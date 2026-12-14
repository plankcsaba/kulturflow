# KultúrFlow — Zenekari Fellépés- és Eseménynaptár Rendszer

A **KultúrFlow** a *Rendszerfejlesztés technológiája* kurzus féléves csapatprojektje (1–8. heti mérföldkövek, leadás határideje: december 19.). Célja, hogy egy zenekar tagjai, technikusai és menedzsmentje számára egyetlen zárt, szerepkör-alapú felületen biztosítsa a fellépések időpontjainak, helyszíneinek és technikai feltételeinek kezelését, miközben automatikusan megakadályozza a dupla foglalásokat és elválasztja a pénzügyi adatokat a szakmai információktól.

---

## Projekt linkek

* **GitHub Project Board (Kanban):** https://github.com/users/plankcsaba/projects/4
* **Csapatmunka szabályzat:** [`docs/Team-working agreement.md`](docs/Team-working%20agreement.md)
* **Követelményspecifikáció:** [`docs/requirements.md`](docs/requirements.md)
* **Architektúra driverek:** [`docs/architecture/drivers.md`](docs/architecture/drivers.md)
* **Architektúra döntési rekord (ADR-001):** [`docs/architecture/adr/0001-modular-monolith.md`](docs/architecture/adr/0001-modular-monolith.md)
* **C4 System Context diagram:** [`docs/architecture/c4-system-context.png`](docs/architecture/c4-system-context.png) ([`.mmd` forrás](docs/architecture/c4-system-context.mmd))
* **C4 Container diagram:** [`docs/architecture/c4-container.png`](docs/architecture/c4-container.png) ([`.mmd` forrás](docs/architecture/c4-container.mmd))
* **Ütközésvizsgálat Sequence diagram:** [`docs/architecture/sequence-collision.png`](docs/architecture/sequence-collision.png) ([`.mmd` forrás](docs/architecture/sequence-collision.mmd))
* **Relációs adatmodell:** [`docs/design/data-model.md`](docs/design/data-model.md)
* **Entitás-kapcsolati diagram (ERD):** [`docs/design/erd.png`](docs/design/erd.png) ([`.mmd` forrás](docs/design/erd.mmd))
* **REST API szerződés:** [`docs/design/api-contract.md`](docs/design/api-contract.md)
* **UI/UX User Flow és Wireframe tervek:** [`docs/design/ui-design.md`](docs/design/ui-design.md) ([User Flow diagram](docs/design/user-flow.png) / [`.mmd` forrás](docs/design/user-flow.mmd))

---

## Alapfunkciók (MVP Scope)

1. **RBAC Jogosultságkezelés és Pénzügyi Adatszűrés:** `ADMIN` (zenekarvezető / menedzser) és `USER` (zenekari tag / technikus) szerepkörök elkülönítése; a pénzügyi adatok (gázsi, útiköltség) szerveroldali elrejtése `USER` szerepkör elől (`403 Forbidden`).
2. **Fellépésnaptár és Kettős Ütközésvizsgálat (Dupla foglalás tiltása):** Események rögzítése pontos idősávokkal (érkezés/beállás, soundcheck, koncertkezdés, befejezés) és státuszokkal (*Tervezett / Lekötött / Lemondva*), automatikus ütközésvizsgálattal — ugyanarra a helyszínre és átfedő idősávra, illetve zenekari idősáv-ütközés esetén nem rögzíthető újabb fellépés (`409 Conflict`).
3. **Fellépési Feltételek és Technikai Rider Kezelés:** Kötelező helyszíni és technikai feltételek (PA/hangtechnika, színpadméret, áramellátás, parkolás, ellátás) rögzítése és ellenőrzése státuszváltáskor, valamint technikai riderek / stage planek (max. 20 MB `PDF`, `DOCX`, `PNG`, `JPG/JPEG`) csatolása (`400 Bad Request` validációval).
4. **Konténerizált Webes Felület (`http://localhost:8080`):** Beépített Java HTTP szerveren keresztül elérhető, szerepkörváltóval ellátott böngészős felület (`WF-01`–`WF-03`), amely élőben demonstrálja az ütközésvizsgálatot, a feltételkezelést és a pénzügyi adatok szűrését.

---

## Csapat és munkamegosztás

* **Csapattagok:** Gyöngyösi Renáta, Plánk Csaba, Bartha Krisztián

A csapattagok közösen vesznek részt a tervezési dokumentációban (`docs/`), az üzleti logika és a webes réteg implementálásában (`src/`), a konténerizációban (`Dockerfile`, `docker-compose.yml`), az izolált egységtesztek megírásában (`tests/unit/`) és a kölcsönös Code Review folyamatban.

