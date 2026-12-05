package com.anime.dto;

import java.util.ArrayList;
import java.util.List;

public class Anime {
    public int getKitsuId() {
		return kitsuId;
	}
	public void setKitsuId(int kitsuId) {
		this.kitsuId = kitsuId;
	}
	public String getSlug() {
		return slug;
	}
	public void setSlug(String slug) {
		this.slug = slug;
	}
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public String getTitleJa() {
		return titleJa;
	}
	public void setTitleJa(String titleJa) {
		this.titleJa = titleJa;
	}
	public String getPosterUrl() {
		return posterUrl;
	}
	public void setPosterUrl(String posterUrl) {
		this.posterUrl = posterUrl;
	}
	public String getSubtype() {
		return subtype;
	}
	public void setSubtype(String subtype) {
		this.subtype = subtype;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public Integer getEpisodeCount() {
		return episodeCount;
	}
	public void setEpisodeCount(Integer episodeCount) {
		this.episodeCount = episodeCount;
	}
	public String getStartDate() {
		return startDate;
	}
	public void setStartDate(String startDate) {
		this.startDate = startDate;
	}
	public Double getAverageRating() {
		return averageRating;
	}
	public void setAverageRating(Double averageRating) {
		this.averageRating = averageRating;
	}
	public Integer getPopularityRank() {
		return popularityRank;
	}
	public void setPopularityRank(Integer popularityRank) {
		this.popularityRank = popularityRank;
	}
	public String getAgeRating() {
		return ageRating;
	}
	public void setAgeRating(String ageRating) {
		this.ageRating = ageRating;
	}
	public boolean isNsfw() {
		return nsfw;
	}
	public void setNsfw(boolean nsfw) {
		this.nsfw = nsfw;
	}
	public String getSynopsis() {
		return synopsis;
	}
	public void setSynopsis(String synopsis) {
		this.synopsis = synopsis;
	}
	public List<Integer> getCategoryIds() {
		return categoryIds;
	}
	public void setCategoryIds(List<Integer> categoryIds) {
		this.categoryIds = categoryIds;
	}
	private int kitsuId;
    private String slug;
    private String title;          // canonicalTitle
    private String titleJa;        // titles.ja_jp
    private String posterUrl;      // posterImage.medium
    private String subtype;
    private String status;
    private Integer episodeCount;  // null 가능
    private String startDate;      // "1998-04-03", null 가능
    private Double averageRating;  // 100점 만점, null 가능
    private Integer popularityRank;
    private String ageRating;
    private boolean nsfw;
    private String synopsis;
    private List<Integer> categoryIds = new ArrayList<>();  // 이 애니의 카테고리 ID들

    // getter / setter는 Eclipse가 자동 생성
}