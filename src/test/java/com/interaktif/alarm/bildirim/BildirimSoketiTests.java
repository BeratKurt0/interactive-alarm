package com.interaktif.alarm.bildirim;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.security.Principal;
import java.util.HashMap;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketMessage;
import org.springframework.web.socket.WebSocketSession;

/**
 * WebSocket baglanti yoneticisinin birim testi (Spring baslatilmaz, baglantilar sahte nesnedir).
 */
class BildirimSoketiTests {

    private final BildirimSoketi soket = new BildirimSoketi();

    @Test
    void mesajYalnizcaIlgiliKullanicininTumBaglantilarinaGider() throws Exception {
        WebSocketSession aliTelefon = baglanti("ali@ornek.com");
        WebSocketSession aliBilgisayar = baglanti("ali@ornek.com");
        WebSocketSession ayse = baglanti("ayse@ornek.com");
        soket.afterConnectionEstablished(aliTelefon);
        soket.afterConnectionEstablished(aliBilgisayar);
        soket.afterConnectionEstablished(ayse);

        assertThat(soket.gonder("ali@ornek.com", "{\"tur\":\"CALIYOR\"}")).isEqualTo(2);

        ArgumentCaptor<WebSocketMessage<?>> mesaj = ArgumentCaptor.forClass(WebSocketMessage.class);
        verify(aliTelefon).sendMessage(mesaj.capture());
        assertThat(((TextMessage) mesaj.getValue()).getPayload()).isEqualTo("{\"tur\":\"CALIYOR\"}");
        verify(aliBilgisayar).sendMessage(any());
        verify(ayse, never()).sendMessage(any());
    }

    @Test
    void kapananBaglantiListedenCikar() {
        WebSocketSession s = baglanti("ali@ornek.com");
        soket.afterConnectionEstablished(s);
        assertThat(soket.baglantiSayisi("ali@ornek.com")).isEqualTo(1);

        soket.afterConnectionClosed(s, CloseStatus.NORMAL);
        assertThat(soket.baglantiSayisi("ali@ornek.com")).isZero();
        assertThat(soket.gonder("ali@ornek.com", "{}")).isZero();
    }

    @Test
    void girisYapmamisBaglantiKapatilir() throws Exception {
        WebSocketSession s = baglanti(null);
        soket.afterConnectionEstablished(s);
        verify(s).close(CloseStatus.POLICY_VIOLATION);
    }

    private WebSocketSession baglanti(String email) {
        WebSocketSession s = mock(WebSocketSession.class);
        Principal p = email == null ? null : () -> email;
        when(s.getPrincipal()).thenReturn(p);
        when(s.isOpen()).thenReturn(true);
        when(s.getAttributes()).thenReturn(new HashMap<>());
        when(s.getId()).thenReturn(String.valueOf(System.nanoTime()));
        return s;
    }
}
