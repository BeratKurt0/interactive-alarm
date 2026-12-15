package com.interaktif.alarm.repository;

import com.interaktif.alarm.model.Alarm;
import com.interaktif.alarm.model.AlarmDurumu;
import com.interaktif.alarm.model.AlarmKaydi;
import com.interaktif.alarm.model.Kullanici;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlarmKaydiRepository extends JpaRepository<AlarmKaydi, Integer> {

    // Bir alarmin gecmis calmalari, en yenisi en ustte.
    List<AlarmKaydi> findByAlarmOrderByCalmaZamaniDesc(Alarm alarm);

    // Su anda calmakta / ertelenmis olan kaydi bulmak icin (ayni alarm iki kez baslatilmasin).
    AlarmKaydi findFirstByAlarmAndDurumInOrderByCalmaZamaniDesc(Alarm alarm, List<AlarmDurumu> durumlar);

    // Kullanicinin su anda calmakta olan alarmi (sayfa acildiginda calan alarm ekranina yonlendirmek icin).
    AlarmKaydi findFirstByAlarm_KullaniciAndDurumOrderByCalmaZamaniDesc(Kullanici kullanici, AlarmDurumu durum);

    // Zamanlayici: hala calmakta olan kayitlar (uzun sure kapatilmayanlar KACIRILDI yapilir).
    List<AlarmKaydi> findByDurum(AlarmDurumu durum);

    // Zamanlayici: erteleme suresi dolan kayitlar (yeniden calacak).
    List<AlarmKaydi> findByDurumAndErtelemeBitisLessThanEqual(AlarmDurumu durum, LocalDateTime zaman);

    // Istatistik:kullanicinin belirli tarih araligindaki tum alarm calmalari.
    // "alarm.kullanici" alanina gore arama yapildigi icin metod adinda Alarm_Kullanici kullanilir.
    List<AlarmKaydi> findByAlarm_KullaniciAndCalmaZamaniBetweenOrderByCalmaZamaniAsc(
            Kullanici kullanici, LocalDateTime baslangic, LocalDateTime bitis);
}
