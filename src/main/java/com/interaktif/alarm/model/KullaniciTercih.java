package com.interaktif.alarm.model;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/**
 * Kullaniciya ozel kisisellestirme ayarlari (tema rengi, tema deseni, hitap sekli...).
 * Her kullanicinin tek bir tercih kaydi vardir (1-1 iliski).
 */
@Entity
@Table(name = "kullanici_tercih")
public class KullaniciTercih {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne
    @JoinColumn(nullable = false, unique = true)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Kullanici kullanici;

    @Column(nullable = false, length = 7)
    private String temaRengi = "#6C5CE7";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TemaDeseni temaDeseni = TemaDeseni.DUZ;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private HitapSekli hitapSekli = HitapSekli.ISIM;

    @Column(length = 40)
    private String ozelHitap;

    @Column(nullable = false)
    private Boolean karanlikMod = false;

    @Column(nullable = false)
    private Boolean saatFormati24 = true;

    public KullaniciTercih() {
    }

    public Integer getId() {
        return id;
    }

    public Kullanici getKullanici() {
        return kullanici;
    }

    public void setKullanici(Kullanici kullanici) {
        this.kullanici = kullanici;
    }

    public String getTemaRengi() {
        return temaRengi;
    }

    public void setTemaRengi(String temaRengi) {
        this.temaRengi = temaRengi;
    }

    public TemaDeseni getTemaDeseni() {
        return temaDeseni;
    }

    public void setTemaDeseni(TemaDeseni temaDeseni) {
        this.temaDeseni = temaDeseni;
    }

    public HitapSekli getHitapSekli() {
        return hitapSekli;
    }

    public void setHitapSekli(HitapSekli hitapSekli) {
        this.hitapSekli = hitapSekli;
    }

    public String getOzelHitap() {
        return ozelHitap;
    }

    public void setOzelHitap(String ozelHitap) {
        this.ozelHitap = ozelHitap;
    }

    public Boolean getKaranlikMod() {
        return karanlikMod;
    }

    public void setKaranlikMod(Boolean karanlikMod) {
        this.karanlikMod = karanlikMod;
    }

    public Boolean getSaatFormati24() {
        return saatFormati24;
    }

    public void setSaatFormati24(Boolean saatFormati24) {
        this.saatFormati24 = saatFormati24;
    }
}
