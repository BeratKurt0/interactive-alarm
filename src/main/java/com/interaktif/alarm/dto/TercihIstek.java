package com.interaktif.alarm.dto;

import com.interaktif.alarm.model.HitapSekli;
import com.interaktif.alarm.model.KullaniciTercih;
import com.interaktif.alarm.model.TemaDeseni;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Kisisellestirme (ayarlar) formundan gelen bilgiler.
 */
public class TercihIstek {

    @NotNull
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Tema rengi #RRGGBB biçiminde olmalı")
    private String temaRengi;

    @NotNull
    private TemaDeseni temaDeseni;

    @NotNull
    private HitapSekli hitapSekli;

    // Yalnizca hitapSekli OZEL secildiginde zorunludur (servis katmaninda kontrol edilir).
    @Size(max = 40, message = "Özel hitap en fazla 40 karakter olabilir")
    private String ozelHitap;

    private Boolean karanlikMod = false;

    private Boolean saatFormati24 = true;

    public TercihIstek() {
    }

    // Ayarlar formunu kullanicinin mevcut tercihleriyle doldurmak icin.
    public static TercihIstek tercihten(KullaniciTercih tercih) {
        TercihIstek istek = new TercihIstek();
        istek.setTemaRengi(tercih.getTemaRengi());
        istek.setTemaDeseni(tercih.getTemaDeseni());
        istek.setHitapSekli(tercih.getHitapSekli());
        istek.setOzelHitap(tercih.getOzelHitap());
        istek.setKaranlikMod(tercih.getKaranlikMod());
        istek.setSaatFormati24(tercih.getSaatFormati24());
        return istek;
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
