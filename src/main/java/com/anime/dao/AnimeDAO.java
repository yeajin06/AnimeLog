package com.anime.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.anime.dto.Anime;
import com.anime.dto.Category;
import com.anime.service.KitsuPage;
import com.anime.util.DBUtil;

public class AnimeDAO {

    // 한 페이지(애니 목록 + 카테고리)를 DB에 저장. 반환값: 저장한 애니 수
    public int savePage(KitsuPage page) throws Exception {
        // 이미 있는 데이터면 UPDATE, 없으면 INSERT (같은 데이터를 여러 번 받아도 중복 오류 없음)
        String catSql = "INSERT INTO category (category_id, title, slug, total_media_count, nsfw) "
                + "VALUES (?,?,?,?,?) "
                + "ON DUPLICATE KEY UPDATE title=VALUES(title), slug=VALUES(slug), "
                + "total_media_count=VALUES(total_media_count), nsfw=VALUES(nsfw)";

        String animeSql = "INSERT INTO anime (kitsu_id, slug, title, title_ja, poster_url, subtype, status, "
                + "episode_count, start_date, average_rating, popularity_rank, age_rating, nsfw, synopsis) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?) "
                + "ON DUPLICATE KEY UPDATE slug=VALUES(slug), title=VALUES(title), title_ja=VALUES(title_ja), "
                + "poster_url=VALUES(poster_url), subtype=VALUES(subtype), status=VALUES(status), "
                + "episode_count=VALUES(episode_count), start_date=VALUES(start_date), "
                + "average_rating=VALUES(average_rating), popularity_rank=VALUES(popularity_rank), "
                + "age_rating=VALUES(age_rating), nsfw=VALUES(nsfw), synopsis=VALUES(synopsis)";

        String linkSql = "INSERT IGNORE INTO anime_category (kitsu_id, category_id) VALUES (?,?)";

        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);   // 여러 INSERT를 하나로 묶음 (하나라도 실패하면 전부 취소)
            try (PreparedStatement catPs = conn.prepareStatement(catSql);
                 PreparedStatement animePs = conn.prepareStatement(animeSql);
                 PreparedStatement linkPs = conn.prepareStatement(linkSql)) {

                // ① category 먼저 (anime_category가 참조하므로 순서 중요)
                for (Category c : page.getCategoryMap().values()) {
                    catPs.setInt(1, c.getCategoryId());
                    catPs.setString(2, c.getTitle());
                    catPs.setString(3, c.getSlug());
                    catPs.setInt(4, c.getTotalMediaCount());
                    catPs.setBoolean(5, c.isNsfw());
                    catPs.addBatch();
                }
                catPs.executeBatch();

                // ② anime + ③ anime_category
                int count = 0;
                for (Anime a : page.getAnimeList()) {
                    if (a.isNsfw()) continue;   // 성인물은 저장하지 않음

                    animePs.setInt(1, a.getKitsuId());
                    animePs.setString(2, a.getSlug());
                    animePs.setString(3, a.getTitle());
                    animePs.setString(4, a.getTitleJa());
                    animePs.setString(5, a.getPosterUrl());
                    animePs.setString(6, a.getSubtype());
                    animePs.setString(7, a.getStatus());
                    animePs.setObject(8, a.getEpisodeCount(), Types.INTEGER);   // null 가능
                    animePs.setDate(9, toSqlDate(a.getStartDate()));
                    animePs.setObject(10, a.getAverageRating(), Types.DECIMAL); // null 가능
                    animePs.setObject(11, a.getPopularityRank(), Types.INTEGER);
                    animePs.setString(12, a.getAgeRating());
                    animePs.setBoolean(13, a.isNsfw());
                    animePs.setString(14, a.getSynopsis());
                    animePs.addBatch();

                    for (int cid : a.getCategoryIds()) {
                        if (!page.getCategoryMap().containsKey(cid)) continue;
                        linkPs.setInt(1, a.getKitsuId());
                        linkPs.setInt(2, cid);
                        linkPs.addBatch();
                    }
                    count++;
                }
                animePs.executeBatch();   // anime가 먼저 들어가야 link의 외래키가 성립
                linkPs.executeBatch();

                conn.commit();            // 모두 성공했을 때만 확정
                return count;
            } catch (Exception e) {
                conn.rollback();          // 실패하면 이번 페이지 저장을 취소
                throw e;
            }
        }
    }

    // "1998-04-03" → java.sql.Date. 비어 있거나 형식이 다르면 null
    private Date toSqlDate(String s) {
        try {
            return (s == null || s.length() != 10) ? null : Date.valueOf(s);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
    // 검색 조건에 맞는 애니 목록 (페이지 단위)
    public List<Anime> search(String keyword, int categoryId, String sort,
                              int page, int size) throws Exception {
        List<Object> params = new ArrayList<>();
        String from = buildFrom(keyword, categoryId, params);
        String sql = "SELECT a.kitsu_id, a.title, a.title_ja, a.poster_url, a.subtype, "
                + "a.episode_count, a.average_rating, a.start_date "
                + from + " ORDER BY " + orderBy(sort) + " LIMIT ? OFFSET ?";
        params.add(size);
        params.add((page - 1) * size);

        List<Anime> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Anime a = new Anime();
                    a.setKitsuId(rs.getInt("kitsu_id"));
                    a.setTitle(rs.getString("title"));
                    a.setTitleJa(rs.getString("title_ja"));
                    a.setPosterUrl(rs.getString("poster_url"));
                    a.setSubtype(rs.getString("subtype"));
                    int ep = rs.getInt("episode_count");
                    a.setEpisodeCount(rs.wasNull() ? null : ep);
                    BigDecimal r = rs.getBigDecimal("average_rating");
                    a.setAverageRating(r == null ? null : r.doubleValue());
                    a.setStartDate(rs.getString("start_date"));
                    list.add(a);
                }
            }
        }
        return list;
    }

    // 같은 조건의 전체 개수 (페이지 수 계산용)
    public int count(String keyword, int categoryId) throws Exception {
        List<Object> params = new ArrayList<>();
        String sql = "SELECT COUNT(*) " + buildFrom(keyword, categoryId, params);
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    // 장르 필터 버튼에 쓸 "큰 장르"만 (작품 수 3000 이상)
    public List<Category> getMainCategories() throws Exception {
        String sql = "SELECT category_id, title FROM category "
                + "WHERE total_media_count >= 3000 AND nsfw = 0 ORDER BY title";
        List<Category> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Category c = new Category();
                c.setCategoryId(rs.getInt("category_id"));
                c.setTitle(rs.getString("title"));
                list.add(c);
            }
        }
        return list;
    }

    // WHERE 조건을 조립. 값은 ?로 두고 params에 순서대로 담음 (SQL Injection 방지)
    private String buildFrom(String keyword, int categoryId, List<Object> params) {
        StringBuilder sb = new StringBuilder("FROM anime a ");
        if (categoryId > 0) {
            sb.append("JOIN anime_category ac ON a.kitsu_id = ac.kitsu_id AND ac.category_id = ? ");
            params.add(categoryId);
        }
        sb.append("WHERE a.nsfw = 0 ");
        if (keyword != null && !keyword.isBlank()) {
            sb.append("AND (a.title LIKE ? OR a.title_ja LIKE ?) ");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
        }
        return sb.toString();
    }

    // 정렬은 ?로 못 넣으므로, 정해진 값만 허용(화이트리스트)해서 SQL에 붙임
    private String orderBy(String sort) {
        if ("rating".equals(sort)) return "a.average_rating DESC";
        if ("latest".equals(sort)) return "a.start_date DESC";
        return "a.popularity_rank ASC";   // 기본: 인기순
    }
    // 애니 1개 상세 조회 (없으면 null)
    public Anime findById(int kitsuId) throws Exception {
        String sql = "SELECT * FROM anime WHERE kitsu_id = ? AND nsfw = 0";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kitsuId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Anime a = new Anime();
                a.setKitsuId(rs.getInt("kitsu_id"));
                a.setSlug(rs.getString("slug"));
                a.setTitle(rs.getString("title"));
                a.setTitleJa(rs.getString("title_ja"));
                a.setPosterUrl(rs.getString("poster_url"));
                a.setSubtype(rs.getString("subtype"));
                a.setStatus(rs.getString("status"));
                int ep = rs.getInt("episode_count");
                a.setEpisodeCount(rs.wasNull() ? null : ep);
                a.setStartDate(rs.getString("start_date"));
                BigDecimal r = rs.getBigDecimal("average_rating");
                a.setAverageRating(r == null ? null : r.doubleValue());
                int rank = rs.getInt("popularity_rank");
                a.setPopularityRank(rs.wasNull() ? null : rank);
                a.setAgeRating(rs.getString("age_rating"));
                a.setSynopsis(rs.getString("synopsis"));
                return a;
            }
        }
    }

    // 이 애니에 붙은 카테고리 이름들
    public List<String> findCategoryTitles(int kitsuId) throws Exception {
        String sql = "SELECT c.title FROM anime_category ac "
                + "JOIN category c ON ac.category_id = c.category_id "
                + "WHERE ac.kitsu_id = ? ORDER BY c.total_media_count DESC";
        List<String> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kitsuId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(rs.getString(1));
            }
        }
        return list;
    }
}