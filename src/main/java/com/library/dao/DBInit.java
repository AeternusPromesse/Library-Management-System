package com.library.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * 数据库初始化：首次运行时自动创建 Library 数据库与 user、book、bookcopy、loan 4 张表。
 */
public class DBInit {

    private final MySQLLink link;

    public DBInit() {
        this.link = new MySQLLink();
    }

    /** 建库建表（已存在则跳过），失败抛出 SQLException */
    public void init() throws SQLException {
        link.createDatabase(MySQLLink.DB_NAME);
        try (Connection con = link.getConForMySQL(MySQLLink.DB_NAME);
             Statement st = con.createStatement()) {
            // 用户表：单表继承，各角色专有字段可空
            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS user (
                        id INT PRIMARY KEY,
                        username VARCHAR(50) NOT NULL,
                        password VARCHAR(100) NOT NULL,
                        phone VARCHAR(20),
                        major VARCHAR(100),
                        role VARCHAR(20) NOT NULL,
                        login_time DATETIME NULL,
                        permission_level INT NULL,
                        hire_date DATE NULL,
                        grade VARCHAR(20) NULL,
                        college VARCHAR(100) NULL,
                        title VARCHAR(50) NULL,
                        area VARCHAR(100) NULL,
                        position VARCHAR(50) NULL,
                        create_time DATETIME,
                        update_time DATETIME
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                    """);
            // 图书表
            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS book (
                        id INT PRIMARY KEY,
                        title VARCHAR(100) NOT NULL,
                        author VARCHAR(100),
                        type VARCHAR(50),
                        publisher VARCHAR(100),
                        days INT,
                        price DOUBLE,
                        stock INT,
                        status VARCHAR(20),
                        create_time DATETIME,
                        update_time DATETIME
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                    """);
            // 图书副本表
            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS bookcopy (
                        copy_id INT PRIMARY KEY,
                        book_id INT NOT NULL,
                        borrowed TINYINT(1) DEFAULT 0,
                        status VARCHAR(20) DEFAULT '正常',
                        create_time DATETIME,
                        update_time DATETIME
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                    """);
            // 借阅记录表
            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS loan (
                        id INT PRIMARY KEY,
                        book_id INT NOT NULL,
                        user_id INT NOT NULL,
                        copy_id INT NOT NULL,
                        borrow_date DATE,
                        due_date DATE,
                        return_date DATE NULL,
                        fine DOUBLE DEFAULT 0,
                        create_time DATETIME,
                        update_time DATETIME
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                    """);
        }
    }
}
