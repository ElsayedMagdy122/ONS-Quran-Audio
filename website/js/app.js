/* =================================================_
   UNS App Landing Page - Application Logic (UI, Theme, Lang)
   ================================================= */

let currentLang = localStorage.getItem('uns_lang') || 'ar';
let currentTheme = localStorage.getItem('uns_theme') || 'dark';

document.addEventListener('DOMContentLoaded', () => {
    // Apply stored language and theme on load
    setLanguage(currentLang, false);
    applyTheme(currentTheme, false);
});

function toggleLangDropdown(event) {
    event.stopPropagation();
    const dropdown = document.getElementById('lang-dropdown');
    if (dropdown) {
        dropdown.classList.toggle('hidden');
    }
}

function toggleMobileMenu() {
    const mobileMenu = document.getElementById('mobile-menu');
    if (mobileMenu) {
        mobileMenu.classList.toggle('hidden');
    }
}

function closeDropdowns(event) {
    const dropdown = document.getElementById('lang-dropdown');
    if (dropdown && !dropdown.classList.contains('hidden')) {
        dropdown.classList.add('hidden');
    }
}

function setLanguage(lang, save = true) {
    currentLang = lang;
    if (save) {
        localStorage.setItem('uns_lang', currentLang);
    }

    const html = document.documentElement;
    html.lang = currentLang;
    html.dir = currentLang === 'ar' ? 'rtl' : 'ltr';

    const t = translations[currentLang];
    if (!t) return;

    // Safely update elements by ID
    const updateText = (id, text) => {
        const el = document.getElementById(id);
        if (el) el.innerText = text;
    };

    updateText('page-title', t.pageTitle);
    updateText('nav-brand', currentLang === 'ar' ? 'أنس' : 'Uns');

    // Desktop & Mobile Nav links
    ['nav-features', 'm-nav-features'].forEach(id => updateText(id, t.navFeatures));
    ['nav-recitations', 'm-nav-recitations'].forEach(id => updateText(id, t.navRecitations));
    ['nav-apps', 'm-nav-apps'].forEach(id => updateText(id, t.navApps));
    ['nav-tools', 'm-nav-tools'].forEach(id => updateText(id, t.navTools));
    ['nav-privacy', 'm-nav-privacy'].forEach(id => updateText(id, t.navPrivacy));
    ['nav-about', 'm-nav-about'].forEach(id => updateText(id, t.navAbout));

    updateText('nav-download', t.navDownload);

    updateText('hero-badge', t.badge);
    updateText('hero-title-1', t.title1);
    updateText('hero-title-2', t.title2);
    updateText('hero-desc', t.desc);
    updateText('btn-download', t.download);
    updateText('btn-features', t.featuresBtn);

    updateText('feat-tag', t.featTag);
    updateText('feat-title', t.featTitle);
    updateText('feat-subtitle', t.featSubtitle);

    updateText('f1-title', t.f1Title);
    updateText('f1-desc', t.f1Desc);
    updateText('f2-title', t.f2Title);
    updateText('f2-desc', t.f2Desc);
    updateText('f3-title', t.f3Title);
    updateText('f3-desc', t.f3Desc);
    updateText('f4-title', t.f4Title);
    updateText('f4-desc', t.f4Desc);
    updateText('f5-title', t.f5Title);
    updateText('f5-desc', t.f5Desc);
    updateText('f6-title', t.f6Title);
    updateText('f6-desc', t.f6Desc);

    updateText('rec-tag', t.recTag);
    updateText('rec-title', t.recTitle);
    updateText('rec-subtitle', t.recSubtitle);

    updateText('r1-tag', t.r1Tag);
    updateText('r1-title', t.r1Title);
    updateText('r1-desc', t.r1Desc);
    updateText('r2-tag', t.r2Tag);
    updateText('r2-title', t.r2Title);
    updateText('r2-desc', t.r2Desc);
    updateText('r3-tag', t.r3Tag);
    updateText('r3-title', t.r3Title);
    updateText('r3-desc', t.r3Desc);

    updateText('apps-tag', t.appsTag);
    updateText('apps-title', t.appsTitle);
    updateText('apps-subtitle', t.appsSubtitle);

    updateText('app1-title', t.app1Title);
    updateText('app1-sub', t.app1Sub);
    updateText('app1-desc', t.app1Desc);
    updateText('app2-title', t.app2Title);
    updateText('app2-sub', t.app2Sub);
    updateText('app2-desc', t.app2Desc);
    updateText('app3-title', t.app3Title);
    updateText('app3-sub', t.app3Sub);
    updateText('app3-desc', t.app3Desc);

    updateText('footer-brand', t.footerBrand);
    updateText('footer-tagline', t.footerTagline);
    updateText('footer-copy', t.footerCopy);

    // Privacy policy specific translations
    updateText('privacy-title', t.privacyTitle);
    updateText('privacy-updated', t.privacyUpdated);
    updateText('privacy-intro', t.privacyIntro);
    updateText('privacy-contents', t.privacyContents);
    updateText('sidebar-intro', t.sidebarIntro);
    updateText('sidebar-p1', t.sidebarP1);
    updateText('sidebar-p2', t.sidebarP2);
    updateText('sidebar-p3', t.sidebarP3);
    updateText('sidebar-p4', t.sidebarP4);
    updateText('sidebar-p5', t.sidebarP5);
    updateText('sidebar-p6', t.sidebarP6);
    updateText('sidebar-p7', t.sidebarP7);

    updateText('p1-title', t.p1Title);
    updateText('p1-li1', t.p1Li1);
    updateText('p1-li2', t.p1Li2);
    updateText('p2-title', t.p2Title);
    updateText('p2-desc', t.p2Desc);
    updateText('p2-box', t.p2Box);
    updateText('p3-title', t.p3Title);
    updateText('p3-desc', t.p3Desc);
    updateText('p4-title', t.p4Title);
    updateText('p4-li1', t.p4Li1);
    updateText('p4-li2', t.p4Li2);
    updateText('p5-title', t.p5Title);
    updateText('p5-li1', t.p5Li1);
    updateText('p5-li2', t.p5Li2);
    updateText('p6-title', t.p6Title);
    updateText('p6-desc', t.p6Desc);
    updateText('p7-title', t.p7Title);
    updateText('p7-desc', t.p7Desc);

    // Tools specific translations
    updateText('tools-heading', t.toolsHeading);
    updateText('tools-sub', t.toolsSub);
    updateText('tab-albums-btn', t.tabAlbums);
    updateText('tab-playlist-btn', t.tabPlaylist);
    updateText('tab-wallpapers-btn', t.tabWallpapers);
    updateText('loadBtn', t.fetchReadersBtn);
    updateText('lbl-title', t.playlistTitleLabel);
    updateText('lbl-desc', t.playlistDescLabel);
    updateText('lbl-cover', t.playlistCoverLabel);
    updateText('lbl-creator', t.playlistCreatorLabel);
    updateText('lbl-curated', t.playlistCuratedLabel);
    updateText('lbl-reader', t.selectReaderLabel);
    updateText('lbl-surah', t.selectSurahLabel);
    updateText('btn-add-track', t.addToListBtn);
    updateText('btn-gen-sql', t.generateSqlBtn);
    updateText('btn-copy-sql', t.copySqlBtn);

    const dropdown = document.getElementById('lang-dropdown');
    if (dropdown) {
        dropdown.classList.add('hidden');
    }
}

function toggleTheme() {
    currentTheme = currentTheme === 'dark' ? 'light' : 'dark';
    applyTheme(currentTheme, true);
}

function applyTheme(theme, save = true) {
    currentTheme = theme;
    if (save) {
        localStorage.setItem('uns_theme', currentTheme);
    }

    const body = document.body;
    const navbar = document.getElementById('navbar');

    if (currentTheme === 'light') {
        body.classList.remove('dark-mode');
        body.classList.add('light-mode');
        if (navbar) {
            navbar.style.backgroundColor = 'rgba(255, 255, 255, 0.85)';
            navbar.style.borderColor = 'rgba(226, 232, 240, 0.8)';
        }
    } else {
        body.classList.remove('light-mode');
        body.classList.add('dark-mode');
        if (navbar) {
            navbar.style.backgroundColor = 'rgba(8, 13, 36, 0.85)';
            navbar.style.borderColor = 'rgba(47, 46, 52, 0.8)';
        }
    }
}
