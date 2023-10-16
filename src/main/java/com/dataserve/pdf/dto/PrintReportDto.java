package com.dataserve.pdf.dto;

import java.sql.Timestamp;

public class PrintReportDto {
	private long printAuditId;
	private String unitTypeAr;
	private String unitTypeEn;
	private int serial;
	private int numberOfPrints;
	private Timestamp printDate;
	private String printedByNameAr;
	private String printedByNameEn;
	private String printedByLDAPName;
	private String reprintReason;

	public int getSerial() {
		return serial;
	}
	public void setSerial(int serial) {
		this.serial = serial;
	}
	public int getNumberOfPrints() {
		return numberOfPrints;
	}
	public void setNumberOfPrints(int numberOfPrints) {
		this.numberOfPrints = numberOfPrints;
	}
	public Timestamp getPrintDate() {
		return printDate;
	}
	public void setPrintDate(Timestamp printDate) {
		this.printDate = printDate;
	}
	public long getPrintAuditId() {
		return printAuditId;
	}
	public void setPrintAuditId(long printAuditId) {
		this.printAuditId = printAuditId;
	}
	public String getUnitTypeAr() {
		return unitTypeAr;
	}
	public void setUnitTypeAr(String unitTypeAr) {
		this.unitTypeAr = unitTypeAr;
	}
	public String getUnitTypeEn() {
		return unitTypeEn;
	}
	public void setUnitTypeEn(String unitTypeEn) {
		this.unitTypeEn = unitTypeEn;
	}
	public String getPrintedByNameAr() {
		return printedByNameAr;
	}
	public void setPrintedByNameAr(String printedByNameAr) {
		this.printedByNameAr = printedByNameAr;
	}
	public String getPrintedByNameEn() {
		return printedByNameEn;
	}
	public void setPrintedByNameEn(String printedByNameEn) {
		this.printedByNameEn = printedByNameEn;
	}
	public String getPrintedByLDAPName() {
		return printedByLDAPName;
	}
	public void setPrintedByLDAPName(String printedByLDAPName) {
		this.printedByLDAPName = printedByLDAPName;
	}
	public String getReprintReason() {
		return reprintReason;
	}
	public void setReprintReason(String reprintReason) {
		this.reprintReason = reprintReason;
	}
	
	
}
