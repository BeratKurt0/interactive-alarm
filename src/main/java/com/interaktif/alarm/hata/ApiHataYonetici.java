package com.interaktif.alarm.hata;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * REST API icin hata yonetimi: HTML hata sayfasi yerine {"hata": "..."} JSON'u dondurur.
 */
@RestControllerAdvice(basePackages = "com.interaktif.alarm.api")
public class ApiHataYonetici {

    @ExceptionHandler(KayitBulunamadiException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> bulunamadi(KayitBulunamadiException e) {
        return Map.of("hata", e.getMessage());
    }

    @ExceptionHandler(IsKuraliException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> isKurali(IsKuraliException e) {
        return Map.of("hata", e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> gecersiz(MethodArgumentNotValidException e) {
        String alan = e.getBindingResult().getFieldError() != null
                ? e.getBindingResult().getFieldError().getField() : "istek";
        return Map.of("hata", "Geçersiz istek: " + alan);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> okunamadi(HttpMessageNotReadableException e) {
        return Map.of("hata", "İstek gövdesi okunamadı");
    }
}
