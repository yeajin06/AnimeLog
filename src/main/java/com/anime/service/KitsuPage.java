package com.anime.service;

import java.util.List;
import java.util.Map;

import com.anime.dto.Anime;
import com.anime.dto.Category;

public class KitsuPage {
    private final List<Anime> animeList;
    private final Map<Integer, Category> categoryMap;

    public KitsuPage(List<Anime> animeList, Map<Integer, Category> categoryMap) {
        this.animeList = animeList;
        this.categoryMap = categoryMap;
    }

    public List<Anime> getAnimeList() { return animeList; }
    public Map<Integer, Category> getCategoryMap() { return categoryMap; }
}