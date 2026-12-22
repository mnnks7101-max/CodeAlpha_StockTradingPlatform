
import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Main {

    // Stock class
    static class Stock {
        String symbol;
        String company;
        double price;

        Stock(String symbol, String company, double price) {
            this.symbol = symbol;
            this.company = company;
            this.price = price;
        }
    }

    // Portfolio holding class
    static class Holding {
        int quantity;
        double averagePrice;

        Holding(int quantity, double averagePrice) {
            this.quantity = quantity;
            this.averagePrice = averagePrice;
        }
    }

    // Transaction class
    static class Transaction {
        String type, symbol, time;
        int quantity;
        double price;

        Transaction(String type, String symbol,
                    int quantity, double price) {
            this.type = type;
            this.symbol = symbol;
            this.quantity = quantity;
            this.price = price;

            time = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")
            );
        }
    }

    static Scanner sc = new Scanner(System.in);

    static Map<String, Stock> market = new LinkedHashMap<>();
    static Map<String, Holding> portfolio = new LinkedHashMap<>();
    static ArrayList<Transaction> history = new ArrayList<>();

    static double cash = 100000;
    static double initialCash = 100000;

    static Random random = new Random();

    public static void main(String[] args) {

        market.put("TCS", new Stock("TCS", "Tata Consultancy", 3800));
        market.put("INFY", new Stock("INFY", "Infosys", 1500));
        market.put("RELIANCE", new Stock("RELIANCE", "Reliance", 2900));
        market.put("WIPRO", new Stock("WIPRO", "Wipro", 500));
        market.put("HDFC", new Stock("HDFC", "HDFC Bank", 1700));

        int choice;

        do {
            System.out.println("\n===== STOCK TRADING PLATFORM =====");
            System.out.println("1. Display Market Data");
            System.out.println("2. Buy Stock");
            System.out.println("3. Sell Stock");
            System.out.println("4. View Portfolio");
            System.out.println("5. Transaction History");
            System.out.println("6. Update Market Prices");
            System.out.println("7. Exit");

            choice = readInt("Enter your choice: ");

            switch (choice) {

                case 1:
                    displayMarket();
                    break;

                case 2:
                    buyStock();
                    break;

                case 3:
                    sellStock();
                    break;

                case 4:
                    viewPortfolio();
                    break;

                case 5:
                    showHistory();
                    break;

                case 6:
                    updateMarket();
                    break;

                case 7:
                    System.out.println("Thank you for trading!");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 7);

        sc.close();
    }

    // Read integer safely
    static int readInt(String message) {
        while (true) {
            System.out.print(message);
            try {
                return Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    // Display stock market
    static void displayMarket() {

        System.out.println("\n===== MARKET DATA =====");

        for (Stock s : market.values()) {
           System.out.printf("%s - %s : Rs.%.2f%n",
    s.symbol, s.company, s.price);
        }

        System.out.printf("Available Cash: Rs.%.2f%n", cash);
    }

    // Buy stocks
    static void buyStock() {

        System.out.print("Enter stock symbol: ");
        String symbol = sc.nextLine().toUpperCase().trim();

        Stock stock = market.get(symbol);

        if (stock == null) {
            System.out.println("Stock not found!");
            return;
        }

        int qty = readInt("Enter quantity: ");

        if (qty <= 0) {
            System.out.println("Quantity must be positive.");
            return;
        }

        double total = stock.price * qty;

        if (total > cash) {
            System.out.println("Insufficient balance!");
            return;
        }

        Holding h = portfolio.get(symbol);

        if (h == null) {
            portfolio.put(symbol, new Holding(qty, stock.price));
        } else {
            h.averagePrice =
                (h.averagePrice * h.quantity + total) /
                (h.quantity + qty);

            h.quantity += qty;
        }

        cash -= total;

        history.add(new Transaction(
            "BUY", symbol, qty, stock.price
        ));

        System.out.println("Stock purchased successfully!");
        System.out.println("Total Amount: Rs." + total);
    }

    // Sell stocks
    static void sellStock() {

        System.out.print("Enter stock symbol: ");
        String symbol = sc.nextLine().toUpperCase().trim();

        Holding h = portfolio.get(symbol);
        Stock stock = market.get(symbol);

        if (h == null || stock == null) {
            System.out.println("You do not own this stock!");
            return;
        }

        int qty = readInt("Enter quantity to sell: ");

        if (qty <= 0 || qty > h.quantity) {
            System.out.println("Invalid quantity!");
            return;
        }

        double total = stock.price * qty;

        h.quantity -= qty;
        cash += total;

        history.add(new Transaction(
            "SELL", symbol, qty, stock.price
        ));

        if (h.quantity == 0) {
            portfolio.remove(symbol);
        }

        System.out.println("Stock sold successfully!");
        System.out.println("Amount Received: Rs." + total);
    }

    // Display portfolio
    static void viewPortfolio() {

        System.out.println("\n===== MY PORTFOLIO =====");

        double marketValue = 0;

        if (portfolio.isEmpty()) {
            System.out.println("No stocks purchased yet.");
        }

        for (String symbol : portfolio.keySet()) {

            Holding h = portfolio.get(symbol);
            Stock s = market.get(symbol);

            double value = s.price * h.quantity;
            double cost = h.averagePrice * h.quantity;
            double profit = value - cost;

            marketValue += value;

            System.out.printf(
    "%s | Quantity: %d | Value: Rs.%.2f | Profit/Loss: Rs.%.2f%n",
    symbol, h.quantity, value, profit
);
        }

        double totalValue = cash + marketValue;
        double overallPL = totalValue - initialCash;

        System.out.println("-----------------------------");

System.out.printf("Available Cash: Rs.%.2f%n", cash);
System.out.printf("Stock Value: Rs.%.2f%n", marketValue);
System.out.printf("Total Portfolio Value: Rs.%.2f%n", totalValue);
System.out.printf("Overall Profit/Loss: Rs.%.2f%n", overallPL);
    }

    // Display transaction history
    static void showHistory() {

        System.out.println("\n===== TRANSACTION HISTORY =====");

        if (history.isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }

        for (Transaction t : history) {
            System.out.printf(
    "%s | %s | %s | Quantity: %d | Price: Rs.%.2f%n",
    t.time, t.type, t.symbol, t.quantity, t.price
);
        }
    }

    // Simulate market price changes
    static void updateMarket() {

        System.out.println("\n===== MARKET UPDATE =====");

        for (Stock s : market.values()) {

            double change = -0.03 + random.nextDouble() * 0.06;

            s.price = Math.round(s.price * (1 + change) * 100) / 100.0;

           System.out.printf("%s New Price: Rs.%.2f%n", s.symbol, s.price);
        }

        System.out.println("Market prices updated!");
    }
}
