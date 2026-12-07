package dev.hyperdeath.common.platform;

/**
 * Platform scheduler abstraction.
 */
public interface PlatformScheduler {
    void runLater(Runnable task, long delayTicks);
    void runNow(Runnable task);
}
