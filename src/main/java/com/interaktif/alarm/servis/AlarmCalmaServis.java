package com.interaktif.alarm.servis;

import com.interaktif.alarm.dto.OyunSonucIstek;
import com.interaktif.alarm.hata.IsKuraliException;
import com.interaktif.alarm.hata.KayitBulunamadiException;
import com.interaktif.alarm.model.Alarm;
import com.interaktif.alarm.model.AlarmDurumu;
import com.interaktif.alarm.model.AlarmKaydi;
import com.interaktif.alarm.model.MiniOyun;
import com.interaktif.alarm.repository.AlarmKaydiRepository;
import com.interaktif.alarm.repository.AlarmRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Bir alarmin calmasindan susturulmasina kadar gecen sureci yonetir:
 * caldir -> (ertele -> yeniden caldir)* -> oyunu kazan / sustur  ya da  kacirildi.
 */
@Service
public class AlarmCalmaServis {

    private static final List<AlarmDurumu> DEVAM_EDEN = List.of(AlarmDurumu.CALIYOR, AlarmDurumu.ERTELENDI);

    private final AlarmKaydiRepository alarmKaydiRepository;
    private final AlarmRepository alarmRepository;
    private final OyunServis oyunServis;
    private final KullaniciServis kullaniciServis;

    public AlarmCalmaServis(AlarmKaydiRepository alarmKaydiRepository, AlarmRepository alarmRepository,
                            OyunServis oyunServis, KullaniciServis kullaniciServis) {
        this.alarmKaydiRepository = alarmKaydiRepository;
        this.alarmRepository = alarmRepository;
        this.oyunServis = oyunServis;
        this.kullaniciServis = kullaniciServis;
    }

    /**
     * Alarmi caldirir (zamanlayici cagirir). Ayni alarm zaten caliyor/ertelenmisse yeni kayit acilmaz.
     */
    @Transactional
    public AlarmKaydi alarmiCaldir(Alarm alarm, LocalDateTime simdi) {
        AlarmKaydi mevcut = alarmKaydiRepository.findFirstByAlarmAndDurumInOrderByCalmaZamaniDesc(alarm, DEVAM_EDEN);
        if (mevcut != null) {
            return mevcut;
        }
        AlarmKaydi kayit = new AlarmKaydi();
        kayit.setAlarm(alarm);
        kayit.setCalmaZamani(simdi);
        kayit.setDurum(AlarmDurumu.CALIYOR);
        return alarmKaydiRepository.save(kayit);
    }

    /**
     * Kayit yoksa ya da baska kullaniciya aitse 404 gibi davranilir.
     */
    public AlarmKaydi kayitGetir(String email, Integer kayitId) {
        AlarmKaydi kayit = alarmKaydiRepository.findById(kayitId)
                .orElseThrow(() -> new KayitBulunamadiException("Alarm kaydı bulunamadı"));
        if (!kayit.getAlarm().getKullanici().getEmail().equals(email)) {
            throw new KayitBulunamadiException("Alarm kaydı bulunamadı");
        }
        return kayit;
    }

    /**
     * Kullanicinin su anda calan alarmi; yoksa null.
     */
    public AlarmKaydi calanKayit(String email) {
        return alarmKaydiRepository.findFirstByAlarm_KullaniciAndDurumOrderByCalmaZamaniDesc(
                kullaniciServis.kullaniciGetir(email), AlarmDurumu.CALIYOR);
    }

    @Transactional
    public AlarmKaydi ertele(String email, Integer kayitId, LocalDateTime simdi) {
        AlarmKaydi kayit = kayitGetir(email, kayitId);
        Alarm alarm = kayit.getAlarm();
        if (kayit.getDurum() != AlarmDurumu.CALIYOR) {
            throw new IsKuraliException("Yalnızca çalmakta olan bir alarm ertelenebilir");
        }
        if (kayit.getErtelemeSayisi() >= alarm.getMaxErtelemeSayisi()) {
            throw new IsKuraliException("Erteleme hakkınız bitti, uyanma vakti!");
        }
        kayit.setErtelemeSayisi(kayit.getErtelemeSayisi() + 1);
        kayit.setDurum(AlarmDurumu.ERTELENDI);
        kayit.setErtelemeBitis(simdi.plusMinutes(alarm.getErtelemeDakika()));
        return alarmKaydiRepository.save(kayit);
    }

