package net.eribyte.crud.drawing;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;


@Component
public class DrawingRateLimiter {

    //INCREASE THESE IF IT SUDDENLY STOPS WORKING FUTURE ERIBYTE
    private static final long WINDOW_MS = 60 * 60 * 1000;
    private static final int MAX_PER_IP = 20;
    private static final int MAX_TOTAL = 500;

    private final Map<String, Integer> countsByIp = new HashMap<>();
    private long windowStart = System.currentTimeMillis();
    private int total = 0;

    public synchronized boolean allow(String ip){
        long now = System.currentTimeMillis();
        if(now - windowStart >= WINDOW_MS){
            windowStart = now;
            total = 0;
            countsByIp.clear();
        }

        if(total >= MAX_TOTAL || countsByIp.getOrDefault(ip, 0) >= MAX_PER_IP){
            return false;
        }

        total++;
        countsByIp.merge(ip, 1, Integer::sum);
        return true;
    }
}
