// Mini oyun: RENK_TUZAGI (Stroop etkisi) - kelimenin anlamini degil, YAZILDIGI RENGI sec.
// Oyun arayuzu icin bkz. /js/oyun-cercevesi.js
(function () {
    const { karistir, sec } = window.OyunYardimci;
    const RENKLER = [
        { ad: "KIRMIZI", kod: "#E53935" },
        { ad: "MAVİ", kod: "#1E88E5" },
        { ad: "YEŞİL", kod: "#2E9E44" },
        { ad: "SARI", kod: "#E3B505" },
        { ad: "MOR", kod: "#8E24AA" },
        { ad: "TURUNCU", kod: "#F57C00" }
    ];
    // tur: soru sayisi, renk: kullanilan renk sayisi, hak: izin verilen hata, sure: soru basina ms (0 = sinirsiz)
    const AYAR = {
        KOLAY: { tur: 5, renk: 4, hak: 2, sure: 0 },
        ORTA: { tur: 7, renk: 5, hak: 2, sure: 4000 },
        ZOR: { tur: 10, renk: 6, hak: 1, sure: 2500 }
    };

    window.MiniOyunlar.RENK_TUZAGI = {
        baslat(alan, ayar, bitti) {
            const a = AYAR[ayar.zorluk] || AYAR.ORTA;
            const renkler = karistir(RENKLER).slice(0, a.renk);
            let tur = 0;
            let hata = 0;
            let murekkep = null;
            let zamanlayici = null;
            let kilitli = false;

            alan.innerHTML = `
                <p class="oyun-yonerge">Yazının <b>rengini</b> seç, ne yazdığını değil!</p>
                <div class="oyun-bilgi">
                    <span>Soru <b class="r-tur">1</b> / ${a.tur}</span>
                    <span>Kalan hak <b class="r-hak">${a.hak - hata}</b></span>
                </div>
                <div class="sure-cubugu" ${a.sure ? "" : "hidden"}><span></span></div>
                <div class="renk-kelime" aria-live="polite"></div>
                <div class="renk-secenekler"></div>`;
            const kelimeEl = alan.querySelector(".renk-kelime");
            const seceneklerEl = alan.querySelector(".renk-secenekler");
            const turEl = alan.querySelector(".r-tur");
            const hakEl = alan.querySelector(".r-hak");
            const sureEl = alan.querySelector(".sure-cubugu span");

            function yeniSoru() {
                kilitli = false;
                const kelime = sec(renkler);
                // Murekkep rengi her zaman kelimeden farkli olur ki tuzak olsun
                murekkep = sec(renkler.filter((r) => r.ad !== kelime.ad));
                turEl.textContent = tur + 1;
                kelimeEl.textContent = kelime.ad;
                kelimeEl.style.color = murekkep.kod;
                kelimeEl.className = "renk-kelime";

                seceneklerEl.innerHTML = karistir(renkler).map((r) => {
                    // ZOR: buton yazilari da yaniltici renkte
                    const yaziRengi = ayar.zorluk === "ZOR" ? sec(renkler.filter((x) => x.ad !== r.ad)).kod : "";
                    return `<button type="button" data-renk="${r.ad}" style="${yaziRengi ? "color:" + yaziRengi : ""}">${r.ad}</button>`;
                }).join("");
                seceneklerEl.querySelectorAll("button").forEach((b) => b.addEventListener("click", () => cevapla(b.dataset.renk)));

                clearTimeout(zamanlayici);
                if (a.sure) {
                    sureEl.style.transition = "none";
                    sureEl.style.width = "100%";
                    requestAnimationFrame(() => requestAnimationFrame(() => {
                        sureEl.style.transition = `width ${a.sure}ms linear`;
                        sureEl.style.width = "0%";
                    }));
                    zamanlayici = setTimeout(() => cevapla(null), a.sure);
                }
            }

            function cevapla(secilen) {
                if (kilitli) return;
                kilitli = true;
                clearTimeout(zamanlayici);
                const dogru = secilen === murekkep.ad;
                kelimeEl.classList.add(dogru ? "dogru" : "yanlis");
                if (dogru) {
                    tur++;
                } else {
                    hata++;
                    hakEl.textContent = Math.max(0, a.hak - hata);
                }
                zamanlayici = setTimeout(() => {
                    if (hata > a.hak) {
                        bitti({ basarili: false, denemeSayisi: 1 });
                    } else if (tur >= a.tur) {
                        bitti({ basarili: true, denemeSayisi: 1 + hata });
                    } else {
                        yeniSoru();
                    }
                }, dogru ? 250 : 650);
            }

            yeniSoru();
            return { durdur() { clearTimeout(zamanlayici); } };
        }
    };
})();
