package com.anime.controller;

import java.io.IOException;
import java.util.List;

import com.anime.dao.AnimeDAO;
import com.anime.dao.WatchDAO;
import com.anime.dto.Anime;
import com.anime.dto.Member;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/anime/detail")
public class AnimeDetailServlet extends HttpServlet {
    private final AnimeDAO dao = new AnimeDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            Anime anime = dao.findById(id);
            if (anime == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            List<String> categories = dao.findCategoryTitles(id);
            request.setAttribute("anime", anime);
            request.setAttribute("categories", categories);
            // 로그인했다면 이 애니에 대한 내 기록도 함께 전달
            HttpSession session = request.getSession(false);
            Member user = (session == null) ? null : (Member) session.getAttribute("loginUser");
            if (user != null) {
                request.setAttribute("watch", new WatchDAO().findOne(user.getId(), id));
            }
            request.getRequestDispatcher("/anime/detail.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);   // id가 숫자가 아닐 때
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}