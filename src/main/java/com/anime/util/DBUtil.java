package com.anime.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

public class DBUtil {
    private static final String URL;
    private static final String USER;
    private static final String PASSWORD;

    // 클래스가 처음 로딩될 때 한 번만 실행되는 static 블록
    static {
        try (InputStream in = DBUtil.class.getClassLoader()
                .getResourceAsStream("db.properties")) {
            Properties p = new Properties();
            p.load(in);                      // 파일 내용을 key=value로 읽음
            URL = p.getProperty("db.url");
            USER = p.getProperty("db.user");
            PASSWORD = p.getProperty("db.password");
            Class.forName("com.mysql.cj.jdbc.Driver");  // 드라이버 로딩
        } catch (Exception e) {
            throw new RuntimeException("DB 설정을 읽을 수 없습니다.", e);
        }
    }

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}