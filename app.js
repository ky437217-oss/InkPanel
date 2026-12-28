const covers = {
  neon: "./app/src/main/res/drawable/img_comic_neon_noir_1798449834445.jpg",
  star: "./app/src/main/res/drawable/img_comic_starbound_1798449834116.jpg",
  solstice: "./app/src/main/res/drawable/img_comic_solstice_1798449834570.jpg",
  ronin: "./app/src/main/res/drawable/img_comic_iron_ronin_1798449834764.jpg"
};

const comics = [
  { id:"razors_edge", title:"Razor's Edge: Rain Circuit", subtitle:"A Neon Noir Detective Mystery", publisher:"Redline Editions", genre:"Noir", pages:18, rating:4.9, reads:"48.2K reads", cover:covers.neon, featured:true, synopsis:"When a dead courier's keycard wakes beneath Synth Ramen, disgraced inspector Cole Vance has until dawn to stop Club 21 from auctioning the city's memory vault.", tags:["Cyberpunk","Detective","Complete Arc"] },
  { id:"starbound_halcyon", title:"Starbound: Beyond Halcyon", subtitle:"Retro-Futuristic Space Opera", publisher:"Meridian Comics", genre:"Sci-Fi", pages:18, rating:4.8, reads:"36.7K reads", cover:covers.star, trending:true, synopsis:"Stranded beneath the cobalt rings of Halcyon-4, surveyor Kora Lin discovers an ancient vessel transmitting a welcome beacon centuries too early.", tags:["Space Opera","Exploration","CC BY-NC"] },
  { id:"solstice_keep", title:"Solstice Keep", subtitle:"The Lantern Bridge Chronicles", publisher:"Paper Lantern Studio", genre:"Fantasy", pages:10, rating:4.9, reads:"61.4K reads", cover:covers.solstice, staff:true, synopsis:"Once every hundredth autumn, the floating citadel lowers its mossy bridge. Young Tamsin climbs to reclaim the forgotten solstice bell.", tags:["High Fantasy","All Ages","Watercolor"] },
  { id:"iron_ronin", title:"Iron Ronin: Ash Bridge", subtitle:"Sumi-e Samurai Graphic Novel", publisher:"Ironclad Press", genre:"Action", pages:10, rating:4.8, reads:"29.9K reads", cover:covers.ronin, staff:true, synopsis:"Exiled from the crimson citadel, lone ronin Kuroda guards the crossing at Kiri Valley, facing twelve spears with an unbroken promise.", tags:["Samurai","Ink Wash","Graphic Novel"] },
  { id:"arctic_signal", title:"Station Borealis", subtitle:"A Polar Horror Anthology", publisher:"Valkyrie Archive", genre:"Horror", pages:4, rating:4.6, reads:"18.1K reads", cover:covers.star, staff:true, synopsis:"During the sixty-day polar night, radio operator Ingrid picks up a Morse distress call from a station abandoned in 1978.", tags:["Horror","Polar Night","Anthology"] },
  { id:"clockwork_manor", title:"The Clockwork Manor", subtitle:"Golden Age Detective Revival", publisher:"Valkyrie Archive", genre:"Mystery", pages:4, rating:4.7, reads:"22.6K reads", cover:covers.neon, staff:true, synopsis:"A digitally restored 1948 mystery about a vanished horologist and a locked pendulum tower full of ticking gears.", tags:["Restored","Detective","1948"] },
  { id:"midnight_diner", title:"Corner Booth at 3 AM", subtitle:"Quiet Stories Over Coffee", publisher:"Paper Lantern Studio", genre:"Slice of Life", pages:4, rating:4.9, reads:"31.2K reads", cover:covers.solstice, staff:true, synopsis:"Small miracles unfold in a tiny coastal diner as night-shift nurses, jazz students, and insomniac bakers share pancakes and stories.", tags:["Slice of Life","All Ages","Community"] },
  { id:"pulp_sky_ace", title:"Sky Ace Squadron", subtitle:"1942 Pulp Aviation Classics", publisher:"Valkyrie Archive", genre:"Anthology", pages:4, rating:4.5, reads:"15.8K reads", cover:covers.star, staff:true, synopsis:"Restored Golden Age aviation thrills follow biplane couriers racing monsoons across the Pacific ridge.", tags:["Pulp","1942","Restored"] },
  { id:"harbor_ghost", title:"Foghorn at Pier 8", subtitle:"Maritime Mystery Graphic Novel", publisher:"Redline Editions", genre:"Mystery", pages:4, rating:4.7, reads:"20.4K reads", cover:covers.neon, staff:true, synopsis:"A lighthouse keeper's grandson fishes sealed bottles from Pier 8, each containing an accurate map of tomorrow's missing tugboat.", tags:["Mystery","Maritime","One-Shot"] },
  { id:"mecha_garage", title:"Grease & Titanium", subtitle:"Indie Mecha Pit-Crew Series", publisher:"Ironclad Press", genre:"Sci-Fi", pages:4, rating:4.6, reads:"25.0K reads", cover:covers.ronin, staff:true, synopsis:"Two rookie mechanics buy a rusted salvage mech and have seventy-two hours to tune its reactor before the harbor derby.", tags:["Mecha","Indie","Pit Crew"] }
];

