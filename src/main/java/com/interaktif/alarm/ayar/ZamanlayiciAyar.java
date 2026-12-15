package com.interaktif.alarm.ayar;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * @Scheduled metodlarini (AlarmZamanlayici) etkinlestirir.
 * application.properties'te uygulama.zamanlayici.aktif=false yapilirsa kapanir;
 * testlerde kapali tutulur ki testler calisirken gercek alarmlar caldirilmasin.
 */
@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "uygulama.zamanlayici.aktif", havingValue = "true", matchIfMissing = true)
public class ZamanlayiciAyar {
}
