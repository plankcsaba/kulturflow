
```markdown
# KultúrFlow — Zenekari Fellépés- és Eseménynaptár Rendszer

A **KultúrFlow** a *Rendszerfejlesztés technológiája* kurzus féléves csapatprojektje (1–7. heti mérföldkövek, leadás: december 19.). Célja, hogy egy zenekar tagjai, technikusai és menedzsmentje számára egyetlen zárt, szerepkör-alapú felületen biztosítsa a fellépések időpontjainak, helyszíneinek, technikai feltételeinek és a tagok ráéréseinek kezelését, megakadályozva a dupla foglalásokat.

---

## Projekt linkek

* **GitHub Project Board (Kanban):** `[Ide illeszd be a Kanban tábla linkjét]`
* **Követelményspecifikáció:** [`docs/requirements.md`](docs/requirements.md)
* **Architektúra dokumentáció & ADR:** [`docs/architecture/`](docs/architecture/)
* **Adatmodell, API szerződés & UI/UX:** [`docs/design/`](docs/design/)
* **Csapatmunka szabályzat:** [`docs/team-working-agreement.md`](docs/team-working-agreement.md)

---

## Alapfunkciók (MVP Scope)

1. **RBAC Jogosultságkezelés:** `ADMIN` (zenekarvezető / menedzser) és `USER` (zenekari tag / technikus) szerepkörök elkülönítése; a pénzügyi adatok (gázsi, útiköltség) elrejtése `USER` szerepkör elől (`403 Forbidden`).
2. **Fellépésnaptár és Időpontkezelés (Dupla foglalás tiltása):** Események rögzítése pontos idősávokkal (érkezés/beállás, soundcheck, koncertkezdés, befejezés) és státuszokkal (*Tervezett / Lekötött / Lemondva*), automatikus ütközésvizsgálattal — ugyanarra a helyszínre és átfedő idősávra nem rögzíthető újabb fellépés (`409 Conflict`).
3. **Fellépési Feltételek és Rider Kezelés:** Kötelező helyszíni és technikai feltételek (hangtechnika/PA, színpadméret, áramellátás, parkolás, ellátás, technikai rider státusza) rögzítése és teljesülésük ellenőrzése.
4. **Tagok Ráérése (Availability):** A zenészek és technikusok előre megjelölhetik a nem elérhető napjaikat a naptárban, amit a rendszer ellenőriz új fellépés szervezésekor.

---

## Csapat és felelősségi területek (1–7. hét)

| Szerepkör | Csapattag | Fő felelősségi terület |
| :--- | :--- | :--- |
| **Backend & Infrastructure Lead** | `[Csapattárs Neve 1]` | Repó & Kanban alapok, adatmodell (ERD), REST API szerződés, backend üzleti logika (dupla foglalás tiltása, feltételek, RBAC), Docker/Compose környezet |
| **Frontend & Documentation Lead** | `[Csapattárs Neve 2]` | Követelmények (`requirements.md`), User Story-k, UI/UX User Flow & Wireframe, tervezési dokumentációk karbantartása |
| **QA, Testing & Architecture Lead** | `[Csapattárs Neve 3]` | NFR-ek, C4 architektúra, szekvenciadiagram & ADR-001, izolált egységtesztek (Unit tesztek) és PR/Code Review felügyelet |

### 1–3. Hét (Tervezés és architektúra alapok)

* **`[Csapattárs Neve 1]` (Backend & Infrastructure Lead):**
  * Repository inicializálása, alap mappastruktúra (`src/`, `tests/`, `docs/`) és `.gitignore` konfiguráció beállítása.
  * GitHub Project Board (Kanban tábla) létrehozása (`Backlog`, `In Progress`, `Review`, `Done` oszlopokkal).
  * Az 1. heti kezdeti Issue-k és az alap dokumentációk (`README.md`, `docs/team-working-agreement.md`) rögzítése.
* **`[Csapattárs Neve 2]` (Frontend & Documentation Lead):**
  * A 2. heti követelmények (`docs/requirements.md`) és User Story-k kidolgozása Given-When-Then elfogadási feltételekkel.
  * Az In-Scope / Out-of-Scope határok lefektetése (rögzítve, hogy teljes webes frontend nem készül kódban, a felületet a wireframe/mockup tervek képviselik).
* **`[Csapattárs Neve 3]` (QA, Testing & Architecture Lead):**
  * A nem-funkcionális követelmények (NFR-ek) és a 4 architecture driver (`docs/architecture/drivers.md`) meghatározása.
  * A 3. heti C4 architektúradokumentáció (`docs/architecture/`), kontextus-/konténerdiagramok, szekvenciadiagram (új fellépés ütközésvizsgálata) és az `ADR-001` (Moduláris Monolit döntés) kidolgozása.

### 4. Hét (Részletes tervezés: Adatmodell, API és UI/UX)

* **`[Csapattárs Neve 1]` (Backend & Infrastructure Lead):**
  * A fő User Story-khoz tartozó adatok és üzleti szabályok (`Event`, `Venue`, `Condition`, `Availability`, `User` entitások, státuszátmenetek, ütközési kényszerek) meghatározása.
  * Az Entity-Relationship Diagram (`docs/design/erd.mmd` + `erd.png`) és a REST API szerződés (`docs/design/api-contract.md`) kidolgozása.
* **`[Csapattárs Neve 2]` (Frontend & Documentation Lead):**
  * A UI/UX User Flow (felhasználói útvonal) lépésről lépésre történő leírása és folyamatábrája (beleértve a dupla foglalás miatti hibás/validációs ágat is).
  * A fő képernyők vizuális felülettervének (Wireframe / Mockup) elkészítése és verziókövetése (`docs/design/ui-design.md` + képfájlok): közös fellépésnaptár, új időpont és feltételek rögzítése, tagok szabadnap-jelölése.
* **`[Csapattárs Neve 3]` (QA, Testing & Architecture Lead):**
  * A `docs/design/` mappastruktúra ellenőrzése, valamint az üzleti szabályok és API státuszkódok (`201 Created`, `403 Forbidden`, `409 Conflict`) validálása az egységtesztek előkészítéséhez.
  * A tervezési dokumentumokra érkező Pull Requestek és Code Review folyamatok felügyelete.

### 5–7. Hét (Implementáció, Konténerizáció és Egységtesztek)

* **`[Csapattárs Neve 1]` (Backend & Infrastructure Lead):**
  * A kritikus üzleti logika (helyszín- és idősáv-ütközés tiltása, fellépési feltételek ellenőrzése, tagok ráérésének vizsgálata, RBAC gázsi-adatszűrés) implementálása.
  * A 6. heti `Dockerfile`, `docker-compose.yml` és `.env.example` kialakítása a reprodukálható futtatáshoz.
* **`[Csapattárs Neve 2]` (Frontend & Documentation Lead):**
  * A wireframe-ek és a tervezési dokumentációk véglegesítése, naprakészen tartása a repóban.
  * Részvétel a Pull Requestek keresztbe review-zásában.
* **`[Csapattárs Neve 3]` (QA, Testing & Architecture Lead):**
  * A 7. heti izolált egységtesztek (`tests/unit/`) megírása adatbázis és külső hálózat nélkül (mock/stub repository használatával), happy path és edge case forgatókönyvekkel.
  * A Pull Request és Code Review folyamatok felügyelete a védési követelményeknek megfelelően.

---

## Repó struktúra

```text
KulturFlow/
├── docs/
│   ├── architecture/
│   │   ├── adr/
│   │   │   └── 0001-modular-monolith.md
│   │   ├── drivers.md
│   │   └── ... (C4 és szekvenciadiagramok: .mmd + .png)
│   ├── design/
│   │   ├── api-contract.md
│   │   ├── data-model.md
│   │   ├── erd.mmd / erd.png
│   │   └── ui-design.md
│   ├── requirements.md
│   └── team-working-agreement.md
├── src/                      # Alkalmazás forráskódja és üzleti logikája
├── tests/
│   └── unit/                 # Izolált egységtesztek
├── .env.example              # Környezeti változók sablonja
├── .gitignore
├── Dockerfile
├── docker-compose.yml
├── LICENSE
└── README.md
```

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

A kritikus üzleti logikát (helyszín- és időpont-ütközés tiltása, fellépési feltételek ellenőrzése, zenekari tagok ráérése, RBAC gázsi-adatszűrés) ellenőrző izolált egységtesztek adatbázis és külső hálózat nélkül futtathatók az alábbi paranccsal:

```bash
# [Hagyd meg csak a saját stack parancsát, pl.:]
mvn test
# vagy: ./gradlew test | npm test | pytest
```

---

## Fejlesztési folyamat (Git Workflow)

* Közvetlenül a `main` ágra pusholni **tilos** (az 1–4. hétben csak tervezési dokumentumok készülnek, alkalmazáskód az 5. héttől kerül a repóba).
* Minden feladat egy névre szóló GitHub Issue-ból indul, saját feature branchen (pl. `feature/6-fellepes-utkozesvizsgalat`).
* A munka befejezésekor **Pull Requestet** kell nyitni a `main` ág felé (`Closes #<issue-szám>` hivatkozással).
* Merge előtt legalább egy másik csapattag **Code Review** jóváhagyása (`Approve`) kötelező.

```
