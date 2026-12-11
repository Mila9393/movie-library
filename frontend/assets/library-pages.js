const empty = {
  items: [], page: -1, total: null, collectionTotal: null, filtered: false,
  hasNext: false, loading: false, failed: false
};

export function initLibraryPages({ fetchPage, onChange, onError }) {
  let view = empty;
  let request;

  function reset() {
    request?.abort();
    request = undefined;
    view = empty;
    onChange(view, []);
  }

  function reload(query, filtered) {
    request?.abort();
    request = undefined;
    view = { ...empty, items: [], ids: new Set(), query: new URLSearchParams(query), filtered, hasNext: true };
    return more();
  }

  async function more() {
    if (request || !view.hasNext) return;
    const active = view;
    const controller = new AbortController();
    request = controller;
    active.loading = true;
    active.failed = false;
    const nextPage = active.page + 1;
    const query = new URLSearchParams(active.query);
    query.set("page", nextPage);
    onChange(active, nextPage === 0 ? [] : null);
    try {
      const result = await fetchPage(query, controller.signal);
      if (request !== controller) return;
      const added = [];
      for (const entry of result.items) {
        if (active.ids.has(entry.id)) continue;
        active.ids.add(entry.id);
        active.items.push(entry);
        added.push(entry);
      }
      active.page = nextPage;
      active.total = result.total;
      active.collectionTotal = result.collectionTotal;
      active.hasNext = result.hasNext;
      finish(active);
      onChange(active, added);
    } catch (error) {
      if (request !== controller) return;
      active.failed = true;
      finish(active);
      onChange(active);
      onError(error);
    }
  }

  function finish(active) {
    active.loading = false;
    request = undefined;
  }

  return { reset, reload, more, get view() { return view; } };
}
