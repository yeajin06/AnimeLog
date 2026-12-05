package com.anime.service;

public class SyncTest {
    public static void main(String[] args) throws Exception {
        int saved = new SyncService().sync(100);   // 먼저 100개로 테스트
        System.out.println("동기화 완료: " + saved + "개 저장");
    }
}