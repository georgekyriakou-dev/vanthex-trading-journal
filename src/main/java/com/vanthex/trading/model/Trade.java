package com.vanthex.trading.model;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.Locale;

public class Trade {

    private final int id;
    private final String currencyPair;
    private final TradeType type;
    private final double lotSize;
    private final BigDecimal profitLoss;
    private final LocalDateTime date;

    public Trade(int id, String currencyPair, TradeType type,
                 double lotSize, BigDecimal profitLoss,
                 LocalDateTime date) {

        if (id <= 0) {
            throw new IllegalArgumentException("ID must be positive.");
        }
        if (currencyPair == null || currencyPair.isBlank()) {
            throw new IllegalArgumentException("Currency pair cannot be empty.");
        }
        if (!Double.isFinite(lotSize) || lotSize <= 0) {
            throw new IllegalArgumentException("Invalid lot size.");
        }
        if (type == null || profitLoss == null || date == null) {
            throw new IllegalArgumentException("Trade type, P/L and date are required.");
        }

        this.id = id;
        this.currencyPair = currencyPair.strip().toUpperCase(Locale.ROOT);
        this.type = type;
        this.lotSize = lotSize;
        this.profitLoss = profitLoss;
        this.date = date;
    }

    public int getId() {
        return id;
    }

    public String getCurrencyPair() {
        return currencyPair;
    }

    public TradeType getType() {
        return type;
    }

    public double getLotSize() {
        return lotSize;
    }

    public BigDecimal getProfitLoss() {
        return profitLoss;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public boolean isWinning() {
        return profitLoss.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean isLosing() {
        return profitLoss.compareTo(BigDecimal.ZERO) < 0;
    }

    public boolean isBreakEven() {
        return profitLoss.compareTo(BigDecimal.ZERO) == 0;
    }

    @Override
    public String toString() {
        return "ID: " + id +
                "\nSymbol: " + currencyPair +
                "\nType: " + type +
                "\nProfit/Loss: " + profitLoss +
                "\nLot Size: " + lotSize +
                "\nDate: " + date;
    }
}
