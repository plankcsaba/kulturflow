# Architecture Drivers — KultúrFlow

Ez a dokumentum rögzíti azokat a kulcsfontosságú minőségi és technikai hajtóerőket (*Architecture Drivers*), amelyek közvetlenül meghatározzák a **KultúrFlow** backend rendszerének szerkezetét, rétegzését és technológiai döntéseit. Minden driver közvetlenül visszavezethető a `docs/requirements.md` dokumentumban rögzített funkcionális és nem-funkcionális követelményekre.

---

## 1. Driver-összefoglaló

| Driver ID | Megnevezés | Kapcsolódó követelmények | Architektúra-szintű hatás |
| :--- | :--- | :--- | :--- |
| **AD-01** | **Adatkonzisztencia és dupla foglalás kizárása** | `FR-02`, `FR-03`, `NFR-02`, `US-01` | Tranzakcionális relációs adatbázis és központosított ütközésvizsgálati üzleti logika (`409 Conflict`). |
| **AD-02** | **Szerveroldali RBAC és pénzügyi adatvédelem** | `FR-01`, `NFR-01`, `US-02` | Egységes belépési ponton végzett jogosultság-ellenőrzés (`403 Forbidden`) és szerepkörfüggő DTO-szűrés. |
| **AD-03** | **Izolált, adatbázis-független tesztelhetőség** | `NFR-03`, `US-01`, `US-02`, `US-03` | Szigorú rétegzés (`Controller` $\rightarrow$ `Service` $\rightarrow$ `Repository` interfész) a < 5 mp-es unit tesztekhez. |
| **AD-04** | **Reprodukálható, konténerizált futtatás** | `NFR-05` | Kétkonténeres Docker Compose architektúra (`Backend` + `SQL DB`) perzisztens volume-mal. |
| **AD-05** | **Fájlfeltöltési és állapotátmeneti validáció** | `FR-04`, `NFR-04`, `US-03` | Üzleti szabály-validátor a státuszváltásokhoz (*Tervezett* $\rightarrow$ *Lekötött*) és max. 20 MB-os rider feltöltéshez (`400 Bad Request`). |

---

## 2. Részletes Driver-leírások

### AD-01: Adatkonzisztencia és dupla foglalás kizárása (`NFR-02`, `FR-03`)
* **Kontextus:** A zenekar számára kritikus üzleti hiba, ha ugyanarra a helyszínre és idősávra két fellépés kerül lekötésre, vagy a zenekar egyszerre két különböző helyszínre kap időpontot.
* **Architektúra-következmény:**
  * Relációs (SQL) adatbázist használunk egyértelmű időbélyegekkel (`arrival_time`, `soundcheck_time`, `start_time`, `end_time`) és státuszkezeléssel (*Tervezett*, *Lekötött*, *Lemondva*).
  * Minden mentési és módosítási művelet egyetlen központi `EventService` rétegen halad át, amely ütközés esetén **`409 Conflict`** válasszal blokkolja a tranzakciót, figyelmen kívül hagyva a *Lemondva* státuszú rekordokat.

### AD-02: Szerveroldali RBAC és pénzügyi adatvédelem (`NFR-01`, `FR-01`)
* **Kontextus:** A pénzügyi adatok (gázsi, útiköltség) kizárólag a zenekarvezető (`ADMIN`) számára érhetők el; a zenekari tagok és technikusok (`USER`) nem láthatják őket, és nem módosíthatják a naptárat.
* **Architektúra-következmény:**
  * A jogosultságellenőrzés nem kliensoldalon, hanem 100%-ban a szerveroldali API és üzleti rétegben történik.
  * Az írási műveletek (`POST`, `PATCH`, `DELETE`) és pénzügyi végpontok `USER` szerepkör esetén **`403 Forbidden`** hibát adnak.
  * A `GET /api/events` lekérdezés szerepkör alapján eltérő válaszobjektumot (DTO-t) épít fel, így a gázsi mezők hálózati szinten sem kerülnek kiküldésre `USER` kliensnek.

### AD-03: Izolált, adatbázis-független tesztelhetőség (`NFR-03`)
* **Kontextus:** A féléves projekt kritikus üzleti szabályait (ütközésvizsgálat, feltételek validálása, RBAC gázsi-szűrés) gyors, determinisztikus, adatbázistól és külső hálózattól független egységtesztekkel kell igazolni (**5 másodpercen belüli** futási idővel).
* **Architektúra-következmény:**
  * A rendszer **moduláris monolit** szerkezetben, függőséginjektálással (Dependency Injection) és repository interfészekkel készül.
  * Az üzleti logika (`Service` osztályok) semmilyen közvetlen SQL-hívást vagy fájlrendszeri függőséget nem tartalmaz, így teszteléskor memóriaalapú mock/stub objektumokkal teljes mértékben izolálható.

### AD-04: Reprodukálható, konténerizált futtatás (`NFR-05`)
* **Kontextus:** A fejlesztői környezetek eltéréseiből adódó telepítési hibák elkerülése érdekében az alkalmazásnak és az adatbázisnak manuális előtelepítés nélkül, egyetlen paranccsal (`docker compose up -d --build`) kell elindulnia.
* **Architektúra-következmény:**
  * A backend alkalmazás saját `Dockerfile` alapján fordul, és egy `docker-compose.yml` hálózaton keresztül kapcsolódik a relációs adatbázishoz, míg a környezeti paramétereket `.env` fájl vezérli.