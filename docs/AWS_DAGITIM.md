# AWS'ye Dağıtım Rehberi

Akış: **GitHub'a push → GitHub Actions JAR üretir → sürüm etiketi JAR'ı Release'e koyar →
EC2 sunucusu JAR'ı Release'ten indirir → systemd ile çalışır.**

Ekran görüntülü, adım adım anlatım (projeyi oluşturmaktan yayına almaya kadar 16 aşama):
[AWS_Dagitim_Rehberi.pdf](AWS_Dagitim_Rehberi.pdf)

```
Bilgisayar ──git push──▶ GitHub ──Actions (mvn verify)──▶ interactive-alarm.jar
                              │                                  │
                              └── git tag v* ──▶ Release ◀───────┘
                                                    │  curl (sunucu kendisi indirir)
                                                    ▼
                    AWS EC2 (Ubuntu 24.04) : Nginx :80 ──▶ Spring Boot :8080 ──▶ MySQL
```

| | Bu projede |
|---|---|
| Bölge | Europe (Stockholm) `eu-north-1` |
| Sunucu | EC2 `interactive-alarm`, `t3.micro` (2 vCPU, 1 GB RAM), 20 GB gp3 |
| İşletim sistemi | Ubuntu Server **24.04 LTS** |
| Güvenlik grubu | `interactive-alarm-sg`: HTTP 80 herkese, SSH 22 yalnızca kendi IP'nize ve EC2 Instance Connect'e |
| Adres | `http://16.171.153.213/` |

## 1. Yerelde hazırlık (bir kez)

Veritabanı şifresi kodda değil. Proje kök dizinindeki `yerel.properties.ornek` dosyasını
`yerel.properties` adıyla kopyalayıp kendi MySQL şifrenizi yazın. Bu dosya `.gitignore`'dadır,
GitHub'a gitmez. Eclipse'ten veya `mvnw` ile çalıştırınca otomatik okunur.

```powershell
.\mvnw.cmd spring-boot:run      # http://localhost:8080/
.\mvnw.cmd -B verify            # testler + target\interactive-alarm.jar
```

Testler gerçek MySQL kullanır; `verify` sırasında yerel MySQL çalışıyor olmalı.

## 2. GitHub'da JAR üretimi

`.github/workflows/build.yml` her `main` push'unda:

1. Geçici bir MySQL 8.4 konteyneri açar,
2. `./mvnw -B verify` ile derler ve tüm testleri çalıştırır (test geçmezse JAR üretilmez),
3. `target/interactive-alarm.jar` dosyasını **Artifacts** olarak yükler (30 gün).

Kalıcı ve herkese açık bir adres için sürüm etiketi gönderin; JAR **Releases** sayfasına eklenir:

```powershell
git tag v1.0.0
git push origin v1.0.0
```

JAR adresi: `https://github.com/BeratKurt0/interactive-alarm/releases/download/v1.0.0/interactive-alarm.jar`

## 3. AWS hesabı

- Ücretsiz planda kredi ve süre **Billing and Cost Management → Credits** sayfasında görünür.
- "You are not eligible for the free plan" ekranındaki **Confirm / Upgrade plan** hesabı ücretli
  plana geçirir; bilerek karar verin.
- **Budgets → Zero spend budget** ile bütçe uyarısı kurun.
- Konsolda "Bad request" alırsanız aynı tarayıcıdaki başka bir AWS oturumundan çıkın veya gizli
  pencere kullanın.
- Sunucu yalnızca açıldığı bölgede görünür (bu projede Stockholm).

## 4. EC2 sunucusunu oluşturma

**EC2 → Bulut sunucusu başlat (Launch instance):**

- Ad: `interactive-alarm`
- AMI: **Ubuntu** → listeden **Ubuntu Server 24.04 LTS**. Dikkat: konsol varsayılan olarak 26.04'ü
  seçiyor; kurulum betiği 24.04 için yazıldı.
