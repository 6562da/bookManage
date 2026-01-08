package com.bookmanage.util;

import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * 读写锁管理器
 * 为不同的数据表提供独立的读写锁，实现线程安全
 */
public class ReadWriteLockManager {

    // 单例实例
    private static volatile ReadWriteLockManager instance;

    // 图书表读写锁
    private final ReadWriteLock bookLock;

    // 用户表读写锁
    private final ReadWriteLock userLock;

    /**
     * 私有构造函数
     */
    private ReadWriteLockManager() {
        // 使用公平锁，防止写线程饥饿
        bookLock = new ReentrantReadWriteLock(true);
        userLock = new ReentrantReadWriteLock(true);

        System.out.println("[ReadWriteLockManager] 读写锁管理器初始化完成");
    }

    /**
     * 获取单例实例
     */
    public static ReadWriteLockManager getInstance() {
        if (instance == null) {
            synchronized (ReadWriteLockManager.class) {
                if (instance == null) {
                    instance = new ReadWriteLockManager();
                }
            }
        }
        return instance;
    }

    // ==================== 图书表锁操作 ====================

    /**
     * 获取图书表读锁
     */
    public void lockBookRead() {
        bookLock.readLock().lock();
    }

    /**
     * 释放图书表读锁
     */
    public void unlockBookRead() {
        bookLock.readLock().unlock();
    }

    /**
     * 获取图书表写锁
     */
    public void lockBookWrite() {
        bookLock.writeLock().lock();
    }

    /**
     * 释放图书表写锁
     */
    public void unlockBookWrite() {
        bookLock.writeLock().unlock();
    }

    // ==================== 用户表锁操作 ====================

    /**
     * 获取用户表读锁
     */
    public void lockUserRead() {
        userLock.readLock().lock();
    }

    /**
     * 释放用户表读锁
     */
    public void unlockUserRead() {
        userLock.readLock().unlock();
    }

    /**
     * 获取用户表写锁
     */
    public void lockUserWrite() {
        userLock.writeLock().lock();
    }

    /**
     * 释放用户表写锁
     */
    public void unlockUserWrite() {
        userLock.writeLock().unlock();
    }

    // ==================== 便捷方法 ====================

    /**
     * 在图书表读锁保护下执行任务
     */
    public <T> T executeWithBookReadLock(java.util.concurrent.Callable<T> task) throws Exception {
        lockBookRead();
        try {
            return task.call();
        } finally {
            unlockBookRead();
        }
    }

    /**
     * 在图书表写锁保护下执行任务
     */
    public <T> T executeWithBookWriteLock(java.util.concurrent.Callable<T> task) throws Exception {
        lockBookWrite();
        try {
            return task.call();
        } finally {
            unlockBookWrite();
        }
    }

    /**
     * 在用户表读锁保护下执行任务
     */
    public <T> T executeWithUserReadLock(java.util.concurrent.Callable<T> task) throws Exception {
        lockUserRead();
        try {
            return task.call();
        } finally {
            unlockUserRead();
        }
    }

    /**
     * 在用户表写锁保护下执行任务
     */
    public <T> T executeWithUserWriteLock(java.util.concurrent.Callable<T> task) throws Exception {
        lockUserWrite();
        try {
            return task.call();
        } finally {
            unlockUserWrite();
        }
    }
}
