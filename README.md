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

## Csapat és munkamegosztás (1–7. hét)

A projektben minden csapattagnak van egy **koordinációs felelősségi területe**, ugyanakkor az agilis munkamenetnek megfelelően **mindannyian részt veszünk a tervezésben (`docs/`), az üzleti logika megvalósításában (`src/`), az egységtesztek írásában (`tests/unit/`) és a kölcsönös Code Review folyamatokban is.**

| Csapattag | Koordinációs szerepkör | Saját felelősségi szelet (tervezés + kód + teszt) |
| :--- | :--- | :--- |
| **`[Csapattag 1]`** | **Repo, Infra & Backend Koordinátor** | Repó/Kanban alapok, adatmodell (ERD) és API szerződés, **helyszín- és időpont-ütközésvizsgálat** üzleti logika + unit tesztek, Docker/Compose környezet |
| **`[Csapattag 2]`** | **Követelmények & UI/UX Koordinátor** | `requirements.md` és User Story-k, UI/UX User Flow & Wireframe tervek, **tagok ráérése (Availability)** üzleti logika + unit tesztek |
| **`[Csapattag 3]`** | **Architektúra, QA & Review Koordinátor** | `drivers.md`, C4 és Sequence diagramok, `ADR-001`, **fellépési feltételek és RBAC gázsi-szűrés** üzleti logika + unit tesztek, PR/Review felügyelet |

### Munkamegosztás fázisonként

* **1–4. hét (Tervezés és dokumentáció — mindenki `docs/` ágon dolgozik):**
   * **`[Csapattag 1]`:** Repó struktúra, Kanban tábla, `team-working-agreement.md`, valamint az adatmodell (`erd.mmd` / `data-model.md`) és `api-contract.md`.
   * **`[Csapattag 2]`:** Követelményspecifikáció (`requirements.md`), *Given-When-Then* elfogadási feltételek, valamint a User Flow és Wireframe tervek (`ui-design.md`).
   * **`[Csapattag 3]`:** `drivers.md`, C4 System Context és Container diagramok, ütközésvizsgálati Sequence diagram és az `ADR-001` döntési rekord.
* **5–7. hét (Implementáció, Docker és Unit tesztek — mindenki ír kódot és tesztet is):**
   * **`[Csapattag 1]`:** Dupla foglalás tiltása (helyszín- és idősáv-ütközés) üzleti logika + izolált unit tesztek, valamint a `Dockerfile`, `docker-compose.yml` és `.env.example`.
   * **`[Csapattag 2]`:** Zenekari tagok ráérésének (szabadnapok) ellenőrzése üzleti logika + izolált unit tesztek, valamint a dokumentációk naprakészen tartása.
   * **`[Csapattag 3]`:** Fellépési feltételek validálása és az RBAC pénzügyi adatszűrés (`ADMIN` vs. `USER`) üzleti logika + izolált unit tesztek, valamint a PR merge-ek ellenőrzése.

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
* Minden feladat egy névre szóló GitHub Issue-ból indul, saját feature branchen (pl. `feature/6-utkozesvizsgalat`).
* A munka befejezésekor **Pull Requestet** kell nyitni a `main` ág felé (`Closes #<issue-szám>` hivatkozással).
* Merge előtt legalább egy másik csapattag **Code Review** jóváhagyása (`Approve`) kötelező.