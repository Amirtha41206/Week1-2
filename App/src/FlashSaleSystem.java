import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

class InventoryManager {

    // Hash table for stock lookup
    private ConcurrentHashMap<String, AtomicInteger> stockMap;

    // Waiting list for each product
    private ConcurrentHashMap<String, Queue<Integer>> waitingList;

    public InventoryManager() {
        stockMap = new ConcurrentHashMap<>();
        waitingList = new ConcurrentHashMap<>();
    }

    // Add product with initial stock
    public void addProduct(String productId, int stock) {
        stockMap.put(productId, new AtomicInteger(stock));
        waitingList.put(productId, new LinkedList<>());
    }

    // Check stock availability
    public int checkStock(String productId) {
        AtomicInteger stock = stockMap.get(productId);

        if (stock == null) {
            return -1;
        }

        return stock.get();
    }

    // Purchase item (Thread Safe)
    public String purchaseItem(String productId, int userId) {

        AtomicInteger stock = stockMap.get(productId);

        if (stock == null) {
            return "Product not found";
        }

        synchronized (stock) {

            if (stock.get() > 0) {

                int remaining = stock.decrementAndGet();

                return "Success! User " + userId +
                        " purchased item. Remaining stock: " + remaining;
            }

            else {

                Queue<Integer> queue = waitingList.get(productId);
                queue.add(userId);

                return "Stock finished. User " + userId +
                        " added to waiting list. Position: " + queue.size();
            }
        }
    }

    // Show waiting list
    public void showWaitingList(String productId) {

        Queue<Integer> queue = waitingList.get(productId);

        if (queue == null || queue.isEmpty()) {
            System.out.println("Waiting list empty");
            return;
        }

        System.out.println("Waiting list for " + productId + ":");

        for (Integer user : queue) {
            System.out.println("User " + user);
        }
    }
}

public class FlashSaleSystem {

    public static void main(String[] args) {

        InventoryManager manager = new InventoryManager();

        // Add product
        manager.addProduct("IPHONE15_256GB", 100);

        // Check stock
        System.out.println("Stock: " +
                manager.checkStock("IPHONE15_256GB") + " units available");

        // Simulate purchases
        for (int i = 1; i <= 105; i++) {

            String result = manager.purchaseItem("IPHONE15_256GB", i);

            System.out.println(result);
        }

        // Show waiting list
        manager.showWaitingList("IPHONE15_256GB");
    }
}