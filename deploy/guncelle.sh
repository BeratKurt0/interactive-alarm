#!/usr/bin/env bash
# Yeni JAR'i yerine koyar ve servisi yeniden baslatir. Onceki JAR .eski olarak saklanir.
# Kullanim (sunucuda):  sudo /opt/interactive-alarm/guncelle.sh /tmp/interactive-alarm.jar
set -euo pipefail

YENI_JAR="${1:-/tmp/interactive-alarm.jar}"
HEDEF=/opt/interactive-alarm/interactive-alarm.jar

if [ ! -s "$YENI_JAR" ]; then
  echo "HATA: $YENI_JAR bulunamadi veya bos." >&2
  exit 1
fi

if [ -f "$HEDEF" ]; then
  cp -f "$HEDEF" "$HEDEF.eski"
fi
install -o alarm -g alarm -m 640 "$YENI_JAR" "$HEDEF"
rm -f "$YENI_JAR"

systemctl restart interactive-alarm
echo "Servis yeniden baslatildi, saglik kontrolu bekleniyor..."

for i in $(seq 1 30); do
  if curl -fs http://127.0.0.1:8080/actuator/health | grep -q '"UP"'; then
    echo "Uygulama ayakta (UP)."
    exit 0
  fi
  sleep 3
done

echo "UYARI: Uygulama 90 saniyede ayaga kalkmadi. Loglar: sudo journalctl -u interactive-alarm -n 100" >&2
exit 1
