package com.interaktif.alarm.kontrol;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.interaktif.alarm.dto.KayitIstek;
import com.interaktif.alarm.model.MiniOyun;
import com.interaktif.alarm.model.Zorluk;
import com.interaktif.alarm.repository.MiniOyunRepository;
import com.interaktif.alarm.servis.KullaniciServis;
import com.interaktif.alarm.servis.OyunServis;
import java.util.Locale;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.UserRequestPostProcessor;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Mini oyunlar: antrenman sayfasi, antrenman API'si ve oyun dosyalarinin katalogla uyumu.
 */
@SpringBootTest(properties = "uygulama.zamanlayici.aktif=false")
@AutoConfigureMockMvc
@Transactional
class OyunTests {

    private static final String ALI = "test_ali@ornek.com";

    @Autowired private MockMvc mvc;
    @Autowired private KullaniciServis kullaniciServis;
    @Autowired private MiniOyunRepository miniOyunRepository;

    @BeforeEach
    void hazirla() {
        KayitIstek k = new KayitIstek();
        k.setKullaniciAdi("test_ali");
        k.setAd("Ali");
        k.setSoyad("Yilmaz");
        k.setEmail(ALI);
        k.setSifre("gizli123");
        kullaniciServis.kayitOl(k);
    }

    @Test
    void katalogdakiHerOyununJsDosyasiVarVeArayuzuKaydediyor() throws Exception {
        for (MiniOyun oyun : miniOyunRepository.findByAktifTrueOrderByAdAsc()) {
            String dosya = "/js/oyunlar/" + oyun.getKod().toLowerCase(Locale.ROOT).replace('_', '-') + ".js";
            mvc.perform(get(dosya))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("window.MiniOyunlar." + oyun.getKod() + " =")));
        }
        mvc.perform(get("/js/oyun-cercevesi.js")).andExpect(status().isOk());
    }

    @Test
    void oyunListesiAntrenmanSayfalarinaBaglanir() throws Exception {
        mvc.perform(get("/oyunlar").with(giris()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/oyunlar/TEPKI_HIZI\"")))
                .andExpect(content().string(containsString("Antrenman yap")));
    }

    @Test
    void antrenmanSayfasiAcilirOlmayanOyun404() throws Exception {
        mvc.perform(get("/oyunlar/RENK_TUZAGI").with(giris()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("data-oyun-kodu=\"RENK_TUZAGI\"")))
                .andExpect(content().string(containsString("Renk Tuzağı")))
                .andExpect(content().string(containsString("/js/antrenman.js")));

        mvc.perform(get("/oyunlar/YOK_BOYLE").with(giris())).andExpect(status().isNotFound());

        miniOyunRepository.findByKod("TEPKI_HIZI").setAktif(false);
        mvc.perform(get("/oyunlar/TEPKI_HIZI").with(giris())).andExpect(status().isNotFound());
    }

    @Test
    void antrenmanApiPuaniSunucudaHesaplar() throws Exception {
        mvc.perform(post("/api/oyunlar/antrenman").with(csrf()).with(giris())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"oyunKodu\":\"SAYI_SIRALAMA\",\"zorluk\":\"ZOR\",\"basarili\":true,"
                                + "\"sureSaniye\":20,\"denemeSayisi\":2,\"puan\":99999}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.oyunAdi").value("Sayı Sıralama"))
                .andExpect(jsonPath("$.puan").value(OyunServis.puanHesapla(Zorluk.ZOR, true, 20, 2)));
    }

    @Test
    void antrenmanApiGuvenlikVeDogrulama() throws Exception {
        String govde = "{\"oyunKodu\":\"MATEMATIK\",\"zorluk\":\"KOLAY\",\"basarili\":true,\"sureSaniye\":5,\"denemeSayisi\":1}";
        mvc.perform(post("/api/oyunlar/antrenman").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(govde))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/oyunlar/antrenman").with(giris())
                        .contentType(MediaType.APPLICATION_JSON).content(govde))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/oyunlar/antrenman").with(csrf()).with(giris())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"oyunKodu\":\"MATEMATIK\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/oyunlar/antrenman").with(csrf()).with(giris())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(govde.replace("MATEMATIK", "YOK_BOYLE")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.hata").value(containsString("Mini oyun bulunamadı")));
    }

    private UserRequestPostProcessor giris() {
        return user(ALI).roles("USER");
    }
}
