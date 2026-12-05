package com.anime.util;

import java.sql.Connection;

public class DBTest {
    public static void main(String[] args) throws Exception {
        try (Connection conn = DBUtil.getConnection()) {
            System.out.println("DB 연결 성공: " + conn.getCatalog());
        }
    }
}