import java.util.*;
import java.io.*;

// ── Stock ──
class Stock {
    String symbol;
    String name;
    double price;

    Stock(String symbol, String name, double price) {
        this.symbol = symbol;
        this.name   = name;
        this.price  = price;
    }

    void display() {
        System.out.printf("%-6s %-20s $%.2f%n", symbol, name, price);
    }
}

// ── Portfolio ──
class Portfolio {
    String owner;
    double balance;
    HashMap<String, Integer> holdings; // symbol → quantity

    Portfolio(String owner, double balance) {
        this.owner    = owner;
        this.balance  = balance;
        this.holdings = new HashMap<>();
    }

    void buy(Stock stock, int qty) {
        double cost = stock.price * qty;
        if (cost > balance) {
            System.out.println("Insufficient balance!");
            return;
        }
        balance -= cost;
        holdings.put(stock.symbol,
            holdings.getOrDefault(stock.symbol, 0) + qty);
        System.out.printf("Bought %d x %s. Balance: $%.2f%n",
            qty, stock.symbol, balance);
    }

    void sell(Stock stock, int qty) {
        int owned = holdings.getOrDefault(stock.symbol, 0);
        if (owned < qty) {
            System.out.println("Not enough shares!");
            return;
        }
        balance += stock.price * qty;
        holdings.put(stock.symbol, owned - qty);
        if (holdings.get(stock.symbol) == 0)
            holdings.remove(stock.symbol);
        System.out.printf("Sold %d x %s. Balance: $%.2f%n",
            qty, stock.symbol, balance);
    }

    void showReport(ArrayList<Stock> market) {
        System.out.println("\n===== PORTFOLIO: " + owner + " =====");
        System.out.printf("Cash Balance : $%.2f%n", balance);
        double invested = 0;
        for (Stock s : market) {
            int qty = holdings.getOrDefault(s.symbol, 0);
            if (qty > 0) {
                double val = s.price * qty;
                invested += val;
                System.out.printf("  %-6s x%d  = $%.2f%n", s.symbol, qty, val);
            }
        }
        System.out.printf("Invested Value : $%.2f%n", invested);
        System.out.printf("Total Net Worth: $%.2f%n", balance + invested);
        System.out.println("================================");
    }

    // ── File I/O ──
    void saveToFile() {
        try (PrintWriter pw = new PrintWriter("portfolio_" + owner + ".txt")) {
            pw.println(owner);
            pw.println(balance);
            for (Map.Entry<String, Integer> e : holdings.entrySet()) {
                pw.println(e.getKey() + "," + e.getValue());
            }
            System.out.println("Portfolio saved.");
        } catch (IOException e) {
            System.out.println("Save failed: " + e.getMessage());
        }
    }

    static Portfolio loadFromFile(String owner) {
        File f = new File("portfolio_" + owner + ".txt");
        if (!f.exists()) return null;
        try (Scanner sc = new Scanner(f)) {
            String name    = sc.nextLine();
            double balance = Double.parseDouble(sc.nextLine());
            Portfolio p    = new Portfolio(name, balance);
            while (sc.hasNextLine()) {
                String[] parts = sc.nextLine().split(",");
                p.holdings.put(parts[0], Integer.parseInt(parts[1]));
            }
            System.out.println("Portfolio loaded.");
            return p;
        } catch (IOException e) {
            return null;
        }
    }
}

// ── Main Platform ──────────────────────────────────
public class TradingPlatform {

    static ArrayList<Stock> market = new ArrayList<>();

    static void seedMarket() {
        market.add(new Stock("AAPL", "Apple Inc.",        189.50));
        market.add(new Stock("TSLA", "Tesla Inc.",        242.10));
        market.add(new Stock("GOOG", "Alphabet Inc.",     175.30));
        market.add(new Stock("AMZN", "Amazon.com Inc.",   185.70));
        market.add(new Stock("INFY", "Infosys Ltd.",       19.80));
    }

    static Stock findStock(String symbol) {
        for (Stock s : market)
            if (s.symbol.equalsIgnoreCase(symbol)) return s;
        return null;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        seedMarket();

        System.out.print("Enter your name: ");
        String name = sc.nextLine();

        Portfolio portfolio = Portfolio.loadFromFile(name);
        if (portfolio == null) {
            portfolio = new Portfolio(name, 10000.00); // $10k start
            System.out.println("New portfolio created. Starting balance: $10,000");
        }

        while (true) {
            System.out.println("\n=== STOCK TRADING PLATFORM ===");
            System.out.println("1. View Market");
            System.out.println("2. Buy Stock");
            System.out.println("3. Sell Stock");
            System.out.println("4. View Portfolio");
            System.out.println("5. Save & Exit");
            System.out.print("Choice: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    System.out.println("\n--- MARKET DATA ---");
                    System.out.printf("%-6s %-20s %s%n", "SYM", "NAME", "PRICE");
                    for (Stock s : market) s.display();
                    break;

                case 2:
                    System.out.print("Symbol to buy: ");
                    Stock buyStock = findStock(sc.nextLine());
                    if (buyStock == null) { System.out.println("Stock not found."); break; }
                    System.out.print("Quantity: ");
                    portfolio.buy(buyStock, sc.nextInt());
                    sc.nextLine();
                    break;

                case 3:
                    System.out.print("Symbol to sell: ");
                    Stock sellStock = findStock(sc.nextLine());
                    if (sellStock == null) { System.out.println("Stock not found."); break; }
                    System.out.print("Quantity: ");
                    portfolio.sell(sellStock, sc.nextInt());
                    sc.nextLine();
                    break;

                case 4:
                    portfolio.showReport(market);
                    break;

                case 5:
                    portfolio.saveToFile();
                    System.out.println("Bye!");
                    sc.close();
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}