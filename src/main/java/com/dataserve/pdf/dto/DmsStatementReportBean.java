package com.dataserve.pdf.dto;


import java.sql.Timestamp;
import java.util.List;

public class DmsStatementReportBean {
	private int statmentId;
	private String statmentNumber;
	private Timestamp statmentDate;
	private String statmentDateStr;
	private Timestamp createDate; 
	private String createDateStr; 
	private User addedUser;
	private String addedUserName;
	private List<DmsFilesReportBean>  dmsFiles ;
	public int getStatmentId() {
		return statmentId;
	}
	public void setStatmentId(
			int statmentId) {
		this.statmentId = statmentId;
	}
	public String getStatmentNumber() {
		return statmentNumber;
	}
	public void setStatmentNumber(String statmentNumber) {
		this.statmentNumber = statmentNumber;
	}
	public Timestamp getStatmentDate() {
		return statmentDate;
	}
	public void setStatmentDate(Timestamp statmentDate) {
		this.statmentDate = statmentDate;
	}
	public String getStatmentDateStr() {
		return statmentDateStr;
	}
	public void setStatmentDateStr(String statmentDateStr) {
		this.statmentDateStr = statmentDateStr;
	}
	public Timestamp getCreateDate() {
		return createDate;
	}
	public void setCreateDate(
			Timestamp createDate) {
		this.createDate = createDate;
	}
	public String getCreateDateStr() {
		return createDateStr;
	}
	public void setCreateDateStr(
			String createDateStr) {
		this.createDateStr = createDateStr;
	}
	public User getAddedUser() {
		return addedUser;
	}
	public void setAddedUser(
			User addedUser) {
		this.addedUser = addedUser;
	}
	public String getAddedUserName() {
		return addedUserName;
	}
	public void setAddedUserName(
			String addedUserName) {
		this.addedUserName = addedUserName;
	}
	public List<DmsFilesReportBean> getDmsFiles() {
		return dmsFiles;
	}
	public void setDmsFiles(List<DmsFilesReportBean> dmsFiles) {
		this.dmsFiles = dmsFiles;
	}

	
	
}
