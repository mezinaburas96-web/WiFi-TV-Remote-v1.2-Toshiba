package com.local.tvremote;

/** Tracks each physical press so the release follows the same target as its down event. */
final class HardwareVolumeKeys {
    enum Result { PASS, CONSUME, SEND }
    private final boolean[] captured = new boolean[2];
    private final long[] lastSent = new long[2];
    static final long REPEAT_INTERVAL_MS = 180;

    Result handle(boolean up, boolean down, boolean repeat, boolean cancelled,
                  boolean available, long now) {
        int i = up ? 0 : 1;
        if (!down) {
            boolean consume = captured[i];
            captured[i] = false;
            return consume ? Result.CONSUME : Result.PASS;
        }
        if (!repeat) {
            captured[i] = available && !cancelled;
            if (!captured[i]) return Result.PASS;
            lastSent[i] = now;
            return Result.SEND;
        }
        if (!captured[i]) return Result.PASS;
        if (available && !cancelled && now - lastSent[i] >= REPEAT_INTERVAL_MS) {
            lastSent[i] = now;
            return Result.SEND;
        }
        return Result.CONSUME;
    }

    void reset() { captured[0] = captured[1] = false; }
}
