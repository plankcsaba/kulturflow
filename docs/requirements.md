# Követelményspecifikáció — KultúrFlow (Zenekari Fellépés- és Eseménynaptár Rendszer)

## 1. Bevezetés és projektcél

A **KultúrFlow** egy zárt, szerepkör-alapú zenekari fellépés- és eseménynaptár rendszer. Célja, hogy egyetlen felületen kezelje a zenekar fellépéseinek időpontjait, helyszíneit, technikai és szervezési feltételeit, valamint a tagok ráéréseit, miközben automatikusan megakadályozza a dupla foglalásokat és elválasztja a pénzügyi adatokat a technikai információktól.

---

## 2. Szerepkörök (Stakeholderek)

A rendszer két, egymástól szigorúan elválasztott jogosultsági szintet kezel:

| Szerepkör | Megnevezés | Fő feladatok és jogosultságok | Korlátozások |
| --- | --- | --- | --- |
| **`ADMIN`** | Zenekarvezető / Menedzser | Fellépések létrehozása, módosítása, státuszváltása és törlése; helyszínek és kötelező fellépési feltételek rögzítése; technikai riderek feltöltése; tagok beosztása; pénzügyi adatok (gázsi, útiköltség) rögzítése és megtekintése. | Nem rögzíthet átfedő idősávú fellépést ugyanarra a helyszínre vagy időpontra. |
| **`USER`** | Zenekari tag / Technikus | Közös fellépési naptár, menetrend (beállás, soundcheck, koncertkezdés, befejezés), helyszíni feltételek és technikai riderek megtekintése/letöltése; saját nem elérhető napok (szabadnapok) rögzítése és módosítása. | **Nem látja** a pénzügyi adatokat (gázsi, költségtérítés), és **nem hozhat létre / nem módosíthat** fellépéseket vagy feltételeket (`403 Forbidden`). |

---

## 3. Terjedelem (In-Scope és Out-of-Scope)
### In-Scope (A félév során elkészülő elemek)

- **Szerepkör-alapú hozzáférés-vezérlés (RBAC):** Szerveroldali jogosultságellenőrzés `ADMIN` és `USER` szerepkörökre, a pénzügyi adatok szűrésével.
- **Fellépésnaptár és időpontkezelés:** Fellépések rögzítése pontos dátummal, idősávokkal (`érkezés/beállás`, `soundcheck`, `koncertkezdés`, `befejezés`) és státusszal (*Tervezett*, *Lekötött*, *Lemondva*).
- **Dupla foglalás tiltása (Ütközésvizsgálat):** Automatikus ellenőrzés új fellépés létrehozásakor és módosításakor (helyszín-ütközés és zenekari időpont-ütközés kizárása).
- **Fellépési feltételek és rider kezelés:** Helyszíni/technikai feltételek (PA/hangtechnika, színpadméret, áramellátás, parkolás, ellátás) rögzítése, teljesülésük követése (*Teljesítve / Függőben*), valamint technikai rider fájlok (PDF/kép) csatolása.
- **Tagok ráérése (Availability):** A zenészek és technikusok előre rögzíthetik nem elérhető napjaikat, amit a rendszer ellenőriz a fellépések szervezésekor.
- **Backend üzleti logika, REST API és Konténerizáció:** Moduláris monolit felépítésű backend üzleti logika, `Dockerfile` + `docker-compose.yml` alapú futtatás és adatbázistól független, izolált egységtesztek.
- **UI/UX tervezés:** Lépésről lépésre kidolgozott User Flow és vizuális Wireframe/Mockup tervek (`docs/design/`).

### Out-of-Scope (A félév során NEM készül el)

- **Kódban implementált, kattintható webes frontend:** Teljes kliensoldali webalkalmazás nem készül kódban; a felhasználói felületet és a használati folyamatokat a `docs/design/ui-design.md` dokumentumban szereplő Wireframe/Mockup tervek reprezentálják.
- **Külső naptárszinkronizáció:** Google Calendar, Apple Calendar vagy iCal kétirányú szinkronizáció.
- **Számlázás és online fizetés:** Automatikus számlakiállítás (pl. Billingo/Számlázz.hu integráció) vagy bankkártyás fizetés.
- **Értesítési rendszer:** E-mail, SMS vagy push értesítések küldése.

