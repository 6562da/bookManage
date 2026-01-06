package com.bookmanage.dao;

import com.bookmanage.model.UserInfo;
import com.bookmanage.util.DBUtil;
import com.bookmanage.util.MD5Util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 用户数据访问层
 */
public class UserDao {

    /**
     * 用户登录验证
     * 
     * @param username 用户名
     * @param password 密码（明文）
     * @param role     角色
     * @return 登录成功返回用户对象，失败返回null
     */
    public UserInfo login(String username, String password, String role) {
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
                user = new UserInfo();
                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                user.setPwd(rs.getString("pwd"));
                user.setRole(rs.getString("role"));
                user.setNickname(rs.getString("nickname"));
                user.setIntroduce(rs.getString("introduce"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }

        return user;
    }

    /**
     * 用户注册
     * 
     * @param userInfo 用户信息（密码应为明文，方法内部会加密）
     * @return 注册成功返回true，失败返回false
     */
    public boolean register(UserInfo userInfo) {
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
     * 检查用户名是否已存在
     * 
     * @param username 用户名
     * @return 存在返回true，不存在返回false
     */
    public boolean isUsernameExists(String username) {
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
}
