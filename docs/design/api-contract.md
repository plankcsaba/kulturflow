# REST API Szerződés — KultúrFlow

Ez a dokumentum rögzíti a **KultúrFlow** backend REST API végpontjait, kérés/válasz (JSON) struktúráit, szerepkör-alapú jogosultsági szabályait és HTTP státuszkódjait.

---

## 1. Hitelesítés és jogosultságkezelés (RBAC)

* **Alap útvonal:** `/api`
* **Formátum:** `application/json` (kivéve rider feltöltés: `multipart/form-data`)
* **Szerepkör azonosítása:** `Authorization: Bearer <token>` (vagy teszteléshez `X-User-Role: ADMIN | USER` fejléc)
* **Szerepkörök:**
  * `ADMIN`: Teljes olvasási és írási jogosultság, pénzügyi adatok (`fee`, `travelCost`) megtekintése.
  * `USER`: Csak olvasási jogosultság (`GET /api/events`), pénzügyi mezők szerveroldalon szűrve (nem kerülnek a válaszba). Írási műveletre mindig `403 Forbidden` választ kap.

---

## 2. Végpontok összefoglalója

| Metódus | Végpont | Szerepkör | Leírás | Státuszkódok |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/events` | `ADMIN`, `USER` | Fellépések listázása szerepkörfüggő DTO-val | `200`, `401` |
| `POST` | `/api/events` | `ADMIN` | Új fellépés rögzítése ütközésvizsgálattal | `201`, `400`, `403`, `409` |
| `PATCH` | `/api/events/{id}/status` | `ADMIN` | Státusz módosítása (`TERVEZETT` $\rightarrow$ `LEKOTOTT` / `LEMONDVA`) | `200`, `400`, `403`, `404` |
| `PATCH` | `/api/events/{id}/conditions/{condId}` | `ADMIN` | Fellépési feltétel teljesítésének pipálása | `200`, `403`, `404` |
| `POST` | `/api/events/{id}/rider` | `ADMIN` | Technikai rider feltöltése (PDF/DOCX, max. 20 MB) | `201`, `400`, `403`, `404` |

---

## 3. Részletes végpont-specifikációk

### 3.1 `GET /api/events` — Fellépések lekérdezése
Szerepkör alapján eltérő válaszobjektumot ad vissza (`200 OK`).

**Válasz `ADMIN` szerepkör esetén:**
```json
[
  {
    "id": 1,
    "title": "Szatmári Népzenei Est",
    "status": "LEKOTOTT",
    "venue": {
      "id": 10,
      "name": "Művelődési Központ",
      "city": "Mátészalka"
    },
    "arrivalTime": "2026-12-18T16:00:00",
    "soundcheckTime": "2026-12-18T17:00:00",
    "startTime": "2026-12-18T19:00:00",
    "endTime": "2026-12-18T21:30:00",
    "fee": 350000,
    "travelCost": 45000
  }
]
```

**Válasz `USER` szerepkör esetén (pénzügyi mezők teljesen elhagyva):**
```json
[
  {
    "id": 1,
    "title": "Szatmári Népzenei Est",
    "status": "LEKOTOTT",
    "venue": {
      "id": 10,
      "name": "Művelődési Központ",
      "city": "Mátészalka"
    },
    "arrivalTime": "2026-12-18T16:00:00",
    "soundcheckTime": "2026-12-18T17:00:00",
    "startTime": "2026-12-18T19:00:00",
    "endTime": "2026-12-18T21:30:00"
  }
]
```

---

### 3.2 `POST /api/events` — Új fellépés létrehozása
Csak `ADMIN` hívhatja. Mentés előtt lefut a helyszín- és zenekari idősáv-ütközésvizsgálat (a `LEMONDVA` státuszú eseményeket figyelmen kívül hagyva).

**Kérés törzs:**
```json
{
  "title": "Téli Akusztikus Koncert",
  "venueId": 10,
  "arrivalTime": "2026-12-18T18:00:00",
  "soundcheckTime": "2026-12-18T18:30:00",
  "startTime": "2026-12-18T20:00:00",
  "endTime": "2026-12-18T22:00:00",
  "fee": 280000,
  "travelCost": 30000,
  "conditions": [
    { "description": "Szerződés aláírva", "isMandatory": true },
    { "description": "Hangtechnika visszaigazolva", "isMandatory": true }
  ]
}
```

**Sikeres válasz (`201 Created`):** Visszaadja a létrehozott eseményt `TERVEZETT` státusszal.

**Hibaválasz ütközés esetén (`409 Conflict`):**
```json
{
  "error": "BOOKING_CONFLICT",
  "message": "Idősáv-ütközés egy aktív fellépéssel.",
  "conflictingEventId": 1,
  "conflictingEventTitle": "Szatmári Népzenei Est"
}
```

**Hibaválasz jogosulatlan szerepkör esetén (`403 Forbidden`):**
```json
{
  "error": "ACCESS_DENIED",
  "message": "Csak ADMIN szerepkörű felhasználó rögzíthet vagy módosíthat fellépést."
}
```

---

### 3.3 `PATCH /api/events/{id}/status` — Státuszváltás
**Kérés törzs:**
```json
{
  "status": "LEKOTOTT"
}
```

**Hibaválasz teljesítetlen kötelező feltételek esetén (`400 Bad Request`):**
```json
{
  "error": "UNFULFILLED_CONDITIONS",
  "message": "A fellépés nem állítható LEKOTOTT státuszra, mert vannak teljesítetlen kötelező feltételek.",
  "missingConditions": ["Szerződés aláírva"]
}
```

---

### 3.4 `POST /api/events/{id}/rider` — Technikai rider feltöltése
* **Formátum:** `multipart/form-data`, mező neve: `file`
* **Engedélyezett típusok:** `.pdf`, `.docx`
* **Maximális méret:** `25 MB` (`26 214 400` bájt)
* **Sikeres válasz (`201 Created`):** Metaadatok (`id`, `fileName`, `fileSizeBytes`, `uploadedAt`).
* **Hibaválasz (`400 Bad Request`):** Ha a fájl mérete meghaladja a 20 MB-ot, vagy nem támogatott a kiterjesztése.