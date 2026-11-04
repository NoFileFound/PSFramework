package org.psframework.utils;

// Imports
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public final class PSTimer {
    private final ScheduledExecutorService scheduler;
    private final int duration;
    private final TimeUnit unit;
    private ScheduledFuture<?> task;
    private long expirationTime;
    private long gen;

    /**
     * Creates a new timer.
     * @param scheduler The scheduler to set.
     */
    public PSTimer(ScheduledExecutorService scheduler) {
        this(scheduler, 0, TimeUnit.SECONDS);
    }

    /**
     * Creates a new timer.
     * @param scheduler The scheduler to set.
     * @param duration The timer duration.
     * @param unit The timer unit.
     */
    public PSTimer(ScheduledExecutorService scheduler, int duration, TimeUnit unit) {
        this.scheduler = scheduler;
        this.duration = duration;
        this.unit = unit;
    }

    /**
     * Schedules the timer.
     */
    public synchronized void schedule() {
        this.expirationTime = System.currentTimeMillis() + this.unit.toMillis(this.duration);
    }

    /**
     * Schedules the timer.
     * @param action the timer's action.
     * @param delay The timer's delay.
     * @param unit The timer's unit.
     */
    public synchronized void schedule(Runnable action, long delay, TimeUnit unit) {
        this.cancelTask(false);
        long taskGeneration = this.gen;
        this.expirationTime = System.currentTimeMillis() + unit.toMillis(delay);
        this.task = this.scheduler.schedule(() -> {
            synchronized (this) {
                if (taskGeneration != this.gen)
                    return;

                this.task = null;
            }

            action.run();
        }, delay, unit);
    }

    /**
     * Schedules the timer at fixed rate.
     * @param action The timer's action.
     * @param initialDelay The timer's initial delay.
     * @param period The timer's period.
     * @param unit The timer's unit.
     */
    public synchronized void scheduleAtFixedRate(Runnable action, long initialDelay, long period, TimeUnit unit) {
        if (period <= 0)
            throw new IllegalArgumentException("Period must be positive.");

        this.cancelTask(false);
        long taskGeneration = this.gen;
        long periodMillis = unit.toMillis(period);
        long[] nextExecutionTime = {System.currentTimeMillis() + unit.toMillis(initialDelay)};
        this.expirationTime = nextExecutionTime[0];
        this.task = this.scheduler.scheduleAtFixedRate(() -> {
            synchronized (this) {
                if (taskGeneration != this.gen)
                    return;

                this.expirationTime = nextExecutionTime[0] + periodMillis;
                nextExecutionTime[0] = this.expirationTime;
            }

            action.run();
        }, initialDelay, period, unit);
    }

    /**
     * Gets the timer's remaining time.
     * @return The timer's remaining time.
     */
    public synchronized long getRemainingTime() {
        return Math.max(0, this.expirationTime - System.currentTimeMillis());
    }

    /**
     * Cancels the timer.
     * @param reset Should reset the timer's time.
     */
    public synchronized void cancelTask(boolean reset) {
        this.gen++;
        if (this.task != null) {
            this.task.cancel(false);
            this.task = null;
        }

        if (reset)
            this.expirationTime = 0;
    }
}