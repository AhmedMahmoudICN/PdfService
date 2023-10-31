package com.dataserve.pdf.dto;

public class DepartmentsReportDto {	
	private String departmentName;
	private String storageCenterName;
	private String className;
	private String userName;
	
	private int numberOfFiles;
	private int numberOfPages;
	
	public String getDepartmentName() {
		return departmentName;
	}
	public void setDepartmentName(String departmentName) {
		this.departmentName = departmentName;
	}
	public String getStorageCenterName() {
		return storageCenterName;
	}
	public void setStorageCenterName(String storageCenterName) {
		this.storageCenterName = storageCenterName;
	}
	public String getClassName() {
		return className;
	}
	public void setClassName(String className) {
		this.className = className;
	}
	public String getUserName() {
		return userName;
	}
	public void setUserName(String userName) {
		this.userName = userName;
	}
	public int getNumberOfFiles() {
		return numberOfFiles;
	}
	public void setNumberOfFiles(int numberOfFiles) {
		this.numberOfFiles = numberOfFiles;
	}
	public int getNumberOfPages() {
		return numberOfPages;
	}
	public void setNumberOfPages(int numberOfPages) {
		this.numberOfPages = numberOfPages;
	}
}
