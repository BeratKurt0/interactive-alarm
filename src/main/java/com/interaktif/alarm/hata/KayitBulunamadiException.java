package com.interaktif.alarm.hata;

/**
 * Aranan kayit veritabaninda yoksa (ya da istegi yapan kullaniciya ait degilse) firlatilir.
 * Kontrol katmanindaki hata yoneticisi bunu 404 olarak gosterecek.
 */
public class KayitBulunamadiException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public KayitBulunamadiException(String mesaj) {
        super(mesaj);
    }
}
