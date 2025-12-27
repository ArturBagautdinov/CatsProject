<!doctype html>
<html lang="ru">
<head>
  <meta charset="utf-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1"/>
  <title>Породы кошек</title>
  <style>
    body{font-family:Arial, sans-serif;margin:16px;}
    header{margin-bottom:16px;}
    .row{display:flex;gap:12px;align-items:center;flex-wrap:wrap;}
    .grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(260px,1fr));gap:12px;}
    .card{border:1px solid #ddd;padding:12px;}
    .muted{color:#555;font-size:13px;}
    .pill{font-size:12px;border:1px solid #999;padding:1px 6px;}
    .btn{padding:6px 10px;cursor:pointer;}
    .gallery{display:grid;grid-template-columns:repeat(auto-fit,minmax(160px,1fr));gap:8px;margin-top:10px;}
    .gallery img{width:100%;height:140px;object-fit:cover;border:1px solid #ddd;}
    .modal{position:fixed;inset:0;background:rgba(0,0,0,.3);display:none;align-items:center;justify-content:center;padding:16px;}
    .modal .box{background:#fff;border:1px solid #ddd;max-width:900px;width:100%;max-height:85vh;overflow:auto;}
    .pad{margin-top:10px;}
  </style>
</head>
<body>

<header class="row">
  <div>
    <div style="font-weight:700;font-size:18px">Породы кошек</div>
  </div>

  <div class="row">
    <label class="row" style="gap:8px">
      <input id="hypoFilter" type="checkbox" ${hypo?string("checked","")}/>
      Только гипоаллергенные
    </label>

    <button class="btn" id="openCatOfDay">Случайный котик дня</button>
  </div>
</header>

<div class="card">
  <div style="font-weight:700">Галерея случайных котиков</div>
  <div class="muted">Lazy loading при прокрутке (нажать "Ещё котиков")</div>
  <div class="pad row" style="justify-content:space-between">
    <button class="btn" id="reloadGallery">Ещё котиков</button>
  </div>

  <div id="gallery" class="gallery"></div>
  <div id="infinite" style="height:1px;"></div>
</div>

<div style="height:16px"></div>

<section class="grid">
  <#list breeds as b>
    <article class="card" data-breed-id="${b.id}">
      <div class="row" style="justify-content:space-between">
        <div style="font-weight:700">${b.name}</div>
        <#if (b.hypoallergenic!0) == 1><span class="pill">Hypo</span></#if>
      </div>

      <div class="muted">${(b.origin)!""} • ${(b.life_span)!""} лет</div>

      <div class="pad">
        <div class="muted">Адаптивность: <span class="stars" data-stars="${b.adaptability!0}"></span></div>
        <div class="muted">Дружелюбность: <span class="stars" data-stars="${b.affection_level!0}"></span></div>
        <div class="muted">Интеллект: <span class="stars" data-stars="${b.intelligence!0}"></span></div>
      </div>

      <div class="pad">
        <button class="btn js-details">Подробнее + фото</button>
      </div>
    </article>
  </#list>
</section>

<div class="modal" id="modal">
  <div class="box">
    <div style="padding:12px;">
      <div class="row" style="justify-content:space-between">
        <div>
          <div id="mTitle" style="font-weight:700;font-size:18px"></div>
          <div id="mMeta" class="muted"></div>
        </div>
        <button class="btn" id="closeModal">Закрыть</button>
      </div>

      <p id="mDesc" class="muted"></p>
      <div id="mTemper" class="muted" style="margin-bottom:10px"></div>

      <div class="gallery" id="mImages"></div>
    </div>
  </div>
</div>

<div class="modal" id="catOfDayModal">
  <div class="box">
    <div style="padding:12px;">
      <div class="row" style="justify-content:space-between">
        <div style="font-weight:700;font-size:18px">Котик дня</div>
        <button class="btn" id="closeCatOfDay">Закрыть</button>
      </div>

      <div class="pad">
        <img id="codImg"
             src="${catOfDayUrl}"
             alt="cat of day"
             style="width:100%;max-height:70vh;object-fit:cover;border:1px solid #ddd"/>
      </div>
    </div>
  </div>
</div>

<script>
  const BASE = "${(contextPath!"")?js_string}";

  function stars(n){
    n = Math.max(0, Math.min(5, Number(n||0)));
    return "★".repeat(n) + "☆".repeat(5-n);
  }
  document.querySelectorAll("[data-stars]").forEach(el => el.textContent = stars(el.dataset.stars));

  document.getElementById("hypoFilter").addEventListener("change", (e) => {
    const url = new URL(window.location.href);
    if (e.target.checked) url.searchParams.set("hypo","1");
    else url.searchParams.delete("hypo");
    window.location.href = url.toString();
  });

  const modal = document.getElementById("modal");
  const closeModal = () => modal.style.display = "none";
  document.getElementById("closeModal").addEventListener("click", closeModal);
  modal.addEventListener("click", (e) => { if (e.target === modal) closeModal(); });

  async function openBreed(breedId){
    const url = BASE + "/api/breed?id=" + encodeURIComponent(breedId);

    const res = await fetch(url);
    if(!res.ok) throw new Error("API error");
    const data = await res.json();

    const b = data.breed || {};
    document.getElementById("mTitle").textContent = b.name || "";
    document.getElementById("mMeta").textContent =
            (b.origin || "") + " • " + (b.life_span || "") + " лет";
    document.getElementById("mDesc").textContent = b.description || "";
    document.getElementById("mTemper").textContent = "Темперамент: " + (b.temperament || "");

    const box = document.getElementById("mImages");
    box.innerHTML = "";
    (data.images || []).forEach(imgUrl => {
      const img = document.createElement("img");
      img.loading = "lazy";
      img.src = imgUrl;
      box.appendChild(img);
    });

    modal.style.display = "flex";
  }

  document.querySelectorAll(".js-details").forEach(btn => {
    btn.addEventListener("click", async (e) => {
      const card = e.target.closest("[data-breed-id]");
      try { await openBreed(card.dataset.breedId); }
      catch { alert("Не удалось загрузить данные (ошибка внешнего API)."); }
    });
  });

  const cod = document.getElementById("catOfDayModal");
  document.getElementById("openCatOfDay").addEventListener("click", async () => {
    try {
      const res = await fetch(BASE + "/api/cat-of-day");
      if (res.ok) {
        const data = await res.json();
        if (data && data.url) document.getElementById("codImg").src = data.url;
      }
    } catch (e) {}
    cod.style.display = "flex";
  });
  document.getElementById("closeCatOfDay").addEventListener("click", () => cod.style.display = "none");
  cod.addEventListener("click", (e) => { if (e.target === cod) cod.style.display = "none"; });

  const gallery = document.getElementById("gallery");
  let galleryLoading = false;

  async function loadGalleryBatch(limit){
    if (galleryLoading) return;
    galleryLoading = true;
    try{
      const res = await fetch(BASE + "/api/gallery?limit=" + encodeURIComponent(String(limit || 12)));
      if(!res.ok) throw new Error("gallery api error");
      const data = await res.json();
      (data.images || []).forEach(imgUrl => {
        const img = document.createElement("img");
        img.loading = "lazy";
        img.src = imgUrl;
        gallery.appendChild(img);
      });
    } finally {
      galleryLoading = false;
    }
  }

  document.getElementById("reloadGallery").addEventListener("click", () => loadGalleryBatch(12));
  loadGalleryBatch(12);

  const sentinel = document.getElementById("infinite");
  const io = new IntersectionObserver((entries) => {
    if(entries.some(e => e.isIntersecting)) loadGalleryBatch(12);
  });
  io.observe(sentinel);
</script>
</body>
</html>
