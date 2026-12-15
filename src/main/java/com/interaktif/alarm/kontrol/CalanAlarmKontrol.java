package com.interaktif.alarm.kontrol;

import com.interaktif.alarm.dto.AlarmKaydiYanit;
import com.interaktif.alarm.model.AlarmDurumu;
import com.interaktif.alarm.model.AlarmKaydi;
import com.interaktif.alarm.servis.AlarmCalmaServis;
import com.interaktif.alarm.servis.TercihServis;
import java.security.Principal;
import java.time.LocalTime;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import tools.jackson.databind.json.JsonMapper;

/**
 * Alarm caldiginda tarayicinin yonlendirildigi tam ekran sayfa.
 * Sayfa acildiktan sonra erteleme / susturma / oyun sonucu islemleri REST API ile yapilir.
 */
@Controller
public class CalanAlarmKontrol {

    private final AlarmCalmaServis alarmCalmaServis;
    private final TercihServis tercihServis;
    private final JsonMapper jsonMapper;

    public CalanAlarmKontrol(AlarmCalmaServis alarmCalmaServis, TercihServis tercihServis, JsonMapper jsonMapper) {
        this.alarmCalmaServis = alarmCalmaServis;
        this.tercihServis = tercihServis;
        this.jsonMapper = jsonMapper;
    }

    @GetMapping("/alarm/calan/{kayitId}")
    public String calanAlarm(@PathVariable Integer kayitId, Model model, Principal principal) {
        AlarmKaydi kayit = alarmCalmaServis.kayitGetir(principal.getName(), kayitId);
        // Alarm bu arada susturulduysa / ertelendiyse / kacirildiysa ekran gosterilmez
        if (kayit.getDurum() != AlarmDurumu.CALIYOR) {
            return "redirect:/";
        }
        AlarmKaydiYanit yanit = AlarmKaydiYanit.kayittan(kayit);
        model.addAttribute("kayit", yanit);
        // JavaScript'in okuyacagi veri; HTML ozelliginde (data-kayit) guvenli bicimde kacirilarak yazilir
        model.addAttribute("kayitJson", jsonMapper.writeValueAsString(yanit));
        model.addAttribute("selamlama", tercihServis.selamlama(principal.getName(), LocalTime.now()));
        return "calan_alarm";
    }
}
