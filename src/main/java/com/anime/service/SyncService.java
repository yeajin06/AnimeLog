package com.anime.service;

import com.anime.dao.AnimeDAO;

public class SyncService {
    private static final int PAGE_SIZE = 20;   // Kitsu는 한 번에 최대 20개

    private final KitsuClient client = new KitsuClient();
    private final AnimeDAO dao = new AnimeDAO();

    // 인기순 상위 total개를 받아 DB에 저장. 반환값: 저장한 애니 수
    public int sync(int total) throws Exception {
        int saved = 0;
        for (int offset = 0; offset < total; offset += PAGE_SIZE) {
            KitsuPage page = client.fetchPage(PAGE_SIZE, offset);
            saved += dao.savePage(page);
            System.out.println("저장 진행: " + (offset + PAGE_SIZE) + " / " + total);
            Thread.sleep(500);   // API 서버에 부담을 주지 않도록 0.5초 쉬기
        }
        return saved;
    }
}