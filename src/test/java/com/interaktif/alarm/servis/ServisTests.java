package com.interaktif.alarm.servis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.interaktif.alarm.dto.AlarmIstek;
import com.interaktif.alarm.dto.IstatistikOzet;
import com.interaktif.alarm.dto.KayitIstek;
import com.interaktif.alarm.dto.OyunSonucIstek;
import com.interaktif.alarm.dto.TercihIstek;
import com.interaktif.alarm.hata.IsKuraliException;
import com.interaktif.alarm.hata.KayitBulunamadiException;
import com.interaktif.alarm.model.*;
import com.interaktif.alarm.repository.AlarmSesiRepository;
import com.interaktif.alarm.repository.MiniOyunRepository;
import com.interaktif.alarm.repository.OyunSonucuRepository;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servis katmani testleri. Gercek MySQL kullanilir; @Transactional sayesinde
 * her test sonunda yapilan degisiklikler geri alinir.
 */
@SpringBootTest(properties = "uygulama.zamanlayici.aktif=false")
@Transactional
class ServisTests {

    // 16 Kasim 2026 Pazartesi, 07:00
    private static final LocalDateTime PAZARTESI_0700 = LocalDateTime.of(2026, 11, 16, 7, 0);

    @Autowired private KullaniciServis kullaniciServis;
    @Autowired private TercihServis tercihServis;
    @Autowired private AlarmServis alarmServis;
    @Autowired private AlarmCalmaServis alarmCalmaServis;
    @Autowired private OyunServis oyunServis;
    @Autowired private IstatistikServis istatistikServis;
    @Autowired private AlarmSesiRepository alarmSesiRepository;
    @Autowired private MiniOyunRepository miniOyunRepository;
    @Autowired private OyunSonucuRepository oyunSonucuRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private static final String ALI = "test_ali@ornek.com";
    private static final String AYSE = "test_ayse@ornek.com";

    @BeforeEach
    void hazirla() {
        kullaniciServis.kayitOl(kayit("test_ali", "Ali", "Yilmaz", "  Test_Ali@Ornek.com "));
        kullaniciServis.kayitOl(kayit("test_ayse", "Ayse", "Kaya", AYSE));
    }

    // ---------- KullaniciServis ----------

    @Test
    void kayitOlSifreyiSifrelerEmailiKucultupVarsayilanTercihOlusturur() {
        Kullanici ali = kullaniciServis.kullaniciGetir(ALI);
        assertThat(ali.getSifre()).isNotEqualTo("gizli123");
        assertThat(passwordEncoder.matches("gizli123", ali.getSifre())).isTrue();
        assertThat(ali.getRol()).isEqualTo("ROLE_USER");

        KullaniciTercih tercih = tercihServis.tercihGetir(ALI);
        assertThat(tercih.getHitapSekli()).isEqualTo(HitapSekli.ISIM);
        assertThat(tercih.getTemaDeseni()).isEqualTo(TemaDeseni.DUZ);
    }

    @Test
    void ayniEmailVeKullaniciAdiIleIkinciKayitYapilamaz() {
        assertThatThrownBy(() -> kullaniciServis.kayitOl(kayit("baska", "A", "B", "TEST_ALI@ornek.com")))
                .isInstanceOf(IsKuraliException.class).hasMessageContaining("email");
        assertThatThrownBy(() -> kullaniciServis.kayitOl(kayit("test_ali", "A", "B", "yeni@ornek.com")))
                .isInstanceOf(IsKuraliException.class).hasMessageContaining("kullanıcı adı");
        assertThatThrownBy(() -> kullaniciServis.kullaniciGetir("olmayan@ornek.com"))
                .isInstanceOf(KayitBulunamadiException.class);
    }

    // ---------- TercihServis ----------

    @Test
    void hitapSekliSelamlamayaYansir() {
        assertThat(tercihServis.selamlama(ALI, LocalTime.of(7, 30))).isEqualTo("Günaydın, Ali!");

        tercihServis.tercihGuncelle(ALI, tercih(HitapSekli.RESMI, null));
        assertThat(tercihServis.selamlama(ALI, LocalTime.of(20, 0))).isEqualTo("İyi akşamlar, Sayın Ali Yilmaz!");

        tercihServis.tercihGuncelle(ALI, tercih(HitapSekli.OZEL, "  Kaptan "));
        assertThat(tercihServis.selamlama(ALI, LocalTime.of(14, 0))).isEqualTo("İyi günler, Kaptan!");
        assertThat(tercihServis.tercihGetir(ALI).getTemaRengi()).isEqualTo("#FF8800");
    }

