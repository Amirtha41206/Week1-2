import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class UsernameAvailabilitySystem {

    // username -> userId
    private ConcurrentHashMap<String, Integer> userDatabase;

    // username -> attempt frequency
    private ConcurrentHashMap<String, Integer> attemptFrequency;

    public UsernameAvailabilitySystem() {
        userDatabase = new ConcurrentHashMap<>();
        attemptFrequency = new ConcurrentHashMap<>();
    }

    // Register a new username
    public void registerUser(String username, int userId) {
        userDatabase.put(username, userId);
    }

    // Check availability in O(1)
    public boolean checkAvailability(String username) {

        // track attempts
        attemptFrequency.put(username,
                attemptFrequency.getOrDefault(username, 0) + 1);

        return !userDatabase.containsKey(username);
    }

    // Suggest alternative usernames
    public List<String> suggestAlternatives(String username) {

        List<String> suggestions = new ArrayList<>();

        // Append numbers
        for (int i = 1; i <= 5; i++) {
            String suggestion = username + i;
            if (!userDatabase.containsKey(suggestion)) {
                suggestions.add(suggestion);
            }
        }

        // Replace underscore with dot
        if (username.contains("_")) {
            String suggestion = username.replace("_", ".");
            if (!userDatabase.containsKey(suggestion)) {
                suggestions.add(suggestion);
            }
        }

        return suggestions;
    }

    // Get most attempted username
    public String getMostAttempted() {

        String mostAttempted = null;
        int max = 0;

        for (Map.Entry<String, Integer> entry : attemptFrequency.entrySet()) {

            if (entry.getValue() > max) {
                max = entry.getValue();
                mostAttempted = entry.getKey();
            }
        }

        return mostAttempted + " (" + max + " attempts)";
    }

    // Testing
    public static void main(String[] args) {

        UsernameAvailabilitySystem system = new UsernameAvailabilitySystem();

        // Existing users
        system.registerUser("john_doe", 101);
        system.registerUser("admin", 1);
        system.registerUser("alice", 102);

        // Check availability
        System.out.println(system.checkAvailability("john_doe"));     // false
        System.out.println(system.checkAvailability("jane_smith"));   // true

        // Suggestions
        System.out.println(system.suggestAlternatives("john_doe"));

        // Simulate attempts
        system.checkAvailability("admin");
        system.checkAvailability("admin");
        system.checkAvailability("admin");

        // Most attempted
        System.out.println(system.getMostAttempted());
    }
}