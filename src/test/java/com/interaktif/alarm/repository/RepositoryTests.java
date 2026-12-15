package com.interaktif.alarm.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.interaktif.alarm.model.*;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

/**
 * Repository katmani testleri.
 * Gercek MySQL veritabani kullanilir (gomulu veritabani yok). @DataJpaTest her testi
 * bir transaction icinde calistirip sonunda geri aldigi (rollback) icin veritabaninda kayit kalmaz.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class RepositoryTests {

    @Autowired private TestEntityManager em;
    @Autowired private KullaniciRepository kullaniciRepository;
    @Autowired private KullaniciTercihRepository kullaniciTercihRepository;
    @Autowired private AlarmRepository alarmRepository;
    @Autowired private AlarmSesiRepository alarmSesiRepository;
    @Autowired private MiniOyunRepository miniOyunRepository;
    @Autowired private AlarmKaydiRepository alarmKaydiRepository;
    @Autowired private OyunSonucuRepository oyunSonucuRepository;

    private Kullanici ali;
    private Kullanici ayse;
    private AlarmSesi ses;
    private MiniOyun matematik;

    @BeforeEach
    void hazirla() {
        ali = kullanici("test_ali", "test_ali@ornek.com");
        ayse = kullanici("test_ayse", "test_ayse@ornek.com");
        ses = alarmSesiRepository.findByAd("Klasik Zil");
        matematik = miniOyunRepository.findByKod("MATEMATIK");
    }

    @Test
    void katalogVerileriDataSqlIleYuklenir() {
        assertThat(alarmSesiRepository.findAllByOrderByAdAsc()).hasSizeGreaterThanOrEqualTo(6);
        assertThat(miniOyunRepository.findByAktifTrueOrderByAdAsc())
                .extracting(MiniOyun::getKod)
                .contains("MATEMATIK", "HAFIZA_KARTLARI", "RENK_TUZAGI", "SAYI_SIRALAMA", "YAZMA_TESTI", "TEPKI_HIZI");
        assertThat(ses).isNotNull();
        assertThat(matematik).isNotNull();
    }

    @Test
    void kullaniciEmailIleBulunur() {
        assertThat(kullaniciRepository.findByEmail("test_ali@ornek.com").getId()).isEqualTo(ali.getId());
        assertThat(kullaniciRepository.findByEmail("olmayan@ornek.com")).isNull();
        assertThat(kullaniciRepository.existsByEmail("test_ayse@ornek.com")).isTrue();
        assertThat(kullaniciRepository.existsByKullaniciAdi("test_yok")).isFalse();
    }

    @Test
    void kullaniciTercihiKullaniciyaGoreBulunur() {
        KullaniciTercih tercih = new KullaniciTercih();
        tercih.setKullanici(ali);
        tercih.setHitapSekli(HitapSekli.SAMIMI);
        em.persist(tercih);
        em.flush();
        em.clear();

        KullaniciTercih bulunan = kullaniciTercihRepository.findByKullanici(ali);
        assertThat(bulunan.getHitapSekli()).isEqualTo(HitapSekli.SAMIMI);
        assertThat(bulunan.getTemaDeseni()).isEqualTo(TemaDeseni.DUZ);
        assertThat(kullaniciTercihRepository.findByKullanici(ayse)).isNull();
    }

    @Test
    void alarmlarSaateGoreSiraliVeSahibineGoreGelir() {
        Alarm aksam = alarm(ali, LocalTime.of(22, 0), true);
        Alarm sabah = alarm(ali, LocalTime.of(6, 30), true);
        alarm(ayse, LocalTime.of(7, 0), true);
        em.flush();
        em.clear();

        assertThat(alarmRepository.findByKullaniciOrderBySaatAsc(ali))
                .extracting(Alarm::getId).containsExactly(sabah.getId(), aksam.getId());
        // Ayse, Ali'ye ait alarma id ile erisemez.
        assertThat(alarmRepository.findByIdAndKullanici(sabah.getId(), ayse)).isEmpty();
        assertThat(alarmRepository.findByIdAndKullanici(sabah.getId(), ali)).isPresent();
    }

    @Test
    void tekrarGunleriKaydedilirVeAktifAlarmlarSaateGoreBulunur() {
        Alarm a = alarm(ali, LocalTime.of(5, 17), true);
        a.setTekrarGunleri(Set.of(DayOfWeek.MONDAY, DayOfWeek.FRIDAY));
        alarm(ali, LocalTime.of(5, 17), false); // pasif alarm gelmemeli
        em.flush();
        em.clear();

        List<Alarm> calacaklar = alarmRepository.findByAktifTrueAndSaat(LocalTime.of(5, 17));
        assertThat(calacaklar).extracting(Alarm::getId).contains(a.getId());
        assertThat(calacaklar).allMatch(Alarm::getAktif);
        assertThat(alarmRepository.findById(a.getId()).orElseThrow().getTekrarGunleri())
                .containsExactlyInAnyOrder(DayOfWeek.MONDAY, DayOfWeek.FRIDAY);
        assertThat(alarmRepository.countByKullaniciAndAktifTrue(ali)).isEqualTo(1);
    }

    @Test
    void calanAlarmKaydiVeIstatistikAraligiBulunur() {
        Alarm a = alarm(ali, LocalTime.of(7, 0), true);
        AlarmKaydi eski = alarmKaydi(a, LocalDateTime.now().minusDays(1), AlarmDurumu.SUSTURULDU);
        AlarmKaydi simdiki = alarmKaydi(a, LocalDateTime.now(), AlarmDurumu.ERTELENDI);
        em.flush();
        em.clear();

        AlarmKaydi devamEden = alarmKaydiRepository.findFirstByAlarmAndDurumInOrderByCalmaZamaniDesc(
                a, List.of(AlarmDurumu.CALIYOR, AlarmDurumu.ERTELENDI));
        assertThat(devamEden.getId()).isEqualTo(simdiki.getId());

        assertThat(alarmKaydiRepository.findByAlarm_KullaniciAndCalmaZamaniBetweenOrderByCalmaZamaniAsc(
                ali, LocalDateTime.now().minusDays(2), LocalDateTime.now().plusMinutes(1)))
                .extracting(AlarmKaydi::getId).containsExactly(eski.getId(), simdiki.getId());
    }

    @Test
    void oyunSonuclariSayilirVeOrtalamaHesaplanir() {
        oyunSonucu(ali, true, 100, 20);
        oyunSonucu(ali, true, 80, 40);
        oyunSonucu(ali, false, 0, 60);
        em.flush();

        assertThat(oyunSonucuRepository.countByKullanici(ali)).isEqualTo(3);
        assertThat(oyunSonucuRepository.countByKullaniciAndBasariliTrue(ali)).isEqualTo(2);
        assertThat(oyunSonucuRepository.ortalamaSure(ali, matematik)).isEqualTo(30.0);
        assertThat(oyunSonucuRepository.ortalamaSure(ayse, matematik)).isNull();
        assertThat(oyunSonucuRepository.findByKullaniciOrderByOynanmaZamaniDesc(ali)).hasSize(3);
    }

    // ---------- yardimci metodlar ----------

    private Kullanici kullanici(String kullaniciAdi, String email) {
        Kullanici k = new Kullanici();
        k.setKullaniciAdi(kullaniciAdi);
        k.setAd("Test");
        k.setSoyad("Kullanici");
        k.setEmail(email);
        k.setSifre("sifre");
        return em.persist(k);
    }

    private Alarm alarm(Kullanici sahip, LocalTime saat, boolean aktif) {
        Alarm a = new Alarm();
        a.setKullanici(sahip);
        a.setSaat(saat);
        a.setAktif(aktif);
        a.setAlarmSesi(ses);
        a.setMiniOyun(matematik);
        return em.persist(a);
    }

    private AlarmKaydi alarmKaydi(Alarm alarm, LocalDateTime zaman, AlarmDurumu durum) {
        AlarmKaydi k = new AlarmKaydi();
        k.setAlarm(alarm);
        k.setCalmaZamani(zaman);
        k.setDurum(durum);
        return em.persist(k);
    }

    private void oyunSonucu(Kullanici k, boolean basarili, int puan, int sure) {
        OyunSonucu s = new OyunSonucu();
        s.setKullanici(k);
        s.setMiniOyun(matematik);
        s.setZorluk(Zorluk.ORTA);
        s.setBasarili(basarili);
        s.setPuan(puan);
        s.setSureSaniye(sure);
        em.persist(s);
    }
}