---

## 4. Funkcionális követelmények (FR)

FR-01 — Hitelesítés és RBAC jogosultságkezelés:
A rendszer azonosítja a bejelentkezett felhasználó szerepkörét (ADMIN vagy USER). Pénzügyi adatokat (gázsi, útiköltség) kizárólag ADMIN jogosultsággal lehet lekérdezni és módosítani; USER szerepkör esetén ezek a mezők nem jelennek meg, a védett végpontok elérése pedig tiltott.

FR-02 — Fellépések és idősávok kezelése:
Az ADMIN új fellépést rögzíthet a következő kötelező adatokkal: esemény neve, helyszín, dátum, beállás kezdete, koncertkezdés, várható befejezés, státusz (Tervezett / Lekötött / Lemondva), valamint opcionális gázsi összeg.

FR-03 — Dupla foglalás automatikus tiltása (Ütközésvizsgálat):
Új fellépés létrehozásakor vagy meglévő időpont módosításakor a rendszer ellenőrzi a meglévő (Tervezett és Lekötött státuszú) eseményeket. Nem rögzíthető olyan fellépés, amely:
Ugyanarra a helyszínre esik egy már létező foglalással átfedő idősávban; vagy
A zenekar számára jelent időbeli átfedést egy másik fellépéssel.
(A Lemondva státuszú események nem okoznak ütközést.)

- **FR-04 — Fellépési feltételek és technikai rider kezelése:**
  Minden fellépéshez kötelezően teljesítendő technikai/szervezési feltételek rendelhetők (pl. hangtechnika/PA, színpadméret, áramellátás, ellátás, parkolás) `Függőben` vagy `Teljesítve` állapottal, valamint csatolható hozzájuk technikai rider / stage plan dokumentum.

- **FR-05 — Tagok ráérésének (Availability) kezelése:**
  Minden felhasználó (`USER` és `ADMIN`) megjelölheti a naptárban azokat a dátumokat, amelyeken nem érhető el. Fellépés rögzítésekor a rendszer ellenőrzi a tagok ráérését, és jelzi (vagy blokkolja a véglegesítést), ha az adott napon valamelyik beosztott tag nem elérhető.

## 5. Nem-funkcionális követelmények (NFR)

- **NFR-01 — Szerveroldali RBAC védelem (Biztonság):**
  Minden végponton szerveroldali jogosultság-ellenőrzés fut. Amennyiben egy `USER` szerepkörű felhasználó `ADMIN`-hoz kötött műveletet (pl. fellépés létrehozása, törlése vagy pénzügyi adatok lekérése) kísérel meg, a rendszer **100%-os megbízhatósággal `403 Forbidden`** HTTP státuszkóddal utasítja el a kérést.
- **NFR-02 — Adatkonzisztencia és ütközésmentesség:**
  Az üzleti logika azonos helyszín vagy zenekari időpont átfedése esetén **minden esetben `409 Conflict`** hibával utasítja el a mentést, megakadályozva az inkonzisztens naptárállapot létrejöttét.

- **NFR-03 — Izolált tesztelhetőség:**
  A kritikus üzleti logika (ütközésvizsgálat, feltételek validálása, tagok ráérésének ellenőrzése, RBAC adatszűrés) rétegzetten, adatbázistól és külső hálózattól függetlenül implementálandó, hogy az egységtesztek mock/stub repository-kkal **5 másodpercen belül** lefussanak.
- **NFR-04 — Fájlfeltöltési korlátok:**
  A technikai riderek és stage planek feltöltésekor a rendszer legfeljebb **20 MB** fájlméretet és kizárólag **`PDF`, `PNG`, `JPG/JPEG`** formátumokat fogad el; az ennél nagyobb vagy nem támogatott fájlokat `400 Bad Request` válasszal elutasítja.

