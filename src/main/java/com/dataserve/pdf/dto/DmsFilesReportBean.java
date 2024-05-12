package com.dataserve.pdf.dto;


import java.io.Serializable;
import java.sql.Timestamp;
public class DmsFilesReportBean implements Serializable {
	private int fileId;
	private String documentId;
	private int folderId;
	private int savePeriod;
	private Timestamp createDate;
	private Timestamp modifiedDate;

	private int folerNo;
	private int boxNo;
	private String departmentCode;
	private String departmentName;
	
	private String classificationSymbolicName;
	private String classificationName;
	private String classificationCode; 

	private String createYearHijri;
	private String documentTitle;
	private int noPages;
	private int tempSavePeriodAllDeptSum;
	private String fileYearHijri;
	private int permanentSavePeriodAllDeptSum;
	

	public DmsFilesReportBean() {
	}

	
	public DmsFilesReportBean(int fileId) {
		super();
		this.fileId = fileId;
	}

	
	public int getFileId() {
		return fileId;
	}

	public void setFileId(int fileId) {
		this.fileId = fileId;
	}

	public String getDocumentId() {
		return documentId;
	}

	public void setDocumentId(String documentId) {
		this.documentId = documentId;
	}

	public int getFolderId() {
		return folderId;
	}

	public void setFolderId(int folderId) {
		this.folderId = folderId;
	}


	public int getSavePeriod() {
		return savePeriod;
	}


	public void setSavePeriod(int savePeriod) {
		this.savePeriod = savePeriod;
	}


	public Timestamp getCreateDate() {
		return createDate;
	}


	public void setCreateDate(Timestamp createDate) {
		this.createDate = createDate;
	}
	
	

	public Timestamp getModifiedDate() {
		return modifiedDate;
	}


	public void setModifiedDate(
			Timestamp modifiedDate) {
		this.modifiedDate = modifiedDate;
	}


	public int getFolerNo() {
		return folerNo;
	}


	public void setFolerNo(int folerNo) {
		this.folerNo = folerNo;
	}


	public int getBoxNo() {
		return boxNo;
	}


	public void setBoxNo(int boxNo) {
		this.boxNo = boxNo;
	}


	public String getDepartmentCode() {
		return departmentCode;
	}


	public void setDepartmentCode(String departmentCode) {
		this.departmentCode = departmentCode;
	}


	public String getDepartmentName() {
		return departmentName;
	}


	public void setDepartmentName(String departmentName) {
		this.departmentName = departmentName;
	}


	public void print() {
//		System.out.println("document Id : "+this.getDocumentId());
		
	}


	public String getClassificationSymbolicName() {
		return classificationSymbolicName;
	}


	public void setClassificationSymbolicName(String classificationSymbolicName) {
		this.classificationSymbolicName = classificationSymbolicName;
	}


	public String getClassificationName() {
		return classificationName;
	}


	public void setClassificationName(String classificationName) {
		this.classificationName = classificationName;
	}


	public String getCreateYearHijri() {
		return createYearHijri;
	}


	public void setCreateYearHijri(String createYearHijri) {
		this.createYearHijri = createYearHijri;
	}


	public String getDocumentTitle() {
		return documentTitle;
	}


	public void setDocumentTitle(String documentTitle) {
		this.documentTitle = documentTitle;
	}


	public int getNoPages() {
		return noPages;
	}


	public void setNoPages(int noPages) {
		this.noPages = noPages;
	}


	public int getTempSavePeriodAllDeptSum() {
		return tempSavePeriodAllDeptSum;
	}


	public void setTempSavePeriodAllDeptSum(int tempSavePeriodAllDeptSum) {
		this.tempSavePeriodAllDeptSum = tempSavePeriodAllDeptSum;
	}


	public String getFileYearHijri() {
		return fileYearHijri;
	}


	public void setFileYearHijri(String fileYearHijri) {
		this.fileYearHijri = fileYearHijri;
	}


	public String getClassificationCode() {
		return classificationCode;
	}


	public void setClassificationCode(
			String classificationCode) {
		this.classificationCode = classificationCode;
	}


	public int getPermanentSavePeriodAllDeptSum() {
		return permanentSavePeriodAllDeptSum;
	}


	public void setPermanentSavePeriodAllDeptSum(
			int permanentSavePeriodAllDeptSum) {
		this.permanentSavePeriodAllDeptSum = permanentSavePeriodAllDeptSum;
	}
	

}