    @Test
    void ozelHitapBosBirakilamaz() {
        assertThatThrownBy(() -> tercihServis.tercihGuncelle(ALI, tercih(HitapSekli.OZEL, "   ")))
                .isInstanceOf(IsKuraliException.class);
    }

    // ---------- AlarmServis ----------

    @Test
    void alarmOlusturulurSaniyelerSifirlanirVeBaskasiErisemez() {
        AlarmIstek istek = alarmIstek(LocalTime.of(6, 45, 33), null);
        istek.setEtiket("   ");
        Alarm alarm = alarmServis.alarmOlustur(ALI, istek);

        assertThat(alarm.getSaat()).isEqualTo(LocalTime.of(6, 45));
        assertThat(alarm.getEtiket()).isNull();
        assertThat(alarmServis.kullanicininAlarmlari(ALI)).hasSize(1);
        assertThatThrownBy(() -> alarmServis.alarmGetir(AYSE, alarm.getId()))
                .isInstanceOf(KayitBulunamadiException.class);
        assertThatThrownBy(() -> alarmServis.alarmSil(AYSE, alarm.getId()))
                .isInstanceOf(KayitBulunamadiException.class);

        alarmServis.aktiflikDegistir(ALI, alarm.getId());
        assertThat(alarmServis.alarmGetir(ALI, alarm.getId()).getAktif()).isFalse();
        alarmServis.alarmSil(ALI, alarm.getId());
        assertThat(alarmServis.kullanicininAlarmlari(ALI)).isEmpty();
    }

    @Test
    void birSonrakiCalmaDogruHesaplanir() {
        // Tek seferlik, saati gecmemis -> bugun
        Alarm tek = alarmServis.alarmOlustur(ALI, alarmIstek(LocalTime.of(8, 0), null));
        assertThat(alarmServis.birSonrakiCalma(tek, PAZARTESI_0700)).isEqualTo(PAZARTESI_0700.withHour(8));

        // Tek seferlik, saati gecmis -> yarin
        Alarm gecmis = alarmServis.alarmOlustur(ALI, alarmIstek(LocalTime.of(6, 0), null));
        assertThat(alarmServis.birSonrakiCalma(gecmis, PAZARTESI_0700))
                .isEqualTo(PAZARTESI_0700.plusDays(1).withHour(6));

        // Sadece Cuma -> 4 gun sonra
        AlarmIstek cuma = alarmIstek(LocalTime.of(7, 0), null);
        cuma.setTekrarGunleri(Set.of(DayOfWeek.FRIDAY));
        Alarm cumaAlarmi = alarmServis.alarmOlustur(ALI, cuma);
        assertThat(alarmServis.birSonrakiCalma(cumaAlarmi, PAZARTESI_0700)).isEqualTo(PAZARTESI_0700.plusDays(4));

        // Pasif -> null
        alarmServis.aktiflikDegistir(ALI, tek.getId());
        assertThat(alarmServis.birSonrakiCalma(tek, PAZARTESI_0700)).isNull();
    }

    @Test
    void calmasiGerekenlerGunuVeAktifligiDikkateAlir() {
        AlarmIstek pazartesi = alarmIstek(LocalTime.of(7, 0), null);
        pazartesi.setTekrarGunleri(Set.of(DayOfWeek.MONDAY));
        AlarmIstek sali = alarmIstek(LocalTime.of(7, 0), null);
        sali.setTekrarGunleri(Set.of(DayOfWeek.TUESDAY));
        Alarm p = alarmServis.alarmOlustur(ALI, pazartesi);
        Alarm s = alarmServis.alarmOlustur(ALI, sali);
        Alarm tek = alarmServis.alarmOlustur(AYSE, alarmIstek(LocalTime.of(7, 0), null));

        assertThat(alarmServis.calmasiGerekenler(PAZARTESI_0700.plusSeconds(20)))
                .extracting(Alarm::getId).contains(p.getId(), tek.getId()).doesNotContain(s.getId());
    }

