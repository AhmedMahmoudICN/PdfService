package com.dataserve.pdf.controller;

import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import com.dataserve.pdf.service.RequestsGeneratorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.dataserve.pdf.service.DestroyReportPDFGenerator;
import com.dataserve.pdf.service.PdfGeneratorService;
import com.dataserve.pdf.service.TransferStatmentReportGenerator;
import com.google.gson.Gson;

@Controller
public class PdfController {
	@Autowired
	PdfGeneratorService service;
	
	@Autowired
	TransferStatmentReportGenerator transferStatmentService;
	
	@Autowired
	DestroyReportPDFGenerator destroyStatmentService;

	@Autowired
	RequestsGeneratorService requestsGeneratorService;
	
//	@Value("${reports-logo-path}")
//	String logoPath;
	
	@Value("${reports-site-name}")
	String siteName;
	
	private Logger logger = LoggerFactory.getLogger(PdfController.class);
	
	// @PostMapping(path = "/generateBarcode", produces = MediaType.APPLICATION_PDF_VALUE)
	// public ResponseEntity<byte[]> generateBarcode(@RequestParam(required = false) String serial) {
	// 	if (serial == null || serial.trim().equals("")) {
	// 		logger.error("Invalid parameter " + serial);
	// 		return new ResponseEntity<byte[]>((byte[])null, HttpStatus.BAD_REQUEST);
	// 	}
		
	// 	try {
	// 		byte[] result = service.generateBarcode(serial);
	// 		return new ResponseEntity<byte[]>(result, HttpStatus.OK);
	// 	} catch (Exception e) {
	// 		logger.error("Error generating barcode from provided input", e);
	// 		return new ResponseEntity<byte[]>((byte[])null, HttpStatus.INTERNAL_SERVER_ERROR);
	// 	}
	// }

