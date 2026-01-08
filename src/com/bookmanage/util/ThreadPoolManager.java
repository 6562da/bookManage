package com.bookmanage.util;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class ThreadPoolManager {

    private static volatile ThreadPoolManager instance;

    private static final int CORE_POOL_SIZE = 50;
    private static final int MAX_POOL_SIZE = 200;
    private static final int QUEUE_CAPACITY = 1000;
    private static final long KEEP_ALIVE_TIME = 60L;

    private final ThreadPoolExecutor threadPool;

    private final AtomicInteger taskCounter = new AtomicInteger(0);

    private ThreadPoolManager() {

        ThreadFactory threadFactory = new ThreadFactory() {
            private final AtomicInteger threadNumber = new AtomicInteger(1);

            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r, "BookManage-Worker-" + threadNumber.getAndIncrement());
                t.setDaemon(false);
                t.setPriority(Thread.NORM_PRIORITY);
                return t;
            }
        };

        RejectedExecutionHandler handler = new ThreadPoolExecutor.CallerRunsPolicy();

        threadPool = new ThreadPoolExecutor(
                CORE_POOL_SIZE,
                MAX_POOL_SIZE,
                KEEP_ALIVE_TIME,
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(QUEUE_CAPACITY),
                threadFactory,
                handler);

        threadPool.allowCoreThreadTimeOut(true);

        System.out.println("[ThreadPoolManager] 线程池初始化完成 - 核心:" + CORE_POOL_SIZE +
                " 最大:" + MAX_POOL_SIZE + " 队列:" + QUEUE_CAPACITY);
    }

    public static ThreadPoolManager getInstance() {
        if (instance == null) {
            synchronized (ThreadPoolManager.class) {
                if (instance == null) {
                    instance = new ThreadPoolManager();
                }
            }
        }
        return instance;
    }

    public void execute(Runnable task) {
        taskCounter.incrementAndGet();
        threadPool.execute(() -> {
            try {
                task.run();
            } finally {
                taskCounter.decrementAndGet();
            }
        });
    }

    public <T> Future<T> submit(Callable<T> task) {
        taskCounter.incrementAndGet();
        return threadPool.submit(() -> {
            try {
                return task.call();
            } finally {
                taskCounter.decrementAndGet();
            }
        });
    }

    public int getActiveCount() {
        return threadPool.getActiveCount();
    }

    public int getQueueSize() {
        return threadPool.getQueue().size();
    }

    /**
     * 获取已完成任务数
     */
    public long getCompletedTaskCount() {
        return threadPool.getCompletedTaskCount();
    }

    /**
     * 获取正在执行的任务数
     */
    public int getRunningTaskCount() {
        return taskCounter.get();
    }

    /**
     * 获取线程池状态信息
     */
    public String getStatus() {
        return String.format("[线程池状态] 活跃:%d 队列:%d 完成:%d 运行中:%d",
                getActiveCount(), getQueueSize(), getCompletedTaskCount(), getRunningTaskCount());
    }

    /**
     * 关闭线程池
     */
    public void shutdown() {
        System.out.println("[ThreadPoolManager] 正在关闭线程池...");
        threadPool.shutdown();
        try {
            if (!threadPool.awaitTermination(30, TimeUnit.SECONDS)) {
                threadPool.shutdownNow();
                if (!threadPool.awaitTermination(30, TimeUnit.SECONDS)) {
                    System.err.println("[ThreadPoolManager] 线程池未能完全关闭");
                }
            }
        } catch (InterruptedException e) {
            threadPool.shutdownNow();
            Thread.currentThread().interrupt();
        }
        System.out.println("[ThreadPoolManager] 线程池已关闭");
    }

    /**
     * 检查线程池是否已关闭
     */
    public boolean isShutdown() {
        return threadPool.isShutdown();
    }
}
