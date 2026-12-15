package com.interaktif.alarm.servis;

import com.interaktif.alarm.dto.IstatistikOzet;
import com.interaktif.alarm.model.AlarmDurumu;
import com.interaktif.alarm.model.AlarmKaydi;
import com.interaktif.alarm.model.Kullanici;
import com.interaktif.alarm.repository.AlarmKaydiRepository;
import com.interaktif.alarm.repository.OyunSonucuRepository;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/**
 * Uyanma ve oyun istatistikleri.
 */
@Service
public class IstatistikServis {

    // Seri hesabinda en fazla bu kadar gun geriye bakilir.
    private static final int SERI_GUN_SINIRI = 60;

    private final AlarmKaydiRepository alarmKaydiRepository;
    private final OyunSonucuRepository oyunSonucuRepository;
    private final KullaniciServis kullaniciServis;

    public IstatistikServis(AlarmKaydiRepository alarmKaydiRepository, OyunSonucuRepository oyunSonucuRepository,
                            KullaniciServis kullaniciServis) {
        this.alarmKaydiRepository = alarmKaydiRepository;
        this.oyunSonucuRepository = oyunSonucuRepository;
        this.kullaniciServis = kullaniciServis;
    }

    /**
     * Son "gun" gunluk ozet (bugun dahil).
     */
    public IstatistikOzet ozet(String email, int gun, LocalDateTime simdi) {
        Kullanici kullanici = kullaniciServis.kullaniciGetir(email);
        LocalDateTime baslangic = simdi.toLocalDate().minusDays(gun - 1L).atStartOfDay();
        List<AlarmKaydi> kayitlar = alarmKaydiRepository
                .findByAlarm_KullaniciAndCalmaZamaniBetweenOrderByCalmaZamaniAsc(kullanici, baslangic, simdi);

        List<AlarmKaydi> susturulan = kayitlar.stream().filter(k -> k.getDurum() == AlarmDurumu.SUSTURULDU).toList();
        int kacirilan = (int) kayitlar.stream().filter(k -> k.getDurum() == AlarmDurumu.KACIRILDI).count();
        int toplamErteleme = kayitlar.stream().mapToInt(AlarmKaydi::getErtelemeSayisi).sum();

        Integer ortalamaUyanma = null;
        if (!susturulan.isEmpty()) {
            double ort = susturulan.stream()
                    .mapToLong(k -> Duration.between(k.getCalmaZamani(), k.getSusturmaZamani()).getSeconds())
                    .average().orElse(0);
            ortalamaUyanma = (int) Math.round(ort);
        }

        return new IstatistikOzet(kayitlar.size(), susturulan.size(), kacirilan, toplamErteleme, ortalamaUyanma,
                uyanmaSerisi(kullanici, simdi),
                oyunSonucuRepository.countByKullanici(kullanici),
                oyunSonucuRepository.countByKullaniciAndBasariliTrue(kullanici));
    }

    /**
     * Uyanma serisi: bugunden geriye dogru her gun en az bir alarm susturulmus ve hic alarm
     * kacirilmamissa seri devam eder. Bugun henuz alarm calmadiysa seri dunden sayilir.
     */
    int uyanmaSerisi(Kullanici kullanici, LocalDateTime simdi) {
        LocalDate bugun = simdi.toLocalDate();
        List<AlarmKaydi> kayitlar = alarmKaydiRepository.findByAlarm_KullaniciAndCalmaZamaniBetweenOrderByCalmaZamaniAsc(
                kullanici, bugun.minusDays(SERI_GUN_SINIRI).atStartOfDay(), simdi);
        Map<LocalDate, List<AlarmKaydi>> gunlere = kayitlar.stream()
                .collect(Collectors.groupingBy(k -> k.getCalmaZamani().toLocalDate()));

        LocalDate gun = gunlere.containsKey(bugun) ? bugun : bugun.minusDays(1);
        int seri = 0;
        while (seri < SERI_GUN_SINIRI) {
            List<AlarmKaydi> o = gunlere.get(gun);
            boolean basarili = o != null
                    && o.stream().anyMatch(k -> k.getDurum() == AlarmDurumu.SUSTURULDU)
                    && o.stream().noneMatch(k -> k.getDurum() == AlarmDurumu.KACIRILDI);
            if (!basarili) {
                break;
            }
            seri++;
            gun = gun.minusDays(1);
        }
        return seri;
    }
}
