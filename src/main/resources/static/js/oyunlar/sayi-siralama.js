// Mini oyun: SAYI_SIRALAMA - karisik sayilara kucukten buyuge dogru dokun.
// Oyun arayuzu icin bkz. /js/oyun-cercevesi.js
(function () {
    const { karistir, rastgele } = window.OyunYardimci;
    // adet: sayi sayisi, sutun: izgara genisligi, ardisik: 1..n mi yoksa rastgele sayilar mi, ipucu: siradaki sayi gosterilsin mi
    const AYAR = {
        KOLAY: { adet: 9, sutun: 3, ardisik: true, ipucu: true },
        ORTA: { adet: 16, sutun: 4, ardisik: true, ipucu: true },
        ZOR: { adet: 20, sutun: 4, ardisik: false, ipucu: false }
    };

    function sayilariUret(a) {
        if (a.ardisik) return Array.from({ length: a.adet }, (_, i) => i + 1);
        const kume = new Set();
        while (kume.size < a.adet) kume.add(rastgele(1, 99));
        return [...kume];
    }

    window.MiniOyunlar.SAYI_SIRALAMA = {
        baslat(alan, ayar, bitti) {
            const a = AYAR[ayar.zorluk] || AYAR.ORTA;
            const sayilar = sayilariUret(a);
            const sirali = sayilar.slice().sort((x, y) => x - y);
            let sira = 0;
            let hata = 0;
            let zamanlayici = null;

            alan.innerHTML = `
                <p class="oyun-yonerge">Sayılara <b>küçükten büyüğe</b> doğru dokun.</p>
                <div class="oyun-bilgi">
                    <span>${a.ipucu ? 'Sıradaki <b class="s-sonraki"></b>' : 'Kalan <b class="s-kalan"></b>'}</span>
                    <span>Hata <b class="s-hata">0</b></span>
                </div>
                <div class="sayi-izgara" style="grid-template-columns: repeat(${a.sutun}, 1fr)">
                    ${karistir(sayilar).map((n) => `<button type="button" data-sayi="${n}">${n}</button>`).join("")}
                </div>`;
            const sonrakiEl = alan.querySelector(".s-sonraki");
            const kalanEl = alan.querySelector(".s-kalan");
            const hataEl = alan.querySelector(".s-hata");

            function bilgiYaz() {
                if (sonrakiEl) sonrakiEl.textContent = sirali[sira];
                if (kalanEl) kalanEl.textContent = sirali.length - sira;
            }

            alan.querySelectorAll("[data-sayi]").forEach((b) => {
                b.addEventListener("click", () => {
                    if (b.classList.contains("tamam") || sira >= sirali.length) return;
                    if (Number(b.dataset.sayi) === sirali[sira]) {
                        b.classList.add("tamam");
                        b.disabled = true;
                        sira++;
                        bilgiYaz();
                        if (sira === sirali.length) {
                            // Her 3 hata bir deneme sayilir (puandan duser)
                            zamanlayici = setTimeout(() => bitti({ basarili: true, denemeSayisi: 1 + Math.floor(hata / 3) }), 300);
                        }
                    } else {
                        hata++;
                        hataEl.textContent = hata;
                        b.classList.remove("yanlis");
                        void b.offsetWidth; // animasyonu yeniden baslatmak icin
                        b.classList.add("yanlis");
                    }
                });
            });

            bilgiYaz();
            return { durdur() { clearTimeout(zamanlayici); } };
        }
    };
})();