    /**
     * Zamanlayici: erteleme suresi dolan alarmlar yeniden CALIYOR durumuna gecer.
     * ertelemeBitis alani silinmez; alarmin en son ne zaman caldigini gosterir.
     */
    @Transactional
    public List<AlarmKaydi> ertelemesiBitenleriCaldir(LocalDateTime simdi) {
        List<AlarmKaydi> kayitlar = alarmKaydiRepository.findByDurumAndErtelemeBitisLessThanEqual(AlarmDurumu.ERTELENDI, simdi);
        for (AlarmKaydi kayit : kayitlar) {
            kayit.setDurum(AlarmDurumu.CALIYOR);
        }
        return alarmKaydiRepository.saveAll(kayitlar);
    }

    /**
     * Mini oyunu olmayan alarmi dogrudan susturur.
     */
    @Transactional
    public AlarmKaydi sustur(String email, Integer kayitId, LocalDateTime simdi) {
        AlarmKaydi kayit = devamEdenKayit(email, kayitId);
        if (kayit.getAlarm().getMiniOyun() != null) {
            throw new IsKuraliException("Bu alarmı susturmak için önce mini oyunu kazanmalısınız");
        }
        return kapat(kayit, simdi);
    }

    /**
     * Alarm sirasinda oynanan oyunun sonucu. Basarisiz denemeler de istatistik icin kaydedilir;
     * oyun kazanildiysa alarm susturulur, kaybedildiyse calmaya devam eder.
     * Zorluk istemciden degil alarmin ayarindan alinir (kolay oyun secilerek hile yapilmasin).
     */
    @Transactional
    public AlarmKaydi oyunSonucuGonder(String email, Integer kayitId, OyunSonucIstek istek, LocalDateTime simdi) {
        AlarmKaydi kayit = devamEdenKayit(email, kayitId);
        Alarm alarm = kayit.getAlarm();
        MiniOyun oyun = alarm.getMiniOyun();
        if (oyun == null) {
            throw new IsKuraliException("Bu alarm için mini oyun tanımlı değil");
        }
        if (!oyun.getKod().equals(istek.getOyunKodu())) {
            throw new IsKuraliException("Gönderilen oyun bu alarmın oyunu değil");
        }

        oyunServis.sonucKaydet(alarm.getKullanici(), oyun, alarm.getZorluk(), istek, kayit);

        if (Boolean.TRUE.equals(istek.getBasarili())) {
            return kapat(kayit, simdi);
        }
        return kayit;
    }

    /**
     * Zamanlayici: belirtilen dakikadan uzun suredir calan ve kapatilmayan alarmlar KACIRILDI olur.
     * Son calma zamani: ertelendiyse ertelemeBitis, hic ertelenmediyse calmaZamani.
     */
    @Transactional
    public List<AlarmKaydi> kacirilanlariIsaretle(LocalDateTime simdi, int dakika) {
        List<AlarmKaydi> kacirilan = new ArrayList<>();
        for (AlarmKaydi kayit : alarmKaydiRepository.findByDurum(AlarmDurumu.CALIYOR)) {
            LocalDateTime sonCalma = kayit.getErtelemeBitis() != null ? kayit.getErtelemeBitis() : kayit.getCalmaZamani();
            if (!sonCalma.plusMinutes(dakika).isAfter(simdi)) {
                kayit.setDurum(AlarmDurumu.KACIRILDI);
                tekSeferlikseKapat(kayit.getAlarm());
                kacirilan.add(kayit);
            }
        }
        return alarmKaydiRepository.saveAll(kacirilan);
    }

    private AlarmKaydi devamEdenKayit(String email, Integer kayitId) {
        AlarmKaydi kayit = kayitGetir(email, kayitId);
        if (!DEVAM_EDEN.contains(kayit.getDurum())) {
            throw new IsKuraliException("Bu alarm zaten kapatılmış");
        }
        return kayit;
    }

    private AlarmKaydi kapat(AlarmKaydi kayit, LocalDateTime simdi) {
        kayit.setDurum(AlarmDurumu.SUSTURULDU);
        kayit.setSusturmaZamani(simdi);
        tekSeferlikseKapat(kayit.getAlarm());
        return alarmKaydiRepository.save(kayit);
    }

    // Tekrar gunu olmayan (tek seferlik) alarm, caldiktan sonra pasif yapilir.
    private void tekSeferlikseKapat(Alarm alarm) {
        if (alarm.getTekrarGunleri().isEmpty()) {
            alarm.setAktif(false);
            alarmRepository.save(alarm);
        }
    }
}
