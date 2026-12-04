package com.library.dao;

import com.library.model.Loan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Loan 表数据访问对象：实现借阅记录的新增、修改、查询。
 */
public class LoanDAO {

    private final MySQLLink link = new MySQLLink();

    /** 新增借阅记录 */
    public void insert(Loan l) throws SQLException {
        String sql = "INSERT INTO loan (id, book_id, user_id, copy_id, borrow_date, due_date,"
                + " return_date, fine, create_time, update_time) VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (Connection con = link.getConForMySQL(MySQLLink.DB_NAME);
             PreparedStatement ps = con.prepareStatement(sql)) {
            fill(ps, l);
            ps.executeUpdate();
        }
    }

    /** 修改借阅记录（归还日期、罚款、更新时间） */
    public void update(Loan l) throws SQLException {
        String sql = "UPDATE loan SET book_id=?, user_id=?, copy_id=?, borrow_date=?, due_date=?,"
                + " return_date=?, fine=?, update_time=? WHERE id=?";
        try (Connection con = link.getConForMySQL(MySQLLink.DB_NAME);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, l.getBookId());
            ps.setInt(2, l.getUserId());
            ps.setInt(3, l.getCopyId());
            ps.setDate(4, l.getBorrowDate() == null ? null : java.sql.Date.valueOf(l.getBorrowDate()));
            ps.setDate(5, l.getDueDate() == null ? null : java.sql.Date.valueOf(l.getDueDate()));
            ps.setDate(6, l.getReturnDate() == null ? null : java.sql.Date.valueOf(l.getReturnDate()));
            ps.setDouble(7, l.getFine());
            ps.setTimestamp(8, Timestamp.valueOf(l.getUpdateTime()));
            ps.setInt(9, l.getId());
            ps.executeUpdate();
        }
    }

    /** 查询全部借阅记录 */
    public List<Loan> findAll() throws SQLException {
        String sql = "SELECT * FROM loan ORDER BY id";
        List<Loan> list = new ArrayList<>();
        try (Connection con = link.getConForMySQL(MySQLLink.DB_NAME);
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** 查询某用户的全部借阅记录 */
    public List<Loan> findByUser(int userId) throws SQLException {
        String sql = "SELECT * FROM loan WHERE user_id=? ORDER BY id";
        List<Loan> list = new ArrayList<>();
        try (Connection con = link.getConForMySQL(MySQLLink.DB_NAME);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /** 按 ID 查询 */
    public Loan findById(int id) throws SQLException {
        String sql = "SELECT * FROM loan WHERE id=?";
        try (Connection con = link.getConForMySQL(MySQLLink.DB_NAME);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    // ==================== 内部工具 ====================

    private static void fill(PreparedStatement ps, Loan l) throws SQLException {
        ps.setInt(1, l.getId());
        ps.setInt(2, l.getBookId());
        ps.setInt(3, l.getUserId());
        ps.setInt(4, l.getCopyId());
        ps.setDate(5, l.getBorrowDate() == null ? null : java.sql.Date.valueOf(l.getBorrowDate()));
        ps.setDate(6, l.getDueDate() == null ? null : java.sql.Date.valueOf(l.getDueDate()));
        ps.setDate(7, l.getReturnDate() == null ? null : java.sql.Date.valueOf(l.getReturnDate()));
        ps.setDouble(8, l.getFine());
        ps.setTimestamp(9, Timestamp.valueOf(l.getCreateTime()));
        ps.setTimestamp(10, Timestamp.valueOf(l.getUpdateTime()));
    }

    private static Loan mapRow(ResultSet rs) throws SQLException {
        Loan l = new Loan();
        l.setId(rs.getInt("id"));
        l.setBookId(rs.getInt("book_id"));
        l.setUserId(rs.getInt("user_id"));
        l.setCopyId(rs.getInt("copy_id"));
        java.sql.Date bd = rs.getDate("borrow_date");
        if (bd != null) {
            l.setBorrowDate(bd.toLocalDate());
        }
        java.sql.Date dd = rs.getDate("due_date");
        if (dd != null) {
            l.setDueDate(dd.toLocalDate());
        }
        java.sql.Date rd = rs.getDate("return_date");
        if (rd != null) {
            l.setReturnDate(rd.toLocalDate());
        }
        l.setFine(rs.getDouble("fine"));
        Timestamp ct = rs.getTimestamp("create_time");
        if (ct != null) {
            l.setCreateTime(ct.toLocalDateTime());
        }
        Timestamp ut = rs.getTimestamp("update_time");
        if (ut != null) {
            l.setUpdateTime(ut.toLocalDateTime());
        }
        return l;
    }
}
