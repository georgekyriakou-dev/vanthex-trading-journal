package com.vanthex.trading.service;

import com.vanthex.trading.model.Trade;
import com.vanthex.trading.model.TradeType;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class TradeAnalyticsTest {
    private final TradeManager manager = new TradeManager();
    private final TradeAnalytics analytics = new TradeAnalytics(manager);

    private void add(int id, String pair, String pl) {
        assertTrue(manager.addTrade(new Trade(id, pair, TradeType.BUY, 0.1,
                new BigDecimal(pl), LocalDateTime.of(2026, 1, 1, 12, 0))));
    }

    private void example() {
        add(1, "EUR/USD", "90.00");
        add(2, "USD/JPY", "-50.00");
        add(3, "GBP/USD", "100.00");
        add(4, " eur/usd ", "-30.00");
        add(5, "USD/JPY", "0.00");
    }

    private void money(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual));
    }

    @Test
    void rejectsMissingManager() {
        assertThrows(IllegalArgumentException.class, () -> new TradeAnalytics(null));
    }

    @Test
    void countsTradeOutcomes() {
        example();
        assertEquals(2L, analytics.countWinningTrades());
        assertEquals(2L, analytics.countLosingTrades());
        assertEquals(1L, analytics.countBreakEvenTrades());
    }

    @Test
    void calculatesTotalsWithSignedLoss() {
        example();
        money("190", analytics.getTotalProfit());
        money("-80", analytics.getTotalLoss());
        money("110", analytics.getNetProfit());
    }

    @Test
    void usesExactDecimalArithmetic() {
        add(1, "EUR/USD", "0.10");
        add(2, "EUR/USD", "0.20");
        money("0.30", analytics.getNetProfit());
    }

    @Test
    void calculatesWinRateIncludingBreakEven() {
        example();
        assertEquals(40.0, analytics.getWinRate(), 0.00001);
    }

    @Test
    void calculatesProfitFactorWithRounding() {
        example();
        assertEquals(new BigDecimal("2.38"), analytics.getProfitFactor());
    }

    @Test
    void calculatesAverages() {
        example();
        assertEquals(new BigDecimal("95.00"), analytics.getAverageProfit());
        assertEquals(new BigDecimal("-40.00"), analytics.getAverageLoss());
    }

    @Test
    void roundsRepeatingAverage() {
        add(1, "EUR/USD", "1.00");
        add(2, "EUR/USD", "1.00");
        add(3, "EUR/USD", "2.00");
        assertEquals(new BigDecimal("1.33"), analytics.getAverageProfit());
    }

    @Test
    void identifiesBestAndWorstTrade() {
        example();
        assertEquals(3, analytics.getBestTrade().orElseThrow().getId());
        assertEquals(2, analytics.getWorstTrade().orElseThrow().getId());
    }

    @Test
    void groupsByNormalizedPair() {
        example();
        assertEquals(2, analytics.getTradesByPair().get("EUR/USD").size());
        assertEquals(3, analytics.getTradesByPair().size());
        assertEquals(Map.of("EUR/USD", 2L, "USD/JPY", 2L, "GBP/USD", 1L),
                analytics.countTradesByPair());
    }

    @Test
    void aggregatesProfitByPair() {
        example();
        var totals = analytics.getNetProfitByPair();
        assertEquals(3, totals.size());
        money("60", totals.get("EUR/USD"));
        money("-50", totals.get("USD/JPY"));
        money("100", totals.get("GBP/USD"));
    }

    @Test
    void identifiesBestAndWorstPair() {
        example();
        assertEquals("GBP/USD", analytics.getBestPair().orElseThrow());
        assertEquals("USD/JPY", analytics.getWorstPair().orElseThrow());
    }

    @Test
    void handlesEmptyJournal() {
        assertEquals(0L, analytics.countWinningTrades());
        assertEquals(0L, analytics.countLosingTrades());
        assertEquals(0L, analytics.countBreakEvenTrades());
        money("0", analytics.getTotalProfit());
        money("0", analytics.getTotalLoss());
        money("0", analytics.getNetProfit());
        money("0", analytics.getAverageProfit());
        money("0", analytics.getAverageLoss());
        money("0", analytics.getProfitFactor());
        assertEquals(0.0, analytics.getWinRate(), 0.00001);
        assertTrue(analytics.getBestTrade().isEmpty());
        assertTrue(analytics.getWorstTrade().isEmpty());
        assertTrue(analytics.getBestPair().isEmpty());
        assertTrue(analytics.getWorstPair().isEmpty());
        assertTrue(analytics.getTradesByPair().isEmpty());
        assertTrue(analytics.countTradesByPair().isEmpty());
        assertTrue(analytics.getNetProfitByPair().isEmpty());
    }

    @Test
    void handlesAllWinningWithoutDivisionByZero() {
        add(1, "EUR/USD", "10");
        money("0", analytics.getProfitFactor()); // Existing sentinel; CLI displays N/A.
        money("0", analytics.getAverageLoss());
        assertEquals(100.0, analytics.getWinRate(), 0.00001);
    }

    @Test
    void handlesAllLosing() {
        add(1, "EUR/USD", "-5");
        add(2, "EUR/USD", "-20");
        money("-25", analytics.getNetProfit());
        money("0", analytics.getProfitFactor());
        money("0", analytics.getAverageProfit());
        assertEquals(1, analytics.getBestTrade().orElseThrow().getId());
    }

    @Test
    void recomputesAfterDeletion() {
        example();
        assertTrue(manager.removeTrade(3));
        money("10", analytics.getNetProfit());
        assertEquals(25.0, analytics.getWinRate(), 0.00001);
        assertEquals("EUR/USD", analytics.getBestPair().orElseThrow());
    }
}
