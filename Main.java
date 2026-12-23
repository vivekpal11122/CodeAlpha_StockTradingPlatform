import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * CodeAlpha Task 2: Stock Trading Platform (simulation only; no real market orders).
 * Run: javac Main.java && java Main
 */
public class Main {
    static class Stock {
        String symbol, company;
        double price;
        Stock(String symbol, String company, double price) {
            this.symbol = symbol; this.company = company; this.price = price;
        }
    }
    static class Holding {
        int quantity;
        double averageBuyPrice;
    }
    static class Transaction {
        String type, symbol, time;
        int quantity;
        double price;
        Transaction(String type, String symbol, int quantity, double price) {
            this.type = type; this.symbol = symbol; this.quantity = quantity; this.price = price;
            this.time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        }
        public String toString() {
            return time + " | " + type + " | " + symbol + " | Qty: " + quantity
                    + " | Price: Rs." + String.format("%.2f", price);
        }
    }

    static Scanner sc = new Scanner(System.in);
    static Map<String, Stock> market = new LinkedHashMap<>();
    static Map<String, Holding> portfolio = new LinkedHashMap<>();
    static List<Transaction> history = new ArrayList<>();
    static double cash = 100000.00;

    static {
        market.put("TCS", new Stock("TCS", "Tata Consultancy Services", 3850));
        market.put("INFY", new Stock("INFY", "Infosys", 1580));
        market.put("RELIANCE", new Stock("RELIANCE", "Reliance Industries", 2920));
        market.put("HDFCBANK", new Stock("HDFCBANK", "HDFC Bank", 1720));
    }
    static String ask(String prompt) { System.out.print(prompt); return sc.nextLine().trim(); }
    static int quantity() {
        try { int q = Integer.parseInt(ask("Quantity: ")); return q > 0 ? q : -1; }
        catch (NumberFormatException e) { return -1; }
    }
    static void showMarket() {
        System.out.println("\n--- SIMULATED MARKET ---");
        market.values().forEach(s -> System.out.printf("%-10s %-32s Rs. %.2f%n", s.symbol, s.company, s.price));
    }
    static void buy() {
        String symbol = ask("Stock symbol: ").toUpperCase();
        Stock stock = market.get(symbol);
        if (stock == null) { System.out.println("Stock not found."); return; }
        int q = quantity();
        double cost = stock.price * q;
        if (q <= 0) { System.out.println("Invalid quantity."); return; }
        if (cost > cash) { System.out.println("Insufficient cash balance."); return; }
        Holding h = portfolio.computeIfAbsent(symbol, k -> new Holding());
        h.averageBuyPrice = ((h.averageBuyPrice * h.quantity) + cost) / (h.quantity + q);
        h.quantity += q;
        cash -= cost;
        history.add(new Transaction("BUY", symbol, q, stock.price));
        System.out.printf("Bought %d %s for Rs. %.2f%n", q, symbol, cost);
    }
    static void sell() {
        String symbol = ask("Stock symbol: ").toUpperCase();
        Holding h = portfolio.get(symbol);
        Stock stock = market.get(symbol);
        if (h == null || stock == null) { System.out.println("You do not own this stock."); return; }
        int q = quantity();
        if (q <= 0 || q > h.quantity) { System.out.println("Invalid quantity or insufficient shares."); return; }
        double proceeds = stock.price * q;
        h.quantity -= q; cash += proceeds;
        history.add(new Transaction("SELL", symbol, q, stock.price));
        if (h.quantity == 0) portfolio.remove(symbol);
        System.out.printf("Sold %d %s for Rs. %.2f%n", q, symbol, proceeds);
    }
    static void showPortfolio() {
        double invested = 0, value = 0;
        System.out.println("\n--- YOUR PORTFOLIO ---");
        for (Map.Entry<String, Holding> entry : portfolio.entrySet()) {
            Stock s = market.get(entry.getKey()); Holding h = entry.getValue();
            double current = s.price * h.quantity, cost = h.averageBuyPrice * h.quantity;
            invested += cost; value += current;
            System.out.printf("%-10s Qty: %-5d Avg buy: Rs. %-10.2f Current value: Rs. %.2f%n",
                    s.symbol, h.quantity, h.averageBuyPrice, current);
        }
        System.out.printf("Cash: Rs. %.2f | Holdings value: Rs. %.2f | Cost basis: Rs. %.2f%n",
                cash, value, invested);
        System.out.printf("Unrealized profit/loss: Rs. %.2f%n", value - invested);
    }
    static void showHistory() {
        System.out.println("\n--- TRANSACTION HISTORY ---");
        if (history.isEmpty()) System.out.println("No transactions yet.");
        else history.forEach(System.out::println);
    }
    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=== STOCK TRADING SIMULATOR ===");
            System.out.println("1. View market  2. Buy  3. Sell  4. Portfolio  5. History  6. Exit");
            switch (ask("Choose: ")) {
                case "1": showMarket(); break;
                case "2": buy(); break;
                case "3": sell(); break;
                case "4": showPortfolio(); break;
                case "5": showHistory(); break;
                case "6": System.out.println("Goodbye."); return;
                default: System.out.println("Invalid option.");
            }
        }
    }
}
