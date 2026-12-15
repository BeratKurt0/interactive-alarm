package com.interaktif.alarm.hata;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Hata Yonetimi katmani.
 * Controller'larda yakalanmayan exception'lar buraya duser ve kullaniciya
 * Turkce bir hata sayfasi gosterilir (Spring'in varsayilan beyaz hata sayfasi yerine).
 */
@ControllerAdvice(basePackages = "com.interaktif.alarm.kontrol")
public class GenelHataYonetici {

    @ExceptionHandler(KayitBulunamadiException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String bulunamadi(KayitBulunamadiException e, Model model) {
        model.addAttribute("baslik", "Bulunamadı");
        model.addAttribute("mesaj", e.getMessage());
        return "hata";
    }

    @ExceptionHandler(IsKuraliException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String isKurali(IsKuraliException e, Model model) {
        model.addAttribute("baslik", "İşlem yapılamadı");
        model.addAttribute("mesaj", e.getMessage());
        return "hata";
    }
}
