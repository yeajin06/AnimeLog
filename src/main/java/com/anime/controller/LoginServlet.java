package com.anime.controller;

import java.io.IOException;

import com.anime.dao.MemberDAO;
import com.anime.dto.Member;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private final MemberDAO dao = new MemberDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String userid = request.getParameter("userid");
        String password = request.getParameter("password");
        try {
            Member member = (userid == null || password == null) ? null : dao.login(userid, password);
            if (member == null) {
                request.setAttribute("error", "아이디 또는 비밀번호가 올바르지 않습니다.");
                request.getRequestDispatcher("/auth/login.jsp").forward(request, response);
                return;
            }
            HttpSession old = request.getSession(false);
            if (old != null) old.invalidate();             // 이전 세션을 버리고
            HttpSession session = request.getSession(true); // 새 세션 발급 (세션 고정 공격 방지)
            session.setAttribute("loginUser", member);
            response.sendRedirect(request.getContextPath() + "/anime/list");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}