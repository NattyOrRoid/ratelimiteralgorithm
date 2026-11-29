package RateLimiter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class TokenBucketRateLimiter implements RateLimiter {
    // The product team requires each user to be limited to 100 requests per minute
    // -> Give each user a token bucket with a capacity of 100 tokens and a refill
    // rate of 100 tokens per minute.
    private static final int CAPACITY = 100;
    private static final double REFILL_RATE = 100.0 / 60000;

    private static class Bucket {
        double tokens = CAPACITY;
        // Track the last time the bucket was refilled
        long lastRefillTime = System.currentTimeMillis();
    }

    private final Map<String, Bucket> userBuckets = new ConcurrentHashMap<>();

    private void refill(Bucket bucket) {
        long now = System.currentTimeMillis();
        long elapsed = now - bucket.lastRefillTime;

        bucket.tokens = Math.min(
                CAPACITY,
                bucket.tokens + elapsed * REFILL_RATE);

        bucket.lastRefillTime = now;
    }

    @Override
    public boolean allowRequest(String userId) {
        Bucket bucket = userBuckets.computeIfAbsent(
                userId, k -> new Bucket());

        synchronized (bucket) {
            refill(bucket);

            if (bucket.tokens < 1) {
                long retryAfter = getRetryAfterMs(userId);

                System.out.println(
                        "User " + userId +
                                " bucket exceeded the maximum number of requests. Retry after "
                                + retryAfter / 1000 + " s.");

                return false;
            }

            bucket.tokens--;
            return true;
        }
    }

    @Override
    public long getRetryAfterMs(String userId) {
        Bucket bucket = userBuckets.get(userId);

        // Check if the bucket exists for the user
        if (bucket == null) {
            System.out.println(
                    "User " + userId +
                            " bucket does not exist.");
            return 0;
        }

        synchronized (bucket) {
            return (long) Math.ceil(
                    (1 - bucket.tokens) / REFILL_RATE);
        }
    }
}
