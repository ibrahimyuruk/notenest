/*(function(){
    const KEY='nn_theme';
    const root=document.documentElement;
    const prefersDark = window.matchMedia ? window.matchMedia('(prefers-color-scheme: dark)') : {matches:false,addEventListener:()=>{}};

    function applyTheme(next){
        root.setAttribute('data-theme', next);
        try{ localStorage.setItem(KEY,next);}catch(e){}
        const isDark = next === 'dark';
        // aria + ikon senkronu
        ['themeToggle','themeToggleSm'].forEach(id=>{
            const btn = document.getElementById(id);
            if (btn) btn.setAttribute('aria-pressed', isDark ? 'true' : 'false');
        });
        document.querySelectorAll('[data-icon="theme"]').forEach(i=>{
            i.classList.toggle('bi-moon', !isDark);
            i.classList.toggle('bi-sun', isDark);
        });
    }

    // İlk yükleme: localStorage > html attribute > system
    const fromStorage = (()=>{try{ return localStorage.getItem(KEY);}catch(_){ return null; }})();
    const initial = fromStorage || root.getAttribute('data-theme') || (prefersDark.matches ? 'dark' : 'light');
    applyTheme(initial);

    // Toggle
    const toggler = ()=>applyTheme(root.getAttribute('data-theme')==='dark' ? 'light' : 'dark');
    document.getElementById('themeToggle')?.addEventListener('click', toggler);
    document.getElementById('themeToggleSm')?.addEventListener('click', toggler);

    // Sistem teması değişirse ve kullanıcı özel tercih kaydetmemişse uygula
    prefersDark.addEventListener && prefersDark.addEventListener('change', (e)=>{
        try{ if(!localStorage.getItem(KEY)) applyTheme(e.matches?'dark':'light'); }catch(_){}
    });

    // Kısayollar
    document.addEventListener('keydown', (e) => {
        if (e.key === '/' && !e.metaKey && !e.ctrlKey && !e.altKey && !e.target.matches('input,textarea')) {
            e.preventDefault();
            document.querySelector('form[role="search"] input')?.focus();
        }
        if (e.key && e.key.toLowerCase() === 'n' && !e.metaKey && !e.ctrlKey && !e.altKey && !e.target.matches('input,textarea')) {
            window.location.href = '/notes/new';
        }
    });

    // Tooltip
    document.querySelectorAll('[data-bs-toggle="tooltip"]').forEach(el => new bootstrap.Tooltip(el));
})();
*/(function(){
    const KEY='nn_theme';
    const root=document.documentElement;
    const prefersDark = window.matchMedia ? window.matchMedia('(prefers-color-scheme: dark)') : {matches:false, addEventListener:()=>{}, addListener:()=>{}};

    function applyTheme(next){
        root.setAttribute('data-theme', next);
        try{ localStorage.setItem(KEY,next);}catch(e){}
        const isDark = next === 'dark';
        // aria + ikon senkronu
        ['themeToggle','themeToggleSm'].forEach(id=>{
            const btn = document.getElementById(id);
            if (btn) btn.setAttribute('aria-pressed', isDark ? 'true' : 'false');
        });
        document.querySelectorAll('[data-icon="theme"]').forEach(i=>{
            i.classList.toggle('bi-moon', !isDark);
            i.classList.toggle('bi-sun', isDark);
        });
    }

    // İlk yükleme: localStorage > html attribute > system
    const fromStorage = (()=>{try{ return localStorage.getItem(KEY);}catch(_){ return null; }})();
    const initial = fromStorage || root.getAttribute('data-theme') || (prefersDark.matches ? 'dark' : 'light');
    applyTheme(initial);

    // Toggle
    const toggler = ()=>applyTheme(root.getAttribute('data-theme')==='dark' ? 'light' : 'dark');
    document.getElementById('themeToggle')?.addEventListener('click', toggler);
    document.getElementById('themeToggleSm')?.addEventListener('click', toggler);

    // Sistem teması değişirse ve kullanıcı özel tercih kaydetmemişse uygula
    const onChange = (e)=>{ try{ if(!localStorage.getItem(KEY)) applyTheme(e.matches?'dark':'light'); }catch(_){ } };
    if (prefersDark.addEventListener) prefersDark.addEventListener('change', onChange);
    else if (prefersDark.addListener) prefersDark.addListener(onChange); // eski tarayıcılar

    // Kısayollar
    document.addEventListener('keydown', (e) => {
        if (e.key === '/' && !e.metaKey && !e.ctrlKey && !e.altKey && !e.target.matches('input,textarea')) {
            e.preventDefault();
            document.querySelector('form[role="search"] input')?.focus();
        }
        if (e.key && e.key.toLowerCase() === 'n' && !e.metaKey && !e.ctrlKey && !e.altKey && !e.target.matches('input,textarea')) {
            window.location.href = '/notes/new';
        }
        if (e.key && e.key.toLowerCase() === 't' && !e.metaKey && !e.ctrlKey && !e.altKey && !e.target.matches('input,textarea')) {
            toggler();
        }
    });

    // Tooltip (DOMContentLoaded sonrası)
    document.addEventListener('DOMContentLoaded', () => {
        if (window.bootstrap && bootstrap.Tooltip){
            document.querySelectorAll('[data-bs-toggle="tooltip"]').forEach(el => new bootstrap.Tooltip(el));
        }
    });
})();
