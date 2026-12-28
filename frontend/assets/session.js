// The browser owns the HttpOnly refresh cookie. Access tokens live only in this page.
export function createSession(send = globalThis.fetch, locks = globalThis.navigator?.locks) {
  let current = null;
  let generation = 0;
  let renewal = null;

  // Serialize cookie changes across tabs when the browser supports Web Locks.
  function exclusive(action) {
    return locks ? locks.request("movie-library-session", action) : action();
  }

  function check(version, signal) {
    if (version !== generation || signal?.aborted) throw new DOMException("Cancelled", "AbortError");
  }

  async function request(path, { method = "GET", data, signal } = {}, access, sessionId) {
    const headers = {};
    if (access) headers.Authorization = "Bearer " + access;
    if (sessionId) headers["X-Session-Id"] = sessionId;
    if (path.startsWith("/auth/")) headers["X-Movie-Library"] = "1";
    if (data !== undefined) headers["Content-Type"] = "application/json";
    // Complete a cookie rotation even if the user reloads the page mid-request.
    const response = await send(path, {
      method, headers, body: JSON.stringify(data), signal, mode: "same-origin",
      keepalive: path === "/auth/refresh" || path === "/auth/logout"
    });
    if (!response.ok) throw Object.assign(new Error("Request failed"), { status: response.status });
    return response.status === 204 ? null : response.json();
  }

  function clear() {
    generation++;
    current = null;
    renewal = null;
  }

  async function login(data) {
    clear();
    const version = generation;
    const result = await exclusive(() => request("/auth/login", { method:"POST", data }));
    check(version);
    current = result;
  }

  function refresh() {
    if (renewal) return renewal;
    const version = generation;
    renewal = exclusive(async () => {
      check(version);
      const result = await request("/auth/refresh", { method:"POST" }, null, current?.sessionId);
      check(version);
      current = result;
    }).finally(() => {
      if (version === generation) renewal = null;
    });
    return renewal;
  }

  async function api(path, options = {}) {
    if (!path.startsWith("/api/")) return request(path, options);
    const version = generation;
    const original = current;
    const attempt = async () => {
      check(version, options.signal);
      const value = await request(path, options, current?.token);
      check(version, options.signal);
      return value;
    };
    try {
      return await attempt();
    } catch (error) {
      check(version, options.signal);
      if (!original || error.status !== 401) throw error;
      try {
        if (current === original) await refresh();
        return await attempt();
      } catch (retryError) {
        check(version, options.signal);
        throw retryError;
      }
    }
  }

  async function logout() {
    await exclusive(() => request("/auth/logout", { method:"POST" }));
    clear();
  }

  return { api, login, refresh, logout, clear };
}
