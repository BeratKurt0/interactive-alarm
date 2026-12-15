// Mini oyun: HAFIZA_KARTLARI - kapali kartlari cevir, eslesen ciftleri bul.
// Oyun arayuzu icin bkz. /js/oyun-cercevesi.js
(function () {
    const { karistir } = window.OyunYardimci;
    const SIMGELER = ["🌞", "🌙", "⭐", "☁️", "⚡", "🌈", "❄️", "🔥", "🍀", "🎵", "🐝", "🍎"];
    const CIFT_SAYISI = { KOLAY: 4, ORTA: 6, ZOR: 8 };

    window.MiniOyunlar.HAFIZA_KARTLARI = {
        baslat(alan, ayar, bitti) {
            const cift = CIFT_SAYISI[ayar.zorluk] || 6;
            const kartlar = karistir(karistir(SIMGELER).slice(0, cift).flatMap((s) => [s, s]));
            let acikKartlar = [];
            let eslesen = 0;
            let hamle = 0;
            let yanlis = 0;
            let kilitli = false;
            let zamanlayici = null;

            alan.innerHTML = `
                <p class="oyun-yonerge">Kartları çevir, aynı resimleri eşleştir.</p>
                <div class="oyun-bilgi">
                    <span>Eşleşen <b class="h-eslesen">0</b> / ${cift}</span>
                    <span>Hamle <b class="h-hamle">0</b></span>
                </div>
                <div class="hafiza-izgara">
                    ${kartlar.map((_, i) => `
                        <button type="button" class="hafiza-kart" data-i="${i}" aria-label="Kapalı kart">
                            <span class="yuz arka"></span><span class="yuz on"></span>
                        </button>`).join("")}
                </div>`;
            const eslesenEl = alan.querySelector(".h-eslesen");
            const hamleEl = alan.querySelector(".h-hamle");

            function ac(kart) {
                kart.querySelector(".on").textContent = kartlar[kart.dataset.i];
                kart.classList.add("acik");
                kart.setAttribute("aria-label", kartlar[kart.dataset.i]);
            }

            function kapat(kart) {
                kart.classList.remove("acik");
                kart.setAttribute("aria-label", "Kapalı kart");
            }

            alan.querySelectorAll(".hafiza-kart").forEach((kart) => {
                kart.addEventListener("click", () => {
                    if (kilitli || kart.classList.contains("acik")) return;
                    ac(kart);
                    acikKartlar.push(kart);
                    if (acikKartlar.length < 2) return;

                    hamle++;
                    hamleEl.textContent = hamle;
                    const [a, b] = acikKartlar;
                    acikKartlar = [];
                    if (kartlar[a.dataset.i] === kartlar[b.dataset.i]) {
                        a.classList.add("eslesti");
                        b.classList.add("eslesti");
                        eslesen++;
                        eslesenEl.textContent = eslesen;
                        if (eslesen === cift) {
                            // Her "cift sayisi kadar" yanlis hamle bir deneme sayilir (puandan duser)
                            zamanlayici = setTimeout(() => bitti({ basarili: true, denemeSayisi: 1 + Math.floor(yanlis / cift) }), 500);
                        }
                    } else {
                        yanlis++;
                        kilitli = true;
                        zamanlayici = setTimeout(() => { kapat(a); kapat(b); kilitli = false; }, 800);
                    }
                });
            });

            return { durdur() { clearTimeout(zamanlayici); } };
        }
    };
})();
