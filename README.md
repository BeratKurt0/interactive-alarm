# Interactive Alarm v1.0

Spring Boot (Java 21) + MySQL tabanlı interaktif çalar saat.

## Yerelde çalıştırma

1. `yerel.properties.ornek` dosyasını `yerel.properties` olarak kopyalayıp MySQL şifrenizi yazın (GitHub'a gitmez).
2. `.\mvnw.cmd spring-boot:run` → http://localhost:8080

## JAR üretme

- **GitHub:** Her `main` push'unda GitHub Actions testleri çalıştırır ve `interactive-alarm.jar` dosyasını **Actions → Artifacts** altına koyar. `v1.0.0` gibi bir etiket gönderilirse JAR **Releases** sayfasına da eklenir.
- **Yerel:** `.\mvnw.cmd -B package` → `target/interactive-alarm.jar`

## AWS'ye dağıtım

Adım adım rehber: [docs/AWS_DAGITIM.md](docs/AWS_DAGITIM.md) (sunucu dosyaları `deploy/` klasöründe).
