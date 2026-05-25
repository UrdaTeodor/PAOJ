CREATE TABLE IF NOT EXISTS members
(
    id        INTEGER PRIMARY KEY AUTOINCREMENT,
    name      TEXT    NOT NULL,
    email     TEXT    NOT NULL,
    age       INTEGER NOT NULL,
    height_cm REAL
);

CREATE TABLE IF NOT EXISTS trainers
(
    id        INTEGER PRIMARY KEY AUTOINCREMENT,
    name      TEXT NOT NULL,
    email     TEXT NOT NULL,
    specialty TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS exercises
(
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    name          TEXT NOT NULL,
    muscle_group  TEXT NOT NULL,
    exercise_type TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS workouts
(
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    member_id    INTEGER NOT NULL,
    workout_date TEXT    NOT NULL,
    duration_min INTEGER NOT NULL,
    notes        TEXT,
    FOREIGN KEY (member_id) REFERENCES members (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS workout_exercises
(
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    workout_id  INTEGER NOT NULL,
    exercise_id INTEGER NOT NULL,
    sets        INTEGER NOT NULL,
    reps        INTEGER NOT NULL,
    weight_kg   REAL,
    FOREIGN KEY (workout_id) REFERENCES workouts (id) ON DELETE CASCADE,
    FOREIGN KEY (exercise_id) REFERENCES exercises (id)
);

CREATE TABLE IF NOT EXISTS goals
(
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    member_id    INTEGER NOT NULL,
    goal_type    TEXT    NOT NULL,
    target_value REAL    NOT NULL,
    deadline     TEXT    NOT NULL,
    status       TEXT    NOT NULL,
    FOREIGN KEY (member_id) REFERENCES members (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS measurements
(
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    member_id        INTEGER NOT NULL,
    measurement_date TEXT    NOT NULL,
    weight_kg        REAL    NOT NULL,
    body_fat_pct     REAL,
    FOREIGN KEY (member_id) REFERENCES members (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS nutrition_logs
(
    id        INTEGER PRIMARY KEY AUTOINCREMENT,
    member_id INTEGER NOT NULL,
    log_date  TEXT    NOT NULL,
    calories  INTEGER NOT NULL,
    protein_g REAL,
    carbs_g   REAL,
    fats_g    REAL,
    FOREIGN KEY (member_id) REFERENCES members (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS achievements
(
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    member_id     INTEGER NOT NULL,
    title         TEXT    NOT NULL,
    awarded_date  TEXT    NOT NULL,
    FOREIGN KEY (member_id) REFERENCES members (id) ON DELETE CASCADE
);
