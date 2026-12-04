package com.library.dao;

import com.library.model.Admin;
import com.library.model.Operator;
import com.library.model.Student;
import com.library.model.Teacher;
import com.library.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * User 表数据访问对象：实现 User 对象的新增、验证、查询、修改。
 */
public class UserDAO {

    private final MySQLLink link = new MySQLLink();

    /** 新增用户 */
    public void insert(User u) throws SQLException {
        String sql = "INSERT INTO user (id, username, password, phone, major, role, login_time,"
                + " permission_level, hire_date, grade, college, title, area, position,"
                + " create_time, update_time) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection con = link.getConForMySQL(MySQLLink.DB_NAME);
             PreparedStatement ps = con.prepareStatement(sql)) {
            fill(ps, u);
            ps.executeUpdate();
        }
    }

    /** 修改用户（登录时间、更新时间等） */
    public void update(User u) throws SQLException {
        String sql = "UPDATE user SET username=?, password=?, phone=?, major=?, role=?, login_time=?,"
                + " permission_level=?, hire_date=?, grade=?, college=?, title=?, area=?, position=?,"
                + " update_time=? WHERE id=?";
        try (Connection con = link.getConForMySQL(MySQLLink.DB_NAME);
             PreparedStatement ps = con.prepareStatement(sql)) {
            int i = 1;
            ps.setString(i++, u.getUsername());
            ps.setString(i++, u.getPassword());
            setNullableString(ps, i++, u.getPhone());
            setNullableString(ps, i++, u.getMajor());
            ps.setString(i++, u.getRole());
            ps.setTimestamp(i++, u.getLoginTime() == null ? null : Timestamp.valueOf(u.getLoginTime()));
            if (u instanceof Admin a) {
                ps.setInt(i++, a.getPermissionLevel());
                ps.setDate(i++, a.getHireDate() == null ? null : java.sql.Date.valueOf(a.getHireDate()));
            } else {
                ps.setNull(i++, java.sql.Types.INTEGER);
                ps.setNull(i++, java.sql.Types.DATE);
            }
            if (u instanceof Student s) {
                setNullableString(ps, i++, s.getGrade());
                setNullableString(ps, i++, s.getCollege());
            } else if (u instanceof Teacher t) {
                ps.setNull(i++, java.sql.Types.VARCHAR);
                setNullableString(ps, i++, t.getCollege());
            } else {
                ps.setNull(i++, java.sql.Types.VARCHAR);
                ps.setNull(i++, java.sql.Types.VARCHAR);
            }
            if (u instanceof Teacher t) {
                setNullableString(ps, i++, t.getTitle());
            } else {
                ps.setNull(i++, java.sql.Types.VARCHAR);
            }
            if (u instanceof Operator o) {
                setNullableString(ps, i++, o.getArea());
                setNullableString(ps, i++, o.getPosition());
            } else {
                ps.setNull(i++, java.sql.Types.VARCHAR);
                ps.setNull(i++, java.sql.Types.VARCHAR);
            }
            ps.setTimestamp(i++, Timestamp.valueOf(u.getUpdateTime()));
            ps.setInt(i, u.getId());
            ps.executeUpdate();
        }
    }

    /** 登录验证：用户名与密码匹配则返回用户对象，否则返回 null */
    public User verify(String username, String password) throws SQLException {
        String sql = "SELECT * FROM user WHERE username=? AND password=?";
        try (Connection con = link.getConForMySQL(MySQLLink.DB_NAME);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /** 查询全部用户 */
    public List<User> findAll() throws SQLException {
        String sql = "SELECT * FROM user ORDER BY id";
        List<User> list = new ArrayList<>();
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
    public User findById(int id) throws SQLException {
        String sql = "SELECT * FROM user WHERE id=?";
        try (Connection con = link.getConForMySQL(MySQLLink.DB_NAME);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /** 按用户名查询 */
    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM user WHERE username=?";
        try (Connection con = link.getConForMySQL(MySQLLink.DB_NAME);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    // ==================== 内部工具 ====================

    private static void fill(PreparedStatement ps, User u) throws SQLException {
        int i = 1;
        ps.setInt(i++, u.getId());
        ps.setString(i++, u.getUsername());
        ps.setString(i++, u.getPassword());
        setNullableString(ps, i++, u.getPhone());
        setNullableString(ps, i++, u.getMajor());
        ps.setString(i++, u.getRole());
        ps.setTimestamp(i++, u.getLoginTime() == null ? null : Timestamp.valueOf(u.getLoginTime()));
        // 各角色专有字段（college 列由 Student / Teacher 共用）
        if (u instanceof Admin a) {
            ps.setInt(i++, a.getPermissionLevel());
            ps.setDate(i++, a.getHireDate() == null ? null : java.sql.Date.valueOf(a.getHireDate()));
        } else {
            ps.setNull(i++, java.sql.Types.INTEGER);
            ps.setNull(i++, java.sql.Types.DATE);
        }
        if (u instanceof Student s) {
            setNullableString(ps, i++, s.getGrade());
            setNullableString(ps, i++, s.getCollege());
        } else if (u instanceof Teacher t) {
            ps.setNull(i++, java.sql.Types.VARCHAR);
            setNullableString(ps, i++, t.getCollege());
        } else {
            ps.setNull(i++, java.sql.Types.VARCHAR);
            ps.setNull(i++, java.sql.Types.VARCHAR);
        }
        if (u instanceof Teacher t) {
            setNullableString(ps, i++, t.getTitle());
        } else {
            ps.setNull(i++, java.sql.Types.VARCHAR);
        }
        if (u instanceof Operator o) {
            setNullableString(ps, i++, o.getArea());
            setNullableString(ps, i++, o.getPosition());
        } else {
            ps.setNull(i++, java.sql.Types.VARCHAR);
            ps.setNull(i++, java.sql.Types.VARCHAR);
        }
        ps.setTimestamp(i++, Timestamp.valueOf(u.getCreateTime()));
        ps.setTimestamp(i, Timestamp.valueOf(u.getUpdateTime()));
    }

    /** 结果行 → User 子类对象（按 role 选择子类） */
    private static User mapRow(ResultSet rs) throws SQLException {
        String role = rs.getString("role");
        User u = switch (role == null ? "" : role) {
            case User.ROLE_ADMIN -> new Admin();
            case User.ROLE_STUDENT -> new Student();
            case User.ROLE_TEACHER -> new Teacher();
            case User.ROLE_OPERATOR -> new Operator();
            default -> new User();
        };
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setPassword(rs.getString("password"));
        u.setPhone(rs.getString("phone"));
        u.setMajor(rs.getString("major"));
        u.setRole(role);
        Timestamp loginTime = rs.getTimestamp("login_time");
        u.setLoginTime(loginTime == null ? null : loginTime.toLocalDateTime());
        if (u instanceof Admin a) {
            int level = rs.getInt("permission_level");
            if (!rs.wasNull()) {
                a.setPermissionLevel(level);
            }
            java.sql.Date hire = rs.getDate("hire_date");
            if (hire != null) {
                a.setHireDate(hire.toLocalDate());
            }
        }
        if (u instanceof Student s) {
            s.setGrade(rs.getString("grade"));
            s.setCollege(rs.getString("college"));
        }
        if (u instanceof Teacher t) {
            t.setCollege(rs.getString("college"));
            t.setTitle(rs.getString("title"));
        }
        if (u instanceof Operator o) {
            o.setArea(rs.getString("area"));
            o.setPosition(rs.getString("position"));
        }
        Timestamp ct = rs.getTimestamp("create_time");
        if (ct != null) {
            u.setCreateTime(ct.toLocalDateTime());
        }
        Timestamp ut = rs.getTimestamp("update_time");
        if (ut != null) {
            u.setUpdateTime(ut.toLocalDateTime());
        }
        return u;
    }

    private static void setNullableString(PreparedStatement ps, int index, String value)
            throws SQLException {
        if (value == null || value.isEmpty()) {
            ps.setNull(index, java.sql.Types.VARCHAR);
        } else {
            ps.setString(index, value);
        }
    }

    /** 供其他 DAO 复用的类型转换工具 */
    static LocalDateTime toLocalDateTime(Timestamp t) {
        return t == null ? null : t.toLocalDateTime();
    }

    static LocalDate toLocalDate(java.sql.Date d) {
        return d == null ? null : d.toLocalDate();
    }
}
