package com.interaktif.alarm.model;

import jakarta.persistence.*;

/**
 * Alarmi susturmak icin oynanabilecek mini oyunlar (katalog tablosu).
 * kod alani frontend'deki oyun dosyasini belirler (ornegin MATEMATIK -> static/js/oyunlar/matematik.js).
 */
@Entity
@Table(name = "mini_oyun")
public class MiniOyun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 30)
    private String kod;

    @Column(nullable = false, length = 50)
    private String ad;

    @Column(length = 255)
    private String aciklama;

    @Column(nullable = false)
    private Boolean aktif = true;

    public MiniOyun() {
    }

    public Integer getId() {
        return id;
    }

    public String getKod() {
        return kod;
    }

    public void setKod(String kod) {
        this.kod = kod;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = ad;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }

    public Boolean getAktif() {
        return aktif;
    }

    public void setAktif(Boolean aktif) {
        this.aktif = aktif;
    }
}
