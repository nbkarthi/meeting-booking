-- =============================================================
--  Meeting Room Booking System — Phase 1
--  Database : SQLite (via Spring Boot / spring-jdbc or JPA)
--  File     : schema.sql
--  Location : src/main/resources/schema.sql
--             (Spring Boot auto-runs this on startup when
--              spring.sql.init.mode=always is set)
-- =============================================================

-- -------------------------------------------------------------
-- NOTE: SQLite does NOT support:
--   • ALTER TABLE ADD CONSTRAINT (after table creation)
--   • EXCLUDE USING GIST (PostgreSQL-only)
--   • TIMESTAMPTZ (use TEXT in ISO-8601 or INTEGER epoch)
--   Overlap prevention is handled at the APPLICATION layer
--   via a SELECT-before-INSERT conflict check in the service.
-- -------------------------------------------------------------

PRAGMA foreign_keys = ON;
-- SQLite disables FK enforcement by default.
-- Spring Boot must run this PRAGMA each connection.
-- Add to application.properties:
--   spring.datasource.hikari.connection-init-sql=PRAGMA foreign_keys=ON

-- =============================================================
-- TABLE: rooms
-- =============================================================
CREATE TABLE IF NOT EXISTS rooms (
                                     id         INTEGER PRIMARY KEY AUTOINCREMENT,
                                     name       TEXT    NOT NULL,
                                     capacity   INTEGER,                          -- optional, useful Phase 2+
                                     created_at TEXT    NOT NULL
                                     DEFAULT (strftime('%Y-%m-%dT%H:%M:%SZ', 'now')),

    CONSTRAINT uq_room_name UNIQUE (name)
    );

-- =============================================================
-- TABLE: bookings
-- =============================================================
CREATE TABLE IF NOT EXISTS bookings (
                                        id         INTEGER PRIMARY KEY AUTOINCREMENT,
                                        room_id    INTEGER NOT NULL,
                                        title      TEXT    NOT NULL,

    -- Stored as ISO-8601 text: '2025-06-10T09:00:00Z'
    -- Use LocalDateTime / OffsetDateTime in Java; map via @Column
                                        start_time TEXT    NOT NULL,
                                        end_time   TEXT    NOT NULL,

    -- 'confirmed' | 'cancelled' | 'pending'
                                        status     TEXT    NOT NULL DEFAULT 'confirmed',

                                        created_at TEXT    NOT NULL
                                        DEFAULT (strftime('%Y-%m-%dT%H:%M:%SZ', 'now')),

    -- ── Referential integrity ──────────────────────────────
    CONSTRAINT fk_booking_room
    FOREIGN KEY (room_id) REFERENCES rooms (id)
    ON DELETE RESTRICT,                      -- don't delete a room with bookings

-- ── Sanity check: end must be after start ──────────────
    CONSTRAINT chk_time_order
    CHECK (end_time > start_time),

    -- ── Status must be a known value ───────────────────────
    CONSTRAINT chk_status
    CHECK (status IN ('confirmed', 'cancelled', 'pending'))
    );

-- =============================================================
-- INDEXES
-- (SQLite query planner uses these for the overlap-check query)
-- =============================================================

-- Fast lookup: all bookings for a specific room
CREATE INDEX IF NOT EXISTS idx_bookings_room_id
    ON bookings (room_id);

-- Fast lookup: bookings filtered by status (for conflict check)
CREATE INDEX IF NOT EXISTS idx_bookings_room_status
    ON bookings (room_id, status);

-- Fast time-range scans per room
CREATE INDEX IF NOT EXISTS idx_bookings_room_time
    ON bookings (room_id, start_time, end_time);

-- =============================================================
-- OVERLAP CONFLICT CHECK  (run this in BookingService.java
--  BEFORE every INSERT to enforce double-booking prevention)
-- =============================================================
--
--  SELECT COUNT(*) FROM bookings
--  WHERE  room_id   = :roomId
--    AND  status    = 'confirmed'
--    AND  start_time < :endTime      -- existing starts before new ends
--    AND  end_time   > :startTime;   -- existing ends   after  new starts
--
--  If COUNT > 0  → REJECT (conflict)
--  If COUNT = 0  → INSERT (safe)
--
-- Half-open interval logic [start, end):
--   back-to-back bookings (e.g. 09:00–10:00 and 10:00–11:00)
--   do NOT conflict because:  10:00 < 10:00 is FALSE  ✓
-- =============================================================


-- =============================================================
-- SAMPLE SEED DATA  (comment out if loading from CSV instead)
-- =============================================================

INSERT OR IGNORE INTO rooms (name, capacity) VALUES
    ('Boardroom A',  10),
    ('Boardroom B',  10),
    ('Focus Room 1',  4),
    ('Focus Room 2',  4),
    ('Training Hall', 30);

-- Existing confirmed bookings (Phase 1 baseline)
INSERT OR IGNORE INTO bookings (room_id, title, start_time, end_time, status) VALUES
    (1, 'Q2 Planning',        '2025-06-10T09:00:00Z', '2025-06-10T10:00:00Z', 'confirmed'),
    (1, 'Design Review',      '2025-06-10T11:00:00Z', '2025-06-10T12:00:00Z', 'confirmed'),
    (2, 'Sprint Standup',     '2025-06-10T09:30:00Z', '2025-06-10T10:00:00Z', 'confirmed'),
    (3, '1-on-1: Alice',      '2025-06-10T14:00:00Z', '2025-06-10T14:30:00Z', 'confirmed'),
    (5, 'New Hire Onboarding','2025-06-10T09:00:00Z', '2025-06-10T17:00:00Z', 'confirmed');
