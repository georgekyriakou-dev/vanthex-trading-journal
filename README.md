# VANTHEX Trading Journal

A Java 21 console application for recording closed trades and analysing the results.

It is an AI-assisted portfolio project by a university engineering student, built to practise object-oriented design, exact decimal arithmetic, the Stream API and automated testing.

[![Watch the 70-second demo](docs/media/poster.jpg)](docs/media/vanthex-trading-journal-demo.mp4)

**[Watch the 70-second demo](docs/media/vanthex-trading-journal-demo.mp4)** (720p, captioned). The console session in the video is a real recording with its timing edited. The diagrams and charts are motion graphics, not a graphical interface.

## What it does

- Adds, lists, finds and deletes trades by unique ID.
- Stores the currency pair, direction, lot size, realised profit or loss, and entry time.
- Counts winning, losing and break-even trades, and totals profit, loss and net result.
- Calculates win rate, profit factor, average profit and loss, and the best and worst trade.
- Groups results by currency pair and identifies the best and worst pair.
- Rejects invalid trades and duplicate IDs, and recovers from malformed console input.

## Quick start

You need JDK 21 or later and Maven.

```bash
mvn clean package
java -jar target/vanthex-trading-journal-1.0.0.jar
```

In IntelliJ IDEA, open the folder that contains `pom.xml`, select JDK 21 and run `com.vanthex.trading.app.Main`.

## Example

Two closed trades, a EUR/USD profit of 90 and a USD/JPY loss of 50, produce:

```text
=== BASIC ANALYTICS ===
Total Trades: 2
Winning Trades: 1
Losing Trades: 1
Break-even Trades: 0
Total Profit: 90
Total Loss: -50
Net Profit: 40

=== ADVANCED ANALYTICS ===
Win Rate: 50.00%
Profit Factor: 1.80
```

This is an excerpt. The full session is in [docs/demo-output.txt](docs/demo-output.txt).

## Architecture

```mermaid
flowchart LR
    Main["Main<br/>console input and output"] -->|adds, finds, removes| TradeManager["TradeManager<br/>owns the list of trades"]
    Main -->|requests results| TradeAnalytics["TradeAnalytics<br/>calculates"]
    TradeAnalytics -->|getAllTrades returns a copy| TradeManager
    TradeManager --> Trade["Trade<br/>validated, final fields"]
    Trade --> TradeType["TradeType<br/>BUY or SELL"]
```

| Package | Classes | Responsibility |
| --- | --- | --- |
| `app` | `Main` | Console menu, input parsing and error messages |
| `service` | `TradeManager`, `TradeAnalytics` | Trade collection and calculations |
| `model` | `Trade`, `TradeType` | Validated trade data |

## Design decisions

**`BigDecimal` for money.** With `double`, `0.1 + 0.2` gives `0.30000000000000004`. Profit and loss use `BigDecimal`, and every `BigDecimal` division states its scale and rounding mode. Lot size and win rate are not money, so they use `double`.

**A `Trade` cannot be created in an invalid state.** The constructor rejects a non-positive ID, a blank currency pair, an invalid lot size and missing values. All fields are `private final`.

**The list stays private.** `TradeManager.getAllTrades()` returns a new list, so callers cannot add to or clear the journal's own collection.

**Streams for calculations.** Total profit, for example, is a filter, a map and a reduction:

```java
public BigDecimal getTotalProfit() {
    return manager.getAllTrades().stream()
            .filter(t -> t.isWinning())
            .map(t -> t.getProfitLoss())
            .reduce(BigDecimal.ZERO, BigDecimal::add);
}
```

![Stream pipeline: winning trades pass the filter, the others are dropped](docs/media/stream-pipeline.jpg)

**`Optional` for missing results.** An empty journal has no best trade or best pair, so those methods return an empty `Optional` instead of `null`.

## Calculation rules

| Measure | Rule |
| --- | --- |
| Net profit | Total profit plus total loss, where losses are negative |
| Win rate | Winning trades divided by all trades, including break-even trades |
| Profit factor | Total profit divided by the absolute total loss, to two decimals with `HALF_UP` |
| Averages | Two decimals with `HALF_UP` |

With no losing trades, `getProfitFactor()` returns zero as a marker and the console shows `N/A`.

## Tests

The project has 36 JUnit 5 tests covering validation, collection operations, analytics and console sessions. All 36 passed with `mvn clean test` on JDK 21 on 30 December 2026. See [TESTING.md](TESTING.md).

## Limitations

- Trades are held in memory and are lost when the application exits.
- Profit and loss are entered by hand and assumed to be in one account currency.
- Currency pair names are normalised but not checked against real markets.
- There is no live market data, broker connection or automated trading.

File or database storage is the next planned step.

This is an educational project. It is not financial advice.