NFR-05 — Reprodukálható konténerizált futtatás:
A teljes backend alkalmazás és a hozzá tartozó adatbázis egyetlen docker compose up -d --build paranccsal, manuális előtelepítések nélkül elindítható legyen.

## 6. User Story-k és Elfogadási Feltételek (Given-When-Then)

### US-01: Dupla foglalás megakadályozása ugyanarra a helyszínre vagy időpontra *(Issue #6, #8)*

- **Mint** zenekarvezető (`ADMIN`),
- **szeretném**, ha a rendszer automatikusan megakadályozná az átfedő idősávú fellépések rögzítését ugyanarra a helyszínre vagy időpontra,
- **hogy** elkerüljük a dupla lekötéseket és a szervezési hibákat.

**Elfogadási feltételek (Acceptance Criteria):**

- **Given** már létezik egy *Lekötött* fellépés `2026-12-18` napon `18:00–22:00` idősávban a *Mátészalkai Művelődési Központ* helyszínen,
- **When** az `ADMIN` új fellépést próbál rögzíteni `2026-12-18` napon `20:00–23:00` idősávban ugyanarra a helyszínre (vagy a zenekar számára átfedő időpontban),
- **Then** a rendszer elutasítja a mentést `409 Conflict` státuszkóddal, és hibaüzenetben jelzi az ütköző eseményt.
- **Given** a korábbi `2026-12-18` `18:00–22:00` esemény státusza *Lemondva*,
- **When** az `ADMIN` új fellépést rögzít erre a helyszínre és idősávra,
- **Then** a rendszer engedélyezi a mentést és `201 Created` válasszal létrehozza az új fellépést.

### US-02: Pénzügyi adatok elrejtése `USER` szerepkör elől *(Issue #2, #4, #6, #8)*

- **Mint** zenekarvezető (`ADMIN`),
- **szeretném**, ha a fellépésekhez tartozó gázsi és útiköltség adatok csak számomra lennének elérhetők,
- **hogy** a zenekari tagok és technikusok (`USER`) csak a szakmai és menetrendi adatokat lássák.

**Elfogadási feltételek (Acceptance Criteria):**

- **Given** egy `USER` szerepkörű zenekari tag van bejelentkezve,
- **When** lekérdezi a fellépések listáját vagy egy konkrét fellépés részleteit (`GET /api/events`),
- **Then** a válasz `200 OK` státusszal tartalmazza a dátumot, helyszínt, idősávokat és technikai feltételeket, de **nem tartalmazza** a gázsi és útiköltség mezőket.
- **Given** egy `USER` szerepkörű felhasználó van bejelentkezve,
- **When** közvetlenül a pénzügyi végpontot hívja meg vagy fellépést próbál módosítani (`POST/PATCH/DELETE /api/events`),
- **Then** a rendszer `403 Forbidden` válasszal megtagadja a műveletet.

### US-03: Fellépési feltételek rögzítése és ellenőrzése *(Issue #4, #6, #8)*

- **Mint** zenekarvezető (`ADMIN`),
- **szeretném**, ha minden fellépéshez rögzíteni tudnám a kötelező technikai feltételeket és a technikai ridert,
- **hogy** a koncert előtt egyértelműen látható legyen, minden feltétel teljesült-e.

**Elfogadási feltételek (Acceptance Criteria):**

- **Given** létezik egy *Tervezett* státuszú fellépés hiányzó/függőben lévő kötelező feltétellel (pl. `PA rendszer: Függőben`),
- **When** az `ADMIN` *Lekötött* státuszra próbálja állítani az eseményt a kötelező feltételek teljesítése nélkül (vagy 20 MB-nál nagyobb ridert tölt fel),
- **Then** a rendszer `400 Bad Request` válasszal figyelmeztet a hiányzó feltételre / érvénytelen fájlra.
