package com.interaktif.alarm.servis;

import com.interaktif.alarm.dto.AlarmIstek;
import com.interaktif.alarm.hata.IsKuraliException;
import com.interaktif.alarm.hata.KayitBulunamadiException;
import com.interaktif.alarm.model.Alarm;
import com.interaktif.alarm.model.AlarmSesi;
import com.interaktif.alarm.model.Kullanici;
import com.interaktif.alarm.model.MiniOyun;
import com.interaktif.alarm.repository.AlarmRepository;
import com.interaktif.alarm.repository.AlarmSesiRepository;
import com.interaktif.alarm.repository.MiniOyunRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Alarm kurma, duzenleme, silme ve "ne zaman calacak" hesaplari.
 * Tum metodlar istegi yapan kullanicinin email'ini alir; boylece bir kullanici
 * baska bir kullanicinin alarmina erisemez.
 */
@Service
public class AlarmServis {

    private final AlarmRepository alarmRepository;
    private final AlarmSesiRepository alarmSesiRepository;
    private final MiniOyunRepository miniOyunRepository;
    private final KullaniciServis kullaniciServis;

    public AlarmServis(AlarmRepository alarmRepository, AlarmSesiRepository alarmSesiRepository,
                       MiniOyunRepository miniOyunRepository, KullaniciServis kullaniciServis) {
        this.alarmRepository = alarmRepository;
        this.alarmSesiRepository = alarmSesiRepository;
        this.miniOyunRepository = miniOyunRepository;
        this.kullaniciServis = kullaniciServis;
    }

    public List<Alarm> kullanicininAlarmlari(String email) {
        Kullanici kullanici = kullaniciServis.kullaniciGetir(email);
        return alarmRepository.findByKullaniciOrderBySaatAsc(kullanici);
    }

    /**
     * findByIdAndKullanici Optional dondurur; kayit yoksa ya da baska kullaniciya aitse
     * orElseThrow ile exception firlatilir ve metod burada sonlanir.
     */
    public Alarm alarmGetir(String email, Integer alarmId) {
        Kullanici kullanici = kullaniciServis.kullaniciGetir(email);
        return alarmRepository.findByIdAndKullanici(alarmId, kullanici)
                .orElseThrow(() -> new KayitBulunamadiException("Alarm bulunamadı"));
    }

    @Transactional
    public Alarm alarmOlustur(String email, AlarmIstek istek) {
        Alarm alarm = new Alarm();
        alarm.setKullanici(kullaniciServis.kullaniciGetir(email));
        formdanDoldur(alarm, istek);
        return alarmRepository.save(alarm);
    }

    @Transactional
    public Alarm alarmGuncelle(String email, Integer alarmId, AlarmIstek istek) {
        Alarm alarm = alarmGetir(email, alarmId);
        formdanDoldur(alarm, istek);
        return alarmRepository.save(alarm);
    }

    @Transactional
    public void alarmSil(String email, Integer alarmId) {
        alarmRepository.delete(alarmGetir(email, alarmId));
    }

    @Transactional
    public Alarm aktiflikDegistir(String email, Integer alarmId) {
        Alarm alarm = alarmGetir(email, alarmId);
        alarm.setAktif(!alarm.getAktif());
        return alarmRepository.save(alarm);
    }

    public List<AlarmSesi> tumSesler() {
        return alarmSesiRepository.findAllByOrderByAdAsc();
    }

    /**
     * Alarmin bir sonraki calma zamani. Alarm pasifse null.
     * Tekrar gunu yoksa: bugun saati gecmediyse bugun, gectiyse yarin.
     * Tekrar gunu varsa: onumuzdeki 7 gun icinde secili gunlerden ilki.
     */
    public LocalDateTime birSonrakiCalma(Alarm alarm, LocalDateTime simdi) {
        if (!alarm.getAktif()) {
            return null;
        }
        for (int i = 0; i <= 7; i++) {
            LocalDate gun = simdi.toLocalDate().plusDays(i);
            LocalDateTime aday = gun.atTime(alarm.getSaat());
            boolean gunUygun = alarm.getTekrarGunleri().isEmpty()
                    || alarm.getTekrarGunleri().contains(gun.getDayOfWeek());
            if (aday.isAfter(simdi) && gunUygun) {
                return aday;
            }
        }
        return null;
    }

    /**
     * Zamanlayici katmani her dakika bu metodu cagirir: su anki dakikada calmasi gereken alarmlar.
     */
    public List<Alarm> calmasiGerekenler(LocalDateTime simdi) {
        LocalTime dakika = simdi.toLocalTime().truncatedTo(ChronoUnit.MINUTES);
        return alarmRepository.findByAktifTrueAndSaat(dakika).stream()
                .filter(a -> a.getTekrarGunleri().isEmpty()
                        || a.getTekrarGunleri().contains(simdi.getDayOfWeek()))
                .toList();
    }

    // Olusturma ve guncellemede ortak kullanilan alan aktarimi.
    private void formdanDoldur(Alarm alarm, AlarmIstek istek) {
        // Zamanlayici dakika bazinda calistigi icin saniyeler sifirlanir.
        alarm.setSaat(istek.getSaat().truncatedTo(ChronoUnit.MINUTES));
        String etiket = istek.getEtiket() == null ? "" : istek.getEtiket().trim();
        alarm.setEtiket(etiket.isEmpty() ? null : etiket);
        alarm.setTekrarGunleri(istek.getTekrarGunleri() == null
                ? new HashSet<>() : new HashSet<>(istek.getTekrarGunleri()));

        AlarmSesi ses = alarmSesiRepository.findById(istek.getAlarmSesiId())
                .orElseThrow(() -> new KayitBulunamadiException("Alarm sesi bulunamadı"));
        alarm.setAlarmSesi(ses);

        MiniOyun oyun = null;
        if (istek.getMiniOyunId() != null) {
            oyun = miniOyunRepository.findById(istek.getMiniOyunId())
                    .orElseThrow(() -> new KayitBulunamadiException("Mini oyun bulunamadı"));
            if (!oyun.getAktif()) {
                throw new IsKuraliException("Bu mini oyun şu anda kullanılamıyor");
            }
        }
        alarm.setMiniOyun(oyun);

        alarm.setSesSeviyesi(istek.getSesSeviyesi());
        alarm.setTitresim(!Boolean.FALSE.equals(istek.getTitresim()));
        alarm.setZorluk(istek.getZorluk());
        alarm.setErtelemeDakika(istek.getErtelemeDakika());
        alarm.setMaxErtelemeSayisi(istek.getMaxErtelemeSayisi());
    }
}
