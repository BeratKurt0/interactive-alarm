package com.interaktif.alarm.servis;

import com.interaktif.alarm.dto.TercihIstek;
import com.interaktif.alarm.hata.IsKuraliException;
import com.interaktif.alarm.model.HitapSekli;
import com.interaktif.alarm.model.Kullanici;
import com.interaktif.alarm.model.KullaniciTercih;
import com.interaktif.alarm.repository.KullaniciTercihRepository;
import java.time.LocalTime;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Kisisellestirme: tema rengi, tema deseni, hitap sekli.
 */
@Service
public class TercihServis {

    private final KullaniciTercihRepository kullaniciTercihRepository;
    private final KullaniciServis kullaniciServis;

    public TercihServis(KullaniciTercihRepository kullaniciTercihRepository, KullaniciServis kullaniciServis) {
        this.kullaniciTercihRepository = kullaniciTercihRepository;
        this.kullaniciServis = kullaniciServis;
    }

    /**
     * Kullanicinin tercihlerini getirir; herhangi bir nedenle kaydi yoksa varsayilanlarla olusturur.
     */
    @Transactional
    public KullaniciTercih tercihGetir(String email) {
        Kullanici kullanici = kullaniciServis.kullaniciGetir(email);
        KullaniciTercih tercih = kullaniciTercihRepository.findByKullanici(kullanici);
        if (tercih == null) {
            tercih = new KullaniciTercih();
            tercih.setKullanici(kullanici);
            tercih = kullaniciTercihRepository.save(tercih);
        }
        return tercih;
    }

    @Transactional
    public KullaniciTercih tercihGuncelle(String email, TercihIstek istek) {
        String ozelHitap = istek.getOzelHitap() == null ? null : istek.getOzelHitap().trim();
        if (istek.getHitapSekli() == HitapSekli.OZEL && (ozelHitap == null || ozelHitap.isEmpty())) {
            throw new IsKuraliException("Özel hitap seçildiğinde hitap ifadesi boş bırakılamaz");
        }

        KullaniciTercih tercih = tercihGetir(email);
        tercih.setTemaRengi(istek.getTemaRengi().toUpperCase(Locale.ROOT));
        tercih.setTemaDeseni(istek.getTemaDeseni());
        tercih.setHitapSekli(istek.getHitapSekli());
        tercih.setOzelHitap(istek.getHitapSekli() == HitapSekli.OZEL ? ozelHitap : null);
        tercih.setKaranlikMod(Boolean.TRUE.equals(istek.getKaranlikMod()));
        tercih.setSaatFormati24(!Boolean.FALSE.equals(istek.getSaatFormati24()));
        return kullaniciTercihRepository.save(tercih);
    }

    /**
     * Kullaniciya nasil seslenilecegini tercihine gore uretir.
     */
    public String hitapMetni(KullaniciTercih tercih) {
        Kullanici k = tercih.getKullanici();
        return switch (tercih.getHitapSekli()) {
            case ISIM -> k.getAd();
            case RESMI -> "Sayın " + k.getAd() + " " + k.getSoyad();
            case SAMIMI -> "Dostum";
            case OZEL -> tercih.getOzelHitap();
        };
    }

    /**
     * Gunun saatine gore selamlama: "Günaydın, Ayşe!" gibi.
     */
    public String selamlama(String email, LocalTime saat) {
        String hitap = hitapMetni(tercihGetir(email));
        int s = saat.getHour();
        String selam;
        if (s >= 5 && s < 12) {
            selam = "Günaydın";
        } else if (s >= 12 && s < 18) {
            selam = "İyi günler";
        } else if (s >= 18 && s < 22) {
            selam = "İyi akşamlar";
        } else {
            selam = "İyi geceler";
        }
        return selam + ", " + hitap + "!";
    }
}
