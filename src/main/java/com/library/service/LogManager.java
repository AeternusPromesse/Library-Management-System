package com.library.service;

import com.google.gson.reflect.TypeToken;
import com.library.model.Log;
import com.library.util.JsonUtil;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/**
 * 日志管理器：记录登录及各类非查询操作日志（含操作人信息）。
 * 每次新增日志时，调用 saveToFile() 把该条日志直接追加保存到 log/operation.log 文件。
 */
public class LogManager {

    /** JSON 结构化持久化文件 */
    private final Path logFile;

    /** 文本日志文件：log/operation.log */
    private final Path textLogFile;

    private List<Log> logs = new ArrayList<>();

    public LogManager() {
        logFile = Paths.get(System.getProperty("user.dir"), "data", "logs.json");
        textLogFile = Paths.get(System.getProperty("user.dir"), "log", "operation.log");
        logs = JsonUtil.loadList(logFile, new TypeToken<List<Log>>() {}.getType());
    }

    /** 新增一条日志：操作用户 + 操作类型 + 操作信息，并保存到日志文件 */
    public void log(String operator, String type, String info) {
        Log entry = new Log(operator, type, info);
        logs.add(entry);
        JsonUtil.save(logFile, logs);
        saveToFile(entry);
    }

    /**
     * 把每次操作新增的日志，直接追加保存到路径为 log/operation.log 的文本文件上。
     */
    private void saveToFile(Log entry) {
        try {
            if (textLogFile.getParent() != null) {
                Files.createDirectories(textLogFile.getParent());
            }
            Files.writeString(textLogFile, entry.toString() + "\n",
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("写入日志文件失败: " + e.getMessage());
        }
    }

    public List<Log> getLogs() {
        return new ArrayList<>(logs);
    }
}
