import assert from "node:assert/strict";
import test from "node:test";
import { initLibraryPages } from "../../frontend/assets/library-pages.js";

function fixture() {
  const requests = [];
  const errors = [];
  const pages = initLibraryPages({
    fetchPage: (query, signal) => new Promise((resolve, reject) => requests.push({ query, signal, resolve, reject })),
    onChange: () => {},
    onError: error => errors.push(error)
  });
  return { pages, requests, errors };
}

const result = (ids, total = 4, hasNext = true) => ({
  items: ids.map(id => ({ id })), total, hasNext, collectionTotal: 7
});

test("appends each film once and keeps the total independent of the selected list", async () => {
  const { pages, requests } = fixture();
  const first = pages.reload({ tab: "favorite" }, true);
  requests[0].resolve(result([1, 2]));
  await first;
  const next = pages.more();
  await pages.more();
  assert.equal(requests.length, 2);
  assert.equal(requests[1].query.toString(), "tab=favorite&page=1");
  requests[1].resolve(result([2, 3, 4], 4, false));
  await next;
  assert.deepEqual(pages.view.items.map(entry => entry.id), [1, 2, 3, 4]);
  assert.equal(pages.view.collectionTotal, 7);
  assert.equal(pages.view.total, 4);
  await pages.more();
  assert.equal(requests.length, 2);
});

test("ignores an old response after the filter changes or the collection closes", async () => {
  const { pages, requests } = fixture();
  const first = pages.reload({ tab: "all" }, false);
  const recent = pages.reload({ tab: "watched" }, true);
  assert.equal(requests[0].signal.aborted, true);
  requests[1].resolve(result([7], 1, false));
  await recent;
  requests[0].resolve(result([1, 2]));
  await first;
  assert.deepEqual(pages.view.items, [{ id: 7 }]);

  const last = pages.reload({ tab: "all" }, false);
  pages.reset();
  requests[2].resolve(result([3]));
  await last;
  assert.deepEqual(pages.view.items, []);
  assert.equal(pages.view.collectionTotal, null);
});

test("a failed request can retry the same page", async () => {
  const { pages, requests, errors } = fixture();
  const first = pages.reload({ tab: "all" }, false);
  const error = new Error("offline");
  requests[0].reject(error);
  await first;
  assert.deepEqual(errors, [error]);
  assert.equal(pages.view.failed, true);
  const retry = pages.more();
  assert.equal(requests[1].query.get("page"), "0");
  requests[1].resolve(result([4], 1, false));
  await retry;
  assert.equal(pages.view.failed, false);
  assert.deepEqual(pages.view.items, [{ id: 4 }]);
});
