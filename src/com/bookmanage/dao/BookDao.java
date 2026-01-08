package com.bookmanage.dao;

import com.bookmanage.model.Book;
import com.bookmanage.util.DBUtil;
import com.bookmanage.util.ReadWriteLockManager;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 图书数据访问层
 * 使用读写锁保证线程安全
 */
public class BookDao {

    // 读写锁管理器
    private final ReadWriteLockManager lockManager = ReadWriteLockManager.getInstance();

    /**
     * 查询所有图书（读锁）
     */
    public List<Book> findAll() {
        lockManager.lockBookRead();
        try {
            return doFindAll();
        } finally {
            lockManager.unlockBookRead();
        }
    }

    private List<Book> doFindAll() {
        List<Book> books = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM books ORDER BY id DESC";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }

        return books;
    }

    /**
     * 按关键字搜索图书（读锁）
     */
    public List<Book> search(String keyword) {
        lockManager.lockBookRead();
        try {
            return doSearch(keyword);
        } finally {
            lockManager.unlockBookRead();
        }
    }

    private List<Book> doSearch(String keyword) {
        List<Book> books = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM books WHERE bookname LIKE ? OR author LIKE ? ORDER BY id DESC";
            pstmt = conn.prepareStatement(sql);
            String pattern = "%" + keyword + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }

        return books;
    }

    /**
     * 新增图书（写锁）
     */
    public boolean add(Book book) {
        lockManager.lockBookWrite();
        try {
            return doAdd(book);
        } finally {
            lockManager.unlockBookWrite();
        }
    }

    private boolean doAdd(Book book) {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO books (bookname, author, price, isbn, company, num, comment) VALUES (?, ?, ?, ?, ?, ?, ?)";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, book.getBookname());
            pstmt.setString(2, book.getAuthor());
            pstmt.setBigDecimal(3, book.getPrice());
            pstmt.setString(4, book.getIsbn());
            pstmt.setString(5, book.getCompany());
            pstmt.setInt(6, book.getNum());
            pstmt.setString(7, book.getComment());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt);
        }
    }

    /**
     * 更新图书（写锁）
     */
    public boolean update(Book book) {
        lockManager.lockBookWrite();
        try {
            return doUpdate(book);
        } finally {
            lockManager.unlockBookWrite();
        }
    }

    private boolean doUpdate(Book book) {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE books SET bookname=?, author=?, price=?, isbn=?, company=?, num=?, comment=? WHERE id=?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, book.getBookname());
            pstmt.setString(2, book.getAuthor());
            pstmt.setBigDecimal(3, book.getPrice());
            pstmt.setString(4, book.getIsbn());
            pstmt.setString(5, book.getCompany());
            pstmt.setInt(6, book.getNum());
            pstmt.setString(7, book.getComment());
            pstmt.setInt(8, book.getId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt);
        }
    }

    /**
     * 删除图书（写锁）
     */
    public boolean delete(int id) {
        lockManager.lockBookWrite();
        try {
            return doDelete(id);
        } finally {
            lockManager.unlockBookWrite();
        }
    }

    private boolean doDelete(int id) {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBUtil.getConnection();
            String sql = "DELETE FROM books WHERE id=?";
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
     * 根据ID查询图书（读锁）
     */
    public Book findById(int id) {
        lockManager.lockBookRead();
        try {
            return doFindById(id);
        } finally {
            lockManager.unlockBookRead();
        }
    }

    private Book doFindById(int id) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM books WHERE id=?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToBook(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }

        return null;
    }

    /**
     * 将ResultSet映射为Book对象
     */
    private Book mapResultSetToBook(ResultSet rs) throws SQLException {
        Book book = new Book();
        book.setId(rs.getInt("id"));
        book.setBookname(rs.getString("bookname"));
        book.setAuthor(rs.getString("author"));
        book.setPrice(rs.getBigDecimal("price"));
        book.setIsbn(rs.getString("isbn"));
        book.setCompany(rs.getString("company"));
        book.setNum(rs.getInt("num"));
        book.setComment(rs.getString("comment"));
        return book;
    }
}