	@PostMapping(path = "/generateBarcode", produces = MediaType.APPLICATION_PDF_VALUE)
	public ResponseEntity<byte[]> generateBarcode(
			@RequestParam(required = false) String serial,
			@RequestParam(required = false) String ummAlQuraDate,
			@RequestParam(required = false) String gregorianDate,
			@RequestParam(required = false) String classArName) {

		if (serial == null || serial.trim().isEmpty()) {
			logger.error("Invalid parameter serial=" + serial);
			return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
		}

		try {
			logger.info("Generating barcode with params: serial={}, UmmAlQura={}, Gregorian={}, ClassArName={}",
					serial, ummAlQuraDate, gregorianDate, classArName);

			byte[] result = service.generateBarcode(serial, ummAlQuraDate, gregorianDate, classArName);

			return ResponseEntity
					.ok()
					.contentType(MediaType.APPLICATION_PDF)
					.body(result);

		} catch (Exception e) {
			logger.error("Error generating barcode PDF", e);
			return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	
	@PostMapping(path = "/generateBarcodes", produces = MediaType.APPLICATION_PDF_VALUE)
	public ResponseEntity<byte[]> generateBarcodes(
			@RequestParam(required = false) String serials,
			@RequestParam(required = false) String ummAlQuraDate,
			@RequestParam(required = false) String gregorianDate) {

		if (serials == null || serials.trim().isEmpty()) {
			logger.error("Invalid serials parameter: " + serials);
			return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
		}

		try {
			Gson gson = new Gson();
			String[] serialsArray = gson.fromJson(serials, String[].class);

			byte[] result = service.generateBarcodes(serialsArray, ummAlQuraDate, gregorianDate);

			return new ResponseEntity<>(result, HttpStatus.OK);

		} catch (Exception e) {
			logger.error("Error generating barcode from provided input", e);
			return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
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
			String archiveCenterDeptCode = service.getArchiveCenterCode();
			Map<String,Object> params = getReportParameters(departmentDisplayName, from, to, requestingUserDisplayName, requestedForDisplayName, archiveCenterDeptCode);
			byte[] result = service.generateDepartmentReport(params, departmentId, requestingUserName, requestedForUserId, from, to);
			return new ResponseEntity<byte[]>(result, HttpStatus.OK);
		} catch (Exception e) {
			logger.error("Error generating departments report", e);
			return new ResponseEntity<byte[]>((byte[])null, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/generateDepartmentsReportExcel",
			produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
	public ResponseEntity<byte[]> generateDepartmentsReportExcel(
			@RequestParam(required = false) Integer departmentId,
			@RequestParam(required = false) String departmentDisplayName,
			@RequestParam(required = false) String fromDate,
			@RequestParam(required = false) String toDate,
			@RequestParam(required = false) String requestingUserName,
			@RequestParam(required = false) String requestingUserDisplayName,
			@RequestParam(required = false) String requestedForUserId,
			@RequestParam(required = false) String requestedForDisplayName) {

		try {
			Date from = (fromDate != null) ? new Date(new SimpleDateFormat("dd/MM/yyyy").parse(fromDate).getTime()) : null;
			Date to = (toDate != null) ? new Date(new SimpleDateFormat("dd/MM/yyyy").parse(toDate).getTime()) : null;

			String archiveCenterDeptCode = service.getArchiveCenterCode();
			Map<String, Object> params = getReportParameters(departmentDisplayName, from, to,
					requestingUserDisplayName, requestedForDisplayName, archiveCenterDeptCode);

			byte[] result = service.generateDepartmentReportExcel(params, departmentId, requestingUserName, requestedForUserId, from, to);

			HttpHeaders headers = new HttpHeaders();
			headers.setContentDisposition(ContentDisposition.attachment().filename("departments_report.xlsx").build());
			headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));

			return new ResponseEntity<>(result, headers, HttpStatus.OK);

		} catch (Exception e) {
			logger.error("Error generating departments Excel report", e);
			return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}


	@PostMapping(path = "/generateViewRequestsReport", produces = MediaType.APPLICATION_PDF_VALUE)
	public ResponseEntity<byte[]> generateViewRequestsReport(
			@RequestParam(required = false) String corrId,
			@RequestParam(required = false) String corrTypeId,
			@RequestParam(required = false) String requestingUserName,
			@RequestParam(required = false) String requestingUserDisplayName
			){
		try {
			byte[] result = requestsGeneratorService.generateViewRequestReport(corrId, corrTypeId, requestingUserName, requestingUserDisplayName );
			return new ResponseEntity<byte[]>(result, HttpStatus.OK);
		} catch (Exception e) {
			logger.error("Error generateing ViewRequests Report", e);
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
			String archiveCenterDeptCode = service.getArchiveCenterCode(); 
			Map<String,Object> params = getReportParameters(departmentDisplayName, from, to, reportUserDisplayName, requestedForDisplayName, archiveCenterDeptCode);
			byte[] result = service.generateStorageReport(params, unitTypeId, actionTypeId, from, to, departmentId, reportUserId);
			return new ResponseEntity<byte[]>(result, HttpStatus.OK);
		} catch (Exception e) {
			logger.error("Error generating storage report", e);
			return new ResponseEntity<byte[]>((byte[])null, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}


    @PostMapping(path = "/generateStorageReportExcel", produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public ResponseEntity<byte[]> generateStorageReportExcel(
            @RequestParam(required = false) Integer unitTypeId,
            @RequestParam(required = false) Integer actionTypeId,
            @RequestParam(required = false) Integer departmentId,
            @RequestParam(required = false) String departmentDisplayName,
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String toDate,
            @RequestParam(required = false) String reportUserId,
            @RequestParam(required = false) String reportUserDisplayName) {

        try {
            Date from = null;
            if (fromDate != null) {
                from = new Date(new SimpleDateFormat("dd/MM/yyyy").parse(fromDate).getTime());
            }

            Date to = null;
            if (toDate != null) {
                to = new Date(new SimpleDateFormat("dd/MM/yyyy").parse(toDate).getTime());
            }

            String requestedForDisplayName = (departmentDisplayName == null || departmentDisplayName.trim().isEmpty())
                    ? reportUserDisplayName
                    : departmentDisplayName;

            String archiveCenterDeptCode = service.getArchiveCenterCode();
            Map<String, Object> params = getReportParameters(departmentDisplayName, from, to, reportUserDisplayName, requestedForDisplayName, archiveCenterDeptCode);

            byte[] result = service.generateStorageReportExcel(params, unitTypeId, actionTypeId, from, to, departmentId, reportUserId);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentDisposition(ContentDisposition.attachment().filename("storage_report.xlsx").build());
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));

            return new ResponseEntity<>(result, headers, HttpStatus.OK);

        } catch (Exception e) {
            logger.error("Error generating Excel storage report", e);
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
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
			String archiveCenterDeptCode = service.getArchiveCenterCode();
			Map<String,Object> params = getReportParameters(departmentDisplayName, from, to, requestingUserDisplayName, requestedForDisplayName, archiveCenterDeptCode);
			byte[] result = service.generatePrintBarcodeReport(params, unitTypeId, from, to, requestedForUserId, departmentId, requestingUserName);
			return new ResponseEntity<byte[]>(result, HttpStatus.OK);
		} catch (Exception e) {
			logger.error("Error generating print barcode report", e);
			return new ResponseEntity<byte[]>((byte[])null, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/generatePrintBarcodeReportExcel",
			produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
	public ResponseEntity<byte[]> generatePrintBarcodeReportExcel(
			@RequestParam(required = false) Integer unitTypeId,
			@RequestParam(required = false) Integer departmentId,
			@RequestParam(required = false) String departmentDisplayName,
			@RequestParam(required = false) String fromDate,
			@RequestParam(required = false) String toDate,
			@RequestParam(required = false) String requestingUserName,
			@RequestParam(required = false) String requestingUserDisplayName,
			@RequestParam(required = false) String requestedForUserId,
			@RequestParam(required = false) String requestedForDisplayName) {

		try {
			Date from = null;
			if (fromDate != null) {
				from = new Date(new SimpleDateFormat("dd/MM/yyyy").parse(fromDate).getTime());
			}

			Date to = null;
			if (toDate != null) {
				to = new Date(new SimpleDateFormat("dd/MM/yyyy").parse(toDate).getTime());
			}

			String archiveCenterDeptCode = service.getArchiveCenterCode();
			Map<String,Object> params = getReportParameters(departmentDisplayName, from, to, requestingUserDisplayName, requestedForDisplayName, archiveCenterDeptCode);

			byte[] result = service.generatePrintBarcodeExcel(params, unitTypeId, from, to, requestedForUserId, departmentId, requestingUserName);

			return new ResponseEntity<>(result, HttpStatus.OK);

		} catch (Exception e) {
			logger.error("Error generating Excel barcode report", e);
			return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	@PostMapping(path = "/generateUsersPermissionsReport", produces = MediaType.APPLICATION_PDF_VALUE)
	public ResponseEntity<byte[]> generateUsersPermissionsReport(
			@RequestParam(required = false) Integer departmentId,
			@RequestParam(required = false) String departmentDisplayName,
			@RequestParam(required = false) String requestingUserName,
			@RequestParam(required = false) String requestingUserDisplayName,
			@RequestParam(required = false) String requestedForUserId,
			@RequestParam(required = false) String requestedForDisplayName,
			@RequestParam(required = false) String userIds){		
		try {
			
			Map<String,Object> params = getReportParameters("", null, null, requestingUserDisplayName, "","");
			byte[] result = service.generateUsersPermissionsReport(params, departmentId, requestedForUserId, userIds);
			return new ResponseEntity<byte[]>(result, HttpStatus.OK);
		} catch (Exception e) {
			logger.error("Error generating users permisssions report", e);
			return new ResponseEntity<byte[]>((byte[])null, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	private Map<String, Object> getReportParameters(
			String department, 
			Date fromDate, 
			Date toDate, 
			String currentUser,
			String printedForUser,
			String archiveCenterDeptCode) throws Exception {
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
			params.put("archiveCenterDeptCode", archiveCenterDeptCode);
//			params.put("logoPath", logoPath);
			return params;
		} catch (Exception e) {
			throw new Exception("Error getting report parameters!", e);
		}
	}
	
	
	/*
	 * start physical archive destruction report
	 */
	/**
	 * generate new archive center reception report
	 * @param report
	 * @param curretUserId
	 * @param fileIds
	 * @param statmentReportNo
	 * @param statmentReportDate
	 * @param locale
	 * @return
	 */
	@PostMapping(path = "/generateArchiveCenterTransferStatmentReport", produces = MediaType.APPLICATION_PDF_VALUE)
	public ResponseEntity<byte[]> generateArchiveCenterTransferStatmentReport(
			@RequestParam(required = true) String report,
			@RequestParam(required = true) String curretUserId,
			@RequestParam(required = true) String fileIds,
			@RequestParam(required = false) String  statmentReportNo,
			@RequestParam(required = true) String  statmentReportDate,
			@RequestParam(required = true) String locale){		
		try {
			Locale localeObj =  new Locale("en");
			if(locale != null  && !locale.equalsIgnoreCase("") && !locale.equalsIgnoreCase("undefined"))
				localeObj = new Locale(locale);
			
			byte[] result = transferStatmentService.generateTransferStatmentReport(curretUserId, fileIds , statmentReportNo, statmentReportDate, report, localeObj);
			return new ResponseEntity<byte[]>(result, HttpStatus.OK);
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Error generating print ArchiveCenterTransferStatmentReport report", e);
			return new ResponseEntity<byte[]>((byte[])null, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * generate  archive center reception report detail
	 * @param report
	 * @param curretUserId
	 * @param statmentId
	 * @param locale
	 * @return
	 */
	@PostMapping(path = "/generateArchiveCenterStatmentDetailReport", produces = MediaType.APPLICATION_PDF_VALUE)
	public ResponseEntity<byte[]> generateArchiveCenterStatmentDetailReport(
			@RequestParam(required = true) String report,
			@RequestParam(required = true) String curretUserId,
			@RequestParam(required = true) Integer statmentId,
			@RequestParam(required = true) String locale){		
		try {
			Locale localeObj =  new Locale("en");
			if(locale != null  && !locale.equalsIgnoreCase("") && !locale.equalsIgnoreCase("undefined"))
				localeObj = new Locale(locale);
			
			report = "ArchiveCenterTransferStatmentReport";			
			byte[] result = transferStatmentService.generateTransferStatmentDetailReport(curretUserId, statmentId  , report, localeObj );
			return new ResponseEntity<byte[]>(result, HttpStatus.OK);
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Error generating print ArchiveCenterStatmentDetailReport report", e);
			return new ResponseEntity<byte[]>((byte[])null, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	
	@PostMapping(path = "/generateArchiveCenterTransferdStatmentReport", produces = MediaType.APPLICATION_PDF_VALUE)
	public ResponseEntity<byte[]> generateArchiveCenterTransferdStatmentReport(
			@RequestParam(required = true) String report,
			@RequestParam(required = true) String curretUserId,
			@RequestParam(required = true) String locale){		
		try {
			Locale localeObj =  new Locale("en");
			if(locale != null  && !locale.equalsIgnoreCase("") && !locale.equalsIgnoreCase("undefined"))
				localeObj = new Locale(locale);
			
			byte[] result = transferStatmentService.generateTransferStatmentReport(curretUserId, "" , "", "", report, localeObj);
			return new ResponseEntity<byte[]>(result, HttpStatus.OK);
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Error generating print ArchiveCenterTransferdStatmentReport report", e);
			return new ResponseEntity<byte[]>((byte[])null, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * generate  destruction details report detail
	 * @param report
	 * @param curretUserId
	 * @param fileIds
	 * @param statmentReportNo
	 * @param statmentReportDate
	 * @param locale
	 * @return
	 */
	@PostMapping(path = "/generateDestroyStatmentReport", produces = MediaType.APPLICATION_PDF_VALUE)
	public ResponseEntity<byte[]> generateDestroyStatmentReport(
			@RequestParam(required = true) String report,
			@RequestParam(required = true) String curretUserId,
			@RequestParam(required = true) String fileIds,
			@RequestParam(required = false) String  statmentReportNo,
			@RequestParam(required = true) String  statmentReportDate,
			@RequestParam(required = true) String locale){		
		try {
			Locale localeObj =  new Locale("en");
			if(locale != null  && !locale.equalsIgnoreCase("") && !locale.equalsIgnoreCase("undefined"))
				localeObj = new Locale(locale);
			
			report = "ArchiveCenterTransferStatmentReport";			
			byte[] result = destroyStatmentService.generateFilesDestroyStatmentReport(curretUserId, fileIds, statmentReportNo, statmentReportDate, localeObj);
			return new ResponseEntity<byte[]>(result, HttpStatus.OK);
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Error generating print DestroyStatmentReport report", e);
			return new ResponseEntity<byte[]>((byte[])null, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * generate  destruction report detail
	 * @param report
	 * @param curretUserId
	 * @param statmentId
	 * @param locale
	 * @return
	 */
	@PostMapping(path = "/generateDestroyStatmentDetailReport", produces = MediaType.APPLICATION_PDF_VALUE)
	public ResponseEntity<byte[]> generateDestroyStatmentDetailReport(
			@RequestParam(required = true) String report,
			@RequestParam(required = true) String curretUserId,
			@RequestParam(required = true) Integer statmentId,
			@RequestParam(required = true) String locale){		
		try {
			Locale localeObj =  new Locale("en");
			if(locale != null  && !locale.equalsIgnoreCase("") && !locale.equalsIgnoreCase("undefined"))
				localeObj = new Locale(locale);
			
			report = "ArchiveCenterTransferStatmentReport";			
			byte[] result = destroyStatmentService.generateDestroyStatmentReport(curretUserId, statmentId , localeObj);
			return new ResponseEntity<byte[]>(result, HttpStatus.OK);
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Error generating print DestroyStatmentDetailReport report", e);
			return new ResponseEntity<byte[]>((byte[])null, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * generate national center transfer statment report
	 * @param report
	 * @param curretUserId
	 * @param fileIds
	 * @param statmentReportNo
	 * @param statmentReportDate
	 * @param locale
	 * @return
	 */
	@PostMapping(path = "/generateNationalCenterTransferStatmentReport", produces = MediaType.APPLICATION_PDF_VALUE)
	public ResponseEntity<byte[]> generateNationalCenterTransferStatmentReport(
			@RequestParam(required = true) String report,
			@RequestParam(required = true) String curretUserId,
			@RequestParam(required = true) String fileIds,
			@RequestParam(required = false) String  statmentReportNo,
			@RequestParam(required = true) String  statmentReportDate,
			@RequestParam(required = true) String locale){		
		try {
			Locale localeObj =  new Locale("en");
			if(locale != null  && !locale.equalsIgnoreCase("") && !locale.equalsIgnoreCase("undefined"))
				localeObj = new Locale(locale);
			
			byte[] result = transferStatmentService.generateTransferStatmentReport(curretUserId, fileIds , statmentReportNo, statmentReportDate, report, localeObj);
			return new ResponseEntity<byte[]>(result, HttpStatus.OK);
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Error generating print ArchiveCenterTransferStatmentReport report", e);
			return new ResponseEntity<byte[]>((byte[])null, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * generate national center transfer statement  detail report
	 * @param report
	 * @param curretUserId
	 * @param statmentId
	 * @param locale
	 * @return
	 */
	@PostMapping(path = "/generateNationalCenterTransferStatmentDetailReport", produces = MediaType.APPLICATION_PDF_VALUE)
	public ResponseEntity<byte[]> generateNationalCenterTransferStatmentDetailReport(
			@RequestParam(required = true) String report,
			@RequestParam(required = true) String curretUserId,
			@RequestParam(required = true) Integer statmentId,
			@RequestParam(required = true) String locale){		
		try {
			Locale localeObj =  new Locale("en");
			if(locale != null  && !locale.equalsIgnoreCase("") && !locale.equalsIgnoreCase("undefined"))
				localeObj = new Locale(locale);
			
			report = "NationalCenterTransferStatmentReport";
			byte[] result = transferStatmentService.generateTransferStatmentDetailReport(curretUserId, statmentId  , report, localeObj );
			return new ResponseEntity<byte[]>(result, HttpStatus.OK);
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Error generating print NationalCenterDetailReport report", e);
			return new ResponseEntity<byte[]>((byte[])null, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	
	@PostMapping(path = "/generateNationalCenterTransferdStatmentReport", produces = MediaType.APPLICATION_PDF_VALUE)
	public ResponseEntity<byte[]> generateNationalCenterTransferdStatmentReport(
			@RequestParam(required = true) String report,
			@RequestParam(required = true) String curretUserId,
			@RequestParam(required = true) String locale){		
		try {
			Locale localeObj =  new Locale("en");
			if(locale != null  && !locale.equalsIgnoreCase("") && !locale.equalsIgnoreCase("undefined"))
				localeObj = new Locale(locale);
			
			byte[] result = transferStatmentService.generateTransferStatmentReport(curretUserId, "" , "", "", report, localeObj);
			return new ResponseEntity<byte[]>(result, HttpStatus.OK);
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Error generating print generateNationalCenterTransferdStatmentReport report", e);
			return new ResponseEntity<byte[]>((byte[])null, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
}
