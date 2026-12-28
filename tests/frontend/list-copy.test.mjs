import assert from "node:assert/strict";
import test from "node:test";
import { collectFilms, formatList } from "../../frontend/assets/list-copy.js";

const view = { query: new URLSearchParams("tab=watchlist&genre=Drama&actors=true&q=Fellini"), total: 3 };
const film = (id, title) => ({
  id, movie: { title, releaseYear: id === 1 ? null : 2000 + id }, impressions: { note: "Private" }
});
const titleOf = movie => movie.title;

test("copy includes every page and preserves the filters without moving the poster grid", async () => {
  const calls = [];
  const films = await collectFilms(view, async query => {
    calls.push(query.toString());
    const first = calls.length === 1;
    return {
      total: 3, hasNext: first,
      items: first ? [film(1, "Я\n здесь"), film(3, "Атлас")] : [film(2, "Атлас")]
    };
  }, titleOf, new AbortController().signal);
  assert.deepEqual(calls, [0, 1].map(page => view.query + "&page=" + page));
  assert.equal(view.query.has("page"), false);
  assert.equal(formatList(films, "ru"), "1. Атлас (2002)\n2. Атлас (2003)\n3. Я здесь");
});

test("format uses natural ordering and the interface language", () => {
  const films = ["Zoo", "Été", "Film 10", "film 2"].map(title => ({ title }));
  assert.equal(formatList(films, "fr"), "1. Été\n2. film 2\n3. Film 10\n4. Zoo");
  assert.equal(formatList([], "en"), "");
});

test("no partial or duplicate list when a page changes or fails", async () => {
  const signal = new AbortController().signal;
  for (const result of [
    { total: 2, items: [film(1, "A")] },
    { total: 3, items: [film(1, "A"), film(1, "A"), film(2, "B")] },
    { total: 3, items: [film(1, "A")] }
  ]) assert.equal(await collectFilms(view, async () => result, titleOf, signal), null);
  await assert.rejects(collectFilms(view, async () => { throw Error("offline"); }, titleOf, signal), /offline/);
});

test("changing account or filters can cancel an in-flight copy", async () => {
  const controller = new AbortController();
  const promise = collectFilms(view, async () => {
    controller.abort();
    return { total: 3, items: [film(1, "Cancelled")] };
  }, titleOf, controller.signal);
  await assert.rejects(promise, { name: "AbortError" });
});
