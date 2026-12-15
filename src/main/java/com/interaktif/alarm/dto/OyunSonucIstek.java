package com.interaktif.alarm.dto;

import com.interaktif.alarm.model.Zorluk;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Tarayicida oynanan mini oyunun sonucu.
 * Puan istemciden alinmaz; hile yapilamamasi icin servis katmaninda hesaplanir.
 */
public class OyunSonucIstek {

    @NotBlank
    private String oyunKodu;

    @NotNull
    private Zorluk zorluk;

    @NotNull
    private Boolean basarili;

    @NotNull
    @Min(0)
    @Max(3600)
    private Integer sureSaniye;

    @NotNull
    @Min(1)
    @Max(100)
    private Integer denemeSayisi = 1;

    public OyunSonucIstek() {
    }

    public String getOyunKodu() {
        return oyunKodu;
    }

    public void setOyunKodu(String oyunKodu) {
        this.oyunKodu = oyunKodu;
    }

    public Zorluk getZorluk() {
        return zorluk;
    }

    public void setZorluk(Zorluk zorluk) {
        this.zorluk = zorluk;
    }

    public Boolean getBasarili() {
        return basarili;
    }

    public void setBasarili(Boolean basarili) {
        this.basarili = basarili;
    }

    public Integer getSureSaniye() {
        return sureSaniye;
    }

    public void setSureSaniye(Integer sureSaniye) {
        this.sureSaniye = sureSaniye;
    }

    public Integer getDenemeSayisi() {
        return denemeSayisi;
    }

    public void setDenemeSayisi(Integer denemeSayisi) {
        this.denemeSayisi = denemeSayisi;
    }
}
