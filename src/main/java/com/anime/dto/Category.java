package com.anime.dto;

public class Category {
    public int getCategoryId() {
		return categoryId;
	}
	public void setCategoryId(int categoryId) {
		this.categoryId = categoryId;
	}
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public String getSlug() {
		return slug;
	}
	public void setSlug(String slug) {
		this.slug = slug;
	}
	public int getTotalMediaCount() {
		return totalMediaCount;
	}
	public void setTotalMediaCount(int totalMediaCount) {
		this.totalMediaCount = totalMediaCount;
	}
	public boolean isNsfw() {
		return nsfw;
	}
	public void setNsfw(boolean nsfw) {
		this.nsfw = nsfw;
	}
	private int categoryId;
    private String title;
    private String slug;
    private int totalMediaCount;
    private boolean nsfw;

    // getter / setter 자동 생성
}