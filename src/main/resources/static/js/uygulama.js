// Interaktif Alarm - sayfalarda ortak kullanilan kucuk yardimcilar.

/**
 * REST API istegi. POST isteklerinde Spring Security'nin istedigi CSRF token'i
 * <meta name="_csrf"> etiketinden okunup basliga eklenir.
 * Basarisiz cevapta sunucunun {"hata": "..."} mesajiyla Error firlatir.
 */
window.api = async function (yontem, adres, govde) {
    const basliklar = { "Accept": "application/json" };
    const token = document.querySelector("meta[name=_csrf]");
    const tokenBaslik = document.querySelector("meta[name=_csrf_header]");
    if (token && tokenBaslik) basliklar[tokenBaslik.content] = token.content;
    if (govde !== undefined) basliklar["Content-Type"] = "application/json";
    const cevap = await fetch(adres, {
        method: yontem,
        headers: basliklar,
        credentials: "same-origin",
        body: govde !== undefined ? JSON.stringify(govde) : undefined
    });
    if (cevap.status === 204) return null;
    const veri = await cevap.json().catch(() => null);
    if (!cevap.ok) throw new Error((veri && veri.hata) || "Bir hata oluştu (" + cevap.status + ")");
    return veri;
};

/**
 * Bildirim katmaninin istemci tarafi: ws://.../ws/bildirim adresine baglanir.
 * Sunucu bir alarmi caldirdiginda {"tur": "CALIYOR", "kayit": {...}} mesaji gelir ve
 * kullanici hangi sayfada olursa olsun calan alarm ekranina yonlendirilir.
 * Baglanti koparsa artan bekleme suresiyle (1 sn, 2 sn, 4 sn ... en fazla 30 sn) yeniden baglanir.
 */
window.alarmBildirim = (function () {
    const dinleyiciler = [];
    let soket = null;
    let bekleme = 1000;

    function calanEkranindaMiyiz() {
        return location.pathname.startsWith("/alarm/calan/");
    }

    function mesajGeldi(olay) {
        let mesaj;
        try { mesaj = JSON.parse(olay.data); } catch (e) { return; }
        dinleyiciler.forEach((fn) => fn(mesaj));
        if (mesaj.tur === "CALIYOR" && !calanEkranindaMiyiz()) {
            location.href = "/alarm/calan/" + mesaj.kayit.kayitId;
        }
    }

    function baglan() {
        const protokol = location.protocol === "https:" ? "wss://" : "ws://";
        soket = new WebSocket(protokol + location.host + "/ws/bildirim");
        soket.onopen = () => { bekleme = 1000; };
        soket.onmessage = mesajGeldi;
        soket.onclose = () => {
            setTimeout(baglan, bekleme);
            bekleme = Math.min(bekleme * 2, 30000);
        };
    }

    function baslat() {
        if (!document.querySelector("meta[name=giris]")) return;
        baglan();
        // Baglanti bosta kapanmasin diye ara ara "ping" gonderilir
        setInterval(() => { if (soket && soket.readyState === 1) soket.send("ping"); }, 30000);
        // Sayfa acildiginda zaten calan bir alarm varsa (baglanti kopukken calmis olabilir)
        if (!calanEkranindaMiyiz()) {
            window.api("GET", "/api/alarm-kayit/aktif")
                .then((kayit) => { if (kayit) location.href = "/alarm/calan/" + kayit.kayitId; })
                .catch(() => {});
        }
    }

    return { baslat, dinle: (fn) => dinleyiciler.push(fn) };
})();
document.addEventListener("DOMContentLoaded", () => {

    window.alarmBildirim.baslat();

    // Canli saat: <span data-canli-saat data-24="true">
    document.querySelectorAll("[data-canli-saat]").forEach((el) => {
        const saat24 = el.dataset["24"] !== "false";
        const guncelle = () => {
            el.textContent = new Date().toLocaleTimeString("tr-TR", {
                hour: "2-digit", minute: "2-digit", hour12: !saat24
            });
        };
        guncelle();
        setInterval(guncelle, 1000);
    });

    // Saat kutusunun herhangi bir yerine dokununca tarayicinin saat secicisi acilir
    document.querySelectorAll(".saat-girdi").forEach((girdi) => {
        girdi.addEventListener("click", () => {
            try { girdi.showPicker(); } catch (e) { /* desteklemeyen tarayicida klavyeyle girilir */ }
        });
    });

    // Kaydirici degerini yaninda goster: <input type="range" data-deger-hedef="#id">
    document.querySelectorAll("input[type=range][data-deger-hedef]").forEach((girdi) => {
        const hedef = document.querySelector(girdi.dataset.degerHedef);
        const yaz = () => { if (hedef) hedef.textContent = girdi.value; };
        girdi.addEventListener("input", yaz);
        yaz();
    });

    // Ayarlar: secilen renk/desen/karanlik mod sayfada aninda onizlenir
    const kok = document.documentElement;
    document.querySelectorAll("[data-tema-renk]").forEach((girdi) => {
        girdi.addEventListener("input", () => {
            kok.style.setProperty("--ana", girdi.value);
            const renkAlani = document.getElementById("temaRengi");
            if (renkAlani && renkAlani !== girdi) renkAlani.value = girdi.value;
            document.querySelectorAll(".renk-ornek.secili").forEach((r) => r.classList.remove("secili"));
        });
    });
    document.querySelectorAll("[data-renk-sec]").forEach((buton) => {
        buton.addEventListener("click", () => {
            const renk = buton.dataset.renkSec;
            const renkAlani = document.getElementById("temaRengi");
            if (renkAlani) renkAlani.value = renk;
            kok.style.setProperty("--ana", renk);
            document.querySelectorAll(".renk-ornek.secili").forEach((r) => r.classList.remove("secili"));
            buton.classList.add("secili");
        });
    });
    document.querySelectorAll("input[name=temaDeseni]").forEach((girdi) => {
        girdi.addEventListener("change", () => { kok.dataset.desen = girdi.value; });
    });
    const koyuKutu = document.querySelector("input[name=karanlikMod]");
    if (koyuKutu) {
        koyuKutu.addEventListener("change", () => { kok.dataset.koyu = koyuKutu.checked ? "evet" : "hayir"; });
    }

    // Hitap: "Ozel" secilince ozel ifade alani gorunur
    const ozelAlan = document.getElementById("ozelHitapAlani");
    if (ozelAlan) {
        const goster = () => {
            const secili = document.querySelector("input[name=hitapSekli]:checked");
            ozelAlan.hidden = !(secili && secili.value === "OZEL");
        };
        document.querySelectorAll("input[name=hitapSekli]").forEach((r) => r.addEventListener("change", goster));
        goster();
    }

    // Silme gibi geri alinamaz islemlerde onay iste: <form data-onay="Emin misiniz?">
    document.querySelectorAll("form[data-onay]").forEach((form) => {
        form.addEventListener("submit", (e) => {
            if (!confirm(form.dataset.onay)) e.preventDefault();
        });
    });

    // Basari mesajlari birkac saniye sonra kaybolur
    document.querySelectorAll(".uyari-basari").forEach((uyari) => {
        setTimeout(() => uyari.remove(), 3500);
    });
});
