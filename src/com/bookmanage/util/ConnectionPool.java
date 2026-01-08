package com.bookmanage.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 数据库连接池
 * 高效管理数据库连接，避免频繁创建/销毁连接的开销
 */
public class ConnectionPool {

    // 单例实例
    private static volatile ConnectionPool instance;

    // 连接池配置
    private static final int INITIAL_SIZE = 20; // 初始连接数
    private static final int MAX_SIZE = 100; // 最大连接数
    private static final long MAX_WAIT_MS = 30000; // 获取连接超时时间(毫秒)

    // 数据库配置
    private static final String DRIVER = "com.mysql.jdbc.Driver";
    private static final String URL = "jdbc:mysql://localhost:3306/book_manage?useUnicode=true&characterEncoding=utf8";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "123456";

    // 空闲连接队列
    private final BlockingQueue<Connection> freeConnections;

    // 已创建的连接总数
    private final AtomicInteger totalConnections = new AtomicInteger(0);

    // 正在使用的连接数
    private final AtomicInteger activeConnections = new AtomicInteger(0);

    // 是否已关闭
    private volatile boolean closed = false;

    /**
     * 私有构造函数
     */
    private ConnectionPool() {
        freeConnections = new LinkedBlockingQueue<>(MAX_SIZE);

        // 加载驱动
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("数据库驱动加载失败", e);
        }

        // 初始化连接
        for (int i = 0; i < INITIAL_SIZE; i++) {
            try {
                Connection conn = createConnection();
                freeConnections.offer(conn);
            } catch (SQLException e) {
                System.err.println("[ConnectionPool] 初始化连接失败: " + e.getMessage());
            }
        }

        System.out.println("[ConnectionPool] 连接池初始化完成 - 初始:" + INITIAL_SIZE +
                " 最大:" + MAX_SIZE + " 当前:" + totalConnections.get());
    }

    /**
     * 获取单例实例
     */
    public static ConnectionPool getInstance() {
        if (instance == null) {
            synchronized (ConnectionPool.class) {
                if (instance == null) {
                    instance = new ConnectionPool();
                }
            }
        }
        return instance;
    }

    /**
     * 创建新连接
     */
    private Connection createConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
        totalConnections.incrementAndGet();
        return conn;
    }

    /**
     * 获取连接
     */
    public Connection getConnection() throws SQLException {
        if (closed) {
            throw new SQLException("连接池已关闭");
        }

        Connection conn = null;

        // 先尝试从空闲队列获取
        conn = freeConnections.poll();

        if (conn != null) {
            // 验证连接有效性
            if (isValid(conn)) {
                activeConnections.incrementAndGet();
                return conn;
            } else {
                totalConnections.decrementAndGet();
                // 继续尝试获取其他连接
            }
        }

        // 如果没有空闲连接，尝试创建新连接
        if (totalConnections.get() < MAX_SIZE) {
            try {
                conn = createConnection();
                activeConnections.incrementAndGet();
                return conn;
            } catch (SQLException e) {
                // 创建失败，等待空闲连接
            }
        }

        // 等待空闲连接
        try {
            conn = freeConnections.poll(MAX_WAIT_MS, TimeUnit.MILLISECONDS);
            if (conn != null) {
                if (isValid(conn)) {
                    activeConnections.incrementAndGet();
                    return conn;
                } else {
                    totalConnections.decrementAndGet();
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SQLException("获取连接被中断", e);
        }

        throw new SQLException("获取连接超时，当前活跃:" + activeConnections.get() + " 总数:" + totalConnections.get());
    }

    /**
     * 归还连接
     */
    public void releaseConnection(Connection conn) {
        if (conn == null) {
            return;
        }

        activeConnections.decrementAndGet();

        if (closed || !isValid(conn)) {
            closeConnection(conn);
            return;
        }

        // 归还到空闲队列
        if (!freeConnections.offer(conn)) {
            // 队列满了，直接关闭连接
            closeConnection(conn);
        }
    }

    /**
     * 验证连接是否有效
     */
    private boolean isValid(Connection conn) {
        try {
            return conn != null && !conn.isClosed() && conn.isValid(1);
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * 关闭单个连接
     */
    private void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
                totalConnections.decrementAndGet();
            } catch (SQLException e) {
                // 忽略关闭异常
            }
        }
    }

    /**
     * 获取当前活跃连接数
     */
    public int getActiveCount() {
        return activeConnections.get();
    }

    /**
     * 获取空闲连接数
     */
    public int getFreeCount() {
        return freeConnections.size();
    }

    /**
     * 获取总连接数
     */
    public int getTotalCount() {
        return totalConnections.get();
    }

    /**
     * 获取连接池状态
     */
    public String getStatus() {
        return String.format("[连接池状态] 活跃:%d 空闲:%d 总数:%d",
                getActiveCount(), getFreeCount(), getTotalCount());
    }

    /**
     * 关闭连接池
     */
    public void shutdown() {
        closed = true;
        System.out.println("[ConnectionPool] 正在关闭连接池...");

        Connection conn;
        while ((conn = freeConnections.poll()) != null) {
            closeConnection(conn);
        }

        System.out.println("[ConnectionPool] 连接池已关闭");
    }
}
