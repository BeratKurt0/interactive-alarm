package com.interaktif.alarm.dto;

import com.interaktif.alarm.model.Alarm;
import com.interaktif.alarm.model.Zorluk;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * Alarm olusturma / guncelleme formundan gelen bilgiler.
 * miniOyunId bos birakilirsa alarm oyun oynamadan susturulabilir.
 */
public class AlarmIstek {

    @NotNull(message = "Alarm saati seçilmeli")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime saat;

    @Size(max = 60, message = "Etiket en fazla 60 karakter olabilir")
    private String etiket;

    private Set<DayOfWeek> tekrarGunleri = new HashSet<>();

    @NotNull(message = "Alarm sesi seçilmeli")
    private Integer alarmSesiId;

    @NotNull
    @Min(value = 0, message = "Ses seviyesi 0-100 arasında olmalı")
    @Max(value = 100, message = "Ses seviyesi 0-100 arasında olmalı")
    private Integer sesSeviyesi = 80;

    private Boolean titresim = true;

    private Integer miniOyunId;

    @NotNull
    private Zorluk zorluk = Zorluk.ORTA;

    @NotNull
    @Min(value = 1, message = "Erteleme süresi 1-30 dakika olmalı")
    @Max(value = 30, message = "Erteleme süresi 1-30 dakika olmalı")
    private Integer ertelemeDakika = 5;

    @NotNull
    @Min(value = 0, message = "Erteleme sayısı 0-10 arasında olmalı")
    @Max(value = 10, message = "Erteleme sayısı 0-10 arasında olmalı")
    private Integer maxErtelemeSayisi = 3;

    public AlarmIstek() {
    }

    // Duzenleme formunu mevcut alarmin degerleriyle doldurmak icin.
    public static AlarmIstek alarmdan(Alarm alarm) {
        AlarmIstek istek = new AlarmIstek();
        istek.setSaat(alarm.getSaat());
        istek.setEtiket(alarm.getEtiket());
        istek.setTekrarGunleri(new HashSet<>(alarm.getTekrarGunleri()));
        istek.setAlarmSesiId(alarm.getAlarmSesi().getId());
        istek.setSesSeviyesi(alarm.getSesSeviyesi());
        istek.setTitresim(alarm.getTitresim());
        istek.setMiniOyunId(alarm.getMiniOyun() == null ? null : alarm.getMiniOyun().getId());
        istek.setZorluk(alarm.getZorluk());
        istek.setErtelemeDakika(alarm.getErtelemeDakika());
        istek.setMaxErtelemeSayisi(alarm.getMaxErtelemeSayisi());
        return istek;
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

    public Set<DayOfWeek> getTekrarGunleri() {
        return tekrarGunleri;
    }

    public void setTekrarGunleri(Set<DayOfWeek> tekrarGunleri) {
        this.tekrarGunleri = tekrarGunleri;
    }

    public Integer getAlarmSesiId() {
        return alarmSesiId;
    }

    public void setAlarmSesiId(Integer alarmSesiId) {
        this.alarmSesiId = alarmSesiId;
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

    public Integer getMiniOyunId() {
        return miniOyunId;
    }

    public void setMiniOyunId(Integer miniOyunId) {
        this.miniOyunId = miniOyunId;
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
}