const state = {
  route:"discover",
  genre:"All",
  query:"",
  bag:new Set(JSON.parse(localStorage.getItem("inkpanel-bag") || "[]")),
  library:new Set(JSON.parse(localStorage.getItem("inkpanel-library") || "[]")),
  progress:JSON.parse(localStorage.getItem("inkpanel-progress") || "{}"),
  bookmarks:JSON.parse(localStorage.getItem("inkpanel-bookmarks") || "{}")
};

const app = document.querySelector("#app");
const modal = document.querySelector("#modal");
const reader = document.querySelector("#reader");

function save() {
  localStorage.setItem("inkpanel-bag", JSON.stringify([...state.bag]));
  localStorage.setItem("inkpanel-library", JSON.stringify([...state.library]));
  localStorage.setItem("inkpanel-progress", JSON.stringify(state.progress));
  localStorage.setItem("inkpanel-bookmarks", JSON.stringify(state.bookmarks));
  updateCounts();
}

function updateCounts() {
  document.querySelector("#bag-count").textContent = state.bag.size;
  document.querySelector("#top-bag-count").textContent = state.bag.size;
  document.querySelector("#library-count").textContent = state.library.size;
}

function escapeHTML(value) {
  return String(value).replace(/[&<>"']/g, character => ({
    "&":"&amp;", "<":"&lt;", ">":"&gt;", '"':"&quot;", "'":"&#039;"
  })[character]);
}

function routeName(name) {
  state.route = name;
  document.querySelectorAll("[data-route]").forEach(button => {
    const active = button.dataset.route === name;
    button.classList.toggle("active", active);
  });
  window.scrollTo({ top:0, behavior:"smooth" });
  render();
}

function comicCard(comic) {
  const owned = state.library.has(comic.id);
  const inBag = state.bag.has(comic.id);
  return `
    <article class="comic-card">
      <button class="cover" data-detail="${comic.id}" aria-label="View ${escapeHTML(comic.title)}">
        ${comic.featured ? '<span class="cover-badge">FEATURED</span>' : ""}
        <img src="${comic.cover}" alt="" />
      </button>
      <div class="comic-meta">
        <p>${comic.genre.toUpperCase()} / ${comic.pages} PAGES</p>
        <h3>${escapeHTML(comic.title)}</h3>
        <div class="comic-actions">
          ${owned
            ? `<button class="button small" data-read="${comic.id}">Read</button>`
            : `<button class="button small ${inBag ? "accent" : ""}" data-bag="${comic.id}">${inBag ? "In bag" : "Add +"}</button>`}
          <button class="button small" data-detail="${comic.id}" aria-label="Details">•••</button>
        </div>
      </div>
    </article>`;
}

