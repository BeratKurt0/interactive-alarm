package com.interaktif.alarm.guvenlik;

import com.interaktif.alarm.model.Kullanici;
import com.interaktif.alarm.repository.KullaniciRepository;
import com.interaktif.alarm.servis.KullaniciServis;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * UserDetailsService arayuzunu implement ettigi icin Spring Security kullanici bilgilerini
 * bu sinif uzerinden alir. Bu sinif yalnizca Spring Security tarafindan kullanilir.
 *
 * Giris akisi: POST /giris -> SecurityFilterChain -> AuthenticationManager
 *   -> loadUserByUsername(email) -> KullaniciRepository.findByEmail -> MySQL
 *   -> UserDetails -> PasswordEncoder sifreleri karsilastirir.
 */
@Service
public class KullaniciDetayServis implements UserDetailsService {

    private final KullaniciRepository kullaniciRepository;

    public KullaniciDetayServis(KullaniciRepository kullaniciRepository) {
        this.kullaniciRepository = kullaniciRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Kullanici kullanici = kullaniciRepository.findByEmail(KullaniciServis.emailDuzenle(email));
        if (kullanici == null) {
            throw new UsernameNotFoundException("Kullanıcı bulunamadı: " + email);
        }
        // Kullanici adi olarak email kullanilir; Controller katmaninda principal.getName() email'i verir.
        return User.withUsername(kullanici.getEmail())
                .password(kullanici.getSifre())
                .authorities(kullanici.getRol())
                .build();
    }
}
