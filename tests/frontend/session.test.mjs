import assert from "node:assert/strict";
import test from "node:test";
import { createSession } from "../../frontend/assets/session.js";

const success = body => Response.json(body);
const failure = status => new Response(null, {status});
const first = {token:"first", sessionId:"browser"};

test("one refresh for concurrent 401s, retry only the original requests", async () => {
  let renewals = 0;
  let calls = 0;
  const session = createSession(async (path, {headers, body}) => {
    if (path === "/auth/login") return success(first);
    if (path === "/auth/refresh") {
      renewals++;
      assert.equal(headers["X-Session-Id"], first.sessionId);
      assert.equal(headers.Authorization, undefined);
      return success({...first, token:"second"});
    }
    calls++;
    assert.equal(body, '{"favorite":true}');
    return headers.Authorization === "Bearer second" ? success(path) : failure(401);
  });
  await session.login({});
  const paths = ["/api/a", "/api/b"];
  const results = await Promise.all(paths.map(p => session.api(p, {method:"PUT",data:{favorite:true}})));
  assert.deepEqual(results, paths);
  assert.equal(renewals, 1);
  assert.equal(calls, 4);
});

test("never repeat a failed network write, never refresh public requests or 403s", async () => {
  let count = 0;
  const session = createSession(async path => {
    if (path === "/auth/login") return success(first);
    count++;
    if (path === "/api/write") throw new TypeError("offline");
    return failure(path.startsWith("/auth/") ? 401 : 403);
  });
  await session.login({});
  await assert.rejects(session.api("/api/write", {method:"POST"}), /offline/);
  await assert.rejects(session.api("/auth/password/reset"), {status:401});
  await assert.rejects(session.api("/api/admin"), {status:403});
  assert.equal(count, 3);
});

test("stop after one retry if access is still denied", async () => {
  const calls = [];
  const session = createSession(async path => {
    calls.push(path);
    return path.startsWith("/auth/") ? success(first) : failure(401);
  });
  await session.login({});
  await assert.rejects(session.api("/api/library"), {status:401});
  assert.deepEqual(calls, ["/auth/login", "/api/library", "/auth/refresh", "/api/library"]);
});

test("late replies cannot reopen the previous collection after sign out", async () => {
  const pending = Promise.withResolvers();
  const session = createSession(async path => {
    if (path === "/auth/login") return success(first);
    if (path === "/auth/logout") return new Response(null, {status:204});
    return pending.promise;
  });
  await session.login({});
  const request = session.api("/api/library");
  await session.logout();
  pending.resolve(success({items:[]}));
  await assert.rejects(request, {name:"AbortError"});
});

test("a temporary refresh failure allows a subsequent retry", async () => {
  let offline = true;
  const session = createSession(async (path, {headers}) => {
    if (path === "/auth/login") return success(first);
    if (path === "/auth/refresh") {
      if (offline) throw new TypeError("offline");
      return success({...first, token:"second"});
    }
    return headers.Authorization === "Bearer second" ? success("ok") : failure(401);
  });
  await session.login({});
  await assert.rejects(session.api("/api/library"), /offline/);
  offline = false;
  assert.equal(await session.api("/api/library"), "ok");
});
