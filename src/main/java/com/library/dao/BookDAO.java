package com.library.dao;

import com.library.model.Book;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Book 表数据访问对象：实现图书对象的新增、废弃、修改、查询。
 */
public class BookDAO {

    private final MySQLLink link = new MySQLLink();

    /** 新增图书 */
    public void insert(Book b) throws SQLException {
        String sql = "INSERT INTO book (id, title, author, type, publisher, days, price, stock,"
                + " status, create_time, update_time) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection con = link.getConForMySQL(MySQLLink.DB_NAME);
             PreparedStatement ps = con.prepareStatement(sql)) {
            fill(ps, b);
            ps.executeUpdate();
        }
    }

    /** 修改图书（书名、作者、类型、出版社、期限、价格、库存） */
    public void update(Book b) throws SQLException {
        String sql = "UPDATE book SET title=?, author=?, type=?, publisher=?, days=?, price=?,"
                + " stock=?, status=?, update_time=? WHERE id=?";
        try (Connection con = link.getConForMySQL(MySQLLink.DB_NAME);
             PreparedStatement ps = con.prepareStatement(sql)) {
            int i = 1;
            ps.setString(i++, b.getTitle());
            ps.setString(i++, b.getAuthor());
            ps.setString(i++, b.getType());
            ps.setString(i++, b.getPublisher());
            ps.setInt(i++, b.getDays());
            ps.setDouble(i++, b.getPrice());
            ps.setInt(i++, b.getStock());
            ps.setString(i++, b.getStatus());
            ps.setTimestamp(i++, Timestamp.valueOf(b.getUpdateTime()));
            ps.setInt(i, b.getId());
            ps.executeUpdate();
        }
    }

    /** 废弃图书：状态改为"已废弃" */
    public void discard(int bookId) throws SQLException {
        String sql = "UPDATE book SET status=?, update_time=? WHERE id=?";
        try (Connection con = link.getConForMySQL(MySQLLink.DB_NAME);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, Book.STATUS_DISCARDED);
            ps.setTimestamp(2, Timestamp.valueOf(java.time.LocalDateTime.now()));
            ps.setInt(3, bookId);
            ps.executeUpdate();
        }
    }

    /** 查询全部图书（按 id 排序） */
    public List<Book> findAll() throws SQLException {
        String sql = "SELECT * FROM book ORDER BY id";
        List<Book> list = new ArrayList<>();
        try (Connection con = link.getConForMySQL(MySQLLink.DB_NAME);
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** 按 ID 查询 */
    public Book findById(int id) throws SQLException {
        String sql = "SELECT * FROM book WHERE id=?";
        try (Connection con = link.getConForMySQL(MySQLLink.DB_NAME);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    // ==================== 内部工具 ====================

    private static void fill(PreparedStatement ps, Book b) throws SQLException {
        ps.setInt(1, b.getId());
        ps.setString(2, b.getTitle());
        ps.setString(3, b.getAuthor());
        ps.setString(4, b.getType());
        ps.setString(5, b.getPublisher());
        ps.setInt(6, b.getDays());
        ps.setDouble(7, b.getPrice());
        ps.setInt(8, b.getStock());
        ps.setString(9, b.getStatus());
        ps.setTimestamp(10, Timestamp.valueOf(b.getCreateTime()));
        ps.setTimestamp(11, Timestamp.valueOf(b.getUpdateTime()));
    }

    static Book mapRow(ResultSet rs) throws SQLException {
        Book b = new Book();
        b.setId(rs.getInt("id"));
        b.setTitle(rs.getString("title"));
        b.setAuthor(rs.getString("author"));
        b.setType(rs.getString("type"));
        b.setPublisher(rs.getString("publisher"));
        b.setDays(rs.getInt("days"));
        b.setPrice(rs.getDouble("price"));
        b.setStock(rs.getInt("stock"));
        b.setStatus(rs.getString("status"));
        Timestamp ct = rs.getTimestamp("create_time");
        if (ct != null) {
            b.setCreateTime(ct.toLocalDateTime());
        }
        Timestamp ut = rs.getTimestamp("update_time");
        if (ut != null) {
            b.setUpdateTime(ut.toLocalDateTime());
        }
        return b;
    }
}
