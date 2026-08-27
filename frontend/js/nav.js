// =============================================
// HMMS - Public Site Mobile Nav Toggle
// =============================================
document.addEventListener('DOMContentLoaded', function () {
    var burger = document.getElementById('navBurger');
    var menu = document.getElementById('navMobileMenu');
    var overlay = document.getElementById('navOverlay');
    var navEl = document.querySelector('nav');

    if (navEl) {
        var toggleScrolled = function () {
            navEl.classList.toggle('scrolled', window.scrollY > 8);
        };
        toggleScrolled();
        window.addEventListener('scroll', toggleScrolled);
    }

    if (!burger || !menu) return;

    function closeMenu() {
        menu.classList.remove('open');
        burger.classList.remove('active');
        burger.setAttribute('aria-expanded', 'false');
        if (overlay) overlay.classList.remove('show');
        document.body.classList.remove('nav-lock');
    }

    function openMenu() {
        menu.classList.add('open');
        burger.classList.add('active');
        burger.setAttribute('aria-expanded', 'true');
        if (overlay) overlay.classList.add('show');
        document.body.classList.add('nav-lock');
    }

    burger.addEventListener('click', function () {
        if (menu.classList.contains('open')) {
            closeMenu();
        } else {
            openMenu();
        }
    });

    if (overlay) overlay.addEventListener('click', closeMenu);

    menu.querySelectorAll('a').forEach(function (link) {
        link.addEventListener('click', closeMenu);
    });

    window.addEventListener('resize', function () {
        if (window.innerWidth > 900) closeMenu();
    });
});
