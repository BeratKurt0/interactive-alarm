package com.interaktif.alarm.hata;

/**
 * Bir is kurali ihlal edildiginde firlatilir.
 * Ornek: email zaten kayitli, erteleme hakki bitti, oyun kazanilmadan alarm susturulmak istendi.
 * Kontrol katmanindaki hata yoneticisi bunu kullaniciya mesaj olarak gosterecek.
 */
public class IsKuraliException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public IsKuraliException(String mesaj) {
        super(mesaj);
    }
}
