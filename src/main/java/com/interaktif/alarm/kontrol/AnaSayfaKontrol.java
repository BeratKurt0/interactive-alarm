package com.interaktif.alarm.kontrol;

import com.interaktif.alarm.model.Alarm;
import com.interaktif.alarm.servis.AlarmServis;
import com.interaktif.alarm.servis.TercihServis;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * localhost:8080/ adresine gelen HTTP GET istegini yakalar.
 * "/" adresi GuvenlikAyar'da herkese acik oldugu icin giris yapmamis kullanici tanitim
 * sayfasini, giris yapmis kullanici kendi alarm listesini gorur.
 */
@Controller
public class AnaSayfaKontrol {

    private final AlarmServis alarmServis;
    private final TercihServis tercihServis;

    public AnaSayfaKontrol(AlarmServis alarmServis, TercihServis tercihServis) {
        this.alarmServis = alarmServis;
        this.tercihServis = tercihServis;
    }

    @GetMapping("/")
    public String anasayfa(Model model, Principal principal) {
        // Giris yapilmamissa principal null gelir
        if (principal == null) {
            return "tanitim";
        }
        String email = principal.getName();
        LocalDateTime simdi = LocalDateTime.now();

        List<Alarm> alarmlar = alarmServis.kullanicininAlarmlari(email);
        Map<Integer, String> kalanSureler = new HashMap<>();
        LocalDateTime enYakin = null;
        for (Alarm alarm : alarmlar) {
            LocalDateTime sonraki = alarmServis.birSonrakiCalma(alarm, simdi);
            kalanSureler.put(alarm.getId(), Gorunum.kalanSureMetni(simdi, sonraki));
            if (sonraki != null && (enYakin == null || sonraki.isBefore(enYakin))) {
                enYakin = sonraki;
            }
        }

        model.addAttribute("selamlama", tercihServis.selamlama(email, simdi.toLocalTime()));
        model.addAttribute("alarmlar", alarmlar);
        model.addAttribute("kalanSureler", kalanSureler);
        model.addAttribute("enYakinMetin", enYakin == null ? null : Gorunum.kalanSureMetni(simdi, enYakin));
        return "anasayfa";
    }
}
