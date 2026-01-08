package com.bookmanage.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 数据库连接工具类
 * 使用连接池管理数据库连接
 */
public class DBUtil {

    // 连接池实例
    private static final ConnectionPool connectionPool = ConnectionPool.getInstance();

    /**
     * 获取数据库连接（从连接池获取）
     */
    public static Connection getConnection() throws SQLException {
        return connectionPool.getConnection();
    }

    /**
     * 关闭数据库资源（归还连接到连接池）
     */
    public static void close(Connection conn, PreparedStatement pstmt, ResultSet rs) {
        try {
            if (rs != null) {
                rs.close();
            }
            if (pstmt != null) {
                pstmt.close();
            }
            // 归还连接到连接池，而不是关闭
            if (conn != null) {
                connectionPool.releaseConnection(conn);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * 关闭数据库资源（无ResultSet）
     */
    public static void close(Connection conn, PreparedStatement pstmt) {
        close(conn, pstmt, null);
    }

    /**
     * 获取连接池状态
     */
    public static String getPoolStatus() {
        return connectionPool.getStatus();
    }

    /**
     * 关闭连接池
     */
    public static void shutdown() {
        connectionPool.shutdown();
    }
}
