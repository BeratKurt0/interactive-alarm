// Antrenman sayfasi: secilen oyunu alarm beklemeden oynatir, sonucu REST API ile kaydeder.
document.addEventListener("DOMContentLoaded", () => {
    const KOD = document.getElementById("antrenman").dataset.oyunKodu;
    const bolumler = {
        hazirlik: document.getElementById("bolumHazirlik"),
        oyun: document.getElementById("bolumOyun"),
        sonuc: document.getElementById("bolumSonuc")
    };
    const oyunAlani = document.getElementById("oyunAlani");
    const oyunMesaj = document.getElementById("oyunMesaj");
    let oyun = null;
    let calisan = null;
    let zorluk = "ORTA";

    function bolumGoster(ad) {
        Object.entries(bolumler).forEach(([k, el]) => { el.hidden = k !== ad; });
        window.scrollTo(0, 0);
    }

    async function basla() {
        zorluk = (document.querySelector("input[name=zorluk]:checked") || {}).value || "ORTA";
        oyunMesaj.hidden = true;
        bolumGoster("oyun");
        oyun = oyun || await window.oyunCercevesi.yukle(KOD);
        if (!oyun) {
            oyunMesaj.textContent = "Bu oyun yüklenemedi.";
            oyunMesaj.hidden = false;
            return;
        }
        calisan = window.oyunCercevesi.baslat(oyun, oyunAlani, zorluk, bitti);
    }

    async function bitti(sonuc) {
        try {
            const kayit = await window.api("POST", "/api/oyunlar/antrenman", {
                oyunKodu: KOD,
                zorluk: zorluk,
                basarili: sonuc.basarili,
                sureSaniye: sonuc.sureSaniye,
                denemeSayisi: sonuc.denemeSayisi
            });
            document.getElementById("sonucBaslik").textContent = kayit.basarili ? "Tebrikler!" : "Bu sefer olmadı";
            document.getElementById("sonucPuan").textContent = kayit.puan;
            document.getElementById("sonucDetay").textContent =
                kayit.sureSaniye + " saniye · " + (kayit.denemeSayisi > 1 ? kayit.denemeSayisi + ". denemede" : "ilk denemede")
                + (kayit.basarili ? "" : " · Alarmda bu sonuçla alarm susmazdı.");
            bolumGoster("sonuc");
        } catch (e) {
            oyunMesaj.textContent = e.message;
            oyunMesaj.hidden = false;
        }
    }

    document.getElementById("basla").addEventListener("click", basla);
    document.getElementById("tekrar").addEventListener("click", basla);
    document.getElementById("vazgec").addEventListener("click", () => {
        if (calisan) calisan.durdur();
        oyunAlani.innerHTML = "";
        bolumGoster("hazirlik");
    });
});
