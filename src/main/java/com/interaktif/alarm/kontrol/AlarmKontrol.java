package com.interaktif.alarm.kontrol;

import com.interaktif.alarm.dto.AlarmIstek;
import com.interaktif.alarm.hata.IsKuraliException;
import com.interaktif.alarm.model.Alarm;
import com.interaktif.alarm.servis.AlarmServis;
import com.interaktif.alarm.servis.OyunServis;
import jakarta.validation.Valid;
import java.security.Principal;
import java.time.LocalTime;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Alarm kurma / duzenleme / silme sayfalari. Tum adresler giris gerektirir (GuvenlikAyar).
 * Kullanici bilgisi Spring Security'deki Principal nesnesinden alinir; principal.getName() email'dir.
 */
@Controller
@RequestMapping("/alarm")
public class AlarmKontrol {

    private final AlarmServis alarmServis;
    private final OyunServis oyunServis;

    public AlarmKontrol(AlarmServis alarmServis, OyunServis oyunServis) {
        this.alarmServis = alarmServis;
        this.oyunServis = oyunServis;
    }

    @GetMapping("/yeni")
    public String yeniAlarmFormu(Model model) {
        AlarmIstek istek = new AlarmIstek();
        // Bos "--:--" yerine makul bir varsayilan saat ve ilk ses secili gelir
        istek.setSaat(LocalTime.of(7, 0));
        alarmServis.tumSesler().stream().findFirst().ifPresent(s -> istek.setAlarmSesiId(s.getId()));
        model.addAttribute("alarmIstek", istek);
        return formuHazirla(model, null);
    }

    @PostMapping("/yeni")
    public String alarmOlustur(@Valid @ModelAttribute("alarmIstek") AlarmIstek alarmIstek, BindingResult sonuc,
                               Model model, Principal principal, RedirectAttributes yonlendirme) {
        if (sonuc.hasErrors()) {
            return formuHazirla(model, null);
        }
        try {
            alarmServis.alarmOlustur(principal.getName(), alarmIstek);
        } catch (IsKuraliException e) {
            model.addAttribute("hataMesaji", e.getMessage());
            return formuHazirla(model, null);
        }
        yonlendirme.addFlashAttribute("bilgiMesaji", "Alarm kuruldu");
        return "redirect:/";
    }

    @GetMapping("/{id}/duzenle")
    public String duzenlemeFormu(@PathVariable Integer id, Model model, Principal principal) {
        Alarm alarm = alarmServis.alarmGetir(principal.getName(), id);
        model.addAttribute("alarmIstek", AlarmIstek.alarmdan(alarm));
        return formuHazirla(model, id);
    }

    @PostMapping("/{id}/duzenle")
    public String alarmGuncelle(@PathVariable Integer id,
                                @Valid @ModelAttribute("alarmIstek") AlarmIstek alarmIstek, BindingResult sonuc,
                                Model model, Principal principal, RedirectAttributes yonlendirme) {
        if (sonuc.hasErrors()) {
            return formuHazirla(model, id);
        }
        try {
            alarmServis.alarmGuncelle(principal.getName(), id, alarmIstek);
        } catch (IsKuraliException e) {
            model.addAttribute("hataMesaji", e.getMessage());
            return formuHazirla(model, id);
        }
        yonlendirme.addFlashAttribute("bilgiMesaji", "Alarm güncellendi");
        return "redirect:/";
    }

    @PostMapping("/{id}/sil")
    public String alarmSil(@PathVariable Integer id, Principal principal, RedirectAttributes yonlendirme) {
        alarmServis.alarmSil(principal.getName(), id);
        yonlendirme.addFlashAttribute("bilgiMesaji", "Alarm silindi");
        return "redirect:/";
    }

    @PostMapping("/{id}/aktiflik")
    public String aktiflikDegistir(@PathVariable Integer id, Principal principal) {
        alarmServis.aktiflikDegistir(principal.getName(), id);
        return "redirect:/";
    }

    // Yeni ve duzenleme formlari ayni sablonu kullanir; secim listeleri modele eklenir.
    private String formuHazirla(Model model, Integer alarmId) {
        model.addAttribute("alarmId", alarmId);
        model.addAttribute("sesler", alarmServis.tumSesler());
        model.addAttribute("oyunlar", oyunServis.aktifOyunlar());
        return "alarm_form";
    }
}
