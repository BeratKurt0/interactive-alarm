package com.interaktif.alarm.kontrol;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.interaktif.alarm.dto.AlarmIstek;
import com.interaktif.alarm.dto.KayitIstek;
import com.interaktif.alarm.model.Alarm;
import com.interaktif.alarm.model.HitapSekli;
import com.interaktif.alarm.model.TemaDeseni;
import com.interaktif.alarm.repository.AlarmSesiRepository;
import com.interaktif.alarm.repository.KullaniciRepository;
import com.interaktif.alarm.servis.AlarmServis;
import com.interaktif.alarm.servis.KullaniciServis;
import com.interaktif.alarm.servis.TercihServis;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.UserRequestPostProcessor;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Kontrol + Guvenlik katmani testleri.
 * MockMvc ile gercek HTTP istegi gibi istek gonderilir: istek once Security'den, sonra
 * DispatcherServlet ve Controller'dan gecer, Thymeleaf sablonu gercekten islenir.
 */
@SpringBootTest(properties = "uygulama.zamanlayici.aktif=false")
@AutoConfigureMockMvc
@Transactional
class KontrolTests {

    private static final String ALI = "test_ali@ornek.com";
    private static final String AYSE = "test_ayse@ornek.com";

    @Autowired private MockMvc mvc;
    @Autowired private KullaniciServis kullaniciServis;
    @Autowired private KullaniciRepository kullaniciRepository;
    @Autowired private AlarmServis alarmServis;
    @Autowired private TercihServis tercihServis;
    @Autowired private AlarmSesiRepository alarmSesiRepository;

    @BeforeEach
    void hazirla() {
        kullaniciServis.kayitOl(kayit("test_ali", "Ali", ALI));
        kullaniciServis.kayitOl(kayit("test_ayse", "Ayse", AYSE));
    }

    // ---------- Giris yapmamis kullanici ----------

