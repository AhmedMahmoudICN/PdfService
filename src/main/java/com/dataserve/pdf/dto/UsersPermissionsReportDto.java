package com.dataserve.pdf.dto;

public class UsersPermissionsReportDto {
	private String permisssionName;
	private String userName;
	private int permisssionId;
	private int userId;
	public String getPermisssionName() {
		return permisssionName;
	}
	public void setPermisssionName(String permisssionName) {
		this.permisssionName = permisssionName;
	}
	public String getUserName() {
		return userName;
	}
	public void setUserName(String userName) {
		this.userName = userName;
	} 
	public int getPermisssionId() {
		return permisssionId;
	}
	public void setPermisssionId(int permisssionId) {
		this.permisssionId = permisssionId;
	}
	public int getUserId() {
		return userId;
	}
	public void setUserId(int userId) {
		this.userId = userId;
	} 
	
	
}
