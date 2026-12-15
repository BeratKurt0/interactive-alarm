// Mini oyun: YAZMA_TESTI - ekrandaki cumleyi hatasiz yaz.
// Uykulu biri icin klavyeyle dogru yazmak iyi bir uyanma testidir; yapistirma (paste) kapalidir.
// Oyun arayuzu icin bkz. /js/oyun-cercevesi.js
(function () {
    const { sec, kacir } = window.OyunYardimci;
    const CUMLELER = {
        KOLAY: [
            "Günaydın dünya",
            "Bugün harika bir gün",
            "Kalk ve parla",
            "Su içmeyi unutma",
            "Yeni bir gün başladı"
        ],
        ORTA: [
            "Erken kalkan yol alır, geç kalan yolda kalır",
            "Bugün dünden daha iyi olacağım",
            "Yatağımı toplayıp güne enerjik başlıyorum",
            "Kahvaltı günün en önemli öğünüdür"
        ],
        ZOR: [
            "Sabahın köründe uyanmak zor; ama başarı, erken kalkanlarındır.",
            "Çalışkan arı, kış gelmeden peteğini doldurur. Sen de şimdi başla!",
            "Her yeni gün, dünkü hatalarını düzeltmek için verilmiş bir fırsattır.",
            "Gözlerini aç, pencereyi aç, güne \"merhaba\" de!"
        ]
    };

    window.MiniOyunlar.YAZMA_TESTI = {
        baslat(alan, ayar, bitti) {
            const zorluk = CUMLELER[ayar.zorluk] ? ayar.zorluk : "ORTA";
            const hedef = sec(CUMLELER[zorluk]);
            // KOLAY ve ORTA'da buyuk/kucuk harf farki onemsenmez; ZOR'da birebir ayni olmali
            const buyukKucukOnemli = zorluk === "ZOR";
            const duzenle = (m) => (buyukKucukOnemli ? m : m.toLocaleLowerCase("tr-TR"));
            const hedefDuz = duzenle(hedef);
            let hata = 0;
            let oncekiUzunluk = 0;
            let zamanlayici = null;

            alan.innerHTML = `
                <p class="oyun-yonerge">Aşağıdaki cümleyi ${buyukKucukOnemli ? "<b>birebir</b>" : ""} yaz.</p>
                <div class="oyun-bilgi"><span>${buyukKucukOnemli ? "Büyük/küçük harf önemli" : "Büyük/küçük harf fark etmez"}</span><span>Hata <b class="y-hata">0</b></span></div>
                <div class="yazma-hedef" aria-label="${kacir(hedef)}"></div>
                <textarea class="girdi yazma-girdi" rows="3" autocomplete="off" autocorrect="off"
                          autocapitalize="off" spellcheck="false" aria-label="Cümleyi buraya yaz"></textarea>`;
            const hedefEl = alan.querySelector(".yazma-hedef");
            const girdiEl = alan.querySelector(".yazma-girdi");
            const hataEl = alan.querySelector(".y-hata");

            function dogruUzunluk(yazilan) {
                const y = duzenle(yazilan);
                let i = 0;
                while (i < y.length && i < hedefDuz.length && y[i] === hedefDuz[i]) i++;
                return i;
            }

            function ciz(yazilan) {
                const k = dogruUzunluk(yazilan);
                const hatali = k < yazilan.length;
                hedefEl.innerHTML =
                    `<span class="dogru">${kacir(hedef.slice(0, k))}</span>` +
                    `<span class="imlec${hatali ? " hatali" : ""}">${kacir(hedef.charAt(k) || "")}</span>` +
                    `<span>${kacir(hedef.slice(k + 1))}</span>`;
                girdiEl.classList.toggle("hatali", hatali);
            }

            girdiEl.addEventListener("input", () => {
                const yazilan = girdiEl.value;
                // Yanlis karakter yazildiginda (geri silme haric) bir hata sayilir
                if (yazilan.length > oncekiUzunluk && dogruUzunluk(yazilan) < yazilan.length) {
                    hata++;
                    hataEl.textContent = hata;
                }
                oncekiUzunluk = yazilan.length;
                ciz(yazilan);
                if (duzenle(yazilan.trim()) === hedefDuz) {
                    girdiEl.disabled = true;
                    // Her 5 hata bir deneme sayilir (puandan duser)
                    zamanlayici = setTimeout(() => bitti({ basarili: true, denemeSayisi: 1 + Math.floor(hata / 5) }), 300);
                }
            });
            girdiEl.addEventListener("paste", (e) => e.preventDefault());
            girdiEl.addEventListener("drop", (e) => e.preventDefault());

            ciz("");
            girdiEl.focus();
            return { durdur() { clearTimeout(zamanlayici); } };
        }
    };
})();
