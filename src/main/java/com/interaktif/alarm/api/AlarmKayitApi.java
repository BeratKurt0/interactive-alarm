package com.interaktif.alarm.api;

import com.interaktif.alarm.bildirim.AlarmBildirimServis;
import com.interaktif.alarm.dto.AlarmKaydiYanit;
import com.interaktif.alarm.dto.OyunSonucIstek;
import com.interaktif.alarm.model.AlarmDurumu;
import com.interaktif.alarm.model.AlarmKaydi;
import com.interaktif.alarm.servis.AlarmCalmaServis;
import jakarta.validation.Valid;
import java.security.Principal;
import java.time.LocalDateTime;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST API katmani: calan alarm uzerindeki islemler.
 *
 * Kontrol katmanindan farki: @RestController HTML sayfasi degil JSON dondurur.
 * Calan alarm ekranindaki JavaScript bu adreslere fetch ile istek gonderir;
 * ileride mobil uygulama da ayni adresleri kullanacak.
 *
 * Her durum degisikliginden sonra kullanicinin diger acik sekmelerine/cihazlarina da
 * WebSocket ile haber verilir (ornegin telefondan susturulunca bilgisayardaki ses de kesilir).
 */
@RestController
@RequestMapping("/api/alarm-kayit")
public class AlarmKayitApi {

    private final AlarmCalmaServis alarmCalmaServis;
    private final AlarmBildirimServis alarmBildirimServis;

    public AlarmKayitApi(AlarmCalmaServis alarmCalmaServis, AlarmBildirimServis alarmBildirimServis) {
        this.alarmCalmaServis = alarmCalmaServis;
        this.alarmBildirimServis = alarmBildirimServis;
    }

    /** Su anda calan alarm. Calan alarm yoksa 204 No Content. */
    @GetMapping("/aktif")
    public ResponseEntity<AlarmKaydiYanit> aktif(Principal principal) {
        AlarmKaydi kayit = alarmCalmaServis.calanKayit(principal.getName());
        return kayit == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(AlarmKaydiYanit.kayittan(kayit));
    }

    @GetMapping("/{id}")
    public AlarmKaydiYanit getir(@PathVariable Integer id, Principal principal) {
        return AlarmKaydiYanit.kayittan(alarmCalmaServis.kayitGetir(principal.getName(), id));
    }

    @PostMapping("/{id}/ertele")
    public AlarmKaydiYanit ertele(@PathVariable Integer id, Principal principal) {
        AlarmKaydi kayit = alarmCalmaServis.ertele(principal.getName(), id, LocalDateTime.now());
        alarmBildirimServis.durumBildir(kayit);
        return AlarmKaydiYanit.kayittan(kayit);
    }

    @PostMapping("/{id}/sustur")
    public AlarmKaydiYanit sustur(@PathVariable Integer id, Principal principal) {
        AlarmKaydi kayit = alarmCalmaServis.sustur(principal.getName(), id, LocalDateTime.now());
        alarmBildirimServis.durumBildir(kayit);
        return AlarmKaydiYanit.kayittan(kayit);
    }

    /**
     * Mini oyunun sonucu JSON govdesinde (@RequestBody) gelir.
     * Oyun kazanildiysa alarm susturulur; kaybedildiyse alarm calmaya devam eder.
     */
    @PostMapping("/{id}/oyun-sonucu")
    public AlarmKaydiYanit oyunSonucu(@PathVariable Integer id, @Valid @RequestBody OyunSonucIstek istek,
                                      Principal principal) {
        AlarmKaydi kayit = alarmCalmaServis.oyunSonucuGonder(principal.getName(), id, istek, LocalDateTime.now());
        if (kayit.getDurum() == AlarmDurumu.SUSTURULDU) {
            alarmBildirimServis.durumBildir(kayit);
        }
        return AlarmKaydiYanit.kayittan(kayit);
    }
}
