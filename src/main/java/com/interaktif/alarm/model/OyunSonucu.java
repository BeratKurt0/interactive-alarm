package com.interaktif.alarm.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/**
 * Oynanan her mini oyunun sonucu.
 * alarmKaydi bos ise oyun alarm disinda (antrenman modunda) oynanmistir.
 */
@Entity
@Table(name = "oyun_sonucu")
public class OyunSonucu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Kullanici kullanici;

    @ManyToOne
    @JoinColumn(nullable = false)
    private MiniOyun miniOyun;

    @ManyToOne
    @JoinColumn
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private AlarmKaydi alarmKaydi;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Zorluk zorluk;

    @Column(nullable = false)
    private Boolean basarili;

    @Column(nullable = false)
    private Integer puan = 0;

    @Column(nullable = false)
    private Integer sureSaniye;

    @Column(nullable = false)
    private Integer denemeSayisi = 1;

    @Column(nullable = false)
    private LocalDateTime oynanmaZamani = LocalDateTime.now();

    public OyunSonucu() {
    }

    public Integer getId() {
        return id;
    }

    public Kullanici getKullanici() {
        return kullanici;
    }

    public void setKullanici(Kullanici kullanici) {
        this.kullanici = kullanici;
    }

    public MiniOyun getMiniOyun() {
        return miniOyun;
    }

    public void setMiniOyun(MiniOyun miniOyun) {
        this.miniOyun = miniOyun;
    }

    public AlarmKaydi getAlarmKaydi() {
        return alarmKaydi;
    }

    public void setAlarmKaydi(AlarmKaydi alarmKaydi) {
        this.alarmKaydi = alarmKaydi;
    }

    public Zorluk getZorluk() {
        return zorluk;
    }

    public void setZorluk(Zorluk zorluk) {
        this.zorluk = zorluk;
    }

    public Boolean getBasarili() {
        return basarili;
    }

    public void setBasarili(Boolean basarili) {
        this.basarili = basarili;
    }

    public Integer getPuan() {
        return puan;
    }

    public void setPuan(Integer puan) {
        this.puan = puan;
    }

    public Integer getSureSaniye() {
        return sureSaniye;
    }

    public void setSureSaniye(Integer sureSaniye) {
        this.sureSaniye = sureSaniye;
    }

    public Integer getDenemeSayisi() {
        return denemeSayisi;
    }

    public void setDenemeSayisi(Integer denemeSayisi) {
        this.denemeSayisi = denemeSayisi;
    }

    public LocalDateTime getOynanmaZamani() {
        return oynanmaZamani;
    }

    public void setOynanmaZamani(LocalDateTime oynanmaZamani) {
        this.oynanmaZamani = oynanmaZamani;
    }
}
