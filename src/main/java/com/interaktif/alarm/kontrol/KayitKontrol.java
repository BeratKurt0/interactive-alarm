package com.interaktif.alarm.kontrol;

import com.interaktif.alarm.dto.KayitIstek;
import com.interaktif.alarm.hata.IsKuraliException;
import com.interaktif.alarm.servis.KullaniciServis;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Kayit ve giris sayfalari.
 * Not: POST /giris istegini yakalayan bir Controller yoktur; o istegi Spring Security
 * (GuvenlikAyar -> formLogin) kendisi yakalar.
 */
@Controller
public class KayitKontrol {

    private final KullaniciServis kullaniciServis;

    public KayitKontrol(KullaniciServis kullaniciServis) {
        this.kullaniciServis = kullaniciServis;
    }

    @GetMapping("/giris")
    public String girisSayfasi(Principal principal) {
        return principal != null ? "redirect:/" : "giris";
    }

    @GetMapping("/kayit")
    public String kayitSayfasi(Model model, Principal principal) {
        if (principal != null) {
            return "redirect:/";
        }
        model.addAttribute("kayitIstek", new KayitIstek());
        return "kayit";
    }

    /**
     * Formdaki bilgiler @ModelAttribute ile KayitIstek nesnesine aktarilir, @Valid ile
     * DTO'daki kurallara gore dogrulanir. Hata varsa form tekrar gosterilir.
     */
    @PostMapping("/kayit")
    public String kaydet(@Valid @ModelAttribute("kayitIstek") KayitIstek kayitIstek,
                         BindingResult sonuc, Model model) {
        if (sonuc.hasErrors()) {
            return "kayit";
        }
        try {
            kullaniciServis.kayitOl(kayitIstek);
        } catch (IsKuraliException e) {
            model.addAttribute("hataMesaji", e.getMessage());
            return "kayit";
        }
        return "redirect:/giris?kayit";
    }
}
