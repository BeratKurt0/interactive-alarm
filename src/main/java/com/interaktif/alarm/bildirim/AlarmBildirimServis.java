package com.interaktif.alarm.bildirim;

import com.interaktif.alarm.dto.AlarmKaydiYanit;
import com.interaktif.alarm.model.AlarmKaydi;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

/**
 * Alarm olaylarini (caliyor / ertelendi / susturuldu / kacirildi) JSON'a cevirip
 * alarmin sahibine WebSocket ile gonderir.
 *
 * Mesaj bicimi: {"tur": "CALIYOR", "kayit": { ...AlarmKaydiYanit... }}
 */
@Service
public class AlarmBildirimServis {

    private final BildirimSoketi bildirimSoketi;
    private final JsonMapper jsonMapper;

    public AlarmBildirimServis(BildirimSoketi bildirimSoketi, JsonMapper jsonMapper) {
        this.bildirimSoketi = bildirimSoketi;
        this.jsonMapper = jsonMapper;
    }

    /** Kaydin guncel durumunu (tur = kayit.durum) sahibine bildirir. */
    public int durumBildir(AlarmKaydi kayit) {
        Map<String, Object> mesaj = new LinkedHashMap<>();
        mesaj.put("tur", kayit.getDurum().name());
        mesaj.put("kayit", AlarmKaydiYanit.kayittan(kayit));
        String email = kayit.getAlarm().getKullanici().getEmail();
        return bildirimSoketi.gonder(email, jsonMapper.writeValueAsString(mesaj));
    }
}
