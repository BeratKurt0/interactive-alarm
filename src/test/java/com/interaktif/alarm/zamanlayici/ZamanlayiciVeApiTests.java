package com.interaktif.alarm.zamanlayici;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.interaktif.alarm.bildirim.BildirimSoketi;
import com.interaktif.alarm.dto.AlarmIstek;
import com.interaktif.alarm.dto.KayitIstek;
import com.interaktif.alarm.model.Alarm;
import com.interaktif.alarm.model.AlarmDurumu;
import com.interaktif.alarm.model.AlarmKaydi;
import com.interaktif.alarm.model.Zorluk;
import com.interaktif.alarm.repository.AlarmSesiRepository;
import com.interaktif.alarm.repository.MiniOyunRepository;
import com.interaktif.alarm.servis.AlarmCalmaServis;
import com.interaktif.alarm.servis.AlarmServis;
import com.interaktif.alarm.servis.KullaniciServis;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.UserRequestPostProcessor;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Zamanlayici, REST API, calan alarm sayfasi ve bildirim (JSON) testleri.
 * BildirimSoketi sahte (mock) nesneyle degistirilir: gercek WebSocket baglantisi yerine
 * "hangi kullaniciya hangi mesaj gonderildi" kontrol edilir.
 */
@SpringBootTest(properties = "uygulama.zamanlayici.aktif=false")
@AutoConfigureMockMvc
@Transactional
class ZamanlayiciVeApiTests {

    private static final String ALI = "test_ali@ornek.com";
    private static final String AYSE = "test_ayse@ornek.com";
    // 16 Kasim 2026 Pazartesi 03:17 (gercek alarmlarla cakismasin diye alisilmadik bir saat)
    private static final LocalDateTime PAZARTESI_0317 = LocalDateTime.of(2026, 11, 16, 3, 17);

    @MockitoBean private BildirimSoketi bildirimSoketi;

    @Autowired private MockMvc mvc;
    @Autowired private AlarmZamanlayici zamanlayici;
    @Autowired private KullaniciServis kullaniciServis;
    @Autowired private AlarmServis alarmServis;
    @Autowired private AlarmCalmaServis alarmCalmaServis;
    @Autowired private AlarmSesiRepository alarmSesiRepository;
    @Autowired private MiniOyunRepository miniOyunRepository;

    @BeforeEach
    void hazirla() {
        kullaniciServis.kayitOl(kayit("test_ali", ALI));
        kullaniciServis.kayitOl(kayit("test_ayse", AYSE));
    }

    // ---------- Zamanlayici ----------

    @Test
    void zamanlayiciDogruDakikadaCaldirirVeBildirir() {
        Alarm pazartesi = alarm(ALI, LocalTime.of(3, 17), null, Set.of(DayOfWeek.MONDAY));
        Alarm sali = alarm(ALI, LocalTime.of(3, 17), null, Set.of(DayOfWeek.TUESDAY));

        // Bir dakika once hicbir sey calmaz
        assertThat(zamanlayici.dakikaKontrolu(PAZARTESI_0317.minusMinutes(1)))
                .extracting(k -> k.getAlarm().getId()).doesNotContain(pazartesi.getId());

        List<AlarmKaydi> calanlar = zamanlayici.dakikaKontrolu(PAZARTESI_0317);
        assertThat(calanlar).extracting(k -> k.getAlarm().getId())
                .contains(pazartesi.getId()).doesNotContain(sali.getId());
        ArgumentCaptor<String> json = ArgumentCaptor.forClass(String.class);
        verify(bildirimSoketi, atLeastOnce()).gonder(eq(ALI), json.capture());
        assertThat(json.getValue()).contains("\"tur\":\"CALIYOR\"").contains("\"saat\":\"03:17:00\"")
                .doesNotContain("sifre");

        // Ayni dakikada ikinci kontrol yeni kayit acmaz
        AlarmKaydi ilk = calanlar.stream().filter(k -> k.getAlarm().getId().equals(pazartesi.getId())).findFirst().orElseThrow();
        assertThat(zamanlayici.dakikaKontrolu(PAZARTESI_0317.plusSeconds(30)))
                .filteredOn(k -> k.getAlarm().getId().equals(pazartesi.getId()))
                .extracting(AlarmKaydi::getId).containsExactly(ilk.getId());
    }

