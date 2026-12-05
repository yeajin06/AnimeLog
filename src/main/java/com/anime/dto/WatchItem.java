package com.anime.dto;

public class WatchItem {
    private int id;
    private int kitsuId;
    private String title;       // 애니 제목 (목록 표시용)
    private String posterUrl;   // 포스터 (목록 표시용)
    private String state;       // 보고싶음 / 시청중 / 완료
    private Integer myRating;   // 1~10, 없으면 null
    private String memo;
    private String createdAt;
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public int getKitsuId() {
		return kitsuId;
	}
	public void setKitsuId(int kitsuId) {
		this.kitsuId = kitsuId;
	}
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public String getPosterUrl() {
		return posterUrl;
	}
	public void setPosterUrl(String posterUrl) {
		this.posterUrl = posterUrl;
	}
	public String getState() {
		return state;
	}
	public void setState(String state) {
		this.state = state;
	}
	public Integer getMyRating() {
		return myRating;
	}
	public void setMyRating(Integer myRating) {
		this.myRating = myRating;
	}
	public String getMemo() {
		return memo;
	}
	public void setMemo(String memo) {
		this.memo = memo;
	}
	public String getCreatedAt() {
		return createdAt;
	}
	public void setCreatedAt(String createdAt) {
		this.createdAt = createdAt;
	}

    // Getter/Setter 생성: 코드 창에서 Alt+Shift+S → Generate Getters and Setters → Select All
}