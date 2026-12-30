# Testing

Run every test from the project root:

```bash
mvn clean test
```

## Coverage by class

| Test class | Tests | What it checks |
| --- | ---: | --- |
| `TradeTest` | 9 | Stored values, pair normalisation, win/loss/break-even classification, constructor validation |
| `TradeManagerTest` | 7 | Adding, finding and removing trades, duplicate IDs, null input, defensive copy |
| `TradeAnalyticsTest` | 16 | Counts, totals, win rate, profit factor, averages, rounding, grouping, empty journal |
| `MainTest` | 4 | Complete console sessions, invalid input, input that ends early |
| **Total** | **36** | |

## Latest result

30 December 2026, JDK 21, Maven Surefire 3.5.2, JUnit Jupiter 5.11.4:

```text
Tests run: 36, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Passing tests show that these cases behave as expected. They do not prove that the application has no other defects.

## Example

```java
@Test
void rejectsNull() {
    TradeManager manager = new TradeManager();
    assertFalse(manager.addTrade(null));
    assertEquals(0, manager.getTotalTrades());
}
```

The test creates an empty manager, tries to add `null`, then checks that it was refused and nothing was stored.