- Tür: `t3.micro` (kurulum betiği 2 GB swap ekler)
- Anahtar çifti: yeni bir RSA `.pem` anahtarı oluşturun; `C:\Users\KULLANICI\.ssh\` altında saklayın
  (**GitHub'a ve OneDrive'a koymayın**)
- Ağ: SSH (22) kaynağı **IP'm**, **İnternetten gelen HTTP trafiğine izin ver** işaretli
- Depolama: 20 GiB gp3
- 8080 ve 3306 portlarını **açmayın**; Nginx 80'den yönlendirir.

Sunucu durdurulup başlatılırsa genel IP değişir. Sabit adres gerekiyorsa Elastic IP bağlayın
(bağlı olmayan Elastic IP ücretlidir).

## 5. Sunucuya bağlanma

**Yol 1 — SSH (bilgisayarınızdan):**

```powershell
$anahtar = "$env:USERPROFILE\.ssh\interactive-alarm-anahtar.pem"
icacls.exe $anahtar /reset
icacls.exe $anahtar /grant:r "$($env:USERNAME):(R)"
icacls.exe $anahtar /inheritance:r
ssh -i $anahtar ubuntu@SUNUCU_IP
```

"Connection timed out" alırsanız `Test-NetConnection github.com -Port 22` ile ağınızı kontrol
edin. Bu da başarısızsa ağınız dışarıya 22. portu kapatıyordur (bu projede böyleydi).

**Yol 2 — EC2 Instance Connect (tarayıcıda terminal, bu projede kullanılan):**

1. Güvenlik grubuna SSH (22) kuralı ekleyin; kaynak: `com.amazonaws.eu-north-1.ec2-instance-connect`
   ön ek listesi.
2. Sunucuyu seçin → **Bağlan** → **EC2 Instance Connect** → kullanıcı `ubuntu` → **Bağlan**.

## 6. Sunucuyu hazırlama (bir kez)

```bash
git clone https://github.com/BeratKurt0/interactive-alarm.git
sudo bash interactive-alarm/deploy/kurulum.sh
```

Betik şunları yapar: saat dilimini İstanbul yapar, 2 GB swap ekler; Java 21, MySQL ve Nginx kurar;
`interaktif_alarm` veritabanını ve rastgele şifreli `alarm_kullanici` kullanıcısını oluşturur (şifre
`/etc/interactive-alarm.env` içinde, yalnızca root okuyabilir); uygulamayı `alarm` kullanıcısıyla
çalıştıran `interactive-alarm` systemd servisini ve Nginx yönlendirmesini tanımlar. Tekrar
çalıştırmak güvenlidir.

## 7. JAR'ı sunucuya gönderme

### A) Release'ten indirme (önerilen, bu projede kullanılan)

Sunucuda:

```bash
curl -fL -o /tmp/interactive-alarm.jar \
  https://github.com/BeratKurt0/interactive-alarm/releases/download/v1.0.0/interactive-alarm.jar
sudo /opt/interactive-alarm/guncelle.sh /tmp/interactive-alarm.jar
```

`guncelle.sh` eski JAR'ı `.eski` olarak saklar, yenisini koyar, servisi yeniden başlatır ve
`/actuator/health` "UP" dönene kadar (en çok 90 sn) bekler.

### B) Bilgisayardan kopyalama (SSH erişiminiz varsa)

```powershell
scp -i $anahtar .\interactive-alarm.jar "ubuntu@SUNUCU_IP:/tmp/"
ssh -i $anahtar ubuntu@SUNUCU_IP "sudo /opt/interactive-alarm/guncelle.sh /tmp/interactive-alarm.jar"
```

### C) Otomatik (her `main` push'unda, isteğe bağlı)

GitHub → depo → **Settings → Secrets and variables → Actions**:

| Tür | Ad | Değer |
|---|---|---|
| Variables | `EC2_HOST` | Sunucunun genel IP'si veya DNS adı |
| Variables | `EC2_USER` | `ubuntu` (boş bırakılırsa varsayılan) |
| Secrets | `EC2_SSH_KEY` | `.pem` dosyasının **tüm içeriği** |

`EC2_HOST` tanımlanınca workflow'daki **deploy** işi devreye girer. GitHub Actions sunucuları
değişken IP'lerden bağlandığı için SSH (22) kuralının kaynağını 0.0.0.0/0 yapmak gerekir; yalnızca
anahtarla girilebildiği için kabul edilebilir, ama "IP'm" kadar sıkı değildir.

## 8. Kontrol

- Tarayıcı: `http://SUNUCU_IP/` (tanıtım sayfası), `http://SUNUCU_IP/actuator/health` → `{"status":"UP"}`
- Korumalı sayfalar (ör. `/alarmlar`) `/giris`'e yönlendirmeli.

Sunucuda faydalı komutlar:

```bash
sudo systemctl status interactive-alarm      # durum
sudo journalctl -u interactive-alarm -f      # canlı loglar
curl http://127.0.0.1:8080/actuator/health   # {"status":"UP"}
sudo systemctl restart interactive-alarm     # yeniden başlat
timedatectl | grep 'Time zone'               # Europe/Istanbul olmalı
free -h                                      # bellek ve swap
```

## 9. Güncelleme ve geri alma

Yeni sürüm: kodu push edin, Actions yeşilse yeni etiket gönderin (`v1.0.1`), sonra sunucuda 7-A'daki
komutları yeni etiketle çalıştırın.

Önceki JAR'a dönmek:

```bash
sudo cp /opt/interactive-alarm/interactive-alarm.jar.eski /tmp/interactive-alarm.jar
sudo /opt/interactive-alarm/guncelle.sh /tmp/interactive-alarm.jar
```

## Maliyet

Stockholm fiyatlarıyla yaklaşık aylık: `t3.micro` ~7,9 $ + genel IPv4 adresi ~3,7 $ + 20 GB gp3
~1,7 $ ≈ **13 $/ay** (vergi hariç; güncel fiyat için konsola bakın). Kullanmadığınız dönemde sunucuyu
**Durdur**; projeyi kapatırken **Sonlandır** ve varsa Elastic IP'yi serbest bırakın.

## Mobil uygulama bağlantısı

Mobil istemci API adresi olarak `http://SUNUCU_IP/` (veya Elastic IP / alan adı) kullanmalı.
REST uçları `/api/**`, WebSocket `ws://SUNUCU_IP/ws/bildirim`.
Gerçek kullanım için bir alan adı alıp `sudo apt install certbot python3-certbot-nginx` ve
`sudo certbot --nginx` ile HTTPS eklemeniz, güvenlik grubuna 443'ü açmanız önerilir (Android,
şifresiz HTTP'yi varsayılan olarak engeller).
