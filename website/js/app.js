/* =================================================_
   UNS App Landing Page - Application Logic (UI, Theme, Lang)
   ================================================= */

let currentLang = 'ar';

function toggleLangDropdown(event) {
    event.stopPropagation();
    const dropdown = document.getElementById('lang-dropdown');
    dropdown.classList.toggle('hidden');
}

function closeDropdowns(event) {
    const dropdown = document.getElementById('lang-dropdown');
    if (dropdown && !dropdown.classList.contains('hidden')) {
        dropdown.classList.add('hidden');
    }
}

function setLanguage(lang) {
    currentLang = lang;
    const html = document.documentElement;
    html.lang = currentLang;
    html.dir = currentLang === 'ar' ? 'rtl' : 'ltr';

    const t = translations[currentLang];
    document.getElementById('page-title').innerText = t.pageTitle;
    document.getElementById('nav-brand').innerText = currentLang === 'ar' ? 'أنس' : 'Uns';
    document.getElementById('nav-features').innerText = t.navFeatures;
    document.getElementById('nav-recitations').innerText = t.navRecitations;
    document.getElementById('nav-apps').innerText = t.navApps;
    document.getElementById('nav-privacy').innerText = t.navPrivacy;
    document.getElementById('nav-about').innerText = t.navAbout;
    document.getElementById('nav-download').innerText = t.navDownload;

    document.getElementById('hero-badge').innerText = t.badge;
    document.getElementById('hero-title-1').innerText = t.title1;
    document.getElementById('hero-title-2').innerText = t.title2;
    document.getElementById('hero-desc').innerText = t.desc;
    document.getElementById('btn-download').innerText = t.download;
    document.getElementById('btn-features').innerText = t.featuresBtn;

    document.getElementById('feat-tag').innerText = t.featTag;
    document.getElementById('feat-title').innerText = t.featTitle;
    document.getElementById('feat-subtitle').innerText = t.featSubtitle;

    document.getElementById('f1-title').innerText = t.f1Title;
    document.getElementById('f1-desc').innerText = t.f1Desc;
    document.getElementById('f2-title').innerText = t.f2Title;
    document.getElementById('f2-desc').innerText = t.f2Desc;
    document.getElementById('f3-title').innerText = t.f3Title;
    document.getElementById('f3-desc').innerText = t.f3Desc;
    document.getElementById('f4-title').innerText = t.f4Title;
    document.getElementById('f4-desc').innerText = t.f4Desc;
    document.getElementById('f5-title').innerText = t.f5Title;
    document.getElementById('f5-desc').innerText = t.f5Desc;
    document.getElementById('f6-title').innerText = t.f6Title;
    document.getElementById('f6-desc').innerText = t.f6Desc;

    document.getElementById('rec-tag').innerText = t.recTag;
    document.getElementById('rec-title').innerText = t.recTitle;
    document.getElementById('rec-subtitle').innerText = t.recSubtitle;

    document.getElementById('r1-tag').innerText = t.r1Tag;
    document.getElementById('r1-title').innerText = t.r1Title;
    document.getElementById('r1-desc').innerText = t.r1Desc;
    document.getElementById('r2-tag').innerText = t.r2Tag;
    document.getElementById('r2-title').innerText = t.r2Title;
    document.getElementById('r2-desc').innerText = t.r2Desc;
    document.getElementById('r3-tag').innerText = t.r3Tag;
    document.getElementById('r3-title').innerText = t.r3Title;
    document.getElementById('r3-desc').innerText = t.r3Desc;

    document.getElementById('apps-tag').innerText = t.appsTag;
    document.getElementById('apps-title').innerText = t.appsTitle;
    document.getElementById('apps-subtitle').innerText = t.appsSubtitle;

    document.getElementById('app1-title').innerText = t.app1Title;
    document.getElementById('app1-sub').innerText = t.app1Sub;
    document.getElementById('app1-desc').innerText = t.app1Desc;
    document.getElementById('app2-title').innerText = t.app2Title;
    document.getElementById('app2-sub').innerText = t.app2Sub;
    document.getElementById('app2-desc').innerText = t.app2Desc;
    document.getElementById('app3-title').innerText = t.app3Title;
    document.getElementById('app3-sub').innerText = t.app3Sub;
    document.getElementById('app3-desc').innerText = t.app3Desc;

    document.getElementById('footer-brand').innerText = t.footerBrand;
    document.getElementById('footer-tagline').innerText = t.footerTagline;
    document.getElementById('footer-copy').innerText = t.footerCopy;

    document.getElementById('lang-dropdown').classList.add('hidden');
}

function toggleTheme() {
    const body = document.body;
    const navbar = document.getElementById('navbar');

    if (body.classList.contains('dark-mode')) {
        body.classList.remove('dark-mode');
        body.classList.add('light-mode');
        navbar.style.backgroundColor = 'rgba(255, 255, 255, 0.85)';
        navbar.style.borderColor = 'rgba(226, 232, 240, 0.8)';
    } else {
        body.classList.remove('light-mode');
        body.classList.add('dark-mode');
        navbar.style.backgroundColor = 'rgba(8, 13, 36, 0.85)';
        navbar.style.borderColor = 'rgba(47, 46, 52, 0.8)';
    }
}
