package com.anime.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.mindrot.jbcrypt.BCrypt;

import com.anime.dto.Member;
import com.anime.util.DBUtil;

public class MemberDAO {

    // 아이디 중복 확인
    public boolean existsByUserid(String userid) throws Exception {
        String sql = "SELECT 1 FROM members WHERE userid = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userid);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // 회원가입: 비밀번호는 BCrypt로 해시해서 저장 (원문은 저장하지 않음)
    public void register(String userid, String rawPassword, String name) throws Exception {
        String hashed = BCrypt.hashpw(rawPassword, BCrypt.gensalt());
        String sql = "INSERT INTO members (userid, password, name) VALUES (?,?,?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userid);
            ps.setString(2, hashed);
            ps.setString(3, name);
            ps.executeUpdate();
        }
    }

    // 로그인: 아이디로 해시를 찾고 BCrypt.checkpw로 비교. 실패하면 null
    public Member login(String userid, String rawPassword) throws Exception {
        String sql = "SELECT id, userid, password, name FROM members WHERE userid = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userid);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                if (!BCrypt.checkpw(rawPassword, rs.getString("password"))) return null;
                Member m = new Member();
                m.setId(rs.getInt("id"));
                m.setUserid(rs.getString("userid"));
                m.setName(rs.getString("name"));
                return m;
            }
        }
    }
}