    @Test
    void pasifMiniOyunSecilemez() {
        MiniOyun oyun = miniOyunRepository.findByKod("TEPKI_HIZI");
        oyun.setAktif(false);
        assertThatThrownBy(() -> alarmServis.alarmOlustur(ALI, alarmIstek(LocalTime.of(7, 0), oyun.getId())))
                .isInstanceOf(IsKuraliException.class);
    }

    // ---------- AlarmCalmaServis ----------

    @Test
    void calErteleYenidenCalOyunKaybetKazanSustur() {
        MiniOyun matematik = miniOyunRepository.findByKod("MATEMATIK");
        AlarmIstek istek = alarmIstek(LocalTime.of(7, 0), matematik.getId());
        istek.setZorluk(Zorluk.ZOR);
        istek.setMaxErtelemeSayisi(1);
        Alarm alarm = alarmServis.alarmOlustur(ALI, istek);

        AlarmKaydi kayit = alarmCalmaServis.alarmiCaldir(alarm, PAZARTESI_0700);
        assertThat(kayit.getDurum()).isEqualTo(AlarmDurumu.CALIYOR);
        // Ayni alarm tekrar caldirilirsa ayni kayit doner
        assertThat(alarmCalmaServis.alarmiCaldir(alarm, PAZARTESI_0700.plusMinutes(1)).getId()).isEqualTo(kayit.getId());

        // Oyunu olan alarm dogrudan susturulamaz, baskasi erteleyemez
        assertThatThrownBy(() -> alarmCalmaServis.sustur(ALI, kayit.getId(), PAZARTESI_0700))
                .isInstanceOf(IsKuraliException.class);
        assertThatThrownBy(() -> alarmCalmaServis.ertele(AYSE, kayit.getId(), PAZARTESI_0700))
                .isInstanceOf(KayitBulunamadiException.class);

        // Ertele: 5 dk sonra yeniden calar
        alarmCalmaServis.ertele(ALI, kayit.getId(), PAZARTESI_0700.plusMinutes(1));
        assertThat(kayit.getErtelemeBitis()).isEqualTo(PAZARTESI_0700.plusMinutes(6));
        assertThat(alarmCalmaServis.ertelemesiBitenleriCaldir(PAZARTESI_0700.plusMinutes(5))).isEmpty();
        assertThat(alarmCalmaServis.ertelemesiBitenleriCaldir(PAZARTESI_0700.plusMinutes(6)))
                .extracting(AlarmKaydi::getId).contains(kayit.getId());
        assertThat(kayit.getDurum()).isEqualTo(AlarmDurumu.CALIYOR);

        // Erteleme hakki 1'di, bitti
        assertThatThrownBy(() -> alarmCalmaServis.ertele(ALI, kayit.getId(), PAZARTESI_0700.plusMinutes(7)))
                .isInstanceOf(IsKuraliException.class).hasMessageContaining("Erteleme hakkınız bitti");

        // Yanlis oyun kodu reddedilir
        assertThatThrownBy(() -> alarmCalmaServis.oyunSonucuGonder(ALI, kayit.getId(),
                oyunSonuc("HAFIZA_KARTLARI", true), PAZARTESI_0700.plusMinutes(7)))
                .isInstanceOf(IsKuraliException.class);

        // Kaybedilen oyun kaydedilir, alarm calmaya devam eder; zorluk istemciden degil alarmdan gelir
        OyunSonucIstek kayip = oyunSonuc("MATEMATIK", false);
        kayip.setZorluk(Zorluk.KOLAY);
        alarmCalmaServis.oyunSonucuGonder(ALI, kayit.getId(), kayip, PAZARTESI_0700.plusMinutes(7));
        assertThat(kayit.getDurum()).isEqualTo(AlarmDurumu.CALIYOR);

        // Kazanilan oyun alarmi susturur, tek seferlik alarm pasif olur
        alarmCalmaServis.oyunSonucuGonder(ALI, kayit.getId(), oyunSonuc("MATEMATIK", true), PAZARTESI_0700.plusMinutes(8));
        assertThat(kayit.getDurum()).isEqualTo(AlarmDurumu.SUSTURULDU);
        assertThat(kayit.getSusturmaZamani()).isEqualTo(PAZARTESI_0700.plusMinutes(8));
        assertThat(alarmServis.alarmGetir(ALI, alarm.getId()).getAktif()).isFalse();

        Kullanici ali = kullaniciServis.kullaniciGetir(ALI);
        assertThat(oyunSonucuRepository.findByKullaniciOrderByOynanmaZamaniDesc(ali))
                .hasSize(2).allMatch(o -> o.getZorluk() == Zorluk.ZOR && o.getAlarmKaydi() != null);

        // Kapanmis alarm tekrar susturulamaz
        assertThatThrownBy(() -> alarmCalmaServis.oyunSonucuGonder(ALI, kayit.getId(),
                oyunSonuc("MATEMATIK", true), PAZARTESI_0700.plusMinutes(9)))
                .isInstanceOf(IsKuraliException.class).hasMessageContaining("zaten kapatılmış");
    }

