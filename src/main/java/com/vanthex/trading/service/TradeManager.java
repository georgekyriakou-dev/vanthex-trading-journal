package com.vanthex.trading.service;
import com.vanthex.trading.model.Trade;
import java.util.ArrayList;
import java.util.Optional;
import java.util.List;

public class TradeManager {

    private final List<Trade> trades;

    public TradeManager() {
        this.trades = new ArrayList<>();
    }
    public boolean addTrade(Trade trade) {

        if (trade == null) {
            return false;
        }

        for (Trade t : trades) {
            if (t.getId() == trade.getId()) {
                return false;
            }
        }

        trades.add(trade);
        return true;
    }
    public boolean removeTrade(int id) {

        for (int i = 0; i < trades.size(); i++) {

            if (trades.get(i).getId() == id) {
                trades.remove(i);
                return true;
            }
        }

        return false;
    }
    public Optional<Trade> findTradeById(int id) {

        return trades.stream()
                .filter(t -> t.getId() == id)
                .findFirst();
    }
    public List<Trade> getAllTrades() {
        return new ArrayList<>(trades);
    }
    public int getTotalTrades() {
        return trades.size();
    }
    public void printAllTrades() {

        trades.stream()
                .forEach(t -> System.out.println(t));
    }

}
