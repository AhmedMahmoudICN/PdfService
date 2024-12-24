package com.dataserve.pdf.dto;

import com.dataserve.pdf.util.DateUtil;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class RequestsReportDto {

	private int fileId;
	private String createUser;
	private Timestamp addedDate;
	private int loanViewPeriod;
	private String addedDateHijri; // Converted Hijri date

	private String managerCreateUser;
	private String managerRouteDateHijri;

    // New Fields
    private String centerArchiveCreateUser; // For manager route user name
    private String centerArchiveRouteDateHijri;    // For manager route date in Hijri format


    public void setManagerRouteDateHijri(String routeDate) {
			this.managerRouteDateHijri = routeDate;
	}

	public String getManagerRouteDateHijri() {
		return managerRouteDateHijri;
	}


	// Getters and Setters for New Fields
	public String getCenterArchiveCreateUser() {
		return centerArchiveCreateUser;
	}

	public void setCenterArchiveCreateUser(String centerArchiveCreateUser) {
		this.centerArchiveCreateUser = centerArchiveCreateUser;
	}

	public String getCenterArchiveRouteDateHijri() {
		return centerArchiveRouteDateHijri;
	}

	public void setCenterArchiveRouteDateHijri(String centerArchiveRouteDateHijri) {
		this.centerArchiveRouteDateHijri = centerArchiveRouteDateHijri;
	}


	// Getters and Setters
	public int getFileId() {
		return fileId;
	}

	public void setFileId(int fileId) {
		this.fileId = fileId;
	}

	public String getCreateUser() {
		return createUser;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	public Timestamp getAddedDate() {
		return addedDate;
	}

	public void setAddedDate(Timestamp addedDate) {
		this.addedDate = addedDate;
		// Convert Gregorian date to Hijri/Umm Al-Qura when setting addedDate
		if (addedDate != null) {
			this.addedDateHijri = convertToHijri(addedDate);
		}
	}

	public String getManagerCreateUser() {
		return managerCreateUser;
	}

	public void setManagerCreateUser(String managerCreateUser) {
		this.managerCreateUser = managerCreateUser;
	}

	public int getLoanViewPeriod() {
		return loanViewPeriod;
	}

	public void setLoanViewPeriod(int loanViewPeriod) {
		this.loanViewPeriod = loanViewPeriod;
	}

	public String getAddedDateHijri() {
		return addedDateHijri;
	}

	// Utility method to convert Gregorian date to Hijri/Umm Al-Qura
	private String convertToHijri(Timestamp gregorianDate) {
		ZonedDateTime zonedDateTime = ZonedDateTime.ofInstant(gregorianDate.toInstant(), ZoneId.systemDefault());
		LocalDate localDate = zonedDateTime.toLocalDate();
		return DateUtil.toMuslim(localDate).toString(); // Assuming DateUtil.toMuslim handles Umm Al-Qura conversion
	}

	@Override
	public String toString() {
		return "RequestsReportDto{" +
				"fileId=" + fileId +
				", createUser='" + createUser + '\'' +
				", addedDate=" + addedDate +
				", addedDateHijri='" + addedDateHijri + '\'' +
				", managerCreateUser='" + managerCreateUser + '\'' +
				", loanViewPeriod=" + loanViewPeriod +
				'}';
	}
}
