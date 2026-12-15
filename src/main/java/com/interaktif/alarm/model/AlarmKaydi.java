package com.interaktif.alarm.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/**
 * Bir alarmin her calisinin kaydi (ne zaman caldi, kac kez ertelendi, ne zaman susturuldu).
 * Uyanma istatistikleri bu tablodan hesaplanir.
 */
@Entity
@Table(name = "alarm_kaydi")
public class AlarmKaydi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Alarm alarm;

    @Column(nullable = false)
    private LocalDateTime calmaZamani = LocalDateTime.now();

    private LocalDateTime susturmaZamani;

    // Ertelenen alarmin tekrar calacagi zaman. Zamanlayici bu zamani gecen kayitlari yeniden caldirir.
    private LocalDateTime ertelemeBitis;

    @Column(nullable = false)
    private Integer ertelemeSayisi = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private AlarmDurumu durum = AlarmDurumu.CALIYOR;

    public AlarmKaydi() {
    }

    public Integer getId() {
        return id;
    }

    public Alarm getAlarm() {
        return alarm;
    }

    public void setAlarm(Alarm alarm) {
        this.alarm = alarm;
    }

    public LocalDateTime getCalmaZamani() {
        return calmaZamani;
    }

    public void setCalmaZamani(LocalDateTime calmaZamani) {
        this.calmaZamani = calmaZamani;
    }

    public LocalDateTime getSusturmaZamani() {
        return susturmaZamani;
    }

    public void setSusturmaZamani(LocalDateTime susturmaZamani) {
        this.susturmaZamani = susturmaZamani;
    }

    public LocalDateTime getErtelemeBitis() {
        return ertelemeBitis;
    }

    public void setErtelemeBitis(LocalDateTime ertelemeBitis) {
        this.ertelemeBitis = ertelemeBitis;
    }

    public Integer getErtelemeSayisi() {
        return ertelemeSayisi;
    }

    public void setErtelemeSayisi(Integer ertelemeSayisi) {
        this.ertelemeSayisi = ertelemeSayisi;
    }

    public AlarmDurumu getDurum() {
        return durum;
    }

    public void setDurum(AlarmDurumu durum) {
        this.durum = durum;
    }
}
