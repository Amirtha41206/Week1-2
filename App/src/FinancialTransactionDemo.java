import java.util.*;

class Transaction {
    int id;
    int amount;
    String merchant;
    String account;
    long time; // minutes since start of day

    Transaction(int id, int amount, String merchant, String account, long time) {
        this.id = id;
        this.amount = amount;
        this.merchant = merchant;
        this.account = account;
        this.time = time;
    }
}

class FinancialTransactionAnalyzer {

    List<Transaction> transactions = new ArrayList<>();

    public void addTransaction(Transaction t) {
        transactions.add(t);
    }

    // Classic Two Sum
    public void findTwoSum(int target) {

        HashMap<Integer, Transaction> map = new HashMap<>();

        for (Transaction t : transactions) {

            int complement = target - t.amount;

            if (map.containsKey(complement)) {

                Transaction other = map.get(complement);

                System.out.println("Pair Found → (" + other.id + ", " + t.id + ")");
            }

            map.put(t.amount, t);
        }
    }

    // Two Sum within 1 hour (60 minutes)
    public void findTwoSumWithTimeWindow(int target) {

        HashMap<Integer, List<Transaction>> map = new HashMap<>();

        for (Transaction t : transactions) {

            int complement = target - t.amount;

            if (map.containsKey(complement)) {

                for (Transaction other : map.get(complement)) {

                    if (Math.abs(t.time - other.time) <= 60) {

                        System.out.println("Time Window Pair → (" +
                                other.id + ", " + t.id + ")");
                    }
                }
            }

            map.putIfAbsent(t.amount, new ArrayList<>());
            map.get(t.amount).add(t);
        }
    }

    // Duplicate Detection
    public void detectDuplicates() {

        HashMap<String, List<Transaction>> map = new HashMap<>();

        for (Transaction t : transactions) {

            String key = t.amount + "-" + t.merchant;

            map.putIfAbsent(key, new ArrayList<>());
            map.get(key).add(t);
        }

        for (String key : map.keySet()) {

            List<Transaction> list = map.get(key);

            if (list.size() > 1) {

                System.out.print("Duplicate Payment → Amount: " +
                        list.get(0).amount + ", Merchant: " +
                        list.get(0).merchant + ", Accounts: ");

                for (Transaction t : list) {
                    System.out.print(t.account + " ");
                }

                System.out.println();
            }
        }
    }

    // K-Sum
    public void findKSum(int k, int target) {
        kSumHelper(transactions, k, target, 0, new ArrayList<>());
    }

    private void kSumHelper(List<Transaction> list, int k, int target,
                            int start, List<Transaction> path) {

        if (k == 0 && target == 0) {

            System.out.print("K-Sum Found → (");

            for (Transaction t : path) {
                System.out.print("id:" + t.id + " ");
            }

            System.out.println(")");
            return;
        }

        if (k == 0 || start >= list.size())
            return;

        for (int i = start; i < list.size(); i++) {

            Transaction t = list.get(i);

            path.add(t);

            kSumHelper(list, k - 1, target - t.amount, i + 1, path);

            path.remove(path.size() - 1);
        }
    }
}

public class FinancialTransactionDemo {

    public static void main(String[] args) {

        FinancialTransactionAnalyzer analyzer = new FinancialTransactionAnalyzer();

        analyzer.addTransaction(new Transaction(1, 500, "Store A", "acc1", 600));
        analyzer.addTransaction(new Transaction(2, 300, "Store B", "acc2", 615));
        analyzer.addTransaction(new Transaction(3, 200, "Store C", "acc3", 630));
        analyzer.addTransaction(new Transaction(4, 500, "Store A", "acc4", 640));

        System.out.println("Two Sum:");
        analyzer.findTwoSum(500);

        System.out.println("\nTwo Sum with Time Window:");
        analyzer.findTwoSumWithTimeWindow(500);

        System.out.println("\nDuplicate Detection:");
        analyzer.detectDuplicates();

        System.out.println("\nK-Sum:");
        analyzer.findKSum(3, 1000);
    }
}