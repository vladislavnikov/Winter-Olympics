# Winter Olympics – Business Logic

## 1. Athletes

### Data Model
| Field | Type | Rules |
|-------|------|-------|
| name | String | Required, 2–100 chars |
| country | String | Required |
| gender | Enum (MALE/FEMALE) | Required for competition |
| dateOfBirth | LocalDate | Required for competition |
| keycloakUserId | String | Unique, set on first login |

### Rules
- An athlete record is **auto-created** on first login with `country = "Unknown"` and null gender/dateOfBirth
- Athlete must **complete their profile** (gender + dateOfBirth) before entering any competition
- An athlete can **only edit/delete their own profile** — admins can edit/delete any
- Athletes are **visible publicly** without login

---

## 2. Competitions

### Types
- **SKI_SLALOM** — two-run race
- **BIATHLON** — cross-country skiing + shooting

### Data Model
| Field | Applies to | Rules |
|-------|-----------|-------|
| name | Both | Required |
| type | Both | SKI_SLALOM or BIATHLON |
| gender | Both | MALE or FEMALE |
| minAge | Both | Minimum age to participate |
| qualifiersPerRun2 | Slalom only | How many advance to Run 2 |
| numLaps | Biathlon only | Number of ski laps |
| shootingStages | Biathlon only | Number of shooting stages |
| penaltySeconds | Biathlon only | Seconds added per missed shot |

### Validation
- Slalom must have `qualifiersPerRun2`
- Biathlon must have `numLaps`, `shootingStages`, and `penaltySeconds`
- Only **ADMIN** can create, edit, or delete competitions

---

## 3. Eligibility Check (both sports)

Before saving any result, the system verifies:

1. **Gender match** — athlete's gender must match competition gender
2. **Minimum age** — athlete's age (calculated from dateOfBirth) must be ≥ competition's minAge
3. **Profile complete** — gender and dateOfBirth must not be null
4. **No duplicate** — athlete cannot have two results in the same competition

---

## 4. Ski Slalom

### Flow
```
All athletes → Run 1 → Top N qualify → Run 2 → Final Ranking
```

### Run 1
- Every registered athlete completes Run 1
- Time measured in seconds (precision: 3 decimal places)
- Athlete can be marked **DNF** (Did Not Finish) — stored as null time
- DNF athletes are **excluded** from Run 1 ranking and do not advance

### Qualification for Run 2
- After Run 1, the top `qualifiersPerRun2` athletes (by fastest time) advance
- Athletes are checked against Run 1 ranking — must appear within the top N
- DNF in Run 1 → cannot enter Run 2

### Run 2
- Only qualified athletes participate
- Per the rules: slowest Run 1 athletes start first (reverse order)
- Athlete can be marked DNF in Run 2

### Final Ranking
- Ranked by **sum of Run 1 + Run 2 times** (ascending)
- Athletes with DNF in either run are **excluded** from final ranking
- Athletes with no Run 2 time yet are also excluded
- Winner = lowest total time

### Total Time Formula
```
totalTime = run1Time + run2Time  (rounded to 3 decimal places)
Returns null if: dnfRun1 = true OR dnfRun2 = true OR run2Time is null
```

---

## 5. Biathlon

### Flow
```
Athlete skis N laps with shooting stages → misses add penalty → ranked by total time
```

### Result Entry
- Admin enters: `skiTime` (seconds) and `missedShots` (integer ≥ 0)
- Maximum missed shots = `shootingStages × 5` (5 shots per stage)
- Athlete can be marked **DNF**

### Penalty Calculation
```
penaltyTime = missedShots × penaltySeconds
totalTime   = skiTime + penaltyTime  (rounded to 3 decimal places)
Returns null if: dnf = true OR skiTime is null
```

### Example
```
skiTime = 1800.000s, missedShots = 3, penaltySeconds = 60
penaltyTime = 3 × 60 = 180s
totalTime   = 1800.000 + 180 = 1980.000s
```

### Final Ranking
- Ranked by **totalTime** ascending
- DNF athletes are **excluded**
- Winner = lowest total time

---

## 6. Medals

### Assignment
- **Gold** → 1st place
- **Silver** → 2nd place
- **Bronze** → 3rd place
- Medals are awarded per competition (slalom and biathlon each give 3 medals)

### Medal Table
- Grouped by **country**
- Sorted by: Gold desc → Silver desc → Bronze desc
- Shows: gold count, silver count, bronze count, total

---

## 7. Olympics Statistics

Calculated across all competitions and athletes:

| Stat | How calculated |
|------|---------------|
| Average Age | Mean age of all athletes with non-null dateOfBirth |
| Youngest Medalist | Medalist with latest dateOfBirth |
| Oldest Medalist | Medalist with earliest dateOfBirth |
| Medal Table | See section 6 |

- Athletes with null dateOfBirth are **skipped** in age calculations
- Statistics are **publicly accessible** (no login required)

---

## 8. User Roles & Permissions

| Action | Public | ATHLETE | ADMIN |
|--------|--------|---------|-------|
| View athletes, competitions, results | ✅ | ✅ | ✅ |
| View medal table & statistics | ✅ | ✅ | ✅ |
| Register account | ✅ | — | — |
| Edit/delete own profile | ❌ | ✅ | ✅ |
| Edit/delete any athlete | ❌ | ❌ | ✅ |
| Create/edit/delete competitions | ❌ | ❌ | ✅ |
| Enter slalom/biathlon results | ❌ | ❌ | ✅ |

---

## 9. Error Handling

| Situation | Exception | HTTP |
|-----------|-----------|------|
| Resource not found (athlete, competition, result) | ResourceNotFoundException | 404 |
| Business rule violation (wrong gender, too young, duplicate) | BusinessException | 400 |
| Editing/deleting another athlete's profile | AccessDeniedException | 403 |
| Validation failure (blank name, invalid date) | MethodArgumentNotValidException | 400 |
| Unauthorized access to admin endpoint | AccessDeniedException (Spring) | 403 |

All errors render a custom HTML error page with message, path, and timestamp.
