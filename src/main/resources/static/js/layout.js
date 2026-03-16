document.addEventListener("DOMContentLoaded", () => {

  fetch("/components/layout.html")
    .then(res => res.text())
    .then(html => {
      document.body.insertAdjacentHTML("afterbegin", html);
      initLayout();
    });

});

function initLayout() {
  const profileBtn = document.getElementById("profileBtn");
  const sidebar = document.getElementById("profileSidebar");
  const overlay = document.getElementById("overlay");
  const closeBtn = document.getElementById("closeProfileSidebar");

  function closeSidebar() {
    sidebar.classList.remove("show");
    overlay.classList.remove("show");
  }

  profileBtn?.addEventListener("click", () => {
    sidebar.classList.toggle("show");
    overlay.classList.toggle("show");
  });

  overlay?.addEventListener("click", closeSidebar);
  closeBtn?.addEventListener("click", closeSidebar);

  document.addEventListener("keydown", e => {
    if (e.key === "Escape") closeSidebar();
  });
}
