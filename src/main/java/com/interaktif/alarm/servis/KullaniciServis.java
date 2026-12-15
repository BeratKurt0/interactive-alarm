package com.interaktif.alarm.servis;

import com.interaktif.alarm.dto.KayitIstek;
import com.interaktif.alarm.hata.IsKuraliException;
import com.interaktif.alarm.hata.KayitBulunamadiException;
import com.interaktif.alarm.model.Kullanici;
import com.interaktif.alarm.model.KullaniciTercih;
import com.interaktif.alarm.repository.KullaniciRepository;
import com.interaktif.alarm.repository.KullaniciTercihRepository;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class KullaniciServis {

    private final KullaniciRepository kullaniciRepository;
    private final KullaniciTercihRepository kullaniciTercihRepository;
    private final PasswordEncoder passwordEncoder;

    public KullaniciServis(KullaniciRepository kullaniciRepository,
                           KullaniciTercihRepository kullaniciTercihRepository,
                           PasswordEncoder passwordEncoder) {
        this.kullaniciRepository = kullaniciRepository;
        this.kullaniciTercihRepository = kullaniciTercihRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Yeni kullanici kaydi.
     * Iki tabloya (kullanici + kullanici_tercih) kayit yapildigi icin @Transactional:
     * tercih kaydi basarisiz olursa kullanici kaydi da geri alinir.
     */
    @Transactional
    public Kullanici kayitOl(KayitIstek istek) {
        String email = emailDuzenle(istek.getEmail());
        String kullaniciAdi = istek.getKullaniciAdi().trim();

        if (kullaniciRepository.existsByEmail(email)) {
            throw new IsKuraliException("Bu email ile kayıtlı bir hesap zaten var");
        }
        if (kullaniciRepository.existsByKullaniciAdi(kullaniciAdi)) {
            throw new IsKuraliException("Bu kullanıcı adı alınmış");
        }

        Kullanici kullanici = new Kullanici();
        kullanici.setKullaniciAdi(kullaniciAdi);
        kullanici.setAd(istek.getAd().trim());
        kullanici.setSoyad(istek.getSoyad().trim());
        kullanici.setEmail(email);
        // Sifre veritabanina acik haliyle degil, BCrypt ile sifrelenmis haliyle yazilir.
        kullanici.setSifre(passwordEncoder.encode(istek.getSifre()));
        kullanici = kullaniciRepository.save(kullanici);

        // Her kullanicinin varsayilan tercihlerle bir tercih kaydi olur.
        KullaniciTercih tercih = new KullaniciTercih();
        tercih.setKullanici(kullanici);
        kullaniciTercihRepository.save(tercih);

        return kullanici;
    }

    /**
     * Giris yapmis kullanicinin email'ine gore kaydini getirir.
     * findByEmail kayit bulamazsa null dondugu icin kontrol edip exception firlatiyoruz.
     */
    public Kullanici kullaniciGetir(String email) {
        Kullanici kullanici = kullaniciRepository.findByEmail(emailDuzenle(email));
        if (kullanici == null) {
            throw new KayitBulunamadiException("Kullanıcı bulunamadı: " + email);
        }
        return kullanici;
    }

    /**
     * Email bosluklardan temizlenip kucuk harfe cevrilir.
     * Locale.ROOT onemli: bilgisayarin dili Turkce oldugunda "ALI".toLowerCase() sonucu "alı" olur
     * (buyuk I -> noktasiz ı) ve ayni email farkli bir kayit gibi gorunur.
     */
    public static String emailDuzenle(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}