function renderDiscover() {
  const featured = comics[0];
  const staff = comics.filter(comic => comic.staff);
  app.innerHTML = `
    <section class="hero-feature">
      <div class="hero-copy">
        <p class="eyebrow">FEATURED SERIES</p>
        <h1>${featured.title}</h1>
        <p>${featured.synopsis}</p>
        <div style="display:flex;gap:10px">
          <button class="button accent" data-read="${featured.id}">Read now</button>
          <button class="button outline" data-detail="${featured.id}">Details</button>
        </div>
      </div>
      <div class="hero-cover" style="background-image:url('${featured.cover}')"></div>
    </section>
    <section class="section">
      <div class="section-header"><h2>Editor’s Spotlight</h2><button data-route="catalog">Browse all →</button></div>
      <div class="comic-grid">${staff.slice(0,4).map(comicCard).join("")}</div>
    </section>
    <section class="section">
      <div class="section-header"><h2>Trending now</h2><button data-route="catalog">View catalog →</button></div>
      <div class="comic-grid">${comics.slice(4).map(comicCard).join("")}</div>
    </section>`;
}

function renderCatalog() {
  const genres = ["All","Noir","Sci-Fi","Fantasy","Action","Mystery","Horror","Slice of Life","Anthology"];
  const filtered = comics.filter(comic =>
    (state.genre === "All" || comic.genre === state.genre) &&
    (!state.query || `${comic.title} ${comic.subtitle} ${comic.publisher} ${comic.genre} ${comic.tags.join(" ")}`.toLowerCase().includes(state.query))
  );
  app.innerHTML = `
    <div class="page-heading"><div><p class="eyebrow">DIGITAL CATALOG</p><h1>Browse comics</h1></div><p>${filtered.length} titles</p></div>
    <div class="filter-row">${genres.map(genre => `<button class="filter-chip ${state.genre === genre ? "active" : ""}" data-genre="${genre}">${genre}</button>`).join("")}</div>
    ${filtered.length ? `<div class="comic-grid">${filtered.map(comicCard).join("")}</div>` : `<div class="empty-state"><div><h2>No titles found</h2><p>Try another search or genre.</p></div></div>`}`;
}

function renderLibrary() {
  const owned = comics.filter(comic => state.library.has(comic.id));
  app.innerHTML = `
    <div class="page-heading"><div><p class="eyebrow">YOUR COLLECTION</p><h1>Library</h1></div><p>${owned.length} titles</p></div>
    ${owned.length
      ? `<div class="comic-grid">${owned.map(comicCard).join("")}</div>`
      : `<div class="empty-state"><div><h2>Your library is empty</h2><p>Add a comic to the bag, then claim it for free.</p><button class="button" data-route="catalog">Browse catalog</button></div></div>`}`;
}

function renderBag() {
  const items = comics.filter(comic => state.bag.has(comic.id));
  app.innerHTML = `
    <div class="page-heading"><div><p class="eyebrow">FREE DIGITAL EDITIONS</p><h1>Bag</h1></div><p>${items.length} items</p></div>
    ${items.length ? `
      <div class="bag-layout">
        <div class="bag-list">${items.map(comic => `
          <article class="bag-row">
            <img src="${comic.cover}" alt="" />
            <div><h3>${escapeHTML(comic.title)}</h3><p>${escapeHTML(comic.publisher)} · ${comic.pages} pages</p></div>
            <button data-remove="${comic.id}" aria-label="Remove ${escapeHTML(comic.title)}">×</button>
          </article>`).join("")}</div>
        <aside class="receipt">
          <h3>Order receipt</h3>
          ${items.map(comic => `<div class="receipt-row"><span>${escapeHTML(comic.title)}</span><span>$0.00</span></div>`).join("")}
          <div class="receipt-total"><span>Total</span><span>$0.00</span></div>
          <button class="button accent" id="claim-order" style="width:100%">Claim for free</button>
        </aside>
      </div>` : `<div class="empty-state"><div><h2>Your bag is empty</h2><p>Choose a title and add it to begin.</p><button class="button" data-route="catalog">Browse catalog</button></div></div>`}`;
}

