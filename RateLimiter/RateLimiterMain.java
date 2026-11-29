package RateLimiter;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class RateLimiterMain {

    void main() {
        RateLimiter slidingWindow = new SlidingWindowRateLimiter();
        RateLimiter tokenBucket = new TokenBucketRateLimiter();

        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);

        AtomicInteger user3Attempts = new AtomicInteger(0);
        AtomicInteger user4Attempts = new AtomicInteger(0);

        final int MAX_ATTEMPTS = 3;

        String user1 = "User1";
        String user2 = "User2";
        String user3 = "User3";
        String user4 = "User4";

        scheduler.scheduleAtFixedRate(() -> {

            // Happy flow
            slidingWindow.allowRequest(user1);
            tokenBucket.allowRequest(user2);
            // Test Exception flow for a user not making requests
            if (user3Attempts.incrementAndGet() <= MAX_ATTEMPTS) {
                slidingWindow.getRetryAfterMs(user3);
            }

        }, 0, 500, TimeUnit.MILLISECONDS);

        scheduler.scheduleAtFixedRate(() -> {
            // Test Exception flow for a user not making requests
            if (user4Attempts.incrementAndGet() <= MAX_ATTEMPTS) {
                tokenBucket.getRetryAfterMs(user4);
            }

        }, 0, 45, TimeUnit.SECONDS);

    }
}
