package com.vanthex.trading.service;

import com.vanthex.trading.model.Trade;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;
import java.util.Comparator;
import java.util.Map;
import java.util.List;
import java.util.stream.Collectors;

public class TradeAnalytics {

    private final TradeManager manager;

    public TradeAnalytics(TradeManager manager) {
        if (manager == null) {
            throw new IllegalArgumentException("TradeManager is required.");
        }
        this.manager = manager;
    }

    // BASIC ANALYTICS

    public long countWinningTrades() {
        return manager.getAllTrades().stream()
                .filter(t -> t.isWinning())
                .count();
    }

    public long countLosingTrades() {
        return manager.getAllTrades().stream()
                .filter(t -> t.isLosing())
                .count();
    }

    public long countBreakEvenTrades() {
        return manager.getAllTrades().stream()
                .filter(t -> t.isBreakEven())
                .count();
    }

    public BigDecimal getTotalProfit() {
        return manager.getAllTrades().stream()
                .filter(t -> t.isWinning())
                .map(t -> t.getProfitLoss())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTotalLoss() {
        return manager.getAllTrades().stream()
                .filter(t -> t.isLosing())
                .map(t -> t.getProfitLoss())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getNetProfit() {
        return getTotalProfit().add(getTotalLoss());
    }

    // ADVANCED ANALYTICS

    public double getWinRate() {

        if (manager.getTotalTrades() == 0) {
            return 0.0;
        }

        return (double) countWinningTrades()
                / manager.getTotalTrades() * 100;
    }

    /**
     * Gross profit divided by the absolute gross loss, rounded to two decimals.
     * Returns zero when there are no losses (sentinel; UI displays N/A).
     */
    public BigDecimal getProfitFactor() {

        BigDecimal profit = getTotalProfit();
        BigDecimal loss = getTotalLoss().abs();

        if (loss.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        return profit.divide(loss, 2, RoundingMode.HALF_UP);
    }

    public Optional<Trade> getBestTrade() {
        return manager.getAllTrades().stream()
                .max(Comparator.comparing(Trade::getProfitLoss));
    }

    public Optional<Trade> getWorstTrade() {
        return manager.getAllTrades().stream()
                .min(Comparator.comparing(Trade::getProfitLoss));
    }

    public BigDecimal getAverageProfit() {

        long count = countWinningTrades();

        if (count == 0) {
            return BigDecimal.ZERO;
        }

        return getTotalProfit().divide(
                BigDecimal.valueOf(count),
                2,
                RoundingMode.HALF_UP
        );
    }

    public BigDecimal getAverageLoss() {

        long count = countLosingTrades();

        if (count == 0) {
            return BigDecimal.ZERO;
        }

        return getTotalLoss().divide(
                BigDecimal.valueOf(count),
                2,
                RoundingMode.HALF_UP
        );
    }

    // CURRENCY PAIR ANALYTICS

    public Map<String, List<Trade>> getTradesByPair() {
        return manager.getAllTrades().stream()
                .collect(Collectors.groupingBy(
                        Trade::getCurrencyPair
                ));
    }

    public Map<String, Long> countTradesByPair() {
        return manager.getAllTrades().stream()
                .collect(Collectors.groupingBy(
                        Trade::getCurrencyPair,
                        Collectors.counting()
                ));
    }

    public Map<String, BigDecimal> getNetProfitByPair() {
        return manager.getAllTrades().stream()
                .collect(Collectors.groupingBy(
                        Trade::getCurrencyPair,
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                Trade::getProfitLoss,
                                BigDecimal::add
                        )
                ));
    }

    public Optional<String> getBestPair() {
        return getNetProfitByPair()
                .entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey);
    }

    public Optional<String> getWorstPair() {
        return getNetProfitByPair()
                .entrySet()
                .stream()
                .min(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey);
    }
}
