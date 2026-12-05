package com.anime.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.anime.dto.Anime;
import com.anime.dto.Category;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class KitsuClient {

    // [ ] 는 주소에 그대로 쓸 수 없어서 %5B %5D 로 바꿔 씀 (브라우저에서 본 주소와 같음)
    private static final String BASE =
        "https://kitsu.app/api/edge/anime?include=categories&sort=popularityRank&page%5Blimit%5D=";

    private final HttpClient http = HttpClient.newHttpClient();

    // ① API 호출: limit개씩, offset번째부터
    public KitsuPage fetchPage(int limit, int offset) throws Exception {
        String url = BASE + limit + "&page%5Boffset%5D=" + offset;

        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .header("Accept", "application/vnd.api+json")
                .GET()
                .build();

        HttpResponse<String> response =
                http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        if (response.statusCode() != 200) {
            throw new RuntimeException("Kitsu API 오류: HTTP " + response.statusCode());
        }
        return parse(response.body());
    }

    // ② JSON 문자열 → Java 객체
    private KitsuPage parse(String json) {
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();

        // 2-1. included 배열에서 카테고리 이름표(ID → Category) 먼저 만들기
        Map<Integer, Category> categoryMap = new LinkedHashMap<>();
        if (root.has("included")) {
            for (JsonElement e : root.getAsJsonArray("included")) {
                JsonObject o = e.getAsJsonObject();
                if (!"categories".equals(str(o, "type"))) continue;

                JsonObject a = o.getAsJsonObject("attributes");
                Category c = new Category();
                c.setCategoryId(Integer.parseInt(str(o, "id")));
                c.setTitle(str(a, "title"));
                c.setSlug(str(a, "slug"));
                Integer count = intOrNull(a, "totalMediaCount");
                c.setTotalMediaCount(count == null ? 0 : count);
                c.setNsfw(bool(a, "nsfw"));
                categoryMap.put(c.getCategoryId(), c);
            }
        }

        // 2-2. data 배열에서 애니 한 편씩 꺼내기
        List<Anime> animeList = new ArrayList<>();
        for (JsonElement e : root.getAsJsonArray("data")) {
            JsonObject o = e.getAsJsonObject();
            JsonObject a = o.getAsJsonObject("attributes");   // 실제 값은 attributes 안에 있음

            Anime anime = new Anime();
            anime.setKitsuId(Integer.parseInt(str(o, "id")));
            anime.setSlug(str(a, "slug"));
            anime.setTitle(str(a, "canonicalTitle"));
            anime.setSubtype(str(a, "subtype"));
            anime.setStatus(str(a, "status"));
            anime.setEpisodeCount(intOrNull(a, "episodeCount"));
            anime.setStartDate(str(a, "startDate"));
            anime.setPopularityRank(intOrNull(a, "popularityRank"));
            anime.setAgeRating(str(a, "ageRating"));
            anime.setNsfw(bool(a, "nsfw"));
            anime.setSynopsis(str(a, "synopsis"));

            // averageRating은 "82.28" 처럼 문자열로 오므로 숫자로 변환
            String rating = str(a, "averageRating");
            anime.setAverageRating(rating == null ? null : Double.valueOf(rating));

            // titles.ja_jp (없을 수 있음)
            if (a.has("titles") && a.get("titles").isJsonObject()) {
                anime.setTitleJa(str(a.getAsJsonObject("titles"), "ja_jp"));
            }
            // posterImage.medium (null일 수 있음)
            if (a.has("posterImage") && a.get("posterImage").isJsonObject()) {
                anime.setPosterUrl(str(a.getAsJsonObject("posterImage"), "medium"));
            }

            // relationships.categories.data 에는 ID만 있음 → 목록에 담아둠
            JsonObject cats = o.getAsJsonObject("relationships").getAsJsonObject("categories");
            if (cats.has("data") && cats.get("data").isJsonArray()) {
                JsonArray ids = cats.getAsJsonArray("data");
                for (JsonElement idEl : ids) {
                    anime.getCategoryIds().add(Integer.parseInt(str(idEl.getAsJsonObject(), "id")));
                }
            }
            animeList.add(anime);
        }
        return new KitsuPage(animeList, categoryMap);
    }

    // ---- null 이거나 없는 값을 안전하게 꺼내는 도우미 메서드 ----
    private static String str(JsonObject o, String key) {
        JsonElement v = o.get(key);
        return (v == null || v.isJsonNull()) ? null : v.getAsString();
    }
    private static Integer intOrNull(JsonObject o, String key) {
        JsonElement v = o.get(key);
        return (v == null || v.isJsonNull()) ? null : v.getAsInt();
    }
    private static boolean bool(JsonObject o, String key) {
        JsonElement v = o.get(key);
        return v != null && !v.isJsonNull() && v.getAsBoolean();
    }
}