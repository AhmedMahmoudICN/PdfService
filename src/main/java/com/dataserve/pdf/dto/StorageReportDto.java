package com.dataserve.pdf.dto;

import java.sql.Timestamp;

public class StorageReportDto {
	private long id;
	private int unitSerial;
	private String unitNameAr;
	private String unitNameEn;
	private String userName;
	private String userDisplayNameAr;
	private String userDisplayNameEn;
	private String actionNameAr;
	private String actionNameEn;
	private Timestamp transactionDate;
	private String beforeChange;
	private String afterChange;
	
	public String getUserDisplayNameAr() {
		return userDisplayNameAr;
	}
	public void setUserDisplayNameAr(String userDisplayNameAr) {
		this.userDisplayNameAr = userDisplayNameAr;
	}
	public String getUserDisplayNameEn() {
		return userDisplayNameEn;
	}
	public void setUserDisplayNameEn(String userDisplayNameEn) {
		this.userDisplayNameEn = userDisplayNameEn;
	}
	public String getActionNameAr() {
		return actionNameAr;
	}
	public void setActionNameAr(String actionNameAr) {
		this.actionNameAr = actionNameAr;
	}
	public String getActionNameEn() {
		return actionNameEn;
	}
	public void setActionNameEn(String actionNameEn) {
		this.actionNameEn = actionNameEn;
	}
	public String getUserName() {
		return userName;
	}
	public void setUserName(String userName) {
		this.userName = userName;
	}
	public long getId() {
		return id;
	}
	public void setId(long id) {
		this.id = id;
	}
	public Timestamp getTransactionDate() {
		return transactionDate;
	}
	public void setTransactionDate(Timestamp transactionDate) {
		this.transactionDate = transactionDate;
	}
	public String getBeforeChange() {
		return beforeChange;
	}
	public void setBeforeChange(String beforeChange) {
		this.beforeChange = beforeChange;
	}
	public String getAfterChange() {
		return afterChange;
	}
	public void setAfterChange(String afterChange) {
		this.afterChange = afterChange;
	}
	public int getUnitSerial() {
		return unitSerial;
	}
	public void setUnitSerial(int unitSerial) {
		this.unitSerial = unitSerial;
	}
	public String getUnitNameAr() {
		return unitNameAr;
	}
	public void setUnitNameAr(String unitNameAr) {
		this.unitNameAr = unitNameAr;
	}
	public String getUnitNameEn() {
		return unitNameEn;
	}
	public void setUnitNameEn(String unitNameEn) {
		this.unitNameEn = unitNameEn;
	}
}
