package com.sharker.util;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.FutureTask;
import java.util.concurrent.RunnableScheduledFuture;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class ThreadPoolUtil {
    //线程池核心线程数
    private static final int CORE_POOL_SIZE = 5;
    //线程池最大线程数
    private static final int MAX_POOL_SIZE = 100;
    //额外线程空状态生存时间
    private static final int KEEP_ALIVE_TIME = 10000;
    //阻塞队列。当核心线程都被占用，且阻塞队列已满的情况下，才会开启额外线程。
    private static final BlockingQueue<Runnable> workQueue = new ArrayBlockingQueue<>(10);
    //线程工厂
    private static final ThreadFactory threadFactory = new ThreadFactory() {
        private final AtomicInteger integer = new AtomicInteger();

        @Override
        public Thread newThread(Runnable r) {
            return new Thread(r, "myThreadPool thread:" + integer.getAndIncrement());
        }
    };
    //线程池
    private static final ThreadPoolExecutor threadPool = new ThreadPoolExecutor(CORE_POOL_SIZE, MAX_POOL_SIZE, KEEP_ALIVE_TIME,
            TimeUnit.SECONDS, workQueue, threadFactory);

    public static ThreadPoolUtil newInstance() {
        return Singleton.INSTANCE;
    }

    private static class Singleton {
        private static final ThreadPoolUtil INSTANCE = new ThreadPoolUtil();
    }

    private ThreadPoolUtil() {
    }

    public void execute(Runnable runnable) {
        threadPool.execute(runnable);
    }

    @SuppressWarnings("unused")
    public void execute(FutureTask<Runnable> futureTask) {
        threadPool.execute(futureTask);
    }

    public void cancel(FutureTask<Runnable> futureTask) {
        futureTask.cancel(true);
    }

    // 从线程队列中移除对象
    public void cancel(Runnable runnable) {
        threadPool.getQueue().remove(runnable);
    }
}