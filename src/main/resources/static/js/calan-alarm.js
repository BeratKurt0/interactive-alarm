// Calan alarm ekrani: ses, titresim, erteleme, susturma ve mini oyun akisi.
// Sunucuyla iletisim REST API (/api/alarm-kayit/...) uzerinden yapilir.
document.addEventListener("DOMContentLoaded", () => {
    const sayfa = document.getElementById("calanAlarm");
    const KAYIT = JSON.parse(sayfa.dataset.kayit);
    const bolumler = {
        caliyor: document.getElementById("bolumCaliyor"),
        oyun: document.getElementById("bolumOyun"),
        sonuc: document.getElementById("bolumSonuc")
    };
    let yerelIslem = false; // islemi bu ekran yaptiysa gelen WebSocket bildirimi yok sayilir

    function bolumGoster(ad) {
        Object.entries(bolumler).forEach(([k, el]) => { el.hidden = k !== ad; });
    }

    // ------------------------------------------------------------------
    // Ses: once alarm sesinin mp3 dosyasi denenir; dosya yoksa ya da calinamazsa
    // Web Audio API ile sese ozel bir melodi uretilir.
    // ------------------------------------------------------------------
    const MELODILER = {
        "Klasik Zil":     { tip: "square",   notalar: [[880, .12], [0, .08], [880, .12], [0, .08], [880, .12], [0, .08], [880, .12], [0, .5]] },
        "Kuş Sesleri":    { tip: "sine",     notalar: [[2400, .08, 3400], [0, .06], [2600, .08, 3600], [0, .3], [3000, .1, 2200], [0, .5]] },
        "Sabah Melodisi": { tip: "triangle", notalar: [[523, .2], [659, .2], [784, .2], [1047, .35], [0, .45]] },
        "Dijital Bip":    { tip: "square",   notalar: [[1000, .1], [0, .1], [1000, .1], [0, .7]] },
        "Yağmur":         { tip: "sine",     notalar: [[440, .5, 520], [0, .2], [392, .5, 470], [0, .4]] },
        "Horoz":          { tip: "sawtooth", notalar: [[500, .15, 900], [900, .5, 700], [700, .25, 400], [0, .6]] }
    };
    let sesBaglami = null;
    let sesZamanlayici = null;
    let mp3 = null;
    let ses = KAYIT.sesSeviyesi / 100;

    function melodiCal() {
        const melodi = MELODILER[KAYIT.sesAdi] || MELODILER["Klasik Zil"];
        let t = sesBaglami.currentTime + 0.05;
        melodi.notalar.forEach(([frekans, sure, bitis]) => {
            if (frekans > 0) {
                const osil = sesBaglami.createOscillator();
                const kazanc = sesBaglami.createGain();
                osil.type = melodi.tip;
                osil.frequency.setValueAtTime(frekans, t);
                if (bitis) osil.frequency.linearRampToValueAtTime(bitis, t + sure);
                kazanc.gain.setValueAtTime(0.0001, t);
                kazanc.gain.exponentialRampToValueAtTime(Math.max(0.0002, 0.25 * ses), t + 0.02);
                kazanc.gain.exponentialRampToValueAtTime(0.0001, t + sure);
                osil.connect(kazanc).connect(sesBaglami.destination);
                osil.start(t);
                osil.stop(t + sure + 0.02);
            }
            t += sure;
        });
        return (t - sesBaglami.currentTime) * 1000;
    }

    function sentezBaslat() {
        const Baglam = window.AudioContext || window.webkitAudioContext;
        if (!Baglam) return;
        sesBaglami = sesBaglami || new Baglam();
        const dongu = () => {
            if (sesBaglami.state === "running") {
                sesZamanlayici = setTimeout(dongu, melodiCal());
            } else {
                document.getElementById("sesAc").hidden = false;
                sesZamanlayici = setTimeout(dongu, 500);
            }
        };
        dongu();
    }

    function sesBaslat() {
        mp3 = new Audio(KAYIT.sesYolu);
        mp3.loop = true;
        mp3.volume = ses;
        mp3.addEventListener("error", () => { mp3 = null; sentezBaslat(); }, { once: true });
        mp3.play().catch((hata) => {
            // Dosya var ama tarayici dokunmadan calmaya izin vermiyor
            if (mp3 && hata.name === "NotAllowedError") document.getElementById("sesAc").hidden = false;
        });
    }

    function sesSeviyesi(oran) {
        ses = (KAYIT.sesSeviyesi / 100) * oran;
        if (mp3) mp3.volume = ses;
    }

    function sesDurdur() {
        clearTimeout(sesZamanlayici);
        if (mp3) { mp3.pause(); mp3 = null; }
        if (sesBaglami) sesBaglami.close().catch(() => {});
        sesBaglami = null;
        if (navigator.vibrate) navigator.vibrate(0);
        clearInterval(titresimZamanlayici);
    }

    // Kullanici herhangi bir yere dokununca ses izni alinmis olur
    document.addEventListener("pointerdown", () => {
        document.getElementById("sesAc").hidden = true;
        if (sesBaglami && sesBaglami.state === "suspended") sesBaglami.resume();
        if (mp3 && mp3.paused) mp3.play().catch(() => {});
    });

    let titresimZamanlayici = null;
    if (KAYIT.titresim && navigator.vibrate) {
        // Tarayicilar titresime ancak kullanici sayfaya bir kez dokunduktan sonra izin verir;
        // oncesinde denenirse her seferinde konsola hata yazilir.
        titresimZamanlayici = setInterval(() => {
            const izinVar = !navigator.userActivation || navigator.userActivation.hasBeenActive;
            if (izinVar) navigator.vibrate([600, 300, 600]);
        }, 2000);
    }

    sesBaslat();

    // ------------------------------------------------------------------
    // Sonuc
    // ------------------------------------------------------------------
    function bitir(baslik, metin) {
        sesDurdur();
        if (typeof calisanOyun !== "undefined" && calisanOyun) calisanOyun.durdur();
        document.getElementById("sonucBaslik").textContent = baslik;
        document.getElementById("sonucMetin").textContent = metin;
        bolumGoster("sonuc");
        setTimeout(() => { location.href = "/"; }, 2500);
    }

    async function islem(adres, govde) {
        yerelIslem = true;
        try {
            return await window.api("POST", adres, govde);
        } finally {
            yerelIslem = false;
        }
    }

    // ------------------------------------------------------------------
    // Ertele / Sustur
    // ------------------------------------------------------------------
    const erteleButon = document.getElementById("ertele");
    if (erteleButon) {
        erteleButon.addEventListener("click", async () => {
            erteleButon.disabled = true;
            try {
                await islem("/api/alarm-kayit/" + KAYIT.kayitId + "/ertele");
                bitir("Ertelendi", KAYIT.ertelemeDakika + " dakika sonra tekrar çalacak.");
            } catch (e) {
                alert(e.message);
                erteleButon.disabled = false;
            }
        });
    }

    const susturButon = document.getElementById("sustur");
    if (susturButon) {
        susturButon.addEventListener("click", async () => {
            susturButon.disabled = true;
            try {
                await islem("/api/alarm-kayit/" + KAYIT.kayitId + "/sustur");
                bitir("Günaydın!", "Alarm susturuldu. Güzel bir gün geçir.");
            } catch (e) {
                alert(e.message);
                susturButon.disabled = false;
            }
        });
    }

    // ------------------------------------------------------------------
    // Mini oyun: oyun-cercevesi.js ile yuklenir ve baslatilir
    // ------------------------------------------------------------------
    const oyunMesaj = document.getElementById("oyunMesaj");
    const oyunAlani = document.getElementById("oyunAlani");
    let oyun = null;
    let calisanOyun = null;

    function oyunuBaslat() {
        if (calisanOyun) calisanOyun.durdur();
        calisanOyun = window.oyunCercevesi.baslat(oyun, oyunAlani, KAYIT.zorluk, oyunBitti);
    }

    async function oyunBitti(sonuc) {
        try {
            const yanit = await islem("/api/alarm-kayit/" + KAYIT.kayitId + "/oyun-sonucu", {
                oyunKodu: KAYIT.oyunKodu,
                zorluk: KAYIT.zorluk,
                basarili: sonuc.basarili,
                sureSaniye: sonuc.sureSaniye,
                denemeSayisi: sonuc.denemeSayisi
            });
            if (yanit.durum === "SUSTURULDU") {
                bitir("Günaydın!", "Oyunu " + sonuc.sureSaniye + " saniyede bitirdin, alarm sustu.");
            } else {
                oyunMesaj.textContent = "Olmadı! Alarm çalmaya devam ediyor, tekrar dene.";
                oyunMesaj.hidden = false;
                oyunuBaslat();
            }
        } catch (e) {
            oyunMesaj.textContent = e.message;
            oyunMesaj.hidden = false;
        }
    }

    const oyunButon = document.getElementById("oyunBaslat");
    if (oyunButon) {
        oyunButon.addEventListener("click", async () => {
            oyunButon.disabled = true;
            bolumGoster("oyun");
            sesSeviyesi(0.35); // oyun oynarken ses kisilir ama durmaz
            oyun = await window.oyunCercevesi.yukle(KAYIT.oyunKodu);
            if (!oyun) {
                oyunMesaj.textContent = "Bu oyun yüklenemedi. Alarmı erteleyebilirsin.";
                oyunMesaj.hidden = false;
                return;
            }
            oyunuBaslat();
        });
    }

    // ------------------------------------------------------------------
    // Alarm baska bir sekmeden / cihazdan kapatilirsa bu ekran da kapanir
    // ------------------------------------------------------------------
    window.alarmBildirim.dinle((mesaj) => {
        if (yerelIslem || !mesaj.kayit || mesaj.kayit.kayitId !== KAYIT.kayitId) return;
        if (mesaj.tur === "SUSTURULDU") bitir("Alarm kapatıldı", "Alarm başka bir cihazdan susturuldu.");
        if (mesaj.tur === "ERTELENDI") bitir("Ertelendi", "Alarm başka bir cihazdan ertelendi.");
        if (mesaj.tur === "KACIRILDI") bitir("Alarm kaçırıldı", "Uzun süre kapatılmadığı için alarm durdu.");
    });
});
