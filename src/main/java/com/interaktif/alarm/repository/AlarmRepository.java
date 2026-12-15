package com.interaktif.alarm.repository;

import com.interaktif.alarm.model.Alarm;
import com.interaktif.alarm.model.Kullanici;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlarmRepository extends JpaRepository<Alarm, Integer> {

    // Anasayfadaki alarm listesi: kullanicinin alarmlari saate gore sirali.
    List<Alarm> findByKullaniciOrderBySaatAsc(Kullanici kullanici);

    // Bir kullanicinin baska bir kullanicinin alarmini gorememesi / silememesi icin
    // id ile birlikte sahibi de kontrol edilir.
    Optional<Alarm> findByIdAndKullanici(Integer id, Kullanici kullanici);

    // Zamanlayici katmani: belirli bir dakikada calmasi gereken aktif alarmlar.
    List<Alarm> findByAktifTrueAndSaat(LocalTime saat);

    long countByKullaniciAndAktifTrue(Kullanici kullanici);
}
