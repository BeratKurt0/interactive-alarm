package com.interaktif.alarm.dto;

import com.interaktif.alarm.model.Alarm;
import com.interaktif.alarm.model.AlarmDurumu;
import com.interaktif.alarm.model.AlarmKaydi;
import com.interaktif.alarm.model.Zorluk;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Calan alarmin istemciye (tarayici, ileride mobil uygulama) gonderilen JSON hali.
 * Entity dogrudan gonderilmez: kullanicinin sifresi gibi alanlar disari cikmasin ve
 * istemcinin ihtiyaci olan bilgiler tek nesnede toplansin.
 */
public record AlarmKaydiYanit(
        Integer kayitId,
        Integer alarmId,
        LocalTime saat,
        String etiket,
        AlarmDurumu durum,
        LocalDateTime calmaZamani,
        LocalDateTime ertelemeBitis,
        int ertelemeSayisi,
        int kalanErtelemeHakki,
        int ertelemeDakika,
        String oyunKodu,
        String oyunAdi,
        Zorluk zorluk,
        String sesAdi,
        String sesYolu,
        int sesSeviyesi,
        boolean titresim) {

    public static AlarmKaydiYanit kayittan(AlarmKaydi kayit) {
        Alarm a = kayit.getAlarm();
        return new AlarmKaydiYanit(
                kayit.getId(),
                a.getId(),
                a.getSaat(),
                a.getEtiket() != null ? a.getEtiket() : "Alarm",
                kayit.getDurum(),
                kayit.getCalmaZamani(),
                kayit.getErtelemeBitis(),
                kayit.getErtelemeSayisi(),
                Math.max(0, a.getMaxErtelemeSayisi() - kayit.getErtelemeSayisi()),
                a.getErtelemeDakika(),
                a.getMiniOyun() != null ? a.getMiniOyun().getKod() : null,
                a.getMiniOyun() != null ? a.getMiniOyun().getAd() : null,
                a.getZorluk(),
                a.getAlarmSesi().getAd(),
                a.getAlarmSesi().getDosyaYolu(),
                a.getSesSeviyesi(),
                a.getTitresim());
    }
}
