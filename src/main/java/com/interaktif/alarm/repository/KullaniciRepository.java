package com.interaktif.alarm.repository;

import com.interaktif.alarm.model.Kullanici;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KullaniciRepository extends JpaRepository<Kullanici, Integer> {

    // Spring Security giris isleminde kullanici adi olarak email kullanilir.
    // JpaRepository icinde hazir olmadigi icin kendimiz tanimliyoruz; kayit yoksa null doner.
    Kullanici findByEmail(String email);

    Kullanici findByKullaniciAdi(String kullaniciAdi);

    // Kayit formunda ayni email / kullanici adinin daha once alinip alinmadigini kontrol eder.
    boolean existsByEmail(String email);

    boolean existsByKullaniciAdi(String kullaniciAdi);
}