    @Test
    void oyunsuzAlarmSusturulurTekrarliAlarmAktifKalir() {
        AlarmIstek istek = alarmIstek(LocalTime.of(7, 0), null);
        istek.setTekrarGunleri(Set.of(DayOfWeek.MONDAY));
        Alarm alarm = alarmServis.alarmOlustur(ALI, istek);
        AlarmKaydi kayit = alarmCalmaServis.alarmiCaldir(alarm, PAZARTESI_0700);

        alarmCalmaServis.sustur(ALI, kayit.getId(), PAZARTESI_0700.plusSeconds(40));
        assertThat(kayit.getDurum()).isEqualTo(AlarmDurumu.SUSTURULDU);
        assertThat(alarmServis.alarmGetir(ALI, alarm.getId()).getAktif()).isTrue();
    }

    @Test
    void uzunSureKapatilmayanAlarmKacirildiOlur() {
        Alarm alarm = alarmServis.alarmOlustur(ALI, alarmIstek(LocalTime.of(7, 0), null));
        AlarmKaydi kayit = alarmCalmaServis.alarmiCaldir(alarm, PAZARTESI_0700);

        assertThat(alarmCalmaServis.kacirilanlariIsaretle(PAZARTESI_0700.plusMinutes(9), 10))
                .extracting(AlarmKaydi::getId).doesNotContain(kayit.getId());
        assertThat(alarmCalmaServis.kacirilanlariIsaretle(PAZARTESI_0700.plusMinutes(10), 10))
                .extracting(AlarmKaydi::getId).contains(kayit.getId());
        assertThat(kayit.getDurum()).isEqualTo(AlarmDurumu.KACIRILDI);
        assertThat(alarmServis.alarmGetir(ALI, alarm.getId()).getAktif()).isFalse();
    }

    // ---------- OyunServis ----------

    @Test
    void puanSunucudaHesaplanir() {
        assertThat(OyunServis.puanHesapla(Zorluk.ORTA, false, 5, 1)).isZero();
        assertThat(OyunServis.puanHesapla(Zorluk.KOLAY, true, 60, 1)).isEqualTo(100);
        assertThat(OyunServis.puanHesapla(Zorluk.ZOR, true, 10, 1)).isEqualTo(400);  // 300 + 50*2
        assertThat(OyunServis.puanHesapla(Zorluk.ORTA, true, 90, 3)).isEqualTo(160); // 200 - 2*20
        assertThat(OyunServis.puanHesapla(Zorluk.KOLAY, true, 200, 20)).isEqualTo(10); // alt sinir
    }

    @Test
    void antrenmanSonucuAlarmKaydiOlmadanKaydedilir() {
        OyunSonucu sonuc = oyunServis.antrenmanSonucuKaydet(ALI, oyunSonuc("RENK_TUZAGI", true));
        assertThat(sonuc.getAlarmKaydi()).isNull();
        assertThat(sonuc.getPuan()).isEqualTo(OyunServis.puanHesapla(Zorluk.ORTA, true, 30, 1));
        assertThat(oyunServis.liderlikTablosu("RENK_TUZAGI")).extracting(OyunSonucu::getId).contains(sonuc.getId());
        assertThatThrownBy(() -> oyunServis.antrenmanSonucuKaydet(ALI, oyunSonuc("YOK_BOYLE_OYUN", true)))
                .isInstanceOf(KayitBulunamadiException.class);
    }

