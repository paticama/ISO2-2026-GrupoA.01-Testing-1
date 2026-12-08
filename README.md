# ISO2-2026-GrupoA.01-Testing-1
Testing problem 1: Antonio Natán Fechete Carpea &amp; Patricia Camacho Rivallo

**ET.02.02 First Problem.** Step 1 (implement the program) was done by Pair 1: Antonio Natán Fechete Carpea & Patricia Camacho Rivallo.

The program takes the entry and exit times of a parking ticket and returns the cost of the stay.

## Business rules

- The first **30 minutes** of the stay are free.
- After that, every minute costs **0.05**.
- Each day costs at most **20**.
- An exception (`InvalidStayException`) is thrown if the entry or exit time is `null`,
  or if the exit time is earlier than the entry time. The check is done in the
  `ParkingStay` constructor.

## Date validation

`DateValidator` checks that the day exists in its month and year ([issue #1](https://github.com/paticama/ISO2-2026-GrupoA.01-Testing-1/issues/1)).

| Month | Days |
|---|---|
| January, March, May, July, August, October, December | 31 |
| April, June, September, November | 30 |
| February in a leap year | 29 |
| February in a common year | 28 |

- A year is a leap year if it is divisible by 4 and not by 100, or if it is divisible by 400
  (2028 and 2000 are leap years; 2026 and 1900 are not).
- Valid years go from 1 to 9999.
- `isValidDate(day, month, year)` returns `true` or `false`.
- `validate(day, month, year)` throws `InvalidDateException` with the reason.
- The console shows the reason and asks for the date again:

```
Entry time (dd/MM/yyyy HH:mm): 30/02/2026 09:00
Error: Invalid date 30/02/2026: the day must be between 1 and 28
```

If the input is closed before both times are typed, the program shows an error and ends.

## Design decisions

The statement leaves some points open. We decided:

| Question | Decision |
|---|---|
| Which minutes are charged after the free period? | Only the minutes after the first 30. A 31-minute stay costs 0.05. |
| What is a "day" for the cap of 20? | A block of 24 hours counted from the entry time. |
| Stays longer than one day | Each complete 24-hour block costs 20. The minutes left over cost 0.05 each, up to 20. |
| Are the 30 free minutes applied every day? | No, only once, at the start of the stay. |
| Seconds | Only whole minutes are charged; leftover seconds are free. The console only accepts minutes. |
| Entry time equal to exit time | Allowed. The cost is 0.00. |
| Money type | `BigDecimal`, always with 2 decimal places, to avoid rounding errors. |

### Examples

| Stay length | Cost |
|---|---|
| 0 min | 0.00 |
| 30 min | 0.00 |
| 31 min | 0.05 |
| 1 h (60 min) | 1.50 |
| 7 h 10 min (430 min) | 20.00 (400 min × 0.05, exactly the cap) |
| 7 h 11 min (431 min) | 20.00 (capped) |
| 24 h (1440 min) | 20.00 |
| 24 h 1 min (1441 min) | 20.05 |
| 48 h (2880 min) | 40.00 |

## Project structure

Domain logic and user interface are separated. The `domain` package never uses the console.

```
src/main/java/iso2/grupoa01/parking/
├── App.java                      Entry point: creates the objects and starts the program
├── domain/
│   ├── ParkingStay.java          Entry and exit times; validates them in the constructor
│   ├── ParkingFeeCalculator.java calculateCost(entry, exit): applies the business rules
│   ├── InvalidStayException.java Exception for invalid stays
│   ├── DateValidator.java        Checks days per month and leap years
│   └── InvalidDateException.java Exception for dates that do not exist
└── ui/
    ├── ConsoleInput.java         Reads dates from the console (Spanish format dd/MM/yyyy HH:mm)
    ├── ConsoleOutput.java        Writes messages, results and errors
    └── ParkingConsole.java       Asks for the times and shows the cost or the error
```

Notes for testing:

- Every condition is a small method that returns `boolean` (for example
  `isExitBeforeEntry`, `isWithinFreePeriod`, `exceedsDailyCap`). They are
  package-private, so tests in the same package can call them directly.
- `ConsoleInput` and `ConsoleOutput` receive the input/output streams in their
  constructors, so tests can use text instead of the keyboard and capture what is printed.

## Step 3 - JUnit tests (Pair 3)

Step 3 (JUnit implementation) was done by Pair 3: Rafael Camilo Rubio Quintero & Alba de la Mata Domínguez.
The tests implement the test case design of Pair 2 (document `ISO2-2026-GrupoA01-Testing-P1`).
Each test class sits in the same package as the class it tests, so it can call the
package-private helpers. Inside each class, `@Nested` groups follow the sections of the
design document, and every test shows its ID (`TC-…`, `DC-…`, `MC-…`) in its display name.

| Test class | Units | Design sections covered |
|---|---|---|
| `domain/ParkingStayTest` | U1, U2 | 4, 6 (TC-U1-01..06), 7 (12 pairs), 8 (DC-01..03), 9 (MC-01..03) |
| `domain/ParkingFeeCalculatorTest` | U3, U4 | 6 (TC-U3-01..13), 7 (44 + 2 tests), U4 helpers (29), 8 (DC-04..08) |
| `domain/DateValidatorTest` | U9, U10, U11 | 6 (TC-U9, TC-U10, TC-U11), 7 (42 + 30 + 36), 8 (DC-16..36), 9 (MC-04..25) |
| `domain/InvalidStayExceptionTest` | U8 | 2 messages |
| `domain/InvalidDateExceptionTest` | U12 | 2 messages |
| `ui/ConsoleInputTest` | U5 | 22 input lines, 8 (DC-09..10) |
| `ui/ConsoleOutputTest` | U7 | 13 values |
| `ui/ParkingConsoleTest` | U6 | 6 (TC-U6-01..05), 7 (9 Latin-square + 2 EOF), 8 (DC-11..15) |

Result: 402 tests, 0 failures. JaCoCo: 100% of lines and branches in every class
except `App` (wiring only, excluded from the test design).

## Build and run

No Maven installation is needed; the Maven Wrapper (`mvnw`) downloads it the first time.

```bash
./mvnw clean verify                                          # compile, run tests and build the jar
java -jar target/ISO2-2026-GrupoA.01-Testing-1-1.0.0-SNAPSHOT.jar
```

On Windows use `mvnw.cmd` instead of `./mvnw`.

Example session:

```
=== Parking cost calculator ===
Entry time (dd/MM/yyyy HH:mm): 15/12/2026 09:00
Exit time (dd/MM/yyyy HH:mm): 15/12/2026 10:00
Total cost: 1.50
```

Reports after `./mvnw test`:

- Test results (Surefire): `target/surefire-reports/`
- Coverage (JaCoCo): `target/site/jacoco/index.html`
