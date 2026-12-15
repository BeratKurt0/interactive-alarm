// Mini oyun cercevesi: hem calan alarm ekrani hem antrenman sayfasi oyunlari bununla yukler ve baslatir.
//
// Her oyun /js/oyunlar/<kod-kucuk-tireli>.js dosyasinda su arayuzu uygular:
//   window.MiniOyunlar[KOD] = {
//     baslat(alan, ayar, bitti) {          // alan: cizilecek eleman, ayar: { zorluk }
//       ...
//       bitti({ basarili: true, denemeSayisi: 1 });   // oyun bitince bir kez cagrilir
//       return { durdur() { ... } };       // zamanlayicilari / klavye dinleyicilerini temizler
//     }
//   }
// Sure olcumu cercevede yapilir; oyun sadece sonucu bildirir.

window.MiniOyunlar = window.MiniOyunlar || {};

/** Oyunlarin ortak kullandigi kucuk yardimcilar. */
window.OyunYardimci = {
    rastgele(alt, ust) {
        return alt + Math.floor(Math.random() * (ust - alt + 1));
    },
    /** Dizinin karistirilmis bir kopyasini dondurur (Fisher-Yates). */
    karistir(dizi) {
        const kopya = dizi.slice();
        for (let i = kopya.length - 1; i > 0; i--) {
            const j = Math.floor(Math.random() * (i + 1));
            [kopya[i], kopya[j]] = [kopya[j], kopya[i]];
        }
        return kopya;
    },
    sec(dizi) {
        return dizi[Math.floor(Math.random() * dizi.length)];
    },
    /** HTML'e yazilacak metindeki ozel karakterleri kacirir. */
    kacir(metin) {
        return String(metin).replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
    }
};

window.oyunCercevesi = (function () {
    function dosya(kod) {
        return "/js/oyunlar/" + kod.toLowerCase().replace(/_/g, "-") + ".js";
    }

    function betikYukle(adres) {
        return new Promise((tamam, hata) => {
            const betik = document.createElement("script");
            betik.src = adres;
            betik.onload = tamam;
            betik.onerror = hata;
            document.head.appendChild(betik);
        });
    }

    /** Oyun dosyasini (gerekirse) yukler; oyun yoksa null dondurur. */
    async function yukle(kod) {
        if (!window.MiniOyunlar[kod]) {
            try { await betikYukle(dosya(kod)); } catch (e) { /* dosya yok */ }
        }
        return window.MiniOyunlar[kod] || null;
    }

    /**
     * Oyunu baslatir. Oyun bitince sonucFn({ basarili, denemeSayisi, sureSaniye }) cagrilir.
     * Donen nesnenin durdur() metodu oyunu yarida keser.
     */
    function baslat(oyun, alan, zorluk, sonucFn) {
        alan.innerHTML = "";
        const baslangic = performance.now();
        let bitti = false;
        let kontrol = null;
        kontrol = oyun.baslat(alan, { zorluk }, (sonuc) => {
            if (bitti) return;
            bitti = true;
            if (kontrol && kontrol.durdur) kontrol.durdur();
            const sure = Math.round((performance.now() - baslangic) / 1000);
            sonucFn({
                basarili: !!(sonuc && sonuc.basarili),
                denemeSayisi: Math.max(1, Math.min((sonuc && sonuc.denemeSayisi) || 1, 100)),
                sureSaniye: Math.min(sure, 3600)
            });
        });
        return {
            durdur() {
                bitti = true;
                if (kontrol && kontrol.durdur) kontrol.durdur();
            }
        };
    }

    return { yukle, baslat };
})();
