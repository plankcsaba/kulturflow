# Relációs Adatmodell — KultúrFlow

Ez a dokumentum rögzíti a **KultúrFlow** relációs (SQL) adatbázisának táblaszerkezetét, megszorításait és üzleti szabályokhoz kapcsolódó mezőit. A modell közvetlenül kiszolgálja a kettős ütközésvizsgálatot (`AD-01`), a szerepkör-alapú hozzáférést (`AD-02`) és a fellépési feltételek kezelését (`AD-05`).

---

## 1. Táblák és mezők részletezése

### `users` (Felhasználók és szerepkörök)
| Mező | Típus | Megszorítás | Leírás |
| :--- | :--- | :--- | :--- |
| `id` | `INT` | `PRIMARY KEY, AUTO_INCREMENT` | Egyedi felhasználói azonosító |
| `username` | `VARCHAR(120)` | `NOT NULL, UNIQUE` | Bejelentkezési név |
| `password_hash` | `VARCHAR(255)` | `NOT NULL` | Titkosított jelszó |
| `role` | `VARCHAR(20)` | `NOT NULL` | Szerepkör: `ADMIN` (zenekarvezető) vagy `USER` (tag/technikus) |

### `venues` (Helyszínek)
| Mező | Típus | Megszorítás | Leírás |
| :--- | :--- | :--- | :--- |
| `id` | `INT` | `PRIMARY KEY, AUTO_INCREMENT` | Egyedi helyszín azonosító |
| `name` | `VARCHAR(150)` | `NOT NULL` | Helyszín megnevezése (pl. művelődési ház, fesztiválszínpad) |
| `city` | `VARCHAR(100)` | `NOT NULL` | Település |
| `address` | `VARCHAR(255)` | `NOT NULL` | Pontos cím |

### `events` (Fellépések és idősávok)
| Mező | Típus | Megszorítás | Leírás |
| :--- | :--- | :--- | :--- |
| `id` | `INT` | `PRIMARY KEY, AUTO_INCREMENT` | Egyedi fellépés azonosító |
| `title` | `VARCHAR(200)` | `NOT NULL` | Rendezvény / koncert neve |
| `status` | `VARCHAR(20)` | `NOT NULL, DEFAULT 'TERVEZETT'` | Állapot: `TERVEZETT`, `LEKOTOTT`, `LEMONDVA` |
| `arrival_time` | `TIMESTAMP` | `NOT NULL` | Érkezés / beállás kezdete (ütközésvizsgálat kezdőpontja) |
| `soundcheck_time` | `TIMESTAMP` | `NULL` | Hangbeállás tervezett időpontja |
| `start_time` | `TIMESTAMP` | `NOT NULL` | Koncert kezdési időpontja |
| `end_time` | `TIMESTAMP` | `NOT NULL` | Koncert / bontás vége (ütközésvizsgálat végpontja) |
| `fee` | `DECIMAL(12,2)` | `NULL` | Zenekari gázsi (HUF) — kizárólag `ADMIN` számára látható |
| `travel_cost` | `DECIMAL(12,2)` | `NULL` | Útiköltség (HUF) — kizárólag `ADMIN` számára látható |
| `venue_id` | `INT` | `NOT NULL, FOREIGN KEY -> venues(id)` | Kapcsolódó helyszín |
| `created_by` | `INT` | `NOT NULL, FOREIGN KEY -> users(id)` | Rögzítő `ADMIN` felhasználó |

### `event_conditions` (Fellépési feltételek)
| Mező | Típus | Megszorítás | Leírás |
| :--- | :--- | :--- | :--- |
| `id` | `INT` | `PRIMARY KEY, AUTO_INCREMENT` | Egyedi feltétel azonosító |
| `event_id` | `INT` | `NOT NULL, FOREIGN KEY -> events(id)` | Kapcsolódó fellépés (`ON DELETE CASCADE`) |
| `description` | `VARCHAR(255)` | `NOT NULL` | Feltétel leírása (pl. „Szerződés aláírva”, „Előleg beérkezett”) |
| `is_mandatory` | `BOOLEAN` | `NOT NULL, DEFAULT TRUE` | Kötelező-e a `LEKOTOTT` státuszra váltáshoz |
| `is_fulfilled` | `BOOLEAN` | `NOT NULL, DEFAULT FALSE` | Teljesült-e a feltétel |

### `technical_riders` (Technikai riderek)
| Mező | Típus | Megszorítás | Leírás |
| :--- | :--- | :--- | :--- |
| `id` | `INT` | `PRIMARY KEY, AUTO_INCREMENT` | Egyedi dokumentum azonosító |
| `event_id` | `INT` | `NOT NULL, UNIQUE, FOREIGN KEY -> events(id)` | Kapcsolódó fellépés (1:1 kapcsolat) |
| `file_name` | `VARCHAR(255)` | `NOT NULL` | Eredeti fájlnév (pl. `stageplot-2026.pdf`) |
| `content_type` | `VARCHAR(100)` | `NOT NULL` | MIME típus (`application/pdf`, `application/vnd.openxmlformats-officedocument.wordprocessingml.document`) |
| `file_size_bytes` | `BIGINT` | `NOT NULL, CHECK (file_size_bytes <= 20971520)` | Fájlméret bájtban (maximum 20 MB) |
| `storage_path` | `VARCHAR(500)` | `NOT NULL` | Fájl elérési útja a Docker volume-ban |
| `uploaded_at` | `TIMESTAMP` | `NOT NULL` | Feltöltés időbélyege |

---

## 2. Adatbázis-szintű integritási szabályok

1. **Idősáv-validáció:** Minden rekordnál teljesülnie kell az `arrival_time <= start_time < end_time` feltételnek.
2. **Ütközésvizsgálat:** Két aktív esemény (`status <> 'LEMONDVA'`) akkor ütközik, ha az `[arrival_time, end_time]` intervallumaik átfednek (`existing.arrival_time < new.end_time AND existing.end_time > new.arrival_time`). A tiltás egyszerre érvényes ugyanarra a `venue_id`-ra és a zenekar teljes naptárára.
3. **Állapotátmenet:** Egy `TERVEZETT` esemény csak akkor állítható `LEKOTOTT` státuszra, ha az adott `event_id`-hoz tartozó összes `is_mandatory = TRUE` feltételnél `is_fulfilled = TRUE`.