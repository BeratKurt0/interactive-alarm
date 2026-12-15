package com.interaktif.alarm.ayar;

import com.interaktif.alarm.bildirim.BildirimSoketi;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * WebSocket adresinin tanimlanmasi. Tarayici ws://localhost:8080/ws/bildirim adresine baglanir.
 * Adres GuvenlikAyar'da "giris gerekli" kapsamindadir; varsayilan olarak yalnizca ayni
 * kaynaktan (ayni site) gelen baglantilar kabul edilir.
 */
@Configuration
@EnableWebSocket
public class WebSocketAyar implements WebSocketConfigurer {

    private final BildirimSoketi bildirimSoketi;

    public WebSocketAyar(BildirimSoketi bildirimSoketi) {
        this.bildirimSoketi = bildirimSoketi;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(bildirimSoketi, "/ws/bildirim");
    }
}
