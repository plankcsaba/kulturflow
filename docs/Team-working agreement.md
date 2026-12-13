Ez a dokumentum rögzíti a **KultúrFlow** (Zenekari Fellépés- és Eseménynaptár Rendszer) fejlesztőcsapatának közös munkarendjét, kommunikációs csatornáit, verziókezelési szabályait és a minőségbiztosítási megállapodásokat.

---

# Team Working Agreement — KultúrFlow

## 1. Kommunikáció és Eszközhasználat

A csapat az alábbi eszközöket használja a napi munka és a tervezés során:

| Eszköz | Felhasználási cél | Elvárt reakcióidő / Szokás |
| --- | --- | --- |
| **GitHub** | Forráskód, tervezési dokumentáció (`docs/`), Issue-k, Kanban tábla és Pull Requestek kezelése (az egyetlen hivatalos forrás a beadáshoz). | Folyamatos frissítés minden munkamenet végén. |
| **Messenger csoport** | Napi gyors egyeztetés, azonnali kérdések, illetve jelzés a többieknek, ha új Pull Request nyílt meg review-ra. | Üzenetekre legfeljebb **24 órán belül** reagálunk. |
| **Microsoft Teams** | Heti online csapatmegbeszélések, közös képernyőmegosztásos tervezés, architektúra- és feladategyeztetés. | Heti 1 alkalommal (vagy szükség szerint előre egyeztetett időpontban). |
| **Notion** | Belső munkajegyzetek, piszkozatok, Git puskák, megbeszélési jegyzetek és ötletelés gyűjtőhelye. | A véglegesített anyagok innen kerülnek át Markdown formátumban a GitHub repóba. |

---

## 2. Verziókezelési és Git Branching Szabályok

1. **`main` ág védelme:** Közvetlenül a `main` ágra pusholni **szigorúan tilos** (kivéve az 1. heti kezdeti üres mappastruktúra létrehozását). A `main` ág minden pillanatban működő, átnézett állapotot tükröz.
2. **Kódstop az 1–4. héten:** A tervezési fázis végéig (4. hét) kizárólag tervezési dokumentumok (`docs/`) kerülhetnek a repóba. Alkalmazáskód (`src/`) és konténerfájlok feltöltése csak az 5. héttől engedélyezett.
3. **Feladat-alapú branching:** Minden feladat egy GitHub Issue-ból indul, és saját munkaágon készül el.
    - **Elnevezési konvenció:** `<típus>/<issue-szám>-<rövid-leírás>` (ékezetek és szóköz nélkül, kötőjellel elválasztva).
    - *Példák:* `docs/1-csapatmunka-szabalyzat`, `docs/2-requirements`, `feature/6-utkozesvizsgalat`, `fix/8-teszt-javitas`.
4. **Commit üzenetek:** Rövid, egyértelmű commit üzeneteket használunk egységes előtaggal:
    - `docs:` dokumentáció írása vagy frissítése
    - `feat:` új üzleti logika vagy funkció hozzáadása
    - `test:` egységtesztek írása vagy módosítása
    - `fix:` hibajavítás
    - `chore:` konfiguráció, `.gitignore`, Docker vagy mappastruktúra karbantartása
5. **Titkok védelme:** Jelszavakat, API-kulcsokat és lokális környezeti változókat tartalmazó `.env` fájlokat tilos feltölteni; ezeket a `.gitignore` automatikusan kizárja.

---

## 3. Pull Request (PR) és Code Review Megállapodás

1. **Pull Request nyitása:** Amikor egy csapattag elkészült a saját ágán, Pull Requestet nyit a `main` ág irányába.
2. **Issue összekapcsolása:** A PR leírásában kötelező feltüntetni a lezárandó feladat számát (`Closes #<issue-szám>`), hogy a merge automatikusan frissítse a Kanban táblát.
3. **Kölcsönös Code Review (kötelező `Approve`):**
    - Saját Pull Requestet senki nem fogadhat el és nem olvaszthat be (`merge`) egyedül.
    - A merge-hez **legalább egy másik csapattag** jóváhagyása (`Approve`) szükséges.
    - Új PR nyitásakor a készítő jelez a Messenger csoportban; a csapattársak vállalják, hogy **24–48 órán belül** átnézik és jóváhagyják (vagy javítást kérnek rá).
4. **Mit ellenőrzünk review során?**
    - Dokumentációnál: helyes fájlnév és mappahely (`docs/...`), érthető megfogalmazás, összhang a többi dokumentummal és a zenekari domainnel.
    - Kódnál és teszteknél: üzleti szabályok helyessége (pl. dupla foglalás tiltása, RBAC szűrés), érthető elnevezések, nincs benne `.env` vagy felesleges IDE-fájl (`.idea/`), és lefutnak a tesztek.
5. **Merge és takarítás:** Jóváhagyás után a PR létrehozója végrehajtja a `Merge pull request` műveletet, és törli a feleslegessé vált távoli munkaágat (`Delete branch`).

---

## 4. Feladatkezelés (Kanban) és Definition of Done (DoD)

A GitHub Project Board három aktív oszlopát (`Backlog`, `In Progress`, `Done`) folyamatosan naprakészen tartjuk (a `Ready` és `In review` oszlopokat nem használjuk, a felülvizsgálat közvetlenül a Pull Requesteken zajlik):

- **`Backlog`:** Előkészített, felelőssel (`Assignee`) és címkével (`Label`) ellátott, még el nem kezdett feladatok.
- **`In Progress`:** Az a feladat, amin a felelős éppen aktívan dolgozik a saját branchén, illetve amelynek a Pull Requestje nyitva van.
- **`Done`:** A PR jóváhagyva és bemergelve a `main` ágba, az Issue automatikusan lezárva.

**Definition of Done (Mikor kész egy feladat?):**
Egy Issue akkor tekinthető lezártnak, ha:

- [ ]  A tartalom / kód elkészült és megfelel az Issue elfogadási feltételeinek (*Acceptance Criteria*).
- [ ]  Saját branch-ről Pull Request nyílt `Closes #<szám>` hivatkozással.
- [ ]  Legalább egy másik csapattag átnézte és jóváhagyta (`Approve`).
- [ ]  A módosítás beolvadt a `main` ágba, és a kártya átkerült a `Done` oszlopba.

---

## 5. Elakadások és Problémakezelés

- **Korai jelzés szabálya:** Ha valaki munkahelyi, egyetemi vagy technikai okból elakad egy feladattal és várhatóan nem tudja tartani a heti mérföldkövet, **legkésőbb 24 órával a tervezett határidő előtt** jelzi a Messenger csoportban.
- **Közös megoldás:** Elakadás esetén rövid MS Teams hívásban átnézzük a problémát, vagy megosztjuk a részfeladatot sub-issue-kkal, hogy egyik heti mérföldkő és a **december 19-i** végső leadás se kerüljön veszélybe.