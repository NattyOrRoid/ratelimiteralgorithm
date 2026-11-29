package RateLimiter;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SlidingWindowRateLimiter implements RateLimiter {

    // The product team requires each user to be limited to 100 requests per minute
    private final int maxRequests = 100;
    private static final long WINDOW_MS = 60000;

    private final Map<String, Deque<Long>> userLogs = new ConcurrentHashMap<>();

    @Override
    public boolean allowRequest(String userId) {
        long now = System.currentTimeMillis();
        long cutoff = now - WINDOW_MS;

        Deque<Long> log = userLogs.computeIfAbsent(
                userId, k -> new ArrayDeque<>());

        synchronized (log) {
            while (!log.isEmpty() && log.peekFirst() <= cutoff) {
                log.pollFirst();
            }

            if (log.size() < maxRequests) {
                log.addLast(now);
                return true;
            }

            long retryAfter = getRetryAfterMs(userId);

            System.out.println(
                    "User " + userId +
                            " window exceeded the maximum number of requests. Retry after "
                            + retryAfter / 1000 + " s.");

            return false;
        }
    }

    @Override
    public long getRetryAfterMs(String userId) {

        Deque<Long> log = userLogs.get(userId);

        // Check if there are any logged requests for the user
        if (log == null || log.isEmpty()) {
            System.out.println(
                    "User " + userId +
                            " has no logged requests.");
            return 0;
        }

        synchronized (log) {
            long retryAfter = log.peekFirst() + WINDOW_MS -
                    System.currentTimeMillis();

            retryAfter = Math.max(0, retryAfter);

            return retryAfter;
        }
    }
}
