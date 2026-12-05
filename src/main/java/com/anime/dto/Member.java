package com.anime.dto;

public class Member {
    private int id;
    private String userid;
    private String name;
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getUserid() {
		return userid;
	}
	public void setUserid(String userid) {
		this.userid = userid;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}

    // getter / setter는 Eclipse로 생성 (Alt+Shift+S → Generate Getters and Setters)
}