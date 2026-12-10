# KultúrFlow — Zenekari Fellépés- és Eseménynaptár Rendszer

A **KultúrFlow** a *Rendszerfejlesztés technológiája* kurzus féléves csapatprojektje (1–7. heti mérföldkövek, leadás határideje: december 19.). Célja, hogy egy zenekar tagjai, technikusai és menedzsmentje számára egyetlen zárt, szerepkör-alapú felületen biztosítsa a fellépések időpontjainak, helyszíneinek és technikai feltételeinek kezelését, miközben automatikusan megakadályozza a dupla foglalásokat és elválasztja a pénzügyi adatokat a szakmai információktól.

---

## Projekt linkek

* **GitHub Project Board (Kanban):** 
* **Csapatmunka szabályzat:** [`docs/Team-working agreement.md`](docs/Team-working%20agreement.md)
* **Követelményspecifikáció:** [`docs/requirements.md`](docs/requirements.md)
* **Architektúra driverek:** [`docs/architecture/drivers.md`](docs/architecture/drivers.md)
* **Architektúra döntési rekord (ADR-001):** [`docs/architecture/adr/0001-modular-monolith.md`](docs/architecture/adr/0001-modular-monolith.md)
* **C4 System Context diagram:** [`docs/architecture/c4-system-context.png`](docs/architecture/c4-system-context.png) ([`.mmd` forrás](docs/architecture/c4-system-context.mmd))
* **C4 Container diagram:** [`docs/architecture/c4-container.png`](docs/architecture/c4-container.png) ([`.mmd` forrás](docs/architecture/c4-container.mmd))
* **Ütközésvizsgálat Sequence diagram:** [`docs/architecture/sequence-collision.png`](docs/architecture/sequence-collision.png) ([`.

---

## Alapfunkciók (MVP Scope)

1. **RBAC Jogosultságkezelés és Pénzügyi Adatszűrés:** `ADMIN` (zenekarvezető / menedzser) és `USER` (zenekari tag / technikus) szerepkörök elkülönítése; a pénzügyi adatok (gázsi, útiköltség) szerveroldali elrejtése `USER` szerepkör elől (`403 Forbidden`).
2. **Fellépésnaptár és Kettős Ütközésvizsgálat (Dupla foglalás tiltása):** Események rögzítése pontos idősávokkal (érkezés/beállás, soundcheck, koncertkezdés, befejezés) és státuszokkal (*Tervezett / Lekötött / Lemondva*), automatikus ütközésvizsgálattal — ugyanarra a helyszínre és átfedő idősávra nem rögzíthető újabb fellépés (`409 Conflict`).
3. **Fellépési Feltételek és Technikai Rider Kezelés:** Kötelező helyszíni és technikai feltételek (PA/hangtechnika, színpadméret, áramellátás, parkolás, ellátás) rögzítése és ellenőrzése státuszváltáskor, valamint technikai riderek / stage planek (max. 20 MB `PDF`, `PNG`, `JPG/JPEG`) csatolása (`400 Bad Request` validációval).

---

## Csapat és munkamegosztás

* **Csapattagok:** Gyöngyösi Renáta, Plánk Csaba, Bartha Krisztián

A csapattagok közösen vesznek részt a tervezési dokumentációban (`docs/`), az üzleti logika implementálásában (`src/`), az izolált egységtesztek megírásában (`tests/unit/`) és a kölcsönös Code Review folyamatban.

| Munkarész / Dokumentum | Fázis | Felelős(ök) |
| :--- | :--- | :--- |
| `README.md` szerkesztése és karbantartása | Folyamatos | Bartha Krisztián |
| Repó alapok, Kanban tábla és `Team-working agreement.md` | 1. hét | Gyöngyösi Renáta |
| Követelményspecifikáció (`requirements.md`) és User Story-k | 2. hét | Plánk Csaba, Gyöngyösi Renáta, Bartha Krisztián |
| Architektúra driverek (`drivers.md`) és `ADR-001` | 3. hét | Plánk Csaba |
| C4 System Context és Container diagramok (`.mmd`, `.png`) | 3. hét | Gyöngyösi Renáta |
| Ütközésvizsgálat UML Sequence diagram (`.mmd`, `.png`) | 3. hét | Bartha Krisztián |
| UI/UX tervek (`ui-design.md`, User Flow és Wireframe képek) | 4. hét | `[Név / Nevek]` |
| Üzleti logika: Dupla foglalás tiltása (helyszín- és időpont-ütközés) | 5. hét | `[Név / Nevek]` |
| Üzleti logika: Fellépési feltételek és technikai rider validálása | 5. hét | `[Név / Nevek]` |
| Üzleti logika: RBAC jogosultságkezelés és gázsi-adatszűrés | 5. hét | `[Név / Nevek]` |
| Konténerizáció (`Dockerfile`, `docker-compose.yml`, `.env.example`) | 6. hét | `[Név / Nevek]` |
| Izolált egységtesztek (`tests/unit/`) és kölcsönös Code Review | 5–7. hét | `Minden csapattag` |

---

## Repó felépítése

```text
KulturFlow/
├── docs/
│   ├── Team-working agreement.md
│   ├── requirements.md
│   └── architecture/
│       ├── adr/
│       │   └── 0001-modular-monolith.md
│       ├── drivers.md
│       ├── c4-system-context.mmd
│       ├── c4-system-context.png
│       ├── c4-container.mmd
│       ├── c4-container.png
│       ├── sequence-collision.mmd
│       └── sequence-collision.png
│   └── design/
│       ├── data-model.md
│       ├── erd.mmd / erd.png
│       ├── api-contract.md
│       └── ui-design.md + wireframes/
├── src/
├── tests/unit/
├── Dockerfile
├── docker-compose.yml
├── .env.example
├── .gitignore
├── LICENSE
└── README.md
```

| Fázis | Mappa / Fájl | Tartalom |
| :--- | :--- | :--- |
| **1. hét** | `README.md`, `docs/Team-working agreement.md` | Repó alapok, Kanban tábla, csapat- és PR-szabályzat (`#1`) | ✅ Kész |
| **2. hét** | `docs/requirements.md` | `ADMIN`/`USER` szerepkörök, In/Out scope, FR-01–04, NFR-01–05, US-01–03 (`#2`) | ✅ Kész |
| **3. hét** | `docs/architecture/` | 5 driver, C4 Context & Container, Sequence diagram, `ADR-001` (`#3`) | ✅ Kész |
| **4. hét** | `docs/design/` | Adatmodell + ERD, REST API szerződés, User Flow + Wireframe-ek (`#4`, `#5`) |
| **5. hét** | `src/` | Üzleti logika: ütközésvizsgálat, feltételek/rider validáció, RBAC gázsi-szűrés (`#6`) |
| **6. hét** | `Dockerfile`, `docker-compose.yml`, `.env.example` | Egyparancsos konténerizált indítás adatbázissal (`#7`) |
| **7. hét** | `tests/unit/` | DB- és hálózatfüggetlen izolált egységtesztek (`#8`) |

---

## Telepítés és indítás (Docker Compose)

1. **Klónozd a repót:**
   ```bash
   git clone <repository-url>
   cd KulturFlow
   ```

2. **Készítsd el a környezeti változókat tartalmazó `.env` fájlt a sablonból:**
   ```bash
   cp .env.example .env
   ```
   *(Szükség esetén módosítsd az adatbázis hitelesítő adatait a lokális `.env` fájlban.)*

3. **Indítsd el a rendszert egyetlen paranccsal:**
   ```bash
   docker compose up -d --build
   ```

4. **Leállítás:**
   ```bash
   docker compose down
   ```

---

## Egységtesztek futtatása

A kritikus üzleti logikát (helyszín- és időpont-ütközés tiltása, fellépési feltételek és rider validáció, RBAC gázsi-adatszűrés) ellenőrző izolált egységtesztek adatbázis és külső hálózat nélkül futtathatók az alábbi paranccsal:

```bash
# [Hagyd meg csak a saját stack parancsát, pl.:]
mvn test
# vagy: ./gradlew test | npm test | pytest
```

---

## Fejlesztési folyamat (Git Workflow)

* Közvetlenül a `main` ágra pusholni **tilos** (kivétel az 1–4. hétben, ahol csak tervezési dokumentumok készülnek, alkalmazáskód az 5. héttől csak saját feature branch-ről kerülnek a repóba).
* Minden feladat egy névre szóló GitHub Issue-ból indul, saját feature branchen (pl. `feature/6-utkozesvizsgalat`).
* A munka befejezésekor **Pull Requestet** kell nyitni a `main` ág felé (`Closes #<issue-szám>` hivatkozással).
* Merge előtt legalább egy másik csapattag **Code Review** jóváhagyása (`Approve`) kötelező.