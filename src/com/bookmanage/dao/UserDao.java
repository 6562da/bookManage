package com.bookmanage.dao;

import com.bookmanage.model.UserInfo;
import com.bookmanage.util.DBUtil;
import com.bookmanage.util.MD5Util;
import com.bookmanage.util.ReadWriteLockManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户数据访问层
 * 使用读写锁保证线程安全
 */
public class UserDao {

    // 读写锁管理器
    private final ReadWriteLockManager lockManager = ReadWriteLockManager.getInstance();

    /**
     * 用户登录验证（读锁）
     */
    public UserInfo login(String username, String password, String role) {
        lockManager.lockUserRead();
        try {
            return doLogin(username, password, role);
        } finally {
            lockManager.unlockUserRead();
        }
    }

    private UserInfo doLogin(String username, String password, String role) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        UserInfo user = null;

        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM userinfo WHERE username = ? AND pwd = ? AND role = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, MD5Util.encrypt(password));
            pstmt.setString(3, role);

            rs = pstmt.executeQuery();
            if (rs.next()) {
                user = mapResultSetToUser(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }

        return user;
    }

    /**
     * 用户注册（写锁）
     */
    public boolean register(UserInfo userInfo) {
        lockManager.lockUserWrite();
        try {
            return doRegister(userInfo);
        } finally {
            lockManager.unlockUserWrite();
        }
    }

    private boolean doRegister(UserInfo userInfo) {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO userinfo (username, pwd, role, nickname, introduce) VALUES (?, ?, ?, ?, ?)";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, userInfo.getUsername());
            pstmt.setString(2, MD5Util.encrypt(userInfo.getPwd()));
            pstmt.setString(3, userInfo.getRole());
            pstmt.setString(4, userInfo.getNickname());
            pstmt.setString(5, userInfo.getIntroduce());

            int result = pstmt.executeUpdate();
            return result > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt);
        }
    }

    /**
     * 检查用户名是否已存在（读锁）
     */
    public boolean isUsernameExists(String username) {
        lockManager.lockUserRead();
        try {
            return doIsUsernameExists(username);
        } finally {
            lockManager.unlockUserRead();
        }
    }

    private boolean doIsUsernameExists(String username) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM userinfo WHERE username = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);

            rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }

        return false;
    }

    /**
     * 查询所有用户（读锁）
     */
    public List<UserInfo> findAll() {
        lockManager.lockUserRead();
        try {
            return doFindAll();
        } finally {
            lockManager.unlockUserRead();
        }
    }

    private List<UserInfo> doFindAll() {
        List<UserInfo> users = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM userinfo ORDER BY id DESC";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }

        return users;
    }

    /**
     * 按关键字搜索用户（读锁）
     */
    public List<UserInfo> search(String keyword) {
        lockManager.lockUserRead();
        try {
            return doSearch(keyword);
        } finally {
            lockManager.unlockUserRead();
        }
    }

    private List<UserInfo> doSearch(String keyword) {
        List<UserInfo> users = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM userinfo WHERE username LIKE ? OR nickname LIKE ? ORDER BY id DESC";
            pstmt = conn.prepareStatement(sql);
            String pattern = "%" + keyword + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }

        return users;
    }

    /**
     * 更新用户信息（写锁）
     */
    public boolean update(UserInfo user) {
        lockManager.lockUserWrite();
        try {
            return doUpdate(user);
        } finally {
            lockManager.unlockUserWrite();
        }
    }

    private boolean doUpdate(UserInfo user) {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE userinfo SET nickname=?, role=?, introduce=? WHERE id=?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, user.getNickname());
            pstmt.setString(2, user.getRole());
            pstmt.setString(3, user.getIntroduce());
            pstmt.setInt(4, user.getId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt);
        }
    }

    /**
     * 更新用户信息（包含密码）（写锁）
     */
    public boolean updateWithPassword(UserInfo user, String newPassword) {
        lockManager.lockUserWrite();
        try {
            return doUpdateWithPassword(user, newPassword);
        } finally {
            lockManager.unlockUserWrite();
        }
    }

    private boolean doUpdateWithPassword(UserInfo user, String newPassword) {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE userinfo SET nickname=?, role=?, introduce=?, pwd=? WHERE id=?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, user.getNickname());
            pstmt.setString(2, user.getRole());
            pstmt.setString(3, user.getIntroduce());
            pstmt.setString(4, MD5Util.encrypt(newPassword));
            pstmt.setInt(5, user.getId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt);
        }
    }

    /**
     * 删除用户（写锁）
     */
    public boolean delete(int id) {
        lockManager.lockUserWrite();
        try {
            return doDelete(id);
        } finally {
            lockManager.unlockUserWrite();
        }
    }

    private boolean doDelete(int id) {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBUtil.getConnection();
            String sql = "DELETE FROM userinfo WHERE id=?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt);
        }
    }

    /**
     * 根据ID查询用户（读锁）
     */
    public UserInfo findById(int id) {
        lockManager.lockUserRead();
        try {
            return doFindById(id);
        } finally {
            lockManager.unlockUserRead();
        }
    }

    private UserInfo doFindById(int id) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM userinfo WHERE id=?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }

        return null;
    }

    /**
     * 将ResultSet映射为UserInfo对象
     */
    private UserInfo mapResultSetToUser(ResultSet rs) throws SQLException {
        UserInfo user = new UserInfo();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPwd(rs.getString("pwd"));
        user.setRole(rs.getString("role"));
        user.setNickname(rs.getString("nickname"));
        user.setIntroduce(rs.getString("introduce"));
        return user;
    }
}
