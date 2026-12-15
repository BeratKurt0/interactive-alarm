package com.interaktif.alarm.bildirim;

import java.io.IOException;
import java.security.Principal;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;
import org.springframework.web.socket.handler.TextWebSocketHandler;

/**
 * Bildirim katmani: tarayicilarla acik tutulan WebSocket baglantilari.
 *
 * HTTP'de istegi her zaman istemci baslatir; sunucu "alarm caliyor!" diye kendiliginden
 * haber veremez. WebSocket ile tarayici /ws/bildirim adresine bir kez baglanir ve baglanti
 * acik kalir; zamanlayici alarmi caldirdiginda sunucu mesaji bu baglantidan aninda gonderir.
 *
 * Baglanti istegi de Security'den gecer; oturum acmis kullanicinin email'i
 * session.getPrincipal() ile alinir. Bir kullanicinin birden fazla sekmesi/cihazi olabilir.
 */
@Component
public class BildirimSoketi extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(BildirimSoketi.class);

    // email -> o kullaniciya ait acik baglantilar
    private final Map<String, Set<WebSocketSession>> baglantilar = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        String email = email(session);
        if (email == null) {
            kapat(session);
            return;
        }
        // Ayni baglantiya iki thread ayni anda yazamasin diye (zamanlayici + API) sarmalanir.
        WebSocketSession guvenli = new ConcurrentWebSocketSessionDecorator(session, 5_000, 64 * 1024);
        baglantilar.computeIfAbsent(email, e -> ConcurrentHashMap.newKeySet()).add(guvenli);
        session.getAttributes().put("guvenli", guvenli);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String email = email(session);
        Object guvenli = session.getAttributes().get("guvenli");
        if (email != null && guvenli != null) {
            baglantilar.computeIfPresent(email, (e, set) -> {
                set.remove(guvenli);
                return set.isEmpty() ? null : set;
            });
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        // Istemci yalnizca baglantiyi canli tutmak icin "ping" gonderir; cevap gerekmez.
    }

    /**
     * Kullanicinin acik olan tum baglantilarina mesaj gonderir.
     * @return mesajin ulastigi baglanti sayisi
     */
    public int gonder(String email, String json) {
        Set<WebSocketSession> set = baglantilar.get(email);
        if (set == null) {
            return 0;
        }
        int ulasan = 0;
        for (WebSocketSession s : set) {
            try {
                if (s.isOpen()) {
                    s.sendMessage(new TextMessage(json));
                    ulasan++;
                }
            } catch (IOException | IllegalStateException e) {
                log.debug("Bildirim gonderilemedi ({}): {}", email, e.getMessage());
            }
        }
        return ulasan;
    }

    public int baglantiSayisi(String email) {
        Set<WebSocketSession> set = baglantilar.get(email);
        return set == null ? 0 : set.size();
    }

    private String email(WebSocketSession session) {
        Principal p = session.getPrincipal();
        return p == null ? null : p.getName();
    }

    private void kapat(WebSocketSession session) {
        try {
            session.close(CloseStatus.POLICY_VIOLATION);
        } catch (IOException ignored) {
            // zaten kapali
        }
    }
}