    // ---------- IstatistikServis ----------

    @Test
    void istatistikOzetiVeUyanmaSerisiHesaplanir() {
        AlarmIstek istek = alarmIstek(LocalTime.of(7, 0), null);
        istek.setTekrarGunleri(Set.of(DayOfWeek.values()));
        Alarm alarm = alarmServis.alarmOlustur(ALI, istek);

        // 3 gun once kacirildi, son 2 gun (dun ve bugun) susturuldu
        AlarmKaydi k1 = alarmCalmaServis.alarmiCaldir(alarm, PAZARTESI_0700.minusDays(3));
        alarmCalmaServis.kacirilanlariIsaretle(PAZARTESI_0700.minusDays(3).plusMinutes(30), 10);
        AlarmKaydi k2 = alarmCalmaServis.alarmiCaldir(alarm, PAZARTESI_0700.minusDays(1));
        alarmCalmaServis.ertele(ALI, k2.getId(), PAZARTESI_0700.minusDays(1));
        alarmCalmaServis.sustur(ALI, k2.getId(), PAZARTESI_0700.minusDays(1).plusSeconds(400));
        AlarmKaydi k3 = alarmCalmaServis.alarmiCaldir(alarm, PAZARTESI_0700);
        alarmCalmaServis.sustur(ALI, k3.getId(), PAZARTESI_0700.plusSeconds(200));
        oyunServis.antrenmanSonucuKaydet(ALI, oyunSonuc("MATEMATIK", true));
        oyunServis.antrenmanSonucuKaydet(ALI, oyunSonuc("MATEMATIK", false));

        IstatistikOzet ozet = istatistikServis.ozet(ALI, 7, PAZARTESI_0700.plusMinutes(10));
        assertThat(k1.getDurum()).isEqualTo(AlarmDurumu.KACIRILDI);
        assertThat(ozet.getToplamCalma()).isEqualTo(3);
        assertThat(ozet.getSusturulan()).isEqualTo(2);
        assertThat(ozet.getKacirilan()).isEqualTo(1);
        assertThat(ozet.getToplamErteleme()).isEqualTo(1);
        assertThat(ozet.getOrtalamaUyanmaSaniye()).isEqualTo(300);
        assertThat(ozet.getUyanmaSerisi()).isEqualTo(2);
        assertThat(ozet.getBasariOrani()).isEqualTo(50);

        // Ertesi gun henuz alarm calmadiysa seri dunden sayilir
        assertThat(istatistikServis.ozet(ALI, 7, PAZARTESI_0700.plusDays(1).withHour(5)).getUyanmaSerisi()).isEqualTo(2);
    }

    // ---------- yardimci metodlar ----------

    private KayitIstek kayit(String kullaniciAdi, String ad, String soyad, String email) {
        KayitIstek k = new KayitIstek();
        k.setKullaniciAdi(kullaniciAdi);
        k.setAd(ad);
        k.setSoyad(soyad);
        k.setEmail(email);
        k.setSifre("gizli123");
        return k;
    }

    private TercihIstek tercih(HitapSekli hitap, String ozel) {
        TercihIstek t = new TercihIstek();
        t.setTemaRengi("#ff8800");
        t.setTemaDeseni(TemaDeseni.YILDIZLI);
        t.setHitapSekli(hitap);
        t.setOzelHitap(ozel);
        return t;
    }

    private AlarmIstek alarmIstek(LocalTime saat, Integer miniOyunId) {
        AlarmIstek a = new AlarmIstek();
        a.setSaat(saat);
        a.setAlarmSesiId(alarmSesiRepository.findByAd("Klasik Zil").getId());
        a.setMiniOyunId(miniOyunId);
        return a;
    }

    private OyunSonucIstek oyunSonuc(String kod, boolean basarili) {
        OyunSonucIstek o = new OyunSonucIstek();
        o.setOyunKodu(kod);
        o.setZorluk(Zorluk.ORTA);
        o.setBasarili(basarili);
        o.setSureSaniye(30);
        o.setDenemeSayisi(1);
        return o;
    }
}
