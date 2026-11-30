package com.hanhong.client.utils;

public class Timer {

    private long lastMs;

    public Timer() {
        reset();
    }

    public void reset() {
        lastMs = System.currentTimeMillis();
    }

    public boolean hasPassed(double milliseconds) {
        return System.currentTimeMillis() - lastMs >= milliseconds;
    }

    public boolean hasPassedReset(double milliseconds) {
        if (hasPassed(milliseconds)) {
            reset();
            return true;
        }
        return false;
    }

    public long elapsed() {
        return System.currentTimeMillis() - lastMs;
    }
}
