package com.dataserve.pdf.dto;

import com.dataserve.pdf.util.DateUtil;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class RequestCreatorManagerRouteDetailsDto {
	private String managerCreateUser;
	private Timestamp routeDate;
	private String routeDateHijri; // Converted Hijri date

	// Getters and Setters
	public String getManagerCreateUser() {
		return managerCreateUser;
	}

	public void setManagerCreateUser(String managerCreateUser) {
		this.managerCreateUser = managerCreateUser;
	}

	public Timestamp getRouteDate() {
		return routeDate;
	}

	public void setRouteDate(Timestamp routeDate) {
		this.routeDate = routeDate;
		// Convert Gregorian date to Hijri/Umm Al-Qura
		if (routeDate != null) {
			this.routeDateHijri = convertToHijri(routeDate);
		}
	}

	public String getRouteDateHijri() {
		return routeDateHijri;
	}

	// Utility method to convert Gregorian date to Hijri/Umm Al-Qura
	private String convertToHijri(Timestamp gregorianDate) {
		ZonedDateTime zonedDateTime = ZonedDateTime.ofInstant(gregorianDate.toInstant(), ZoneId.systemDefault());
		LocalDate localDate = zonedDateTime.toLocalDate();
		return DateUtil.toMuslim(localDate).toString(); // Assuming DateUtil.toMuslim handles Umm Al-Qura conversion
	}

	@Override
	public String toString() {
		return "RouteDetailsDto{" +
				"managerCreateUser='" + managerCreateUser + '\'' +
				", routeDate=" + routeDate +
				", routeDateHijri='" + routeDateHijri + '\'' +
				'}';
	}
}
