package com.anime.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.anime.util.DBUtil;

public class StatsDAO {
    private static final int MAIN_MIN = 3000;   // 큰 장르만 집계 (세부 태그 제외)

    // 전체 장르별 작품 수 + 평균 평점(10점 만점)
    public List<Map<String, Object>> genreStats(int limit) throws Exception {
        String sql = "SELECT c.title AS label, COUNT(*) AS cnt, "
                + "ROUND(AVG(a.average_rating) / 10, 1) AS avg_rating "
                + "FROM anime_category ac "
                + "JOIN category c ON ac.category_id = c.category_id "
                + "JOIN anime a ON a.kitsu_id = ac.kitsu_id "
                + "WHERE a.nsfw = 0 AND c.nsfw = 0 AND c.total_media_count >= ? "
                + "GROUP BY c.category_id, c.title "
                + "ORDER BY cnt DESC LIMIT ?";
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, MAIN_MIN);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("label", rs.getString("label"));
                    row.put("cnt", rs.getInt("cnt"));
                    row.put("avg", rs.getDouble("avg_rating"));
                    list.add(row);
                }
            }
        }
        return list;
    }

    // 내 기록의 상태별 개수 (없는 상태는 0)
    public Map<String, Integer> myStateCounts(int memberId) throws Exception {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (String s : WatchDAO.STATES) map.put(s, 0);

        String sql = "SELECT state, COUNT(*) FROM watch_list WHERE member_id = ? GROUP BY state";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) map.put(rs.getString(1), rs.getInt(2));
            }
        }
        return map;
    }

    // 내 평균 별점 (별점을 준 기록이 없으면 null)
    public Double myAvgRating(int memberId) throws Exception {
        String sql = "SELECT ROUND(AVG(my_rating), 1) FROM watch_list "
                + "WHERE member_id = ? AND my_rating IS NOT NULL";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double v = rs.getDouble(1);
                    return rs.wasNull() ? null : v;
                }
            }
        }
        return null;
    }

    // 내가 기록한 애니의 장르 TOP
    public List<Map<String, Object>> myGenreTop(int memberId, int limit) throws Exception {
        String sql = "SELECT c.title AS label, COUNT(*) AS cnt "
                + "FROM watch_list w "
                + "JOIN anime_category ac ON w.kitsu_id = ac.kitsu_id "
                + "JOIN category c ON ac.category_id = c.category_id "
                + "WHERE w.member_id = ? AND c.nsfw = 0 AND c.total_media_count >= ? "
                + "GROUP BY c.category_id, c.title "
                + "ORDER BY cnt DESC LIMIT ?";
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            ps.setInt(2, MAIN_MIN);
            ps.setInt(3, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("label", rs.getString("label"));
                    row.put("cnt", rs.getInt("cnt"));
                    list.add(row);
                }
            }
        }
        return list;
    }
}