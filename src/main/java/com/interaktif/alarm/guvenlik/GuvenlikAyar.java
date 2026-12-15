package com.interaktif.alarm.guvenlik;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.AnyRequestMatcher;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

/**
 * Guvenlik (Security) katmani ayarlari.
 *
 * Gelen her HTTP istegi Spring MVC'ye (Controller katmanina) ulasmadan once
 * SecurityFilterChain'den gecer. Burada hangi adrese kimin girebilecegi belirlenir.
 */
@Configuration
public class GuvenlikAyar {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(yetki -> yetki
                // login gerektirmeden girilebilen sayfalar ve statik dosyalar
                .requestMatchers("/", "/giris", "/kayit", "/hata", "/error",
                        "/css/**", "/js/**", "/sesler/**", "/images/**", "/favicon.ico",
                        "/actuator/health").permitAll()
                // sadece ADMIN rolune sahip kullanicilar
                .requestMatchers("/admin/**").hasRole("ADMIN")
                // geri kalan tum sayfalar icin giris yapmis olmak yeterli
                .anyRequest().authenticated())
            .formLogin(form -> form
                // kendi giris sayfamiz; POST /giris istegini Spring Security kendisi yakalar
                .loginPage("/giris")
                .usernameParameter("email")
                .passwordParameter("sifre")
                .defaultSuccessUrl("/", false)
                .failureUrl("/giris?hata")
                .permitAll())
            .logout(cikis -> cikis
                .logoutUrl("/cikis")
                .logoutSuccessUrl("/giris?cikis")
                .permitAll())
            // REST API'ye giris yapmadan gelen istek giris sayfasina yonlendirilmez, 401 doner
            // (JavaScript / mobil uygulama HTML giris sayfasini isleyemez).
            // Diger tum korumali adresler giris sayfasina yonlendirir. Ikisi acikca ayrilir; aksi halde
            // Accept basligi olmayan sayfa istekleri de 401 alirdi.
            .exceptionHandling(hata -> hata
                .defaultAuthenticationEntryPointFor(
                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                        PathPatternRequestMatcher.withDefaults().matcher("/api/**"))
                .defaultAuthenticationEntryPointFor(
                        new LoginUrlAuthenticationEntryPoint("/giris"),
                        AnyRequestMatcher.INSTANCE));
        return http.build();
    }

    // Kayit olurken sifre BCrypt ile sifrelenir; giriste kullanicinin yazdigi sifre
    // ayni bean ile veritabanindaki sifrelenmis hali ile karsilastirilir.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
