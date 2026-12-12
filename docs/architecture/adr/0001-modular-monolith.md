# ADR-001: Moduláris monolit architektúra választása a KultúrFlow backendhez

* **Státusz:** Elfogadva (*Accepted*)
* **Dátum:** 2026-12-10
* **Kapcsolódó driverek:** `AD-01` (Adatkonzisztencia), `AD-02` (RBAC), `AD-03` (Izolált tesztelhetőség), `AD-04` (Konténerizált futtatás)

---

## Kontextus

A **KultúrFlow** egy háromfős csapat által, 7 hetes mérföldkő-ütemezéssel fejlesztett zenekari fellépés- és eseménynaptár backend rendszer. A rendszernek három szorosan összefüggő üzleti területet kell kiszolgálnia:
1. Szerepkör-alapú hozzáférés-vezérlés (`ADMIN` vs. `USER`) és pénzügyi adatok szerveroldali szűrése.
2. Fellépések és idősávok kezelése kettős (helyszín- és zenekari időpont-) ütközésvizsgálattal.
3. Fellépési feltételek állapotának ellenőrzése és technikai riderek (max. 20 MB) validálása.

A megoldásnak egyetlen `docker compose up -d --build` paranccsal reprodukálhatóan kell indulnia, és lehetővé kell tennie, hogy mindhárom csapattag párhuzamosan, egymás akadályozása nélkül fejlesszen és írjon adatbázis-független egységteszteket.

---

## Döntés

A backend rendszert **rétegzett moduláris monolit (Modular Monolith)** architektúrában valósítjuk meg egyetlen futtatható alkalmazásként, amely egyetlen közös relációs adatbázishoz és egy lokális fájltároló volume-hoz kapcsolódik.

A kódbázis belső felépítése **vertikális domain modulokra** (`auth`, `events`, `conditions`) és **horizontális technikai rétegekre** tagolódik:
* **API / Controller réteg:** REST végpontok, HTTP státuszkódok (`200`, `201`, `400`, `403`, `409`), bemeneti validáció és szerepkörfüggő DTO-leképzés.
* **Üzleti logika / Service réteg:** Az összes üzleti szabály (ütközésvizsgálat, feltétel-teljesülés ellenőrzése státuszváltáskor, fájlméret/formátum ellenőrzés, RBAC szűrés) itt helyezkedik el, kizárólag interfészeken keresztül kommunikálva az adateléréssel.
* **Adatelérési / Repository réteg:** Interfészek és SQL adatbázis-implementációk a perzisztens tároláshoz.

---

## Vizsgált alternatívák

### 1. Mikroszolgáltatás-alapú architektúra (Microservices) — *Elvetve*
* **Leírás:** Különálló szolgáltatások indítása az autentikációra, az eseménynaptárra és a rider-kezelésre, saját adatbázisokkal és hálózati kommunikációval.
* **Elvetés oka:**
  * Jelentős üzemeltetési és konfigurációs többletterhet jelentene a `docker-compose.yml`-ben és a CI/teszt környezetben.
  * Az események, feltételek és státuszváltások közötti atomi tranzakciók (pl. egy *Tervezett* esemény *Lekötött*-té állítása csak teljesült feltételek mellett, egyidejű ütközésvizsgálattal) elosztott tranzakciókat igényelnének, ami feleslegesen növelné a hibalehetőséget egy kis léptékű rendszernél.

### 2. Egyszerű, rétegzetlen monolit (Transaction Script / Controller-ben lévő SQL) — *Elvetve*
* **Leírás:** Az üzleti logika és az adatbázis-lekérdezések közvetlen elhelyezése a REST végpontok kezelőiben.
* **Elvetés oka:**
  * Megsértené az **`NFR-03` (Izolált tesztelhetőség)** követelményt: az üzleti szabályokat nem lehetne élő adatbázis-kapcsolat nélkül, mock/stub repository-kkal tesztelni.
  * Magas merge-konfliktus kockázatot okozna, amikor a három csapattag párhuzamosan dolgozik a három üzleti szabályon.

---

## Következmények és Trade-offok

### Előnyök (Pozitív hatások)
* **Gyors, izolált unit tesztelés:** A `Service` osztályok és `Repository` interfészek szétválasztása miatt az összes üzleti szabály adatbázis nélkül, **< 5 másodperc** alatt tesztelhető.
* **Egyszerű konténerizáció:** Egyetlen backend konténer és egyetlen adatbázis konténer szükséges, így a `docker compose up -d --build` gyors és stabil.
* **ACID tranzakciók:** A dupla foglalás tiltása és a feltételek ellenőrzése egyetlen adatbázis-tranzakción belül, garantált konzisztenciával fut le.
* **Párhuzamos csapatmunka:** A domain modulok mentén (`events`, `conditions`, `auth`) a három csapattag minimális ütközéssel tud saját branchen dolgozni.

### Hátrányok és kompromisszumok (Trade-offok)
* **Közös futásidejű környezet:** Egy esetleges kezeletlen kivétel vagy erőforrás-túlterhelés (pl. nagy fájlfeltöltés) az egész alkalmazásfolyamatra hatással van; ezt szigorú bemeneti validációval (max. 20 MB rider limit) és globális kivételkezeléssel mérsékeljük.
* **Fegyelmezett modulhatárok szükségessége:** A rétegzettség megőrzéséhez a csapatnak Code Review során ellenőriznie kell, hogy a `Service` rétegbe ne kerüljön HTTP- vagy adatbázis-specifikus kód.