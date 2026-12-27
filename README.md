# Kabinenbuch

**Übungen sammeln, teilen und spontan anpassen** – eine responsive Webanwendung für Fußballtrainerinnen und -trainer.

Projekt im Modul *B5.4.3 WP Informatik – Komponentenbasierte Entwicklung* (HTW Berlin, WiSe 2026/27) · **Gruppe 13**
Hüsnü Batuhan Zeybekoglu (s0597550) · Alexander Kroll (s0583048)

---

## Schnellstart (alles mit einem Befehl)

Voraussetzung: **Docker Desktop** läuft.

```bash
./start.sh
```

Das Skript startet Docker im Hintergrund (falls es noch nicht läuft), baut und startet die Anwendung und öffnet den Browser. Anhalten: `./stop.sh` (mit `./stop.sh --docker` wird auch Docker beendet).
Ohne Skript geht es auch direkt mit `docker compose up -d --build`.

Die Anwendung läuft danach **im Hintergrund** – das Terminal kann geschlossen werden.
Solange Docker Desktop läuft, startet sie automatisch mit (auch nach einem Neustart des Laptops).

| Was | Adresse |
|---|---|
| Anwendung | http://localhost:8080 |
| Swagger UI (REST-API) | http://localhost:8081/q/swagger-ui |
| Health-Check | http://localhost:8081/q/health |

**Auf dem Handy testen:** Handy im selben WLAN, dann `http://<IP-des-Laptops>:8080` öffnen.
Die IP findest du am Mac unter *Systemeinstellungen → WLAN → Details*.

| Was | Befehl |
|---|---|
| Neue Version holen und starten | `git pull && docker compose up -d --build` |
| Anhalten | `docker compose stop` |
| Logs ansehen | `docker compose logs -f backend` |
| Container entfernen (Daten bleiben) | `docker compose down` |
| Datenbank komplett zurücksetzen | `docker compose down -v` |

**Admins (Bereich „DFB-Wissen“ bearbeiten):** In `docker-compose.yml` bei `ADMIN_USERS` die Benutzernamen eintragen, durch Komma getrennt (z. B. `"demo,batu,alex"`), danach `docker compose up -d --build`. Die Rolle wird beim Start vergeben.

**Demo-Daten:** Beim ersten Start werden Beispiel-Trainer und öffentliche Übungen angelegt.
Anmeldung für die Vorführung: **demo / demo1234**. Ausschalten: `DEMO_DATA` in `docker-compose.yml` auf `"false"`.

---

## Entwicklung (mit automatischem Neuladen)

**Backend** (Java 21, Quarkus) – in IntelliJ den Ordner `backend` als Maven-Projekt öffnen und das Maven-Goal `quarkus:dev` starten.
Quarkus startet die PostgreSQL-Datenbank dabei automatisch in Docker (Dev Services).
→ http://localhost:8080/q/dev-ui

**Frontend** (Vue 3, TypeScript) – in einem zweiten Terminal:

```bash
cd frontend
npm install
npm run dev
```

→ http://localhost:5173 (leitet `/api` automatisch an das Backend weiter)

### Tests

```bash
cd frontend && npm test          # Vitest
```

Backend-Tests: in IntelliJ Maven-Goal `test` im Ordner `backend` (Docker muss laufen).

---

## Projektstruktur

```
kabinenbuch/
├── backend/            Quarkus-Backend (REST-API, Fachkomponenten, Persistenz)
├── frontend/           Vue-3-Frontend (SPA, responsive)
└── docker-compose.yml  Datenbank + Backend + Frontend
```

## Technologiestack

Vue.js 3 · TypeScript · Vite · Pinia · Vue Router · PrimeVue 4 · Axios ·
Java 21 · Quarkus 3.33 LTS · Hibernate ORM Panache · Liquibase · PostgreSQL 17 ·
Vitest · JUnit 5 · REST Assured · Docker Compose · GitHub Actions
