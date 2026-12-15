package com.interaktif.alarm.servis;

import com.interaktif.alarm.dto.OyunSonucIstek;
import com.interaktif.alarm.hata.IsKuraliException;
import com.interaktif.alarm.hata.KayitBulunamadiException;
import com.interaktif.alarm.model.AlarmKaydi;
import com.interaktif.alarm.model.Kullanici;
import com.interaktif.alarm.model.MiniOyun;
import com.interaktif.alarm.model.OyunSonucu;
import com.interaktif.alarm.model.Zorluk;
import com.interaktif.alarm.repository.MiniOyunRepository;
import com.interaktif.alarm.repository.OyunSonucuRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Mini oyun katalogu, oyun sonuclarinin kaydi ve puan hesabi.
 */
@Service
public class OyunServis {

    private final MiniOyunRepository miniOyunRepository;
    private final OyunSonucuRepository oyunSonucuRepository;
    private final KullaniciServis kullaniciServis;

    public OyunServis(MiniOyunRepository miniOyunRepository, OyunSonucuRepository oyunSonucuRepository,
                      KullaniciServis kullaniciServis) {
        this.miniOyunRepository = miniOyunRepository;
        this.oyunSonucuRepository = oyunSonucuRepository;
        this.kullaniciServis = kullaniciServis;
    }

    public List<MiniOyun> aktifOyunlar() {
        return miniOyunRepository.findByAktifTrueOrderByAdAsc();
    }

    public MiniOyun oyunGetir(String kod) {
        MiniOyun oyun = miniOyunRepository.findByKod(kod);
        if (oyun == null) {
            throw new KayitBulunamadiException("Mini oyun bulunamadı: " + kod);
        }
        return oyun;
    }

    /**
     * Alarm disinda (antrenman modunda) oynanan oyunun sonucu.
     */
    @Transactional
    public OyunSonucu antrenmanSonucuKaydet(String email, OyunSonucIstek istek) {
        Kullanici kullanici = kullaniciServis.kullaniciGetir(email);
        MiniOyun oyun = oyunGetir(istek.getOyunKodu());
        if (!oyun.getAktif()) {
            throw new IsKuraliException("Bu mini oyun şu anda kullanılamıyor");
        }
        return sonucKaydet(kullanici, oyun, istek.getZorluk(), istek, null);
    }

    /**
     * Oyun sonucunu kaydeder. Alarm sirasinda oynandiysa alarmKaydi dolu gelir
     * ve zorluk istemciden degil alarmin ayarindan alinir (AlarmCalmaServis).
     */
    @Transactional
    public OyunSonucu sonucKaydet(Kullanici kullanici, MiniOyun oyun, Zorluk zorluk,
                                  OyunSonucIstek istek, AlarmKaydi alarmKaydi) {
        OyunSonucu sonuc = new OyunSonucu();
        sonuc.setKullanici(kullanici);
        sonuc.setMiniOyun(oyun);
        sonuc.setAlarmKaydi(alarmKaydi);
        sonuc.setZorluk(zorluk);
        sonuc.setBasarili(istek.getBasarili());
        sonuc.setSureSaniye(istek.getSureSaniye());
        sonuc.setDenemeSayisi(istek.getDenemeSayisi());
        sonuc.setPuan(puanHesapla(zorluk, istek.getBasarili(), istek.getSureSaniye(), istek.getDenemeSayisi()));
        return oyunSonucuRepository.save(sonuc);
    }

    public List<OyunSonucu> liderlikTablosu(String oyunKodu) {
        return oyunSonucuRepository.findTop10ByMiniOyunAndBasariliTrueOrderByPuanDescSureSaniyeAsc(oyunGetir(oyunKodu));
    }

    /**
     * Puan sunucuda hesaplanir (istemci puan gonderemez).
     * Basarisiz oyun 0 puan. Basarili oyun: zorluk tabani + hiz bonusu - deneme cezasi, en az 10.
     * KOLAY 100, ORTA 200, ZOR 300 taban; 60 saniyeden once bitirilen her saniye +2;
     * ilk denemeden sonraki her deneme -20.
     */
    public static int puanHesapla(Zorluk zorluk, boolean basarili, int sureSaniye, int denemeSayisi) {
        if (!basarili) {
            return 0;
        }
        int taban = switch (zorluk) {
            case KOLAY -> 100;
            case ORTA -> 200;
            case ZOR -> 300;
        };
        int hizBonusu = Math.max(0, 60 - sureSaniye) * 2;
        int denemeCezasi = Math.max(0, denemeSayisi - 1) * 20;
        return Math.max(10, taban + hizBonusu - denemeCezasi);
    }
}
