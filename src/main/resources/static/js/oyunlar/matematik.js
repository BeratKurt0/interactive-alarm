// Mini oyun: MATEMATIK - ekrandaki islemleri dogru coz.
// Oyun arayuzu icin bkz. /js/oyun-cercevesi.js
(function () {
    window.MiniOyunlar = window.MiniOyunlar || {};

    const SORU_SAYISI = { KOLAY: 3, ORTA: 4, ZOR: 5 };

    function rastgele(alt, ust) {
        return alt + Math.floor(Math.random() * (ust - alt + 1));
    }

    function soruUret(zorluk) {
        if (zorluk === "KOLAY") {
            let a = rastgele(2, 20), b = rastgele(2, 20);
            if (Math.random() < 0.5) return { metin: a + " + " + b, cevap: a + b };
            if (a < b) [a, b] = [b, a];
            return { metin: a + " − " + b, cevap: a - b };
        }
        if (zorluk === "ORTA") {
            if (Math.random() < 0.5) {
                const a = rastgele(3, 12), b = rastgele(3, 12);
                return { metin: a + " × " + b, cevap: a * b };
            }
            const a = rastgele(15, 99), b = rastgele(15, 99);
            return { metin: a + " + " + b, cevap: a + b };
        }
        // ZOR: carpma + toplama / cikarma
        const a = rastgele(4, 15), b = rastgele(3, 12), c = rastgele(10, 60);
        if (Math.random() < 0.5 || a * b <= c) return { metin: a + " × " + b + " + " + c, cevap: a * b + c };
        return { metin: a + " × " + b + " − " + c, cevap: a * b - c };
    }

    window.MiniOyunlar.MATEMATIK = {
        baslat(alan, ayar, bitti) {
            const adet = SORU_SAYISI[ayar.zorluk] || 4;
            let sira = 0;
            let hata = 0;
            let girdi = "";
            let soru = soruUret(ayar.zorluk);
            let kilitli = false;

            alan.innerHTML = `
                <div class="oyun-ilerleme">${"<span></span>".repeat(adet)}</div>
                <div class="mat-soru" aria-live="polite"></div>
                <div class="mat-cevap" aria-label="Cevabın"></div>
                <div class="tus-takimi">
                    ${[1, 2, 3, 4, 5, 6, 7, 8, 9].map((n) => `<button type="button" data-tus="${n}">${n}</button>`).join("")}
                    <button type="button" data-tus="sil" aria-label="Sil">⌫</button>
                    <button type="button" data-tus="0">0</button>
                    <button type="button" data-tus="onay" class="onay" aria-label="Onayla">✓</button>
                </div>`;
            const soruEl = alan.querySelector(".mat-soru");
            const cevapEl = alan.querySelector(".mat-cevap");
            const cubuklar = alan.querySelectorAll(".oyun-ilerleme span");

            function ciz() {
                soruEl.textContent = soru.metin + " = ?";
                cevapEl.textContent = girdi || " ";
                cubuklar.forEach((c, i) => {
                    c.className = i < sira ? "tamam" : i === sira ? "simdi" : "";
                });
            }

            function tus(deger) {
                if (kilitli) return;
                cevapEl.classList.remove("yanlis", "dogru");
                if (deger === "sil") {
                    girdi = girdi.slice(0, -1);
                } else if (deger === "onay") {
                    if (girdi !== "") kontrolEt();
                    return;
                } else if (girdi.length < 4) {
                    girdi += deger;
                }
                ciz();
            }

            function kontrolEt() {
                kilitli = true;
                if (Number(girdi) === soru.cevap) {
                    cevapEl.classList.add("dogru");
                    sira++;
                    setTimeout(() => {
                        if (sira >= adet) {
                            document.removeEventListener("keydown", klavye);
                            bitti({ basarili: true, denemeSayisi: hata + 1 });
                            return;
                        }
                        soru = soruUret(ayar.zorluk);
                        girdi = "";
                        kilitli = false;
                        cevapEl.classList.remove("dogru");
                        ciz();
                    }, 350);
                } else {
                    // Yanlis cevapta ayni soru tekrar sorulmaz; tahminle gecilmesin diye yeni soru gelir
                    hata++;
                    cevapEl.classList.add("yanlis");
                    setTimeout(() => {
                        soru = soruUret(ayar.zorluk);
                        girdi = "";
                        kilitli = false;
                        ciz();
                    }, 500);
                }
            }

            function klavye(olay) {
                if (/^[0-9]$/.test(olay.key)) tus(olay.key);
                else if (olay.key === "Backspace") tus("sil");
                else if (olay.key === "Enter") tus("onay");
            }

            alan.querySelectorAll("[data-tus]").forEach((b) => b.addEventListener("click", () => tus(b.dataset.tus)));
            document.addEventListener("keydown", klavye);
            ciz();

            return {
                durdur() { document.removeEventListener("keydown", klavye); }
            };
        }
    };
})();
