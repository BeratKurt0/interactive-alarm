package com.interaktif.alarm.zamanlayici;

import com.interaktif.alarm.bildirim.AlarmBildirimServis;
import com.interaktif.alarm.model.Alarm;
import com.interaktif.alarm.model.AlarmKaydi;
import com.interaktif.alarm.servis.AlarmCalmaServis;
import com.interaktif.alarm.servis.AlarmServis;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Zamanlayici katmani: kullanici hicbir istek gondermeden, sunucunun kendisi belirli
 * araliklarla calisir.
 *
 *  - Her dakikanin basinda: o dakikada calmasi gereken alarmlar caldirilir.
 *  - 15 saniyede bir: erteleme suresi dolanlar yeniden caldirilir, uzun suredir
 *    kapatilmayanlar KACIRILDI olarak isaretlenir.
 *
 * Her durum degisikligi Bildirim katmani (WebSocket) ile kullanicinin tarayicisina iletilir.
 * Zamana bagli metodlar "simdi" parametresi alir; boylece testlerde istenen an verilebilir.
 */
@Component
public class AlarmZamanlayici {

    private static final Logger log = LoggerFactory.getLogger(AlarmZamanlayici.class);

    private final AlarmServis alarmServis;
    private final AlarmCalmaServis alarmCalmaServis;
    private final AlarmBildirimServis alarmBildirimServis;
    private final int kacirmaDakika;

    public AlarmZamanlayici(AlarmServis alarmServis, AlarmCalmaServis alarmCalmaServis,
                            AlarmBildirimServis alarmBildirimServis,
                            @Value("${uygulama.alarm.kacirma-dakika:10}") int kacirmaDakika) {
        this.alarmServis = alarmServis;
        this.alarmCalmaServis = alarmCalmaServis;
        this.alarmBildirimServis = alarmBildirimServis;
        this.kacirmaDakika = kacirmaDakika;
    }

    // cron: saniye dakika saat gun ay haftanin-gunu -> her dakikanin 0. saniyesi
    @Scheduled(cron = "0 * * * * *")
    public void herDakika() {
        dakikaKontrolu(LocalDateTime.now());
    }

    @Scheduled(fixedDelay = 15_000, initialDelay = 5_000)
    public void periyodikKontrol() {
        ertelemeVeKacirmaKontrolu(LocalDateTime.now());
    }

    /** Bu dakikada calmasi gereken alarmlari caldirir ve sahiplerine bildirir. */
    public List<AlarmKaydi> dakikaKontrolu(LocalDateTime simdi) {
        List<AlarmKaydi> calanlar = new ArrayList<>();
        for (Alarm alarm : alarmServis.calmasiGerekenler(simdi)) {
            // Bir alarmdaki hata digerlerinin calmasini engellemesin
            try {
                AlarmKaydi kayit = alarmCalmaServis.alarmiCaldir(alarm, simdi);
                alarmBildirimServis.durumBildir(kayit);
                calanlar.add(kayit);
            } catch (RuntimeException e) {
                log.error("Alarm caldirilamadi (alarm id={})", alarm.getId(), e);
            }
        }
        if (!calanlar.isEmpty()) {
            log.info("{} alarm caldi ({})", calanlar.size(), simdi.toLocalTime().withNano(0));
        }
        return calanlar;
    }

    /** Ertelemesi dolanlari yeniden caldirir, kapatilmayanlari KACIRILDI yapar. */
    public void ertelemeVeKacirmaKontrolu(LocalDateTime simdi) {
        for (AlarmKaydi kayit : alarmCalmaServis.ertelemesiBitenleriCaldir(simdi)) {
            alarmBildirimServis.durumBildir(kayit);
        }
        for (AlarmKaydi kayit : alarmCalmaServis.kacirilanlariIsaretle(simdi, kacirmaDakika)) {
            alarmBildirimServis.durumBildir(kayit);
        }
    }
}
