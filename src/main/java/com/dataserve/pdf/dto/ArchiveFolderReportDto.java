package com.dataserve.pdf.dto;

public class ArchiveFolderReportDto {
	private int archivedCount;
	private int notArchivedCount;
	private int classifiedCount;
	private int notClassifiedCount;
	private int barcodePrintedCount;
	private int barcodeNotPrintedCount;
	public int getArchivedCount() {
		return archivedCount;
	}
	public void setArchivedCount(int archivedCount) {
		this.archivedCount = archivedCount;
	}
	public int getNotArchivedCount() {
		return notArchivedCount;
	}
	public void setNotArchivedCount(int notArchivedCount) {
		this.notArchivedCount = notArchivedCount;
	}
	public int getClassifiedCount() {
		return classifiedCount;
	}
	public void setClassifiedCount(int classifiedCount) {
		this.classifiedCount = classifiedCount;
	}
	public int getNotClassifiedCount() {
		return notClassifiedCount;
	}
	public void setNotClassifiedCount(int notClassifiedCount) {
		this.notClassifiedCount = notClassifiedCount;
	}
	public int getBarcodePrintedCount() {
		return barcodePrintedCount;
	}
	public void setBarcodePrintedCount(int barcodePrintedCount) {
		this.barcodePrintedCount = barcodePrintedCount;
	}
	public int getBarcodeNotPrintedCount() {
		return barcodeNotPrintedCount;
	}
	public void setBarcodeNotPrintedCount(int barcodeNotPrintedCount) {
		this.barcodeNotPrintedCount = barcodeNotPrintedCount;
	}
}
