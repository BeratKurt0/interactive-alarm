package com.interaktif.alarm.dto;

import com.interaktif.alarm.model.OyunSonucu;
import com.interaktif.alarm.model.Zorluk;
import java.time.LocalDateTime;

/**
 * Kaydedilen oyun sonucunun istemciye donen JSON hali (sunucunun hesapladigi puan dahil).
 */
public record OyunSonucuYanit(
        Integer id,
        String oyunKodu,
        String oyunAdi,
        Zorluk zorluk,
        boolean basarili,
        int puan,
        int sureSaniye,
        int denemeSayisi,
        LocalDateTime oynanmaZamani) {

    public static OyunSonucuYanit sonuctan(OyunSonucu s) {
        return new OyunSonucuYanit(s.getId(), s.getMiniOyun().getKod(), s.getMiniOyun().getAd(), s.getZorluk(),
                s.getBasarili(), s.getPuan(), s.getSureSaniye(), s.getDenemeSayisi(), s.getOynanmaZamani());
    }
}