function renderProfile() {
  const reading = Object.keys(state.progress).length;
  app.innerHTML = `
    <div class="page-heading"><div><p class="eyebrow">READER PROFILE</p><h1>My progress</h1></div></div>
    <div class="profile-grid">
      <aside class="profile-card">
        <div class="avatar">IP</div>
        <h2>InkReader</h2>
        <p>Free-reader member</p>
        <div class="profile-stats">
          <div><strong>${state.library.size}</strong><span>OWNED</span></div>
          <div><strong>${reading}</strong><span>READING</span></div>
          <div><strong>${Object.values(state.bookmarks).flat().length}</strong><span>BOOKMARKS</span></div>
        </div>
      </aside>
      <section class="progress-card">
        <p class="eyebrow">WEEKLY READING GOAL</p>
        <h2>${Math.min(reading * 20,100)}%</h2>
        <div class="progress-bar"><i style="width:${Math.min(reading * 20,100)}%"></i></div>
        <p>Keep reading to build your streak.</p>
        ${reading ? `<button class="button" data-route="library">Open library</button>` : `<button class="button" data-route="catalog">Find a comic</button>`}
      </section>
    </div>`;
}

function render() {
  if (state.route === "catalog") renderCatalog();
  else if (state.route === "library") renderLibrary();
  else if (state.route === "bag") renderBag();
  else if (state.route === "profile") renderProfile();
  else renderDiscover();
}

function openDetail(id) {
  const comic = comics.find(item => item.id === id);
  if (!comic) return;
  const owned = state.library.has(id);
  const inBag = state.bag.has(id);
  document.querySelector("#detail-content").innerHTML = `
    <div class="detail-layout">
      <div class="detail-cover" style="background-image:url('${comic.cover}')"></div>
      <div class="detail-info">
        <p class="eyebrow">${comic.publisher}</p>
        <h2 id="detail-title">${escapeHTML(comic.title)}</h2>
        <h3>${escapeHTML(comic.subtitle)}</h3>
        <p class="synopsis">${escapeHTML(comic.synopsis)}</p>
        <div class="detail-tags">${comic.tags.map(tag => `<span>${escapeHTML(tag)}</span>`).join("")}</div>
        <dl>
          <div><dt>Rating</dt><dd>${comic.rating} ★</dd></div>
          <div><dt>Reads</dt><dd>${comic.reads}</dd></div>
          <div><dt>Pages</dt><dd>${comic.pages}</dd></div>
        </dl>
        <div class="detail-actions">
          ${owned
            ? `<button class="button" data-read="${comic.id}">Read now</button>`
            : `<button class="button" data-bag="${comic.id}">${inBag ? "In bag" : "Add to bag"}</button>`}
          <button class="button light" data-preview="${comic.id}">Preview</button>
        </div>
      </div>
    </div>`;
  modal.hidden = false;
}

let readerContext = { comic:null, page:1 };

function openReader(id, claimOwnership = true) {
  const comic = comics.find(item => item.id === id);
  if (!comic) return;
  if (claimOwnership) state.library.add(id);
  save();
  modal.hidden = true;
  readerContext = { comic, page:Math.min(state.progress[id] || 1, comic.pages || 6) };
  document.querySelector("#reader-title").textContent = comic.title;
  document.querySelector("#reader-issue").textContent = `${comic.genre} · ${comic.publisher}`;
  const slider = document.querySelector("#page-slider");
  slider.max = Math.min(comic.pages, 6);
  slider.value = readerContext.page;
  reader.hidden = false;
  renderReaderPage();
}