| Munkarész / Dokumentum | Fázis | Felelős(ök) |
| :--- | :--- | :--- |
| `README.md` szerkesztése és karbantartása | Folyamatos | Bartha Krisztián |
| Repó alapok, Kanban tábla és `Team-working agreement.md` | 1. hét | Gyöngyösi Renáta |
| Követelményspecifikáció (`requirements.md`) és User Story-k | 2. hét | Plánk Csaba, Gyöngyösi Renáta, Bartha Krisztián |
| Architektúra driverek (`drivers.md`) és `ADR-001` | 3. hét | Plánk Csaba |
| C4 System Context és Container diagramok (`.mmd`, `.png`) | 3. hét | Gyöngyösi Renáta |
| Ütközésvizsgálat UML Sequence diagram (`.mmd`, `.png`) | 3. hét | Bartha Krisztián |
| Relációs adatmodell (`data-model.md`) és ERD (`.mmd`, `.png`) | 4. hét | Gyöngyösi Renáta |
| REST API szerződés (`api-contract.md`) | 4. hét | Plánk Csaba |
| UI/UX tervek (`ui-design.md`, User Flow és Wireframe képek) | 4. hét | Bartha Krisztián |
| Üzleti logika: Domain modellek és kettős ütközésvizsgálat (`BookingService`) | 5. hét | Plánk Csaba |
| Üzleti logika: Fellépési feltételek és rider validáció (`ConditionAndRiderService`) | 5. hét | Gyöngyösi Renáta |
| Üzleti logika: RBAC jogosultságkezelés és gázsi-szűrés (`AccessControlService`, DTO-k) | 5. hét | Bartha Krisztián |
| Konténerizáció (`Dockerfile`, `.dockerignore`, `Main.java`) | 6. hét | Plánk Csaba |
| Konténerizáció (`docker-compose.yml`, `.env.example`) | 6. hét | Gyöngyösi Renáta |
| Docker indítási útmutató és dokumentáció karbantartása (`README.md`) | 6. hét | Bartha Krisztián |
| Egységtesztek: Ütközésvizsgálat (`BookingServiceTest`) | 7. hét | Plánk Csaba |
| Egységtesztek: Feltételek és rider validáció (`ConditionAndRiderServiceTest`) | 7. hét | Gyöngyösi Renáta |
| Egységtesztek: RBAC jogosultságkezelés és gázsi-szűrés (`AccessControlServiceTest`) | 7. hét | Bartha Krisztián |
| Beépített HTTP szerver és REST végpontok (`KulturFlowWebServer`, `Main.java`) | 8. hét | Plánk Csaba |
| Docker portnyitás (`8080`) és specifikáció/repó javítások | 8. hét | Gyöngyösi Renáta |
| Webes felület (`index.html`) és `README.md` véglegesítése | 8. hét | Bartha Krisztián |

---

## Repó felépítése

```text
kulturflow/
├── docs/
│   ├── Team-working agreement.md
│   ├── requirements.md
│   ├── architecture/
│   │   ├── adr/
│   │   │   └── 0001-modular-monolith.md
│   │   ├── drivers.md
│   │   ├── c4-system-context.mmd
│   │   ├── c4-system-context.png
│   │   ├── c4-container.mmd
│   │   ├── c4-container.png
│   │   ├── sequence-collision.mmd
│   │   └── sequence-collision.png
│   └── design/
│       ├── data-model.md
│       ├── erd.mmd
│       ├── erd.png
│       ├── api-contract.md
│       ├── ui-design.md
│       ├── user-flow.mmd
│       └── user-flow.png
├── src/
│   └── main/
│       ├── java/
│       │   └── hu/
│       │       └── kulturflow/
│       │           ├── Main.java
│       │           ├── dto/
│       │           │   ├── EventAdminDto.java
│       │           │   └── EventPublicDto.java
│       │           ├── exception/
│       │           │   ├── AccessDeniedException.java
│       │           │   ├── BookingConflictException.java
│       │           │   ├── InvalidRiderException.java
│       │           │   └── UnfulfilledConditionsException.java
│       │           ├── model/
│       │           │   ├── Event.java
│       │           │   ├── EventCondition.java
│       │           │   ├── EventStatus.java
│       │           │   ├── Role.java
│       │           │   ├── TechnicalRider.java
│       │           │   ├── User.java
│       │           │   └── Venue.java
│       │           ├── repository/
│       │           │   └── EventRepository.java
│       │           ├── service/
│       │           │   ├── AccessControlService.java
│       │           │   ├── BookingService.java
│       │           │   └── ConditionAndRiderService.java
│       │           └── web/
│       │               └── KulturFlowWebServer.java
│       └── resources/
│           └── static/
│               └── index.html
├── .dockerignore
├── .env.example
├── .gitignore
├── Dockerfile
├── docker-compose.yml
├── pom.xml
├── README.md
└── tests/
    └── unit/
        └── hu/
            └── kulturflow/
                └── service/
                    ├── AccessControlServiceTest.java
                    ├── BookingServiceTest.java
                    └── ConditionAndRiderServiceTest.java
```