    @Test
    void zamanlayiciErtelenenAlarmiYenidenCaldirirVeKacirilaniIsaretler() {
        Alarm a = alarm(ALI, LocalTime.of(3, 17), null, Set.of());
        AlarmKaydi kayit = alarmCalmaServis.alarmiCaldir(a, PAZARTESI_0317);
        alarmCalmaServis.ertele(ALI, kayit.getId(), PAZARTESI_0317);
        clearInvocations(bildirimSoketi);

        zamanlayici.ertelemeVeKacirmaKontrolu(PAZARTESI_0317.plusMinutes(5));
        assertThat(kayit.getDurum()).isEqualTo(AlarmDurumu.CALIYOR);
        verify(bildirimSoketi).gonder(eq(ALI), org.mockito.ArgumentMatchers.contains("\"tur\":\"CALIYOR\""));

        // Yeniden caldiktan 10 dk sonra hala kapatilmadiysa kacirildi
        zamanlayici.ertelemeVeKacirmaKontrolu(PAZARTESI_0317.plusMinutes(15));
        assertThat(kayit.getDurum()).isEqualTo(AlarmDurumu.KACIRILDI);
        verify(bildirimSoketi).gonder(eq(ALI), org.mockito.ArgumentMatchers.contains("\"tur\":\"KACIRILDI\""));
    }

    // ---------- REST API ----------

    @Test
    void apiGirisYapilmadan401Doner() throws Exception {
        mvc.perform(get("/api/alarm-kayit/aktif")).andExpect(status().isUnauthorized());
    }

