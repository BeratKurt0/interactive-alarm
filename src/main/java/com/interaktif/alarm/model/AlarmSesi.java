package com.interaktif.alarm.model;

import jakarta.persistence.*;

/**
 * Alarm calarken kullanilabilecek ses dosyalari (katalog tablosu).
 */
@Entity
@Table(name = "alarm_sesi")
public class AlarmSesi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 50)
    private String ad;

    @Column(nullable = false, length = 150)
    private String dosyaYolu;

    private Integer sureSaniye;

    public AlarmSesi() {
    }

    public Integer getId() {
        return id;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = ad;
    }

    public String getDosyaYolu() {
        return dosyaYolu;
    }

    public void setDosyaYolu(String dosyaYolu) {
        this.dosyaYolu = dosyaYolu;
    }

    public Integer getSureSaniye() {
        return sureSaniye;
    }

    public void setSureSaniye(Integer sureSaniye) {
        this.sureSaniye = sureSaniye;
    }
}
