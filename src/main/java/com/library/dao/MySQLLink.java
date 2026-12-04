package com.library.dao;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * MySQL 数据库连接类：读取 data/mysql.properties 配置，
 * 实现与指定数据库的连接并返回连接对象。
 */
public class MySQLLink {

    /** 默认连接的数据库名 */
    public static final String DB_NAME = "Library";

    private final String host;
    private final String port;
    private final String user;
    private final String password;

    public MySQLLink() {
        Properties props = new Properties();
        Path file = Paths.get(System.getProperty("user.dir"), "data", "mysql.properties");
        if (Files.exists(file)) {
            try (InputStream in = Files.newInputStream(file)) {
                props.load(in);
            } catch (IOException e) {
                System.err.println("读取 mysql.properties 失败: " + e.getMessage());
            }
        }
        this.host = props.getProperty("host", "localhost");
        this.port = props.getProperty("port", "3306");
        this.user = props.getProperty("user", "root");
        this.password = props.getProperty("password", "");
    }

    /**
     * 实现与 MySQL 上的 dBName 数据库的连接，并返回一个连接对象。
     * 调用方负责关闭返回的连接。
     */
    public Connection getConForMySQL(String dBName) throws SQLException {
        String url = "jdbc:mysql://" + host + ":" + port + "/" + dBName
                + "?useSSL=false&allowPublicKeyRetrieval=true"
                + "&serverTimezone=Asia/Shanghai&characterEncoding=utf8";
        return DriverManager.getConnection(url, user, password);
    }

    /** 不指定数据库连接 MySQL 服务器（用于建库） */
    private Connection getServerCon() throws SQLException {
        String url = "jdbc:mysql://" + host + ":" + port
                + "?useSSL=false&allowPublicKeyRetrieval=true"
                + "&serverTimezone=Asia/Shanghai&characterEncoding=utf8";
        return DriverManager.getConnection(url, user, password);
    }

    /** 若数据库不存在则创建（utf8mb4 字符集） */
    public void createDatabase(String dBName) throws SQLException {
        try (Connection con = getServerCon();
             Statement st = con.createStatement()) {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + dBName
                    + "` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        }
    }
}