    @Test
    void aktifAlarmYoksa204VarsaJsonDoner() throws Exception {
        mvc.perform(get("/api/alarm-kayit/aktif").with(giris(ALI))).andExpect(status().isNoContent());

        Alarm a = alarm(ALI, LocalTime.of(3, 17), "MATEMATIK", Set.of());
        AlarmKaydi kayit = alarmCalmaServis.alarmiCaldir(a, LocalDateTime.now());

        mvc.perform(get("/api/alarm-kayit/aktif").with(giris(ALI)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.kayitId").value(kayit.getId()))
                .andExpect(jsonPath("$.durum").value("CALIYOR"))
                .andExpect(jsonPath("$.oyunKodu").value("MATEMATIK"))
                .andExpect(jsonPath("$.zorluk").value("ZOR"))
                .andExpect(jsonPath("$.kalanErtelemeHakki").value(3))
                .andExpect(jsonPath("$.sifre").doesNotExist());
        // Ayse'nin calan alarmi yok
        mvc.perform(get("/api/alarm-kayit/aktif").with(giris(AYSE))).andExpect(status().isNoContent());
    }

    @Test
    void apiErteleVeSusturCsrfVeSahiplikKontrollu() throws Exception {
        Alarm a = alarm(ALI, LocalTime.of(3, 17), null, Set.of());
        AlarmKaydi kayit = alarmCalmaServis.alarmiCaldir(a, LocalDateTime.now());
        String adres = "/api/alarm-kayit/" + kayit.getId();

        mvc.perform(post(adres + "/ertele").with(giris(ALI))).andExpect(status().isForbidden()); // CSRF yok
        mvc.perform(post(adres + "/ertele").with(csrf()).with(giris(AYSE)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.hata").value("Alarm kaydı bulunamadı"));

        mvc.perform(post(adres + "/ertele").with(csrf()).with(giris(ALI)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.durum").value("ERTELENDI"))
                .andExpect(jsonPath("$.kalanErtelemeHakki").value(2));
        // Ertelenmis alarm tekrar ertelenemez
        mvc.perform(post(adres + "/ertele").with(csrf()).with(giris(ALI)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.hata").value(containsString("çalmakta olan")));

        mvc.perform(post(adres + "/sustur").with(csrf()).with(giris(ALI)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.durum").value("SUSTURULDU"));
        verify(bildirimSoketi).gonder(eq(ALI), org.mockito.ArgumentMatchers.contains("\"tur\":\"SUSTURULDU\""));
    }

    @Test
    void apiOyunSonucuKaybedilinceCalarKazanilincaSusar() throws Exception {
        Alarm a = alarm(ALI, LocalTime.of(3, 17), "MATEMATIK", Set.of());
        AlarmKaydi kayit = alarmCalmaServis.alarmiCaldir(a, LocalDateTime.now());
        String adres = "/api/alarm-kayit/" + kayit.getId() + "/oyun-sonucu";
        clearInvocations(bildirimSoketi);

        mvc.perform(post(adres).with(csrf()).with(giris(ALI))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"oyunKodu\":\"MATEMATIK\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.hata").value(containsString("Geçersiz istek")));
        mvc.perform(post(adres).with(csrf()).with(giris(ALI))
                        .contentType(MediaType.APPLICATION_JSON).content("bozuk json"))
                .andExpect(status().isBadRequest());

        mvc.perform(post(adres).with(csrf()).with(giris(ALI)).contentType(MediaType.APPLICATION_JSON)
                        .content(sonucJson(false)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.durum").value("CALIYOR"));
        verify(bildirimSoketi, never()).gonder(anyString(), anyString());

        mvc.perform(post(adres).with(csrf()).with(giris(ALI)).contentType(MediaType.APPLICATION_JSON)
                        .content(sonucJson(true)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.durum").value("SUSTURULDU"));
        verify(bildirimSoketi).gonder(eq(ALI), org.mockito.ArgumentMatchers.contains("\"tur\":\"SUSTURULDU\""));
    }

    // ---------- Calan alarm sayfasi ----------

    @Test
    void calanAlarmSayfasiSadeceCalarkenVeSahibineAcilir() throws Exception {
        Alarm a = alarm(ALI, LocalTime.of(3, 17), "MATEMATIK", Set.of());
        AlarmKaydi kayit = alarmCalmaServis.alarmiCaldir(a, LocalDateTime.now());

        mvc.perform(get("/alarm/calan/{id}", kayit.getId()).with(giris(ALI)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("data-kayit=")))
                .andExpect(content().string(containsString("Matematik oyununu başlat")))
                .andExpect(content().string(containsString("5 dk ertele (3 hak)")))
                .andExpect(content().string(containsString("name=\"_csrf\"")));
        mvc.perform(get("/alarm/calan/{id}", kayit.getId()).with(giris(AYSE)))
                .andExpect(status().isNotFound());

        alarmCalmaServis.ertele(ALI, kayit.getId(), LocalDateTime.now());
        mvc.perform(get("/alarm/calan/{id}", kayit.getId()).with(giris(ALI)))
                .andExpect(redirectedUrl("/"));
    }

    // ---------- yardimci metodlar ----------

    private UserRequestPostProcessor giris(String email) {
        return user(email).roles("USER");
    }

    private KayitIstek kayit(String kullaniciAdi, String email) {
        KayitIstek k = new KayitIstek();
        k.setKullaniciAdi(kullaniciAdi);
        k.setAd("Test");
        k.setSoyad("Kullanici");
        k.setEmail(email);
        k.setSifre("gizli123");
        return k;
    }

    private Alarm alarm(String email, LocalTime saat, String oyunKodu, Set<DayOfWeek> gunler) {
        AlarmIstek a = new AlarmIstek();
        a.setSaat(saat);
        a.setEtiket("Test alarmı");
        a.setTekrarGunleri(gunler);
        a.setAlarmSesiId(alarmSesiRepository.findByAd("Klasik Zil").getId());
        a.setMiniOyunId(oyunKodu == null ? null : miniOyunRepository.findByKod(oyunKodu).getId());
        a.setZorluk(Zorluk.ZOR);
        return alarmServis.alarmOlustur(email, a);
    }

    private String sonucJson(boolean basarili) {
        return "{\"oyunKodu\":\"MATEMATIK\",\"zorluk\":\"KOLAY\",\"basarili\":" + basarili
                + ",\"sureSaniye\":25,\"denemeSayisi\":1}";
    }
}
