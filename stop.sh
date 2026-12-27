#!/bin/bash
# Hält Kabinenbuch an (Daten bleiben erhalten):  ./stop.sh
# Mit  ./stop.sh --docker  wird zusätzlich Docker beendet.
cd "$(dirname "$0")"
docker compose stop && echo "✔ Kabinenbuch angehalten – deine Daten bleiben erhalten."
if [ "$1" = "--docker" ]; then
  osascript -e 'quit app "Docker"' && echo "✔ Docker beendet."
fi
