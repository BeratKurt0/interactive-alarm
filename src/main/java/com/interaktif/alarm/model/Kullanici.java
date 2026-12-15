package com.interaktif.alarm.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Uygulamaya kayit olan kullanici. Spring Security giris islemlerinde email kullanici adi olarak kullanilir.
 */
@Entity
@Table(name = "kullanici")
public class Kullanici {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 30)
    private String kullaniciAdi;

    @Column(nullable = false, length = 50)
    private String ad;

    @Column(nullable = false, length = 50)
    private String soyad;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false)
    private String sifre;

    @Column(nullable = false, length = 20)
    private String rol = "ROLE_USER";

    @Column(nullable = false)
    private LocalDateTime kayitZamani = LocalDateTime.now();

    public Kullanici() {
    }

    public Integer getId() {
        return id;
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

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public LocalDateTime getKayitZamani() {
        return kayitZamani;
    }

    public void setKayitZamani(LocalDateTime kayitZamani) {
        this.kayitZamani = kayitZamani;
    }
}
