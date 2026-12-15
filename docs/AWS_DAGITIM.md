# AWS'ye Dağıtım Rehberi

Akış: **GitHub'a push → GitHub Actions JAR üretir → JAR EC2 sunucusuna gider → systemd ile çalışır.**

```
Bilgisayar ──git push──▶ GitHub ──Actions (mvn verify)──▶ interactive-alarm.jar
                                                              │
                                          (elle scp veya otomatik deploy job'u)
                                                              ▼
                                   AWS EC2 (Ubuntu) : Nginx :80 ──▶ Spring Boot :8080 ──▶ MySQL
```

## 1. Yerelde hazırlık (bir kez)

Veritabanı şifresi artık kodda değil. Proje kök dizinindeki `yerel.properties.ornek` dosyasını
`yerel.properties` adıyla kopyalayıp kendi MySQL şifrenizi yazın. Bu dosya `.gitignore`'dadır,
GitHub'a gitmez. Eclipse'ten veya `mvnw` ile çalıştırınca otomatik okunur.

## 2. GitHub'da JAR üretimi

`.github/workflows/build.yml` her `main` push'unda:

1. Geçici bir MySQL konteyneri açar (testler gerçek MySQL kullanıyor),
2. `./mvnw -B verify` ile derler ve tüm testleri çalıştırır,
3. `target/interactive-alarm.jar` dosyasını **Artifacts** olarak yükler.

JAR'ı indirmek: GitHub → depo → **Actions** → son çalışma → en altta **interactive-alarm-jar**.

Kalıcı bir sürüm (Release) için etiket gönderin; JAR, Releases sayfasına eklenir:

```powershell
git tag v1.0.0
git push origin v1.0.0
```

## 3. EC2 sunucusunu oluşturma (AWS Konsolu)

1. **EC2 → Launch instance**
   - AMI: **Ubuntu Server 24.04 LTS**
   - Tür: **t2.micro / t3.micro** (Free Tier) — kurulum betiği 2 GB swap ekler
   - Key pair: yeni bir anahtar oluşturun, `.pem` dosyasını saklayın (**GitHub'a koymayın**)
   - Depolama: 15–20 GB
2. **Security Group** gelen kurallar:
   - SSH (22) → **My IP**
   - HTTP (80) → 0.0.0.0/0
   - (8080'i açmaya gerek yok; Nginx 80'den yönlendirir)
3. İsteğe bağlı: **Elastic IP** ayırıp sunucuya bağlayın (yeniden başlatınca IP değişmesin).

## 4. Sunucuyu hazırlama (bir kez)

```powershell
ssh -i C:\yol\anahtar.pem ubuntu@SUNUCU_IP
```

Sunucuda:

```bash
git clone https://github.com/BeratKurt0/interactive-alarm.git
sudo bash interactive-alarm/deploy/kurulum.sh
```

Betik şunları yapar: Java 21, MySQL ve Nginx kurar; saat dilimini İstanbul yapar; `interaktif_alarm`
veritabanını ve rastgele şifreli `alarm_kullanici` kullanıcısını oluşturur (şifre
`/etc/interactive-alarm.env` içinde, yalnızca root okuyabilir); `interactive-alarm` systemd
servisini ve Nginx yönlendirmesini tanımlar.

## 5. JAR'ı sunucuya gönderme

### A) Elle

Actions'tan indirdiğiniz (ya da yerelde `.\mvnw.cmd -B package` ile ürettiğiniz) JAR'ı gönderin:

```powershell
scp -i C:\yol\anahtar.pem interactive-alarm.jar ubuntu@SUNUCU_IP:/tmp/
```

```powershell
ssh -i C:\yol\anahtar.pem ubuntu@SUNUCU_IP "sudo /opt/interactive-alarm/guncelle.sh /tmp/interactive-alarm.jar"
```

`guncelle.sh` eski JAR'ı `.eski` olarak saklar, yenisini koyar, servisi yeniden başlatır ve
`/actuator/health` "UP" dönene kadar bekler.

### B) Otomatik (her `main` push'unda)

GitHub → depo → **Settings → Secrets and variables → Actions**:

| Tür | Ad | Değer |
|---|---|---|
| Variables | `EC2_HOST` | Sunucunun genel IP'si veya DNS adı |
| Variables | `EC2_USER` | `ubuntu` (boş bırakılırsa varsayılan) |
| Secrets | `EC2_SSH_KEY` | `.pem` dosyasının **tüm içeriği** |

`EC2_HOST` tanımlanınca workflow'daki **deploy** işi devreye girer. Not: GitHub Actions
sunucuları değişken IP'lerden bağlanır; otomatik deploy için Security Group'ta SSH (22)
kuralının 0.0.0.0/0 olması gerekir (yalnızca anahtar ile giriş yapılabildiği için kabul
edilebilir, ama "My IP" kadar sıkı değildir). İstemiyorsanız A yöntemini kullanın.

## 6. Kontrol

Tarayıcıdan: `http://SUNUCU_IP/`

Sunucuda faydalı komutlar:

```bash
sudo systemctl status interactive-alarm      # durum
sudo journalctl -u interactive-alarm -f      # canlı loglar
curl http://127.0.0.1:8080/actuator/health   # {"status":"UP"}
sudo systemctl restart interactive-alarm     # yeniden başlat
```

Geri dönmek (önceki JAR'a):

```bash
sudo cp /opt/interactive-alarm/interactive-alarm.jar.eski /tmp/interactive-alarm.jar
sudo /opt/interactive-alarm/guncelle.sh /tmp/interactive-alarm.jar
```

## Mobil uygulama bağlantısı

Mobil istemci API adresi olarak `http://SUNUCU_IP/` (veya Elastic IP / alan adı) kullanmalı.
REST uçları `/api/**`, WebSocket `ws://SUNUCU_IP/ws/bildirim`.
Gerçek kullanım için bir alan adı alıp `sudo apt install certbot python3-certbot-nginx` ve
`sudo certbot --nginx` ile HTTPS eklemeniz önerilir (Android, şifresiz HTTP'yi varsayılan olarak engeller).