function renderReaderPage() {
  const { comic, page } = readerContext;
  const pageElement = document.querySelector("#comic-page");
  pageElement.innerHTML = `
    <img src="${comic.cover}" alt="" />
    <div class="panel-overlay"></div>
    <div class="speech one">${page % 2 ? "The city remembers every secret." : "We follow the only lead that remains."}</div>
    <div class="speech two">${page % 3 ? "Stay close. We’re nearly there." : "No turning back now."}</div>
    <div class="caption">PAGE ${page} · ${escapeHTML(comic.subtitle)}</div>`;
  document.querySelector("#page-slider").value = page;
  document.querySelector("#page-label").textContent = `${page} / ${Math.min(comic.pages,6)}`;
  document.querySelector("#reader-bookmark").textContent =
    (state.bookmarks[comic.id] || []).includes(page) ? "★" : "☆";
  state.progress[comic.id] = page;
  save();
}

function toast(message) {
  const element = document.querySelector("#toast");
  element.textContent = message;
  element.classList.add("show");
  clearTimeout(toast.timer);
  toast.timer = setTimeout(() => element.classList.remove("show"), 2200);
}

document.addEventListener("click", event => {
  const route = event.target.closest("[data-route]");
  if (route) { routeName(route.dataset.route); return; }

  const detail = event.target.closest("[data-detail]");
  if (detail) { openDetail(detail.dataset.detail); return; }

  const bag = event.target.closest("[data-bag]");
  if (bag) {
    const id = bag.dataset.bag;
    if (state.bag.has(id)) toast("Already in your bag");
    else { state.bag.add(id); save(); toast("Added to bag"); render(); }
    if (!modal.hidden) openDetail(id);
    return;
  }

  const read = event.target.closest("[data-read], [data-preview]");
  if (read) {
    openReader(read.dataset.read || read.dataset.preview, Boolean(read.dataset.read));
    return;
  }

  const remove = event.target.closest("[data-remove]");
  if (remove) { state.bag.delete(remove.dataset.remove); save(); renderBag(); return; }

  const genre = event.target.closest("[data-genre]");
  if (genre) { state.genre = genre.dataset.genre; renderCatalog(); }

  if (event.target.closest("#claim-order")) {
    [...state.bag].forEach(id => state.library.add(id));
    state.bag.clear();
    save();
    toast("Comics claimed — your library is ready");
    routeName("library");
  }
});

document.querySelector("#modal-close").addEventListener("click", () => modal.hidden = true);
modal.addEventListener("click", event => { if (event.target === modal) modal.hidden = true; });
document.querySelector("#reader-close").addEventListener("click", () => reader.hidden = true);
document.querySelector("#prev-page").addEventListener("click", () => {
  if (readerContext.page > 1) { readerContext.page--; renderReaderPage(); }
});
document.querySelector("#next-page").addEventListener("click", () => {
  const max = Math.min(readerContext.comic.pages,6);
  if (readerContext.page < max) { readerContext.page++; renderReaderPage(); }
});
document.querySelector("#page-slider").addEventListener("input", event => {
  readerContext.page = Number(event.target.value);
  renderReaderPage();
});
document.querySelector("#reader-bookmark").addEventListener("click", () => {
  const id = readerContext.comic.id;
  state.bookmarks[id] ||= [];
  const index = state.bookmarks[id].indexOf(readerContext.page);
  if (index >= 0) state.bookmarks[id].splice(index,1);
  else state.bookmarks[id].push(readerContext.page);
  save();
  renderReaderPage();
  toast(index >= 0 ? "Bookmark removed" : "Page bookmarked");
});
document.querySelector("#search-input").addEventListener("input", event => {
  state.query = event.target.value.trim().toLower();
  if (state.route !== "catalog") routeName("catalog");
  else renderCatalog();
});
document.querySelector("#reader-settings").addEventListener("click", () => {
  const canvas = document.querySelector("#reader-canvas");
  canvas.classList.toggle("comfort");
  toast(canvas.classList.contains("comfort") ? "Comfort mode on" : "Comfort mode off");
});

updateCounts();
render();
