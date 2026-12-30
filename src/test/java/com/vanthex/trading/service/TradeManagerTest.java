package com.vanthex.trading.service;

import com.vanthex.trading.model.Trade;
import com.vanthex.trading.model.TradeType;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class TradeManagerTest {
    private Trade trade(int id) {
        return new Trade(id, "EUR/USD", TradeType.BUY, 0.2,
                new BigDecimal("10.50"), LocalDateTime.of(2026, 1, 1, 12, 0));
    }

    @Test
    void startsEmpty() {
        TradeManager manager = new TradeManager();
        assertEquals(0, manager.getTotalTrades());
        assertTrue(manager.getAllTrades().isEmpty());
    }

    @Test
    void addsAndFindsTrade() {
        TradeManager manager = new TradeManager();
        Trade trade = trade(1);
        assertTrue(manager.addTrade(trade));
        assertEquals(1, manager.getTotalTrades());
        assertEquals(trade, manager.findTradeById(1).orElseThrow());
    }

    @Test
    void rejectsDuplicateId() {
        TradeManager manager = new TradeManager();
        Trade original = trade(1);
        manager.addTrade(original);
        assertFalse(manager.addTrade(trade(1)));
        assertEquals(1, manager.getTotalTrades());
        assertEquals(original, manager.findTradeById(1).orElseThrow());
    }

    @Test
    void rejectsNull() {
        TradeManager manager = new TradeManager();
        assertFalse(manager.addTrade(null));
        assertEquals(0, manager.getTotalTrades());
    }

    @Test
    void removesExistingTrade() {
        TradeManager manager = new TradeManager();
        manager.addTrade(trade(1));
        manager.addTrade(trade(2));
        assertTrue(manager.removeTrade(1));
        assertTrue(manager.findTradeById(1).isEmpty());
        assertTrue(manager.findTradeById(2).isPresent());
        assertEquals(1, manager.getTotalTrades());
    }

    @Test
    void handlesMissingId() {
        TradeManager manager = new TradeManager();
        assertFalse(manager.removeTrade(99));
        assertTrue(manager.findTradeById(99).isEmpty());
    }

    @Test
    void returnsDefensiveCopy() {
        TradeManager manager = new TradeManager();
        manager.addTrade(trade(1));
        var copy = manager.getAllTrades();
        copy.clear();
        copy.add(trade(2));
        assertEquals(1, manager.getTotalTrades());
        assertTrue(manager.findTradeById(1).isPresent());
        assertTrue(manager.findTradeById(2).isEmpty());
    }
}
