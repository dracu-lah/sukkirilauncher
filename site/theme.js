/* Theme switcher: system, light, dark. Stored on this device only. */
(function () {
  var d = document.documentElement, k = "sukkiri-theme", modes = ["system", "light", "dark"];
  function get() { try { return localStorage.getItem(k) || "system"; } catch (e) { return "system"; } }
  function set(m) { if (m === "system") d.removeAttribute("data-theme"); else d.setAttribute("data-theme", m); }
  set(get());
  document.addEventListener("DOMContentLoaded", function () {
    var b = document.getElementById("theme");
    if (!b) return;
    function show() { var m = get(); b.textContent = m.charAt(0).toUpperCase() + m.slice(1); b.setAttribute("aria-label", "Colour theme: " + m + ". Press to change."); }
    b.hidden = false; show();
    b.addEventListener("click", function () {
      var m = modes[(modes.indexOf(get()) + 1) % 3];
      try { localStorage.setItem(k, m); } catch (e) {}
      set(m); show();
    });
  });
})();
