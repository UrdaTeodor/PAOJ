# Fitness Tracker - Proiect Paoj 2026


## Continut

### Etapa I

**12+ actiuni in meniu** (24 in total):
1. Add member / 2. List members
3. Add trainer / 4. List trainers
5. Add exercise / 6. List exercises / 7. Report grouped by muscle group
8. Create workout / 9. Add exercise to workout / 10. List workouts for member / 11. List exercises for workout
12. Set goal / 13. List goals for member / 14. Update goal status / 15. List active goals
16. Add measurement / 17. List measurements / 18. Average weight report
19. Add nutrition entry / 20. Daily calories report
21. Award achievement / 22. List achievements
23. Delete member / 24. Delete workout

**10+ entitati / clase:**
- `Printable` (interfata)
- `User` (clasa abstracta) -> `Member`, `Trainer` (ierarhie de mostenire)
- `Exercise`, `Workout`, `WorkoutExercise`, `FitnessGoal`
- `BodyMeasurement`, `NutritionLog`, `Achievement`

**Enums:** `GoalType`, `GoalStatus`, `MuscleGroup`, `ExerciseType`

**Colectii:**
- `List<T>` (ArrayList) in toate repository-urile
- `TreeMap<MuscleGroup, List<Exercise>>` in `ExerciseService` (colectie sortata)
- `TreeMap<LocalDate, Integer>` in `NutritionService` pentru raportul de calorii
- `Map<ExerciseType, Long>` cu `Collectors.counting()`
- Sortari cu `Comparator` pentru goluri si workout-uri

**Exception handling:** `EntityNotFoundException`, `ValidationException`,
`DeleteNotAllowedException`, `InvalidStateException` + try/catch in `Main.run()`.

###  II

- Schema SQLite cu 9 tabele si chei straine (`src/main/resources/schema.sql`)
- CRUD complet pentru 9 entitati (Members, Trainers, Exercises, Workouts,
  WorkoutExercises, Goals, Measurements, NutritionLogs, Achievements)
- Strat DAO/Repository separat de Service (pachetele `repository/` si `service/`)
- `AuditService` singleton scrie in `audit.csv` la fiecare actiune
  (`actiune,timestamp` cu ISO-8601)

###  III 

- **Unit testing (JUnit 5 + Mockito):** 18 teste in
  `MemberServiceTest`, `GoalServiceTest`, `ExerciseServiceTest`, `NutritionServiceTest`
- **Streams API (5+ utilizari):** `groupingBy`, `counting`, `summingInt`,
  `averagingInt`, `filter`, `sorted`, `mapToInt`/`mapToDouble` in
  `ExerciseService`, `WorkoutService`, `GoalService`, `MeasurementService`, `NutritionService`

## Structura proiect

```
proiect-fitness/
├── pom.xml
├── README.md
├── lib/                     
├── src/
│   ├── main/
│   │   ├── java/ro/unibuc/fitness/
│   │   │   ├── Main.java                (meniu consola)
│   │   │   ├── config/                  (ConfigLoader, DatabaseConnection, etc.)
│   │   │   ├── exception/               (4 exceptii custom)
│   │   │   ├── model/                   (entitati + enums + interfata)
│   │   │   ├── repository/              (9 repositories - JDBC pur)
│   │   │   └── service/                 (8 services + AuditService singleton)
│   │   └── resources/
│   │       ├── application.properties   (db.url=jdbc:sqlite:fitness.db)
│   │       └── schema.sql               (DDL pt 9 tabele)
│   └── test/java/ro/unibuc/fitness/service/   (18 teste JUnit)
├── fitness.db               (generat la prima rulare)
└── audit.csv                (generat la fiecare actiune)
```

## Arhitectura aplicatiei

Aplicatia respecta pattern-ul de straturi (layered architecture). Fluxul unei
operatiuni porneste din `Main` si coboara prin straturi pana la baza de date:

```
   Main.java          (consola, meniu, citire input)
       |
       v
   service/           validari, reguli de business, audit
       |
       v
   repository/        acces la baza de date (JDBC + SQL)
       |
       v
   config/            conexiune SQLite, schema, properties
       |
       v
   fitness.db
```


