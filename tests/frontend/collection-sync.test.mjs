import test from "node:test";
import assert from "node:assert/strict";
import { setImmediate } from "node:timers/promises";
import { initCatalog } from "../../frontend/assets/catalog.js";
import { initDiscovery } from "../../frontend/assets/discovery.js";

class Element {
  constructor(tag = "div") {
    this.tagName = tag;
    this.children = [];
    this.listeners = new Map();
    this.dataset = {};
    this.hidden = false;
    this.open = false;
    this.value = "";
    this.disabled = false;
    this.text = "";
  }
  set textContent(value) { this.text = value; this.children = []; }
  get textContent() { return this.text + this.children.map(child => child.textContent).join(" "); }
  append(...children) { this.children.push(...children); }
  replaceChildren(...children) { this.children = children; this.text = ""; }
  addEventListener(name, callback) {
    if (!this.listeners.has(name)) this.listeners.set(name, []);
    this.listeners.get(name).push(callback);
  }
  querySelector() { return this.submit ??= new Element("button"); }
  querySelectorAll() { return []; }
  reset() {}
  async emit(name) {
    await Promise.all((this.listeners.get(name) ?? []).map(callback => callback({ preventDefault() {} })));
  }
}

function button(root, label) {
  if (root.tagName === "button" && root.textContent === label) return root;
  for (const child of root.children) {
    const found = button(child, label);
    if (found) return found;
  }
}

async function scenario(t, save) {
  const elements = new Map();
  const node = id => {
    if (!elements.has(id)) elements.set(id, new Element());
    return elements.get(id);
  };
  const oldDocument = globalThis.document;
  globalThis.document = {
    getElementById: node,
    createElement: tag => new Element(tag)
  };
  t.after(() => { globalThis.document = oldDocument; });
  node("catalog-kind").value = "title";
  node("catalog-form").elements = { query: { value: "Film" }, year: { value: "" } };
  const film = { id: 12, title: "Film", year: 2001, libraryEntryId: null };
  const other = { id: 24, title: "Other", year: 2002 };
  const saved = { id: 51, tmdbId: 12, movie: { title: "Film", releaseYear: 2001 }, impressions: { watched: true } };
  const calls = [];
  const notifications = [];
  const errors = [];
  const details = [];
  const api = async (path, options = {}) => {
    calls.push({ path, options });
    if (path.startsWith("/api/catalog/films?")) return [film];
    if (path.startsWith("/api/library?")) return {
      items: [{ id: 99, tmdbId: 100, movie: { title: "Anchor", releaseYear: 2000 } }]
    };
    if (path.startsWith("/api/discovery/recommendations?")) return [
      { film, reasons: [] }, { film: other, reasons: [] }
    ];
    if (path.includes("/12/watched?")) return save(saved);
    throw new Error("Unexpected request: " + path);
  };
  const shared = {
    api, t: key => key, language: () => "en", poster: () => new Element("img"),
    requestError: error => errors.push(error)
  };
  let discovery;
  let catalog;
  const onSaved = entry => {
    notifications.push(entry);
    discovery.updateLibraryEntry(entry);
    catalog.updateLibraryEntry(entry);
  };
  discovery = initDiscovery({
    ...shared, titleOf: movie => movie.title, openFilm() {}, onSaved
  });
  catalog = initCatalog({
    ...shared, openFilm: film => details.push(film), onSaved
  });
  await node("catalog-form").emit("submit");
  await setImmediate();
  node("recommendation-panel").open = true;
  discovery.show();
  await setImmediate();
  await node("anchor-results").children[0].emit("click");
  await node("discovery-form").emit("submit");
  return { node, film, saved, calls, notifications, errors, details, discovery, catalog };
}

test("marking a recommendation watched updates the cached catalog card without another search", async t => {
  const s = await scenario(t, entry => entry);
  assert.ok(button(s.node("catalog-results"), "catalogWatchlist"));

  await button(s.node("discovery-results"), "alreadyWatched").emit("click");

  assert.deepEqual(s.notifications, [s.saved]);
  assert.match(s.node("catalog-results").textContent, /alreadyInLibrary/);
  assert.equal(button(s.node("catalog-results"), "catalogWatchlist"), undefined);
  assert.equal(s.node("discovery-results").children.length, 1);
  assert.equal(s.calls.filter(call => call.path.startsWith("/api/catalog/films?")).length, 1);
  await button(s.node("catalog-results"), "catalogDetails").emit("click");
  assert.equal(s.details[0].libraryEntryId, 51);
});

test("a failed watched request does not mark the catalog card saved or remove the recommendation", async t => {
  const s = await scenario(t, () => { throw Object.assign(new Error("Unavailable"), { status: 503 }); });

  await button(s.node("discovery-results"), "alreadyWatched").emit("click");

  assert.equal(s.notifications.length, 0);
  assert.equal(s.node("discovery-results").children.length, 2);
  assert.ok(button(s.node("catalog-results"), "catalogWatchlist"));
  assert.equal(button(s.node("discovery-results"), "alreadyWatched").disabled, false);
  assert.equal(s.errors.length, 1);
});

test("a watched response arriving after sign-out cannot update another account's catalog", async t => {
  let complete;
  const s = await scenario(t, () => new Promise(resolve => { complete = resolve; }));
  const pending = button(s.node("discovery-results"), "alreadyWatched").emit("click");
  assert.equal(typeof complete, "function");

  s.discovery.reset();
  s.catalog.reset();
  complete(s.saved);
  await pending;

  assert.equal(s.notifications.length, 0);
  assert.equal(s.node("catalog-results").children.length, 0);
  assert.equal(s.node("discovery-results").children.length, 0);
});
