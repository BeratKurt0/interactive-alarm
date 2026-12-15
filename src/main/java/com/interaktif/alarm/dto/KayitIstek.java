package com.interaktif.alarm.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Kayit formundan gelen bilgiler.
 * Entity yerine DTO kullanilmasinin nedeni: formdan sifre/rol gibi alanlarin dogrudan
 * entity'ye yazilmasini engellemek ve dogrulama kurallarini tek yerde toplamak.
 */
public class KayitIstek {

    @NotBlank(message = "Kullanıcı adı boş olamaz")
    @Size(min = 3, max = 30, message = "Kullanıcı adı 3-30 karakter olmalı")
    @Pattern(regexp = "^[a-zA-Z0-9_.]+$", message = "Kullanıcı adı yalnızca harf, rakam, _ ve . içerebilir")
    private String kullaniciAdi;

    @NotBlank(message = "Ad boş olamaz")
    @Size(max = 50)
    private String ad;

    @NotBlank(message = "Soyad boş olamaz")
    @Size(max = 50)
    private String soyad;

    @NotBlank(message = "Email boş olamaz")
    @Email(message = "Geçerli bir email girin")
    @Size(max = 100)
    private String email;

    @NotBlank(message = "Şifre boş olamaz")
    @Size(min = 6, max = 64, message = "Şifre 6-64 karakter olmalı")
    private String sifre;

    public KayitIstek() {
    }

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public void setKullaniciAdi(String kullaniciAdi) {
        this.kullaniciAdi = kullaniciAdi;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = ad;
    }

    public String getSoyad() {
        return soyad;
    }

    public void setSoyad(String soyad) {
        this.soyad = soyad;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSifre() {
        return sifre;
    }

    public void setSifre(String sifre) {
        this.sifre = sifre;
    }
}
