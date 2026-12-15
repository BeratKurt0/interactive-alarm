package com.interaktif.alarm.dto;

/**
 * Istatistik sayfasinda gosterilecek ozet (yanit DTO'su).
 * Alarm alanlari secilen tarih araligi icin, oyun alanlari tum zamanlar icindir.
 */
public class IstatistikOzet {

    private final int toplamCalma;
    private final int susturulan;
    private final int kacirilan;
    private final int toplamErteleme;
    private final Integer ortalamaUyanmaSaniye;
    private final int uyanmaSerisi;
    private final long toplamOyun;
    private final long basariliOyun;

    public IstatistikOzet(int toplamCalma, int susturulan, int kacirilan, int toplamErteleme,
                          Integer ortalamaUyanmaSaniye, int uyanmaSerisi, long toplamOyun, long basariliOyun) {
        this.toplamCalma = toplamCalma;
        this.susturulan = susturulan;
        this.kacirilan = kacirilan;
        this.toplamErteleme = toplamErteleme;
        this.ortalamaUyanmaSaniye = ortalamaUyanmaSaniye;
        this.uyanmaSerisi = uyanmaSerisi;
        this.toplamOyun = toplamOyun;
        this.basariliOyun = basariliOyun;
    }

    public int getToplamCalma() {
        return toplamCalma;
    }

    public int getSusturulan() {
        return susturulan;
    }

    public int getKacirilan() {
        return kacirilan;
    }

    public int getToplamErteleme() {
        return toplamErteleme;
    }

    // Alarm calmaya basladiktan kac saniye sonra susturuldugu (ortalama). Veri yoksa null.
    public Integer getOrtalamaUyanmaSaniye() {
        return ortalamaUyanmaSaniye;
    }

    // Bugunden geriye dogru, alarmlarin hic kacirilmadigi ardisik gun sayisi.
    public int getUyanmaSerisi() {
        return uyanmaSerisi;
    }

    public long getToplamOyun() {
        return toplamOyun;
    }

    public long getBasariliOyun() {
        return basariliOyun;
    }

    // Oyun basari orani (yuzde, 0-100).
    public int getBasariOrani() {
        return toplamOyun == 0 ? 0 : (int) Math.round(basariliOyun * 100.0 / toplamOyun);
    }
}
