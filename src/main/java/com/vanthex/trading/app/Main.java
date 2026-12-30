package com.vanthex.trading.app;

import com.vanthex.trading.model.Trade;
import com.vanthex.trading.model.TradeType;
import com.vanthex.trading.service.TradeManager;
import com.vanthex.trading.service.TradeAnalytics;

import java.util.Scanner;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Main {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        TradeManager manager = new TradeManager();
        TradeAnalytics analytics = new TradeAnalytics(manager);

        boolean running = true;

        while (running) {

            printMenu();
            if (!input.hasNextLine()) {
                break;
            }

            try {
                int choice = Integer.parseInt(input.nextLine().trim());

                switch (choice) {

                    case 1 -> addTrade(input, manager);

                    case 2 -> {
                        if (manager.getTotalTrades() == 0) {
                            System.out.println("No trades available.");
                        } else {
                            manager.printAllTrades();
                        }
                    }

                    case 3 -> searchTrade(input, manager);

                    case 4 -> deleteTrade(input, manager);

                    case 5 -> printBasicAnalytics(manager, analytics);

                    case 6 -> printAdvancedAnalytics(manager, analytics);

                    case 7 -> printCurrencyPairAnalytics(analytics);

                    case 0 -> {
                        running = false;
                        System.out.println("Thank you for using Vanthex.");
                    }

                    default -> System.out.println("Invalid choice.");
                }

            } catch (NoSuchElementException e) {
                System.out.println("Input ended.");
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        }

        input.close();
    }

    // MENU

    private static void printMenu() {

        System.out.println("\n================================");
        System.out.println("    VANTHEX TRADING JOURNAL");
        System.out.println("================================");
        System.out.println("1. Add Trade");
        System.out.println("2. View All Trades");
        System.out.println("3. Search Trade");
        System.out.println("4. Delete Trade");
        System.out.println("5. Basic Analytics");
        System.out.println("6. Advanced Analytics");
        System.out.println("7. Currency Pair Analytics");
        System.out.println("0. Exit");
        System.out.println("================================");
        System.out.print("Enter your choice: ");
    }

    // ADD TRADE

    private static void addTrade(
            Scanner input, TradeManager manager) {

        System.out.print("Enter trade ID: ");
        int id = Integer.parseInt(input.nextLine().trim());

        System.out.print("Enter currency pair: ");
        String currencyPair = input.nextLine();

        System.out.print("Enter trade type (BUY/SELL): ");
        TradeType type = TradeType.valueOf(
                input.nextLine().trim().toUpperCase(Locale.ROOT)
        );

        System.out.print("Enter lot size: ");
        double lotSize = Double.parseDouble(input.nextLine().trim());

        System.out.print("Enter profit/loss: ");
        BigDecimal profitLoss = new BigDecimal(
                input.nextLine().trim()
        );

        Trade trade = new Trade(
                id,
                currencyPair,
                type,
                lotSize,
                profitLoss,
                LocalDateTime.now()
        );

        if (manager.addTrade(trade)) {
            System.out.println("Trade added successfully.");
        } else {
            System.out.println("Trade already exists.");
        }
    }

    // SEARCH TRADE

    private static void searchTrade(
            Scanner input, TradeManager manager) {

        System.out.print("Enter trade ID: ");
        int id = Integer.parseInt(input.nextLine().trim());

        manager.findTradeById(id)
                .ifPresentOrElse(
                        System.out::println,
                        () -> System.out.println("Trade not found.")
                );
    }

    // DELETE TRADE

    private static void deleteTrade(
            Scanner input, TradeManager manager) {

        System.out.print("Enter trade ID: ");
        int id = Integer.parseInt(input.nextLine().trim());

        if (manager.removeTrade(id)) {
            System.out.println("Trade deleted successfully.");
        } else {
            System.out.println("Trade not found.");
        }
    }

    // BASIC ANALYTICS

    private static void printBasicAnalytics(
            TradeManager manager, TradeAnalytics analytics) {

        System.out.println("\n=== BASIC ANALYTICS ===");

        System.out.println("Total Trades: "
                + manager.getTotalTrades());

        System.out.println("Winning Trades: "
                + analytics.countWinningTrades());

        System.out.println("Losing Trades: "
                + analytics.countLosingTrades());

        System.out.println("Break-even Trades: "
                + analytics.countBreakEvenTrades());

        System.out.println("Total Profit: "
                + analytics.getTotalProfit());

        System.out.println("Total Loss: "
                + analytics.getTotalLoss());

        System.out.println("Net Profit: "
                + analytics.getNetProfit());
    }

    // ADVANCED ANALYTICS

    private static void printAdvancedAnalytics(
            TradeManager manager, TradeAnalytics analytics) {

        System.out.println("\n=== ADVANCED ANALYTICS ===");

        if (manager.getTotalTrades() == 0) {
            System.out.println("No trades available.");
            return;
        }

        System.out.printf(
                "Win Rate: %.2f%%%n",
                analytics.getWinRate()
        );

        if (analytics.countLosingTrades() == 0) {
            System.out.println("Profit Factor: N/A");
        } else {
            System.out.println("Profit Factor: "
                    + analytics.getProfitFactor());
        }

        System.out.println("Average Profit: "
                + analytics.getAverageProfit());

        System.out.println("Average Loss: "
                + analytics.getAverageLoss());

        System.out.println("\nBest Trade:");

        analytics.getBestTrade()
                .ifPresentOrElse(
                        System.out::println,
                        () -> System.out.println("No trades available.")
                );

        System.out.println("\nWorst Trade:");

        analytics.getWorstTrade()
                .ifPresentOrElse(
                        System.out::println,
                        () -> System.out.println("No trades available.")
                );
    }

    // CURRENCY PAIR ANALYTICS

    private static void printCurrencyPairAnalytics(
            TradeAnalytics analytics) {

        System.out.println("\n=== CURRENCY PAIR ANALYTICS ===");

        System.out.println("\nTrades per Currency Pair:");

        analytics.countTradesByPair()
                .forEach((pair, count) ->
                        System.out.println(pair + ": " + count)
                );

        System.out.println("\nNet Profit per Currency Pair:");

        analytics.getNetProfitByPair()
                .forEach((pair, profit) ->
                        System.out.println(pair + ": " + profit)
                );

        System.out.println("\nBest Pair: "
                + analytics.getBestPair().orElse("N/A"));

        System.out.println("Worst Pair: "
                + analytics.getWorstPair().orElse("N/A"));
    }
}
