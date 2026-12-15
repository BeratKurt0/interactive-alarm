package com.interaktif.alarm.kontrol;

import com.interaktif.alarm.model.HitapSekli;
import com.interaktif.alarm.model.TemaDeseni;
import com.interaktif.alarm.model.Zorluk;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Sablonlarda (html) kullanilan Turkce etiketler ve bicimlendirme yardimcilari.
 * Thymeleaf icinden ${T(com.interaktif.alarm.kontrol.Gorunum).GUNLER} seklinde erisilir.
 */
public final class Gorunum {

    public static final Map<DayOfWeek, String> GUNLER = new LinkedHashMap<>();
    public static final Map<TemaDeseni, String> DESENLER = new LinkedHashMap<>();
    public static final Map<HitapSekli, String> HITAPLAR = new LinkedHashMap<>();
    public static final Map<Zorluk, String> ZORLUKLAR = new LinkedHashMap<>();
    public static final Map<String, String> OYUN_SIMGELERI = Map.of(
            "MATEMATIK", "🧮",
            "HAFIZA_KARTLARI", "🃏",
            "RENK_TUZAGI", "🎨",
            "SAYI_SIRALAMA", "🔢",
            "YAZMA_TESTI", "⌨️",
            "TEPKI_HIZI", "⚡");

    static {
        GUNLER.put(DayOfWeek.MONDAY, "Pzt");
        GUNLER.put(DayOfWeek.TUESDAY, "Sal");
        GUNLER.put(DayOfWeek.WEDNESDAY, "Çar");
        GUNLER.put(DayOfWeek.THURSDAY, "Per");
        GUNLER.put(DayOfWeek.FRIDAY, "Cum");
        GUNLER.put(DayOfWeek.SATURDAY, "Cmt");
        GUNLER.put(DayOfWeek.SUNDAY, "Paz");

        DESENLER.put(TemaDeseni.DUZ, "Düz");
        DESENLER.put(TemaDeseni.NOKTALI, "Noktalı");
        DESENLER.put(TemaDeseni.CIZGILI, "Çizgili");
        DESENLER.put(TemaDeseni.DALGALI, "Dalgalı");
        DESENLER.put(TemaDeseni.YILDIZLI, "Yıldızlı");
        DESENLER.put(TemaDeseni.GEOMETRIK, "Geometrik");

        HITAPLAR.put(HitapSekli.ISIM, "Adımla");
        HITAPLAR.put(HitapSekli.RESMI, "Resmi (Sayın Ad Soyad)");
        HITAPLAR.put(HitapSekli.SAMIMI, "Samimi (Dostum)");
        HITAPLAR.put(HitapSekli.OZEL, "Kendi yazdığım ifade");

        ZORLUKLAR.put(Zorluk.KOLAY, "Kolay");
        ZORLUKLAR.put(Zorluk.ORTA, "Orta");
        ZORLUKLAR.put(Zorluk.ZOR, "Zor");
    }

    private Gorunum() {
    }

    /** Tekrar gunlerini "Her gün", "Hafta içi", "Hafta sonu", "Tek sefer" ya da "Pzt, Çar" olarak yazar. */
    public static String tekrarMetni(Set<DayOfWeek> gunler) {
        if (gunler == null || gunler.isEmpty()) {
            return "Tek sefer";
        }
        if (gunler.size() == 7) {
            return "Her gün";
        }
        Set<DayOfWeek> haftaSonu = Set.of(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY);
        if (gunler.size() == 5 && gunler.stream().noneMatch(haftaSonu::contains)) {
            return "Hafta içi";
        }
        if (gunler.equals(haftaSonu)) {
            return "Hafta sonu";
        }
        StringBuilder sb = new StringBuilder();
        for (DayOfWeek gun : GUNLER.keySet()) {
            if (gunler.contains(gun)) {
                sb.append(sb.isEmpty() ? "" : ", ").append(GUNLER.get(gun));
            }
        }
        return sb.toString();
    }

    /** "7 sa 20 dk sonra" gibi kalan sure metni. */
    public static String kalanSureMetni(LocalDateTime simdi, LocalDateTime hedef) {
        if (hedef == null) {
            return "Kapalı";
        }
        long dakika = Math.max(1, (Duration.between(simdi, hedef).getSeconds() + 59) / 60);
        long gun = dakika / (60 * 24);
        long saat = (dakika / 60) % 24;
        long dk = dakika % 60;
        StringBuilder sb = new StringBuilder();
        if (gun > 0) {
            sb.append(gun).append(" gün ");
        }
        if (saat > 0) {
            sb.append(saat).append(" sa ");
        }
        if (dk > 0 && gun == 0) {
            sb.append(dk).append(" dk ");
        }
        return sb.append("sonra").toString();
    }
}
