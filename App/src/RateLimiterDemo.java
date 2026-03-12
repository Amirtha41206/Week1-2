import java.util.concurrent.*;

class TokenBucket {
    private final int maxTokens;
    private final int refillRatePerHour;
    private int tokens;
    private long lastRefillTime;

    public TokenBucket(int maxTokens, int refillRatePerHour) {
        this.maxTokens = maxTokens;
        this.refillRatePerHour = refillRatePerHour;
        this.tokens = maxTokens;
        this.lastRefillTime = System.currentTimeMillis();
    }

    private void refill() {
        long now = System.currentTimeMillis();
        long elapsedMillis = now - lastRefillTime;

        double tokensToAdd = (elapsedMillis / 3600000.0) * refillRatePerHour;

        if (tokensToAdd >= 1) {
            tokens = Math.min(maxTokens, tokens + (int) tokensToAdd);
            lastRefillTime = now;
        }
    }

    public synchronized boolean allowRequest() {
        refill();

        if (tokens > 0) {
            tokens--;
            return true;
        }
        return false;
    }

    public synchronized int getRemainingTokens() {
        refill();
        return tokens;
    }

    public synchronized long getResetTime() {
        long now = System.currentTimeMillis();
        return now + (3600000 - (now - lastRefillTime));
    }
}

class DistributedRateLimiter {

    private final ConcurrentHashMap<String, TokenBucket> clientBuckets = new ConcurrentHashMap<>();
    private final int LIMIT = 1000;

    public String checkRateLimit(String clientId) {

        clientBuckets.putIfAbsent(clientId, new TokenBucket(LIMIT, LIMIT));

        TokenBucket bucket = clientBuckets.get(clientId);

        if (bucket.allowRequest()) {
            return "Allowed (" + bucket.getRemainingTokens() + " requests remaining)";
        } else {
            long retryAfter = bucket.getResetTime() / 1000;
            return "Denied (0 requests remaining, retry after " + retryAfter + "s)";
        }
    }

    public void getRateLimitStatus(String clientId) {

        TokenBucket bucket = clientBuckets.get(clientId);

        if (bucket == null) {
            System.out.println("No usage yet");
            return;
        }

        int remaining = bucket.getRemainingTokens();
        int used = LIMIT - remaining;
        long reset = bucket.getResetTime() / 1000;

        System.out.println("{used: " + used + ", limit: " + LIMIT + ", reset: " + reset + "}");
    }
}

public class RateLimiterDemo {

    public static void main(String[] args) {

        DistributedRateLimiter limiter = new DistributedRateLimiter();

        String client = "abc123";

        for (int i = 0; i < 5; i++) {
            System.out.println(limiter.checkRateLimit(client));
        }

        limiter.getRateLimitStatus(client);
    }
}