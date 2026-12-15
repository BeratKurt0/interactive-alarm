package com.interaktif.alarm.api;

import com.interaktif.alarm.dto.OyunSonucIstek;
import com.interaktif.alarm.dto.OyunSonucuYanit;
import com.interaktif.alarm.servis.OyunServis;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST API: alarm disinda (antrenman modunda) oynanan oyunlar.
 */
@RestController
@RequestMapping("/api/oyunlar")
public class OyunApi {

    private final OyunServis oyunServis;

    public OyunApi(OyunServis oyunServis) {
        this.oyunServis = oyunServis;
    }

    /** Antrenman sonucunu kaydeder; puan sunucuda hesaplanir ve yanitta doner. */
    @PostMapping("/antrenman")
    @ResponseStatus(HttpStatus.CREATED)
    public OyunSonucuYanit antrenmanSonucu(@Valid @RequestBody OyunSonucIstek istek, Principal principal) {
        return OyunSonucuYanit.sonuctan(oyunServis.antrenmanSonucuKaydet(principal.getName(), istek));
    }
}
