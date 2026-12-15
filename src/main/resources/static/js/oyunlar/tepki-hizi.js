// Mini oyun: TEPKI_HIZI - ekran yesile dondugu anda dokun.
// Erken dokunmak ya da yavas kalmak turu tekrarlatir; cok fazla hata oyunu kaybettirir.
// Oyun arayuzu icin bkz. /js/oyun-cercevesi.js
(function () {
    const { rastgele } = window.OyunYardimci;
    // tur: basarili tur sayisi, sinir: kabul edilen en uzun tepki suresi (ms), maxHata: kaybetmek icin hata sayisi
    const AYAR = {
        KOLAY: { tur: 3, sinir: 1000, maxHata: 6 },
        ORTA: { tur: 4, sinir: 700, maxHata: 6 },
        ZOR: { tur: 5, sinir: 500, maxHata: 5 }
    };

    window.MiniOyunlar.TEPKI_HIZI = {
        baslat(alan, ayar, bitti) {
            const a = AYAR[ayar.zorluk] || AYAR.ORTA;
            const sureler = [];
            let hata = 0;
            let durum = "bekle"; // bekle -> hazir -> (sonuc) -> bekle ...
            let yesilAn = 0;
            let zamanlayici = null;

            alan.innerHTML = `
                <p class="oyun-yonerge">Kutu <b>yeşil</b> olduğu anda dokun. ${a.sinir} ms'den hızlı olmalısın.</p>
                <div class="oyun-bilgi">
                    <span>Tur <b class="t-tur">0</b> / ${a.tur}</span>
                    <span>Hata <b class="t-hata">0</b> / ${a.maxHata}</span>
                </div>
                <button type="button" class="tepki-kutu"><span class="tepki-yazi"></span></button>
                <div class="tepki-sureler"></div>`;
            const kutu = alan.querySelector(".tepki-kutu");
            const yazi = alan.querySelector(".tepki-yazi");
            const turEl = alan.querySelector(".t-tur");
            const hataEl = alan.querySelector(".t-hata");
            const surelerEl = alan.querySelector(".tepki-sureler");

            function turBaslat() {
                durum = "bekle";
                kutu.className = "tepki-kutu bekle";
                yazi.textContent = "Bekle…";
                zamanlayici = setTimeout(() => {
                    durum = "hazir";
                    kutu.className = "tepki-kutu hazir";
                    yazi.textContent = "ŞİMDİ!";
                    yesilAn = performance.now();
                }, rastgele(1500, 4000));
            }

            function hataYap(mesaj) {
                hata++;
                hataEl.textContent = hata;
                durum = "sonuc";
                kutu.className = "tepki-kutu hata";
                yazi.textContent = mesaj;
                if (hata >= a.maxHata) {
                    zamanlayici = setTimeout(() => bitti({ basarili: false, denemeSayisi: 1 }), 900);
                } else {
                    zamanlayici = setTimeout(turBaslat, 1100);
                }
            }

            // click yerine pointerdown: dokunma aninda tetiklenir, olcum daha dogru olur
            kutu.addEventListener("pointerdown", (olay) => {
                olay.preventDefault();
                if (durum === "bekle") {
                    clearTimeout(zamanlayici);
                    hataYap("Çok erken!");
                } else if (durum === "hazir") {
                    const ms = Math.round(performance.now() - yesilAn);
                    if (ms > a.sinir) {
                        hataYap("Yavaş: " + ms + " ms");
                        return;
                    }
                    sureler.push(ms);
                    turEl.textContent = sureler.length;
                    surelerEl.insertAdjacentHTML("beforeend", `<span class="cip">${ms} ms</span>`);
                    durum = "sonuc";
                    kutu.className = "tepki-kutu iyi";
                    yazi.textContent = ms + " ms";
                    if (sureler.length >= a.tur) {
                        const ortalama = Math.round(sureler.reduce((x, y) => x + y, 0) / sureler.length);
                        yazi.textContent = "Ortalama " + ortalama + " ms";
                        // Her 2 hata bir deneme sayilir (puandan duser)
                        zamanlayici = setTimeout(() => bitti({ basarili: true, denemeSayisi: 1 + Math.floor(hata / 2) }), 900);
                    } else {
                        zamanlayici = setTimeout(turBaslat, 900);
                    }
                }
            });

            turBaslat();
            return { durdur() { clearTimeout(zamanlayici); } };
        }
    };
})();
