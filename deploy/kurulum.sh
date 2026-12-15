#!/usr/bin/env bash
# AWS EC2 (Ubuntu 24.04) sunucusunu Interactive Alarm icin BIR KEZ hazirlar:
#   Java 21, MySQL, Nginx kurar; veritabani ve kullanicisini olusturur; systemd servisini tanimlar.
# Kullanim (sunucuda, depo klonlandiktan sonra):
#   sudo bash interactive-alarm/deploy/kurulum.sh
# Tekrar calistirmak guvenlidir: mevcut sifre ve dosyalar korunur.
set -euo pipefail

if [ "$(id -u)" -ne 0 ]; then
  echo "Bu betik root olarak calismali: sudo bash $0" >&2
  exit 1
fi

BETIK_DIZINI="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
UYGULAMA_DIZINI=/opt/interactive-alarm
ENV_DOSYASI=/etc/interactive-alarm.env
DB_ADI=interaktif_alarm
DB_KULLANICI=alarm_kullanici

echo "==> Saat dilimi: Europe/Istanbul"
timedatectl set-timezone Europe/Istanbul || true

echo "==> Swap (1 GB RAM'li t2.micro/t3.micro icin gerekli)"
if ! swapon --show | grep -q .; then
  fallocate -l 2G /swapfile
  chmod 600 /swapfile
  mkswap /swapfile
  swapon /swapfile
  grep -q '^/swapfile' /etc/fstab || echo '/swapfile none swap sw 0 0' >> /etc/fstab
fi

echo "==> Paketler kuruluyor (Java 21, MySQL, Nginx)"
export DEBIAN_FRONTEND=noninteractive
apt-get update -y
apt-get install -y openjdk-21-jre-headless mysql-server nginx curl openssl

systemctl enable --now mysql

echo "==> Veritabani ve kullanicisi"
if [ ! -f "$ENV_DOSYASI" ]; then
  DB_SIFRE="$(openssl rand -hex 16)"
  mysql <<SQL
CREATE DATABASE IF NOT EXISTS ${DB_ADI} CHARACTER SET utf8mb4;
CREATE USER IF NOT EXISTS '${DB_KULLANICI}'@'localhost' IDENTIFIED BY '${DB_SIFRE}';
ALTER USER '${DB_KULLANICI}'@'localhost' IDENTIFIED BY '${DB_SIFRE}';
GRANT ALL PRIVILEGES ON ${DB_ADI}.* TO '${DB_KULLANICI}'@'localhost';
FLUSH PRIVILEGES;
SQL
  umask 077
  cat > "$ENV_DOSYASI" <<ENV
DB_URL=jdbc:mysql://localhost:3306/${DB_ADI}?createDatabaseIfNotExist=true
DB_USERNAME=${DB_KULLANICI}
DB_PASSWORD=${DB_SIFRE}
PORT=8080
ENV
  chmod 600 "$ENV_DOSYASI"
  echo "    Veritabani sifresi uretildi ve $ENV_DOSYASI dosyasina yazildi."
else
  echo "    $ENV_DOSYASI zaten var, dokunulmadi."
fi

echo "==> Uygulama kullanicisi ve dizini"
id alarm >/dev/null 2>&1 || useradd --system --home "$UYGULAMA_DIZINI" --shell /usr/sbin/nologin alarm
install -d -o alarm -g alarm -m 750 "$UYGULAMA_DIZINI"
install -o root -g root -m 755 "$BETIK_DIZINI/guncelle.sh" "$UYGULAMA_DIZINI/guncelle.sh"

echo "==> systemd servisi"
install -o root -g root -m 644 "$BETIK_DIZINI/interactive-alarm.service" /etc/systemd/system/interactive-alarm.service
systemctl daemon-reload
systemctl enable interactive-alarm

echo "==> Nginx (80 -> 8080)"
install -o root -g root -m 644 "$BETIK_DIZINI/nginx-interactive-alarm.conf" /etc/nginx/sites-available/interactive-alarm
ln -sf /etc/nginx/sites-available/interactive-alarm /etc/nginx/sites-enabled/interactive-alarm
rm -f /etc/nginx/sites-enabled/default
nginx -t
systemctl enable --now nginx
systemctl reload nginx

if [ -f "$UYGULAMA_DIZINI/interactive-alarm.jar" ]; then
  systemctl restart interactive-alarm
  echo "==> Servis yeniden baslatildi."
else
  echo
  echo "Kurulum tamam. Simdi JAR dosyasini sunucuya gonderin, ornegin bilgisayarinizdan:"
  echo "  scp -i anahtar.pem interactive-alarm.jar ubuntu@SUNUCU_IP:/tmp/"
  echo "ve sunucuda calistirin:"
  echo "  sudo $UYGULAMA_DIZINI/guncelle.sh /tmp/interactive-alarm.jar"
fi
