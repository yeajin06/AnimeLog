package com.anime.controller;

import java.io.IOException;

import com.anime.dao.MemberDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private final MemberDAO dao = new MemberDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");   // 한글 이름이 깨지지 않게
        String userid = request.getParameter("userid");
        String password = request.getParameter("password");
        String name = request.getParameter("name");

        String error = null;
        if (userid == null || !userid.matches("[A-Za-z0-9_]{4,20}")) {
            error = "아이디는 영문, 숫자, _ 로 4~20자여야 합니다.";
        } else if (password == null || password.length() < 4) {
            error = "비밀번호는 4자 이상이어야 합니다.";
        } else if (name == null || name.isBlank()) {
            error = "이름을 입력하세요.";
        }

        try {
            if (error == null && dao.existsByUserid(userid)) {
                error = "이미 사용 중인 아이디입니다.";
            }
            if (error != null) {
                request.setAttribute("error", error);
                request.setAttribute("userid", userid);
                request.setAttribute("name", name);
                request.getRequestDispatcher("/auth/register.jsp").forward(request, response);
                return;
            }
            dao.register(userid, password, name.trim());
            response.sendRedirect(request.getContextPath() + "/auth/login.jsp?registered=1");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}