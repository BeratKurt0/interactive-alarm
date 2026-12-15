package com.interaktif.alarm.kontrol;

import com.interaktif.alarm.hata.KayitBulunamadiException;
import com.interaktif.alarm.model.MiniOyun;
import com.interaktif.alarm.servis.IstatistikServis;
import com.interaktif.alarm.servis.OyunServis;
import java.security.Principal;
import java.time.LocalDateTime;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Mini oyun listesi ve istatistik sayfalari.
 * Oyunlarin kendisi frontend asamasinda JavaScript ile yazilacak.
 */
@Controller
public class OyunKontrol {

    private final OyunServis oyunServis;
    private final IstatistikServis istatistikServis;

    public OyunKontrol(OyunServis oyunServis, IstatistikServis istatistikServis) {
        this.oyunServis = oyunServis;
        this.istatistikServis = istatistikServis;
    }

    @GetMapping("/oyunlar")
    public String oyunlar(Model model) {
        model.addAttribute("oyunlar", oyunServis.aktifOyunlar());
        return "oyunlar";
    }

    /**
     * Antrenman: oyunu alarm beklemeden oyna. Oyun yoksa KayitBulunamadiException -> 404.
     */
    @GetMapping("/oyunlar/{kod}")
    public String oyunOyna(@PathVariable String kod, Model model) {
        MiniOyun oyun = oyunServis.oyunGetir(kod);
        if (!oyun.getAktif()) {
            throw new KayitBulunamadiException("Bu oyun şu anda kullanılamıyor");
        }
        model.addAttribute("oyun", oyun);
        return "oyun_oyna";
    }

    @GetMapping("/istatistik")
    public String istatistik(@RequestParam(defaultValue = "7") int gun, Model model, Principal principal) {
        // Yalnizca 7 ve 30 gunluk ozet sunulur; baska deger gelirse 7 kullanilir.
        int aralik = gun == 30 ? 30 : 7;
        model.addAttribute("gun", aralik);
        model.addAttribute("ozet", istatistikServis.ozet(principal.getName(), aralik, LocalDateTime.now()));
        return "istatistik";
    }
}
