package com.interaktif.alarm.kontrol;

import com.interaktif.alarm.model.KullaniciTercih;
import com.interaktif.alarm.servis.TercihServis;
import java.security.Principal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Tum sayfalara ortak veri ekler: giris yapmis kullanicinin tema tercihleri.
 * Boylece her Controller'da ayri ayri tema bilgisi eklemek gerekmez; sablon
 * ${tema} uzerinden rengi, deseni ve karanlik modu uygular.
 */
@ControllerAdvice(basePackages = "com.interaktif.alarm.kontrol")
public class OrtakModelKontrol {

    private final TercihServis tercihServis;

    public OrtakModelKontrol(TercihServis tercihServis) {
        this.tercihServis = tercihServis;
    }

    @ModelAttribute("tema")
    public KullaniciTercih tema(Principal principal) {
        return principal == null ? null : tercihServis.tercihGetir(principal.getName());
    }
}
