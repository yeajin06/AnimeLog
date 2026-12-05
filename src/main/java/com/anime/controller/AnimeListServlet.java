package com.anime.controller;

import java.io.IOException;
import java.util.List;

import com.anime.dao.AnimeDAO;
import com.anime.dto.Anime;
import com.anime.dto.Category;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/anime/list")
public class AnimeListServlet extends HttpServlet {
    private static final int PAGE_SIZE = 12;
    private final AnimeDAO dao = new AnimeDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String keyword = request.getParameter("keyword");
            String sort = request.getParameter("sort");
            int categoryId = toInt(request.getParameter("category"), 0);
            int page = Math.max(1, toInt(request.getParameter("page"), 1));

            int totalCount = dao.count(keyword, categoryId);
            int totalPages = Math.max(1, (int) Math.ceil(totalCount / (double) PAGE_SIZE));
            if (page > totalPages) page = totalPages;

            List<Anime> animeList = dao.search(keyword, categoryId, sort, page, PAGE_SIZE);
            List<Category> categories = dao.getMainCategories();

            request.setAttribute("animeList", animeList);
            request.setAttribute("categories", categories);
            request.setAttribute("keyword", keyword == null ? "" : keyword);
            request.setAttribute("category", categoryId);
            request.setAttribute("sort", sort == null ? "popular" : sort);
            request.setAttribute("page", page);
            request.setAttribute("totalPages", totalPages);
            request.setAttribute("totalCount", totalCount);

            request.getRequestDispatcher("/anime/list.jsp").forward(request, response);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    // 숫자가 아닌 값이 와도 오류 대신 기본값을 쓰는 도우미
    private int toInt(String s, int defaultValue) {
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            return defaultValue;
        }
    }
}