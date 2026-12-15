(function () {
  if (window.__a11yFixInstalled) { return; }
  window.__a11yFixInstalled = true;

  var APP = 'COMPETIA';
  var TITLES = {
    '/': 'Beranda',
    '/login': 'Masuk',
    '/register': 'Daftar',
    '/dashboard': 'Dashboard',
    '/profile': 'Profil Saya',
    '/users': 'Pengguna'
  };

  function pageName() {
    var p = location.pathname.replace(/\/+$/, '') || '/';
    if (TITLES[p]) { return TITLES[p]; }
    var h = document.querySelector('h1:not(#a11y-h1)');
    if (h && h.textContent.trim()) { return h.textContent.trim(); }
    var seg = p.split('/').filter(Boolean).pop() || 'Beranda';
    return seg.charAt(0).toUpperCase() + seg.slice(1);
  }

  function fixTitle() {
    if (document.title && document.title.trim()) { return; }
    var name = pageName();
    document.title = name.indexOf(APP) >= 0 ? name : name + ' | ' + APP;
  }

  function fixLandmarks() {
    var existing = document.querySelector('main, [role="main"]');
    if (existing) { return existing; }

    var layout = document.querySelector('vaadin-app-layout');
    var target = null;

    if (layout) {
      Array.prototype.forEach.call(layout.children, function (c) {
        var slot = c.getAttribute('slot') || '';
        if (slot.indexOf('navbar') === 0) {
          if (!c.hasAttribute('role')) { c.setAttribute('role', 'banner'); }
        } else if (slot === 'drawer') {
          if (!c.hasAttribute('role')) { c.setAttribute('role', 'navigation'); }
          if (!c.hasAttribute('aria-label')) { c.setAttribute('aria-label', 'Menu utama'); }
        } else if (!slot && !target && c.tagName !== 'STYLE' && c.tagName !== 'SCRIPT') {
          target = c;
        }
      });
      if (!target) { return null; }
    } else {
      var outlet = document.getElementById('outlet');
      if (!outlet || outlet.children.length === 0) { return null; }
      target = outlet;
    }

    target.setAttribute('role', 'main');
    return target;
  }

  function fixHeading(main) {
    var mine = document.getElementById('a11y-h1');
    var real = document.querySelectorAll('h1, [role="heading"][aria-level="1"]').length - (mine ? 1 : 0);
    if (real > 0) {
      if (mine) { mine.remove(); }
      return;
    }
    if (!main) { return; }

    var h2 = main.querySelector('h2');
    if (h2) {
      h2.setAttribute('role', 'heading');
      h2.setAttribute('aria-level', '1');
      return;
    }

    var name = pageName();
    if (!mine) {
      mine = document.createElement('h1');
      mine.id = 'a11y-h1';
      mine.style.cssText = 'position:absolute;width:1px;height:1px;margin:-1px;padding:0;overflow:hidden;clip:rect(0,0,0,0);white-space:nowrap;border:0;';
    }
    if (mine.textContent !== name) { mine.textContent = name; }
    if (mine.parentNode !== main) { main.insertBefore(mine, main.firstChild); }
  }

  function fixIndicator() {
    var list = document.querySelectorAll('vaadin-connection-indicator');
    Array.prototype.forEach.call(list, function (el) {
      if (el.getAttribute('aria-hidden') !== 'true') { el.setAttribute('aria-hidden', 'true'); }
    });
  }

  function run() {
    try {
      fixTitle();
      var main = fixLandmarks();
      fixHeading(main);
      fixIndicator();
    } catch (e) { /* jangan ganggu aplikasi */ }
  }

  var timer = null;
  function schedule() {
    if (timer) { return; }
    timer = setTimeout(function () { timer = null; run(); }, 50);
  }

  new MutationObserver(schedule).observe(document.documentElement, {
    childList: true, subtree: true, characterData: true
  });
  run();
})();
