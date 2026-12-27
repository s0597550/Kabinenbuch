#!/bin/bash
# Startet Kabinenbuch komplett aus dem Terminal:  ./start.sh
# Startet Docker im Hintergrund (falls nötig), baut/startet die App und öffnet den Browser.
cd "$(dirname "$0")"

if ! docker info >/dev/null 2>&1; then
  echo "▶ Docker wird gestartet …"
  open -g -a Docker            # -g = im Hintergrund, kein Fenster
  for i in $(seq 1 90); do
    docker info >/dev/null 2>&1 && break
    sleep 2
  done
  if ! docker info >/dev/null 2>&1; then
    echo "✖ Docker ist nach 3 Minuten nicht bereit. Bitte noch einmal ./start.sh ausführen."
    exit 1
  fi
fi
echo "✔ Docker läuft"

echo "▶ Kabinenbuch wird gestartet (beim ersten Mal nach einem Update dauert es ein paar Minuten) …"
docker compose up -d --build || exit 1

echo "▶ Warte, bis das Backend bereit ist …"
for i in $(seq 1 60); do
  curl -sf http://localhost:8080/api/info >/dev/null 2>&1 && break
  sleep 2
done

IP=$(ipconfig getifaddr en0 2>/dev/null || ipconfig getifaddr en1 2>/dev/null)
echo ""
echo "✔ Kabinenbuch läuft"
echo "   Laptop: http://localhost:8080"
[ -n "$IP" ] && echo "   Handy (gleiches WLAN): http://$IP:8080"
echo ""
open http://localhost:8080
