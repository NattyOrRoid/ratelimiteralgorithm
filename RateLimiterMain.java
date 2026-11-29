package RateLimiter;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class RateLimiterMain {

    void main() {
        RateLimiter slidingWindow = new SlidingWindowRateLimiter();

        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

        AtomicInteger userAttempts = new AtomicInteger(0);

        final int MAX_ATTEMPTS = 3;

        String user1 = "User1";
        String user2 = "User2";

        scheduler.scheduleAtFixedRate(() -> {

            // Happy flow
            slidingWindow.allowRequest(user1);
            // Test Exception flow for a user not making requests
            if (userAttempts.incrementAndGet() <= MAX_ATTEMPTS) {
                slidingWindow.getRetryAfterMs(user2);
            }

        }, 0, 500, TimeUnit.MILLISECONDS);

    }
}
