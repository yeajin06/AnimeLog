package com.anime.controller;

import java.io.IOException;
import java.util.List;

import com.anime.dao.AnimeDAO;
import com.anime.dao.WatchDAO;
import com.anime.dto.Member;
import com.anime.dto.WatchItem;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/watch")
public class WatchServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final WatchDAO dao = new WatchDAO();
    private final AnimeDAO animeDao = new AnimeDAO();

    // 내 시청 목록
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Member user = loginUser(request);
        if (user == null) {
            goLogin(request, response);
            return;
        }
        try {
            String state = request.getParameter("state");
            // null이면 contains()에서 오류가 나므로 먼저 검사. 허용된 값만 사용
            if (state == null || !WatchDAO.STATES.contains(state)) {
                state = null;
            }

            List<WatchItem> list = dao.findByMember(user.getId(), state);
            request.setAttribute("items", list);
            request.setAttribute("state", state == null ? "" : state);
            request.setAttribute("states", WatchDAO.STATES);
            request.getRequestDispatcher("/watch/mylist.jsp").forward(request, response);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    // 저장(추가/수정) · 삭제
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        Member user = loginUser(request);
        if (user == null) {
            goLogin(request, response);
            return;
        }

        String ctx = request.getContextPath();
        try {
            int kitsuId = Integer.parseInt(request.getParameter("kitsuId"));
            String action = request.getParameter("action");

            if ("delete".equals(action)) {
                dao.delete(user.getId(), kitsuId);
                String from = request.getParameter("from");
                response.sendRedirect("list".equals(from)
                        ? ctx + "/watch" : ctx + "/anime/detail?id=" + kitsuId);
                return;
            }

            if ("save".equals(action)) {
                String state = request.getParameter("state");
                if (state == null || !WatchDAO.STATES.contains(state)
                        || animeDao.findById(kitsuId) == null) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                    return;
                }
                Integer rating = null;
                String r = request.getParameter("rating");
                if (r != null && !r.isBlank()) {
                    rating = Integer.parseInt(r.trim());
                    if (rating < 1 || rating > 10) {
                        response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                        return;
                    }
                }
                String memo = request.getParameter("memo");
                memo = (memo == null) ? "" : memo.trim();
                if (memo.length() > 300) {
                    memo = memo.substring(0, 300);
                }

                dao.save(user.getId(), kitsuId, state, rating, memo);
                response.sendRedirect(ctx + "/anime/detail?id=" + kitsuId);
                return;
            }
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private Member loginUser(HttpServletRequest request) {
        HttpSession s = request.getSession(false);
        return s == null ? null : (Member) s.getAttribute("loginUser");
    }

    private void goLogin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.sendRedirect(request.getContextPath() + "/auth/login.jsp");
    }
}