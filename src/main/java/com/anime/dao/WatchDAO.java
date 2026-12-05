package com.anime.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.anime.dto.WatchItem;
import com.anime.util.DBUtil;

public class WatchDAO {
    public static final List<String> STATES = List.of("보고싶음", "시청중", "완료");

    // 로그인한 회원의 기록 1건 (없으면 null)
    public WatchItem findOne(int memberId, int kitsuId) throws Exception {
        String sql = "SELECT id, state, my_rating, memo, created_at "
                + "FROM watch_list WHERE member_id = ? AND kitsu_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            ps.setInt(2, kitsuId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                WatchItem w = new WatchItem();
                w.setId(rs.getInt("id"));
                w.setKitsuId(kitsuId);
                w.setState(rs.getString("state"));
                int r = rs.getInt("my_rating");
                w.setMyRating(rs.wasNull() ? null : r);
                w.setMemo(rs.getString("memo"));
                w.setCreatedAt(cut(rs.getString("created_at")));
                return w;
            }
        }
    }

    // 내 시청 목록 (state가 null이면 전체)
    public List<WatchItem> findByMember(int memberId, String state) throws Exception {
        String sql = "SELECT w.id, w.kitsu_id, w.state, w.my_rating, w.memo, w.created_at, "
                + "a.title, a.poster_url "
                + "FROM watch_list w JOIN anime a ON w.kitsu_id = a.kitsu_id "
                + "WHERE w.member_id = ? " + (state != null ? "AND w.state = ? " : "")
                + "ORDER BY w.created_at DESC, w.id DESC";
        List<WatchItem> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            if (state != null) ps.setString(2, state);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    WatchItem w = new WatchItem();
                    w.setId(rs.getInt("id"));
                    w.setKitsuId(rs.getInt("kitsu_id"));
                    w.setState(rs.getString("state"));
                    int r = rs.getInt("my_rating");
                    w.setMyRating(rs.wasNull() ? null : r);
                    w.setMemo(rs.getString("memo"));
                    w.setCreatedAt(cut(rs.getString("created_at")));
                    w.setTitle(rs.getString("title"));
                    w.setPosterUrl(rs.getString("poster_url"));
                    list.add(w);
                }
            }
        }
        return list;
    }

    // 추가 + 수정을 한 번에: 이미 있으면 UPDATE, 없으면 INSERT (UNIQUE(member_id, kitsu_id) 활용)
    public void save(int memberId, int kitsuId, String state, Integer rating, String memo) throws Exception {
        String sql = "INSERT INTO watch_list (member_id, kitsu_id, state, my_rating, memo) "
                + "VALUES (?,?,?,?,?) "
                + "ON DUPLICATE KEY UPDATE state = VALUES(state), "
                + "my_rating = VALUES(my_rating), memo = VALUES(memo)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            ps.setInt(2, kitsuId);
            ps.setString(3, state);
            ps.setObject(4, rating, Types.INTEGER);
            ps.setString(5, memo);
            ps.executeUpdate();
        }
    }

    // 삭제 (member_id 조건이 있어서 남의 기록은 지울 수 없음)
    public int delete(int memberId, int kitsuId) throws Exception {
        String sql = "DELETE FROM watch_list WHERE member_id = ? AND kitsu_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            ps.setInt(2, kitsuId);
            return ps.executeUpdate();
        }
    }

    // "2026-12-03 10:20:30.0" → "2026-12-03"
    private String cut(String s) {
        return (s != null && s.length() >= 10) ? s.substring(0, 10) : s;
    }
}