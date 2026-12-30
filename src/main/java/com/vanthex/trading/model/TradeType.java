package com.vanthex.trading.model;

public enum TradeType {

    BUY("Long position"),
    SELL("Short position");

    private final String description;

    private TradeType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
