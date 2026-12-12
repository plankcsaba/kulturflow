# UI/UX User Flow és Wireframe Tervek — KultúrFlow

Ez a dokumentum rögzíti a **KultúrFlow** felhasználói felületének képernyőfolyamatait (*User Flow*) és drótváz-specifikációit (*Wireframes*), különös tekintettel az `ADMIN` (zenekarvezető) és `USER` (zenekari tag / technikus) szerepkörök eltérő nézeteire, valamint az ütközés- és feltételkezelési visszajelzésekre.

---

## 1. Szerepkörfüggő nézetek összehasonlítása

| Képernyőelem / Funkció | `ADMIN` (Zenekarvezető) | `USER` (Zenekari tag / Technikus) |
| :--- | :--- | :--- |
| **Fellépésnaptár és időpontok** | Látható (érkezés, beállás, kezdés, vége) | Látható (érkezés, beállás, kezdés, vége) |
| **Pénzügyi blokk (Gázsi, Útiköltség)** | Látható és szerkeszthető | **Rejtve** (szerveroldalon sem érkezik adat) |
| **„+ Új fellépés” gomb és űrlap** | Aktív | Nem jelenik meg |
| **Feltételek pipálása és Státuszváltás** | Aktív (`TERVEZETT` $\rightarrow$ `LEKOTOTT`) | Csak olvasható állapotjelző |
| **Technikai rider feltöltése** | Aktív (PDF/DOCX, max. 20 MB) | Csak letöltés / megtekintés |

---

## 2. Képernyő-drótvázak (Wireframes)

### 2.1 Főképernyő: Zenekari Fellépésnaptár (`WF-01`)
* **Fejléc sáv:**
    * Bal oldalon: **KultúrFlow** logó és nézetváltó (*Havi naptár* / *Lista nézet*).
    * Jobb oldalon: Bejelentkezett felhasználó neve + szerepkör jelvény (`ADMIN` vagy `USER`), valamint az **`+ Új fellépés`** elsődleges gomb (csak `ADMIN`-nak).
* **Szűrősáv:** Státusz szűrő chipek (*Összes*, *Tervezett*, *Lekötött*, *Lemondva*) és hónapválasztó.
* **Fő tartalmi terület (Kártyás eseménylista):**
    * Kártya fejléc: Dátum, rendezvény címe, helyszín (város + terem), és színes státuszjelvény (`TERVEZETT` – sárga, `LEKOTOTT` – zöld, `LEMONDVA` – szürke).
    * Kártya törzs: Időrendi sáv (`16:00 Érkezés` | `17:00 Soundcheck` | `19:00 Koncert` | `21:30 Vége`).
    * Pénzügyi sáv *(kizárólag `ADMIN` nézetben)*: `Gázsi: 350 000 Ft | Útiköltség: 50 000 Ft`.
    * Kártya lábléc: `Részletek megnyitása` gomb.

---

### 2.2 Új fellépés rögzítése modális ablak (`WF-02` — `ADMIN`)
* **Alapadatok szekció:**
    * Rendezvény címe (szövegmező, kötelező)
    * Helyszín kiválasztása (legördülő lista meglévő helyszínekkel)
* **Idősávok szekció:**
    * `Érkezés`, `Hangbeállás`, `Kezdés`, `Befejezés` (dátum- és időválasztó mezők)
* **Pénzügyi adatok szekció:**
    * `Gázsi (HUF)` és `Útiköltség (HUF)` (numerikus mezők)
* **Ütközési figyelmeztető sáv (`409 Conflict` esetén):**
    * Piros figyelmeztető kártya az űrlap tetején: *„Idősáv-ütközés! Ebben az időpontban már rögzítve van a(z) [Ütköző koncert neve] fellépés.”*
* **Műveleti gombok:** `Mégse` | `Mentés Tervezettként`

---

### 2.3 Fellépés részletei, feltételek és rider kezelés (`WF-03`)
* **Bal hasáb (Időrend és helyszín):** Pontos cím, térkép link, időpontok, és `ADMIN` esetén a pénzügyi összesítő.
* **Jobb hasáb — Felső kártya (Fellépési feltételek):**
    * Ellenőrzőlista a feltételekről (pl. *Szerződés aláírva*, *Előleg beérkezett*). `ADMIN` felhasználó pipálhatja a teljesülést.
    * **Státuszváltó gomb (`ADMIN`):** `Állapot váltása: LEKOTOTT`
    * **Validációs hibaüzenet (`400 Bad Request` esetén):** Narancssárga figyelmeztetés, ha van még ki nem pipált kötelező feltétel.
* **Jobb hasáb — Alsó kártya (Technikai rider):**
    * Aktuálisan feltöltött rider neve, mérete és letöltés gomb.
    * `ADMIN` esetén fájlfeltöltő zóna (*PDF vagy DOCX, max. 20 MB*), amely 20 MB feletti fájlnál azonnali hibaüzenetet jelenít meg.