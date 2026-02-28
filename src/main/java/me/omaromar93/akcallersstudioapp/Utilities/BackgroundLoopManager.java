package me.omaromar93.akcallersstudioapp.Utilities;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

public final class BackgroundLoopManager {
    public static BackgroundLoopManager INSTANCE;
    private static final Map<String, BackgroundLoop> backgroundThreads = new ConcurrentHashMap<>();

    public BackgroundLoopManager() {
        INSTANCE = this;
    }

    public void runBackgroundLoop(final String threadName, final Runnable task) {
        final BackgroundLoop loop = new BackgroundLoop(task);
        final Thread thread = new Thread(loop);
        thread.setDaemon(true);
        backgroundThreads.put(threadName, loop);
        thread.start();
    }

    public void pauseBackgroundLoop(final String threadName) {
        final BackgroundLoop loop = backgroundThreads.get(threadName);
        if (loop != null) {
            loop.pause();
        }
    }

    public void resumeBackgroundLoop(final String threadName) {
        final BackgroundLoop loop = backgroundThreads.get(threadName);
        if (loop != null) {
            loop.resume();
        }
    }

    public void endBackgroundLoop(final String threadName) {
        final BackgroundLoop loop = backgroundThreads.get(threadName);
        if (loop != null) {
            loop.end();
            backgroundThreads.remove(threadName);
        }
    }

    public boolean isBackgroundLoopExist(final String threadName) {
        return backgroundThreads.containsKey(threadName);
    }

    private static class BackgroundLoop implements Runnable {
        private final Runnable task;
        private final AtomicBoolean paused = new AtomicBoolean(false);
        private final AtomicBoolean running = new AtomicBoolean(true);
        private final Object lock = new Object();

        public BackgroundLoop(final Runnable task) {
            this.task = task;
        }

        @Override
        public void run() {
            while (running.get()) {
                synchronized (lock) {
                    while (paused.get()) {
                        try {
                            lock.wait();
                        } catch (final InterruptedException e) {
                            Thread.currentThread().interrupt();
                            return;
                        }
                    }
                }
                try {
                    task.run();
                    Thread.sleep(100); // Adjust the sleep time as needed
                } catch (final InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }

        public void pause() {
            paused.set(true);
        }

        public void resume() {
            synchronized (lock) {
                paused.set(false);
                lock.notifyAll();
            }
        }

        public void end() {
            running.set(false);
            resume(); // To ensure it exits if it's currently paused
        }
    }
}
