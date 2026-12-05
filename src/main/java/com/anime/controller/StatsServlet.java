package com.anime.controller;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import com.anime.dao.StatsDAO;
import com.anime.dto.Member;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/stats")
public class StatsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final StatsDAO dao = new StatsDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            List<Map<String, Object>> genres = dao.genreStats(10);
            addPercent(genres);
            request.setAttribute("genres", genres);

            // 로그인했다면 내 통계도 함께
            HttpSession session = request.getSession(false);
            Member user = (session == null) ? null : (Member) session.getAttribute("loginUser");
            if (user != null) {
                Map<String, Integer> states = dao.myStateCounts(user.getId());
                int total = 0;
                for (int n : states.values()) total += n;

                List<Map<String, Object>> myGenres = dao.myGenreTop(user.getId(), 5);
                addPercent(myGenres);

                request.setAttribute("myStates", states);
                request.setAttribute("myTotal", total);
                request.setAttribute("myAvg", dao.myAvgRating(user.getId()));
                request.setAttribute("myGenres", myGenres);
            }
            request.getRequestDispatcher("/stats/stats.jsp").forward(request, response);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    // 가장 큰 값을 100%로 놓고 막대 길이(pct)를 계산
    private void addPercent(List<Map<String, Object>> rows) {
        int max = 0;
        for (Map<String, Object> r : rows) max = Math.max(max, (Integer) r.get("cnt"));
        for (Map<String, Object> r : rows) {
            int cnt = (Integer) r.get("cnt");
            r.put("pct", max == 0 ? 0 : cnt * 100 / max);
        }
    }
}