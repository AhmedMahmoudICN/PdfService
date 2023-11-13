package com.dataserve.pdf.controller;

import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.dataserve.pdf.service.PdfGeneratorService;
import com.google.gson.Gson;

@Controller
public class PdfController {
	@Autowired
	PdfGeneratorService service;
	
	@Value("${reports-logo-path}")
	String logoPath;
	
	@Value("${reports-site-name}")
	String siteName;
	
	private Logger logger = LoggerFactory.getLogger(PdfController.class);
	
	@PostMapping(path = "/generateBarcode", produces = MediaType.APPLICATION_PDF_VALUE)
	public ResponseEntity<byte[]> generateBarcode(@RequestParam(required = false) String serial) {
		if (serial == null || serial.trim().equals("")) {
			logger.error("Invalid parameter " + serial);
			return new ResponseEntity<byte[]>((byte[])null, HttpStatus.BAD_REQUEST);
		}
		
		try {
			byte[] result = service.generateBarcode(serial);
			return new ResponseEntity<byte[]>(result, HttpStatus.OK);
		} catch (Exception e) {
			logger.error("Error generating barcode from provided input", e);
			return new ResponseEntity<byte[]>((byte[])null, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	@PostMapping(path = "/generateBarcodes", produces = MediaType.APPLICATION_PDF_VALUE)
	public ResponseEntity<byte[]> generateBarcodes(@RequestParam(required = false) String serials) {
		if (serials == null || serials.trim().equals("")) {
			logger.error("Invalid serials " + serials);
			return new ResponseEntity<byte[]>((byte[])null, HttpStatus.BAD_REQUEST);
		}
		
		try {
			Gson gson = new Gson();
			String[] serialsArray = gson.fromJson(serials, String[].class);
			byte[] result = service.generateBarcodes(serialsArray);
			return new ResponseEntity<byte[]>(result, HttpStatus.OK);
		} catch (Exception e) {
			logger.error("Error generating barcode from provided input", e);
			return new ResponseEntity<byte[]>((byte[])null, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	@PostMapping(path = "/generateDepartmentsReport", produces = MediaType.APPLICATION_PDF_VALUE)
	public ResponseEntity<byte[]> generateDepartmentsReport(
			@RequestParam(required = false) Integer departmentId,
			@RequestParam(required = false) String departmentDisplayName,
			@RequestParam(required = false) String fromDate,
			@RequestParam(required = false) String toDate,
			@RequestParam(required = false) String requestingUserName,
			@RequestParam(required = false) String requestingUserDisplayName,
			@RequestParam(required = false) Integer requestedForUserId,
			@RequestParam(required = false) String requestedForDisplayName){		
		try {
			Date from = null;
			if (fromDate != null) {
				from = new Date(new SimpleDateFormat("dd/MM/yyyy").parse(fromDate).getTime());
			}
			
			Date to = null;
			if (toDate != null) {
				to = new Date(new SimpleDateFormat("dd/MM/yyyy").parse(toDate).getTime());
			}
			
			Map<String,Object> params = getReportParameters(departmentDisplayName, from, to, requestingUserDisplayName, requestedForDisplayName);
			byte[] result = service.generateDepartmentReport(params, departmentId, requestingUserName, requestedForUserId, from, to);
			return new ResponseEntity<byte[]>(result, HttpStatus.OK);
		} catch (Exception e) {
			logger.error("Error generating departments report", e);
			return new ResponseEntity<byte[]>((byte[])null, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	@PostMapping(path = "/generateStorageReport", produces = MediaType.APPLICATION_PDF_VALUE)
	public ResponseEntity<byte[]> generateStorageReport(
			@RequestParam(required = false) Integer unitTypeId,
			@RequestParam(required = false) Integer actionTypeId,
			@RequestParam(required = false) Integer departmentId,
			@RequestParam(required = false) String departmentDisplayName,
			@RequestParam(required = false) String fromDate,
			@RequestParam(required = false) String toDate,
			@RequestParam(required = false) String reportUserId,
			@RequestParam(required = false) String reportUserDisplayName){
		try {
			Date from = null;
			if (fromDate != null) {
				from = new Date(new SimpleDateFormat("dd/MM/yyyy").parse(fromDate).getTime());
			}
			
			Date to = null;
			if (toDate != null) {
				to = new Date(new SimpleDateFormat("dd/MM/yyyy").parse(toDate).getTime());
			}
			
			String requestedForDisplayName = "";
			if (departmentDisplayName == null || "".trim().equals(departmentDisplayName)) {
				requestedForDisplayName = reportUserDisplayName;
			}
			
			Map<String,Object> params = getReportParameters(departmentDisplayName, from, to, reportUserDisplayName, requestedForDisplayName);
			byte[] result = service.generateStorageReport(params, unitTypeId, actionTypeId, from, to, departmentId, reportUserId);
			return new ResponseEntity<byte[]>(result, HttpStatus.OK);
		} catch (Exception e) {
			logger.error("Error generating storage report", e);
			return new ResponseEntity<byte[]>((byte[])null, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	@PostMapping(path = "/generatePrintBarcodeReport", produces = MediaType.APPLICATION_PDF_VALUE)
	public ResponseEntity<byte[]> generatePrintBarcodeReport(
			@RequestParam(required = false) Integer unitTypeId,
			@RequestParam(required = false) Integer departmentId,
			@RequestParam(required = false) String departmentDisplayName,
			@RequestParam(required = false) String fromDate,
			@RequestParam(required = false) String toDate,
			@RequestParam(required = false) String requestingUserName,
			@RequestParam(required = false) String requestingUserDisplayName,
			@RequestParam(required = false) String requestedForUserId,
			@RequestParam(required = false) String requestedForDisplayName){		
		try {
			Date from = null;
			if (fromDate != null) {
				from = new Date(new SimpleDateFormat("dd/MM/yyyy").parse(fromDate).getTime());
			}
			
			Date to = null;
			if (toDate != null) {
				to = new Date(new SimpleDateFormat("dd/MM/yyyy").parse(toDate).getTime());
			}
			
			Map<String,Object> params = getReportParameters(departmentDisplayName, from, to, requestingUserDisplayName, requestedForDisplayName);
			byte[] result = service.generatePrintBarcodeReport(params, unitTypeId, from, to, requestedForUserId, departmentId, requestingUserName);
			return new ResponseEntity<byte[]>(result, HttpStatus.OK);
		} catch (Exception e) {
			logger.error("Error generating print barcode report", e);
			return new ResponseEntity<byte[]>((byte[])null, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	private Map<String, Object> getReportParameters(
			String department, 
			Date fromDate, 
			Date toDate, 
			String currentUser,
			String printedForUser) throws Exception {
		try {	
			String reportDateInterval = " من ";
			if (fromDate != null) {
				reportDateInterval += fromDate;
			} else {
				reportDateInterval += "غير محدد";
			}
			reportDateInterval += " الى ";
			if (toDate != null) {
				reportDateInterval += toDate;
			} else {
				reportDateInterval += "غير محدد";
			}
	
			Map<String, Object> params = new HashMap<String, Object>();
			params.put("reportDateInterval", reportDateInterval);
			params.put("reportDepartment", department);
			params.put("reportEmployee", printedForUser);
			params.put("P_PrintedBy", currentUser);
			params.put("SITE_NAME", siteName);
			params.put("logoPath", logoPath);
			return params;
		} catch (Exception e) {
			throw new Exception("Error getting report parameters!", e);
		}
	}
}
