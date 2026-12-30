package com.vanthex.trading.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class TradeTest {
    private static final LocalDateTime DATE = LocalDateTime.of(2026, 1, 1, 12, 0);

    private Trade trade(String pl) {
        return new Trade(1, "EUR/USD", TradeType.BUY, 0.1, new BigDecimal(pl), DATE);
    }

    @Test
    void storesTradeDetails() {
        Trade trade = trade("25.10");
        assertEquals(1, trade.getId());
        assertEquals("EUR/USD", trade.getCurrencyPair());
        assertEquals(TradeType.BUY, trade.getType());
        assertEquals(0.1, trade.getLotSize(), 0.00001);
        assertEquals(new BigDecimal("25.10"), trade.getProfitLoss());
        assertEquals(DATE, trade.getDate());
        assertTrue(trade.toString().contains("25.10"));
    }

    @Test
    void normalizesCurrencyPair() {
        Trade trade = new Trade(1, " eur/usd ", TradeType.SELL, 1, BigDecimal.ZERO, DATE);
        assertEquals("EUR/USD", trade.getCurrencyPair());
    }

    @Test
    void classifiesWinningTrade() {
        Trade trade = trade("0.01");
        assertTrue(trade.isWinning());
        assertFalse(trade.isLosing());
        assertFalse(trade.isBreakEven());
    }

    @Test
    void classifiesLosingTrade() {
        Trade trade = trade("-0.01");
        assertFalse(trade.isWinning());
        assertTrue(trade.isLosing());
        assertFalse(trade.isBreakEven());
    }

    @Test
    void classifiesZeroRegardlessOfScale() {
        Trade trade = trade("0.000");
        assertFalse(trade.isWinning());
        assertFalse(trade.isLosing());
        assertTrue(trade.isBreakEven());
    }

    @Test
    void rejectsNonpositiveId() {
        for (int id : new int[]{0, -1}) {
            assertThrows(IllegalArgumentException.class,
                    () -> new Trade(id, "EUR/USD", TradeType.BUY, 1, BigDecimal.ZERO, DATE));
        }
    }

    @Test
    void rejectsMissingPair() {
        for (String pair : new String[]{null, "", "  "}) {
            assertThrows(IllegalArgumentException.class,
                    () -> new Trade(1, pair, TradeType.BUY, 1, BigDecimal.ZERO, DATE));
        }
    }

    @Test
    void rejectsInvalidLotSize() {
        for (double size : new double[]{0, -1, Double.NaN, Double.POSITIVE_INFINITY,
                Double.NEGATIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class,
                    () -> new Trade(1, "EUR/USD", TradeType.BUY, size, BigDecimal.ZERO, DATE));
        }
    }

    @Test
    void rejectsMissingRequiredFields() {
        assertThrows(IllegalArgumentException.class,
                () -> new Trade(1, "EUR/USD", null, 1, BigDecimal.ZERO, DATE));
        assertThrows(IllegalArgumentException.class,
                () -> new Trade(1, "EUR/USD", TradeType.BUY, 1, null, DATE));
        assertThrows(IllegalArgumentException.class,
                () -> new Trade(1, "EUR/USD", TradeType.BUY, 1, BigDecimal.ZERO, null));
    }
}