---

## Mérföldkövek

| Fázis | Mappa / Fájl | Tartalom | Státusz |
| :--- | :--- | :--- | :---: |
| **1. hét** | `README.md`, `docs/Team-working agreement.md` | Repó alapok, Kanban tábla, csapat- és PR-szabályzat (`#1`) | ✅ Kész |
| **2. hét** | `docs/requirements.md` | `ADMIN`/`USER` szerepkörök, In/Out scope, FR-01–04, NFR-01–05, US-01–03 (`#2`) | ✅ Kész |
| **3. hét** | `docs/architecture/` | 5 driver, C4 Context & Container, Sequence diagram, `ADR-001` (`#3`) | ✅ Kész |
| **4. hét** | `docs/design/` | Adatmodell + ERD, REST API szerződés, User Flow + Wireframe-ek (`#6`, `#7`) | ✅ Kész |
| **5. hét** | `pom.xml`, `src/main/java/hu/kulturflow/` | Üzleti logika: ütközésvizsgálat, feltételek/rider validáció, RBAC gázsi-szűrés (`#9`) | ✅ Kész |
| **6. hét** | `Dockerfile`, `docker-compose.yml`, `.env.example` | Egyparancsos konténerizált indítás PostgreSQL adatbázissal (`#5`) | ✅ Kész |
| **7. hét** | `tests/unit/` | Izolált JUnit 5 egységtesztek a kritikus üzleti logikához (`#8`) | ✅ Kész |
| **8. hét** | `src/main/java/hu/kulturflow/web/`, `src/main/resources/static/` | Konténeren belüli HTTP szerver és webes felület (`http://localhost:8080`) | ✅ Kész |

---

## Telepítés és indítás (Docker Compose)

> **Előfeltétel:** Futtatás előtt indítsd el a **Docker Desktop** alkalmazást (vagy Linuxon a Docker szolgáltatást).

1. **Klónozd a repót:**
   ```bash
   git clone [https://github.com/plankcsaba/kulturflow.git](https://github.com/plankcsaba/kulturflow.git)
   cd kulturflow
   ```

2. **Készítsd el a lokális `.env` fájlt a sablonból:**
   ```bash
   cp .env.example .env
   ```
   *(Windows PowerShell alatt: `copy .env.example .env` — szükség esetén módosítsd az adatbázis hitelesítő adatait a `.env` fájlban.)*

3. **Indítsd el a rendszert (webes felület + backend alkalmazás + PostgreSQL adatbázis) egyetlen paranccsal:**
   ```bash
   docker compose up -d --build
   ```

4. **Nyisd meg a webes felületet a böngészőben:**
   * **Elérés:** `http://localhost:8080`
   * A jobb felső sarokban válthatsz az **`ADMIN`** (zenekarvezető — teljes hozzáférés, gázsi és útiköltség látható) és a **`USER`** (zenekari tag / technikus — pénzügyi adatok rejtve, csak olvasás) szerepkörök között.

5. **Naplók ellenőrzése és leállítás:**
   ```bash
   docker compose logs app
   docker compose down
   ```

## Fordítás és ellenőrzés (Maven)

A projekt **Java 17** és **Apache Maven** környezetet használ. A forráskód fordításának és a 15 izolált egységtesztnek az ellenőrzéséhez futtasd a gyökérkönyvtárban:

```bash
mvn clean compile
mvn clean test
```

---

## Fejlesztési folyamat (Git Workflow)

* Közvetlenül a `main` ágra pusholni **szigorúan tilos** — minden módosítás egy GitHub Issue-ból induló saját munkaágon (`docs/...`, `feature/...`, `test/...`, `fix/...`, `chore/...`) készül el.
* Elkészülés után Pull Requestet nyitunk a `main` ágra a lezárandó feladat hivatkozásával (`Closes #<issue-szám>`).
* Saját Pull Requestet senki nem fogadhat el egyedül: a beolvasztáshoz (`Merge`) **legalább egy másik csapattag** jóváhagyása (`Approve`) szükséges.
* Érzékeny adatokat tartalmazó lokális `.env` fájlokat tilos feltölteni (a `.gitignore` kizárja őket).