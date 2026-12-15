package com.interaktif.alarm.kontrol;

import com.interaktif.alarm.dto.TercihIstek;
import com.interaktif.alarm.hata.IsKuraliException;
import com.interaktif.alarm.servis.KullaniciServis;
import com.interaktif.alarm.servis.TercihServis;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Kisisellestirme: tema rengi, tema deseni, hitap sekli, karanlik mod, saat bicimi.
 */
@Controller
public class AyarlarKontrol {

    private final TercihServis tercihServis;
    private final KullaniciServis kullaniciServis;

    public AyarlarKontrol(TercihServis tercihServis, KullaniciServis kullaniciServis) {
        this.tercihServis = tercihServis;
        this.kullaniciServis = kullaniciServis;
    }

    @GetMapping("/ayarlar")
    public String ayarlarSayfasi(Model model, Principal principal) {
        model.addAttribute("tercihIstek", TercihIstek.tercihten(tercihServis.tercihGetir(principal.getName())));
        return ayarlariHazirla(model, principal);
    }

    @PostMapping("/ayarlar")
    public String ayarlariKaydet(@Valid @ModelAttribute("tercihIstek") TercihIstek tercihIstek, BindingResult sonuc,
                                 Model model, Principal principal, RedirectAttributes yonlendirme) {
        if (sonuc.hasErrors()) {
            return ayarlariHazirla(model, principal);
        }
        try {
            tercihServis.tercihGuncelle(principal.getName(), tercihIstek);
        } catch (IsKuraliException e) {
            model.addAttribute("hataMesaji", e.getMessage());
            return ayarlariHazirla(model, principal);
        }
        yonlendirme.addFlashAttribute("bilgiMesaji", "Ayarlar kaydedildi");
        return "redirect:/ayarlar";
    }

    private String ayarlariHazirla(Model model, Principal principal) {
        model.addAttribute("kullanici", kullaniciServis.kullaniciGetir(principal.getName()));
        return "ayarlar";
    }
}