    @Test
    void anasayfaHerkeseAcikVeTanitimGosterir() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("tanitim"))
                .andExpect(content().string(containsString("Hemen kayıt ol")));
        mvc.perform(get("/css/stil.css")).andExpect(status().isOk());
    }

    @Test
    void korumaliSayfalarGiriseYonlendirir() throws Exception {
        for (String adres : new String[] {"/alarm/yeni", "/ayarlar", "/oyunlar", "/istatistik"}) {
            mvc.perform(get(adres))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/giris"));
        }
    }

    // ---------- Kayit ve giris ----------

    @Test
    void kayitFormuKullaniciOlusturur() throws Exception {
        mvc.perform(get("/kayit")).andExpect(status().isOk()).andExpect(view().name("kayit"));

        mvc.perform(post("/kayit").with(csrf())
                        .param("ad", "Veli").param("soyad", "Demir").param("kullaniciAdi", "test_veli")
                        .param("email", "Test_Veli@Ornek.com").param("sifre", "gizli123"))
                .andExpect(redirectedUrl("/giris?kayit"));

        assertThat(kullaniciRepository.findByEmail("test_veli@ornek.com")).isNotNull();
    }

    @Test
    void kayitFormuHatalariGosterir() throws Exception {
        // Dogrulama hatalari (bos ad, kisa sifre, gecersiz email)
        mvc.perform(post("/kayit").with(csrf())
                        .param("ad", "").param("soyad", "Demir").param("kullaniciAdi", "test_veli")
                        .param("email", "gecersiz").param("sifre", "123"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ad boş olamaz")))
                .andExpect(content().string(containsString("Şifre 6-64 karakter olmalı")))
                .andExpect(content().string(containsString("Geçerli bir email girin")));

        // Is kurali hatasi (email zaten kayitli)
        mvc.perform(post("/kayit").with(csrf())
                        .param("ad", "Ali").param("soyad", "Yilmaz").param("kullaniciAdi", "test_baska")
                        .param("email", ALI).param("sifre", "gizli123"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Bu email ile kayıtlı bir hesap zaten var")));
    }

    @Test
    void csrfTokeniOlmayanFormReddedilir() throws Exception {
        mvc.perform(post("/kayit").param("ad", "X"))
                .andExpect(status().isForbidden());
    }

    @Test
    void girisDogruSifreyleBasariliYanlisSifreyleBasarisiz() throws Exception {
        mvc.perform(formLogin("/giris").userParameter("email").passwordParam("sifre")
                        .user("TEST_ALI@ornek.com").password("gizli123"))
                .andExpect(redirectedUrl("/"));

        mvc.perform(formLogin("/giris").userParameter("email").passwordParam("sifre")
                        .user(ALI).password("yanlis"))
                .andExpect(redirectedUrl("/giris?hata"));
    }

    @Test
    void cikisYapilir() throws Exception {
        mvc.perform(post("/cikis").with(csrf()).with(giris(ALI)))
                .andExpect(redirectedUrl("/giris?cikis"));
    }

    // ---------- Giris yapmis kullanici ----------

    @Test
    void anasayfaSelamlamaVeAlarmlariGosterir() throws Exception {
        mvc.perform(get("/").with(giris(ALI)))
                .andExpect(status().isOk())
                .andExpect(view().name("anasayfa"))
                .andExpect(content().string(containsString(", Ali!")))
                .andExpect(content().string(containsString("Henüz alarm kurmadın")));

        alarmServis.alarmOlustur(ALI, alarmIstek("Sabah sporu"));
        mvc.perform(get("/").with(giris(ALI)))
                .andExpect(content().string(containsString("Sabah sporu")))
                .andExpect(content().string(containsString("06:30")));
        // Ayse, Ali'ye ait alarmi kendi anasayfasinda gormez
        mvc.perform(get("/").with(giris(AYSE)))
                .andExpect(content().string(not(containsString("Sabah sporu"))));
    }

    @Test
    void alarmFormdanKurulurDuzenlenirSilinir() throws Exception {
        mvc.perform(get("/alarm/yeni").with(giris(ALI)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Matematik")))
                .andExpect(content().string(containsString("Klasik Zil")));

        String sesId = alarmSesiRepository.findByAd("Klasik Zil").getId().toString();
        mvc.perform(post("/alarm/yeni").with(csrf()).with(giris(ALI))
                        .param("saat", "06:15").param("etiket", "Okul")
                        .param("tekrarGunleri", "MONDAY", "WEDNESDAY")
                        .param("alarmSesiId", sesId).param("sesSeviyesi", "70").param("zorluk", "ZOR")
                        .param("ertelemeDakika", "10").param("maxErtelemeSayisi", "2")
                        // Tarayici, isaretlenmemis checkbox icin th:field'in ekledigi gizli alani gonderir
                        .param("_titresim", "on"))
                .andExpect(redirectedUrl("/"));

        Alarm alarm = alarmServis.kullanicininAlarmlari(ALI).get(0);
        assertThat(alarm.getSaat()).isEqualTo(LocalTime.of(6, 15));
        assertThat(alarm.getTekrarGunleri()).hasSize(2);
        assertThat(alarm.getMiniOyun()).isNull();
        assertThat(alarm.getTitresim()).isFalse(); // checkbox gonderilmedi

        mvc.perform(get("/alarm/{id}/duzenle", alarm.getId()).with(giris(ALI)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("value=\"06:15\"")))
                .andExpect(content().string(containsString("Alarmı sil")));

        mvc.perform(post("/alarm/{id}/aktiflik", alarm.getId()).with(csrf()).with(giris(ALI)))
                .andExpect(redirectedUrl("/"));
        assertThat(alarmServis.alarmGetir(ALI, alarm.getId()).getAktif()).isFalse();

        mvc.perform(post("/alarm/{id}/sil", alarm.getId()).with(csrf()).with(giris(ALI)))
                .andExpect(redirectedUrl("/"));
        assertThat(alarmServis.kullanicininAlarmlari(ALI)).isEmpty();
    }

    @Test
    void eksikAlarmFormuHataGosterir() throws Exception {
        mvc.perform(post("/alarm/yeni").with(csrf()).with(giris(ALI)).param("etiket", "Saatsiz"))
                .andExpect(status().isOk())
                .andExpect(view().name("alarm_form"))
                .andExpect(content().string(containsString("Alarm saati seçilmeli")))
                .andExpect(content().string(containsString("Alarm sesi seçilmeli")));
    }

    @Test
    void baskasininAlarminaErisilemez() throws Exception {
        Alarm alarm = alarmServis.alarmOlustur(ALI, alarmIstek("Gizli"));

        mvc.perform(get("/alarm/{id}/duzenle", alarm.getId()).with(giris(AYSE)))
                .andExpect(status().isNotFound())
                .andExpect(view().name("hata"))
                .andExpect(content().string(containsString("Alarm bulunamadı")));
        mvc.perform(post("/alarm/{id}/sil", alarm.getId()).with(csrf()).with(giris(AYSE)))
                .andExpect(status().isNotFound());
        assertThat(alarmServis.kullanicininAlarmlari(ALI)).hasSize(1);
    }

    @Test
    void ayarlarKaydedilirVeTemaSayfayaUygulanir() throws Exception {
        mvc.perform(get("/ayarlar").with(giris(ALI)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("test_ali@ornek.com")));

        mvc.perform(post("/ayarlar").with(csrf()).with(giris(ALI))
                        .param("temaRengi", "#e84393").param("temaDeseni", "YILDIZLI")
                        .param("hitapSekli", "OZEL").param("ozelHitap", "Kaptan")
                        .param("karanlikMod", "true").param("saatFormati24", "true"))
                .andExpect(redirectedUrl("/ayarlar"));

        assertThat(tercihServis.tercihGetir(ALI).getTemaDeseni()).isEqualTo(TemaDeseni.YILDIZLI);
        assertThat(tercihServis.tercihGetir(ALI).getHitapSekli()).isEqualTo(HitapSekli.OZEL);

        mvc.perform(get("/").with(giris(ALI)))
                .andExpect(content().string(containsString("--ana: #E84393")))
                .andExpect(content().string(containsString("\"YILDIZLI\"")))
                .andExpect(content().string(containsString(", Kaptan!")));
    }

    @Test
    void ozelHitapBosIseAyarlarHataGosterir() throws Exception {
        mvc.perform(post("/ayarlar").with(csrf()).with(giris(ALI))
                        .param("temaRengi", "#e84393").param("temaDeseni", "DUZ")
                        .param("hitapSekli", "OZEL").param("ozelHitap", "")
                        .param("saatFormati24", "true"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Özel hitap seçildiğinde")));
    }

    @Test
    void oyunlarVeIstatistikSayfalariAcilir() throws Exception {
        mvc.perform(get("/oyunlar").with(giris(ALI)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Hafıza Kartları")));
        mvc.perform(get("/istatistik").with(giris(ALI)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Son 7 gün")));
        mvc.perform(get("/istatistik").param("gun", "30").with(giris(ALI)))
                .andExpect(status().isOk());
    }

    @Test
    void adminSayfalariNormalKullaniciyaKapali() throws Exception {
        mvc.perform(get("/admin/oyunlar").with(giris(ALI)))
                .andExpect(status().isForbidden());
    }

    // ---------- yardimci metodlar ----------

    // Veritabaninda kayitli kullanici adina (email) giris yapilmis gibi istek gonderir.
    private UserRequestPostProcessor giris(String email) {
        return user(email).roles("USER");
    }

    private KayitIstek kayit(String kullaniciAdi, String ad, String email) {
        KayitIstek k = new KayitIstek();
        k.setKullaniciAdi(kullaniciAdi);
        k.setAd(ad);
        k.setSoyad("Yilmaz");
        k.setEmail(email);
        k.setSifre("gizli123");
        return k;
    }

    private AlarmIstek alarmIstek(String etiket) {
        AlarmIstek a = new AlarmIstek();
        a.setSaat(LocalTime.of(6, 30));
        a.setEtiket(etiket);
        a.setAlarmSesiId(alarmSesiRepository.findByAd("Klasik Zil").getId());
        return a;
    }
}
