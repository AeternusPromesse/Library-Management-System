package com.library.dao;

import com.library.model.BookCopy;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * BookCopy 表数据访问对象：实现图书副本的新增、状态的修改和各种查询。
 */
public class BookCopyDAO {

    private final MySQLLink link = new MySQLLink();

    /** 新增副本 */
    public void insert(BookCopy c) throws SQLException {
        String sql = "INSERT INTO bookcopy (copy_id, book_id, borrowed, status,"
                + " create_time, update_time) VALUES (?,?,?,?,?,?)";
        try (Connection con = link.getConForMySQL(MySQLLink.DB_NAME);
             PreparedStatement ps = con.prepareStatement(sql)) {
            fill(ps, c);
            ps.executeUpdate();
        }
    }

    /** 修改副本（借出状态 + 状态 + 更新时间） */
    public void update(BookCopy c) throws SQLException {
        String sql = "UPDATE bookcopy SET book_id=?, borrowed=?, status=?, update_time=? WHERE copy_id=?";
        try (Connection con = link.getConForMySQL(MySQLLink.DB_NAME);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, c.getBookId());
            ps.setBoolean(2, c.isBorrowed());
            ps.setString(3, c.getStatus());
            ps.setTimestamp(4, Timestamp.valueOf(c.getUpdateTime()));
            ps.setInt(5, c.getCopyId());
            ps.executeUpdate();
        }
    }

    /** 修改副本状态（正常/损坏/废弃） */
    public void updateStatus(int copyId, String newStatus) throws SQLException {
        String sql = "UPDATE bookcopy SET status=?, update_time=? WHERE copy_id=?";
        try (Connection con = link.getConForMySQL(MySQLLink.DB_NAME);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setTimestamp(2, Timestamp.valueOf(java.time.LocalDateTime.now()));
            ps.setInt(3, copyId);
            ps.executeUpdate();
        }
    }

    /** 修改副本借出状态 */
    public void updateBorrowed(int copyId, boolean borrowed) throws SQLException {
        String sql = "UPDATE bookcopy SET borrowed=?, update_time=? WHERE copy_id=?";
        try (Connection con = link.getConForMySQL(MySQLLink.DB_NAME);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, borrowed);
            ps.setTimestamp(2, Timestamp.valueOf(java.time.LocalDateTime.now()));
            ps.setInt(3, copyId);
            ps.executeUpdate();
        }
    }

    /** 查询全部副本 */
    public List<BookCopy> findAll() throws SQLException {
        String sql = "SELECT * FROM bookcopy ORDER BY copy_id";
        List<BookCopy> list = new ArrayList<>();
        try (Connection con = link.getConForMySQL(MySQLLink.DB_NAME);
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** 查询某本图书的全部副本 */
    public List<BookCopy> findByBook(int bookId) throws SQLException {
        String sql = "SELECT * FROM bookcopy WHERE book_id=? ORDER BY copy_id";
        List<BookCopy> list = new ArrayList<>();
        try (Connection con = link.getConForMySQL(MySQLLink.DB_NAME);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /** 按副本 ID 查询 */
    public BookCopy findByCopyId(int copyId) throws SQLException {
        String sql = "SELECT * FROM bookcopy WHERE copy_id=?";
        try (Connection con = link.getConForMySQL(MySQLLink.DB_NAME);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, copyId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /** 查询某图书的可借副本（状态正常且未借出） */
    public List<BookCopy> findAvailableByBook(int bookId) throws SQLException {
        return findByBook(bookId).stream().filter(BookCopy::isAvailable).toList();
    }

    // ==================== 内部工具 ====================

    private static void fill(PreparedStatement ps, BookCopy c) throws SQLException {
        ps.setInt(1, c.getCopyId());
        ps.setInt(2, c.getBookId());
        ps.setBoolean(3, c.isBorrowed());
        ps.setString(4, c.getStatus());
        ps.setTimestamp(5, Timestamp.valueOf(c.getCreateTime()));
        ps.setTimestamp(6, Timestamp.valueOf(c.getUpdateTime()));
    }

    static BookCopy mapRow(ResultSet rs) throws SQLException {
        BookCopy c = new BookCopy();
        c.setCopyId(rs.getInt("copy_id"));
        c.setBookId(rs.getInt("book_id"));
        c.setBorrowed(rs.getBoolean("borrowed"));
        c.setStatus(rs.getString("status"));
        c.setId(rs.getInt("copy_id"));
        Timestamp ct = rs.getTimestamp("create_time");
        if (ct != null) {
            c.setCreateTime(ct.toLocalDateTime());
        }
        Timestamp ut = rs.getTimestamp("update_time");
        if (ut != null) {
            c.setUpdateTime(ut.toLocalDateTime());
        }
        return c;
    }
}
