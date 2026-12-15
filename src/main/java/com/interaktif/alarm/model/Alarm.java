package com.interaktif.alarm.model;

import jakarta.persistence.*;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/**
 * Kullanicinin kurdugu alarm.
 * tekrarGunleri bos ise alarm tek seferliktir; doluysa secilen gunlerde tekrar eder.
 * miniOyun bos ise alarm oyun oynamadan susturulabilir.
 */
@Entity
@Table(name = "alarm")
public class Alarm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Kullanici kullanici;

    @Column(nullable = false)
    private LocalTime saat;

    @Column(length = 60)
    private String etiket;

    @Column(nullable = false)
    private Boolean aktif = true;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "alarm_tekrar_gunu", joinColumns = @JoinColumn(name = "alarm_id"))
    @OnDelete(action = OnDeleteAction.CASCADE)
    @Enumerated(EnumType.STRING)
    @Column(name = "gun", nullable = false, length = 10)
    private Set<DayOfWeek> tekrarGunleri = new HashSet<>();

    @ManyToOne
    @JoinColumn(nullable = false)
    private AlarmSesi alarmSesi;

    @Column(nullable = false)
    private Integer sesSeviyesi = 80;

    @Column(nullable = false)
    private Boolean titresim = true;

    @ManyToOne
    @JoinColumn
    private MiniOyun miniOyun;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Zorluk zorluk = Zorluk.ORTA;

    @Column(nullable = false)
    private Integer ertelemeDakika = 5;

    @Column(nullable = false)
    private Integer maxErtelemeSayisi = 3;

    @Column(nullable = false)
    private LocalDateTime olusturmaZamani = LocalDateTime.now();

    public Alarm() {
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

    public LocalTime getSaat() {
        return saat;
    }

    public void setSaat(LocalTime saat) {
        this.saat = saat;
    }

    public String getEtiket() {
        return etiket;
    }

    public void setEtiket(String etiket) {
        this.etiket = etiket;
    }

    public Boolean getAktif() {
        return aktif;
    }

    public void setAktif(Boolean aktif) {
        this.aktif = aktif;
    }

    public Set<DayOfWeek> getTekrarGunleri() {
        return tekrarGunleri;
    }

    public void setTekrarGunleri(Set<DayOfWeek> tekrarGunleri) {
        this.tekrarGunleri = tekrarGunleri;
    }

    public AlarmSesi getAlarmSesi() {
        return alarmSesi;
    }

    public void setAlarmSesi(AlarmSesi alarmSesi) {
        this.alarmSesi = alarmSesi;
    }

    public Integer getSesSeviyesi() {
        return sesSeviyesi;
    }

    public void setSesSeviyesi(Integer sesSeviyesi) {
        this.sesSeviyesi = sesSeviyesi;
    }

    public Boolean getTitresim() {
        return titresim;
    }

    public void setTitresim(Boolean titresim) {
        this.titresim = titresim;
    }

    public MiniOyun getMiniOyun() {
        return miniOyun;
    }

    public void setMiniOyun(MiniOyun miniOyun) {
        this.miniOyun = miniOyun;
    }

    public Zorluk getZorluk() {
        return zorluk;
    }

    public void setZorluk(Zorluk zorluk) {
        this.zorluk = zorluk;
    }

    public Integer getErtelemeDakika() {
        return ertelemeDakika;
    }

    public void setErtelemeDakika(Integer ertelemeDakika) {
        this.ertelemeDakika = ertelemeDakika;
    }

    public Integer getMaxErtelemeSayisi() {
        return maxErtelemeSayisi;
    }

    public void setMaxErtelemeSayisi(Integer maxErtelemeSayisi) {
        this.maxErtelemeSayisi = maxErtelemeSayisi;
    }

    public LocalDateTime getOlusturmaZamani() {
        return olusturmaZamani;
    }

    public void setOlusturmaZamani(LocalDateTime olusturmaZamani) {
        this.olusturmaZamani = olusturmaZamani;
    }
}
