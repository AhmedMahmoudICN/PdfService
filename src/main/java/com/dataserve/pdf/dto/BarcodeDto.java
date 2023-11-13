package com.dataserve.pdf.dto;

public class BarcodeDto {
	private String serial;
	
	public BarcodeDto(String serial) {
		this.serial = serial;
	}

	public String getSerial() {
		return serial;
	}

	public void setSerial(String serial) {
		this.serial = serial;
	}
	
}
