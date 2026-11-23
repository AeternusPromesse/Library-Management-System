package com.library.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 操作日志实体类：记录操作用户、操作类型、操作信息与操作时间。
 * toString 按如下格式输出（写入 log/operation.log）：
 * ========================================
 * 操作用户： 李四
 * 操作类型： 注册
 * 操作信息： 用户[李四/管理员]
 * 操作时间： 2026-11-03 18:53:17
 * ========================================
 */
public class Log {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private String operator; // 操作用户
    private String type;     // 操作类型（注册/登录/借书/还书等）
    private String info;     // 操作信息
    private LocalDateTime time; // 操作时间

    public Log() {
    }

    public Log(String operator, String type, String info) {
        this.operator = operator;
        this.type = type;
        this.info = info;
        this.time = LocalDateTime.now();
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getInfo() {
        return info;
    }

    public void setInfo(String info) {
        this.info = info;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public void setTime(LocalDateTime time) {
        this.time = time;
    }

    @Override
    public String toString() {
        return "========================================\n"
                + "操作用户： " + operator + "\n"
                + "操作类型： " + type + "\n"
                + "操作信息： " + info + "\n"
                + "操作时间： " + time.format(FORMATTER) + "\n"
                + "========================================";
    }
}
