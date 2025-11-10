package com.dataserve.pdf.service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.sql.Date;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.export.SimpleXlsxReportConfiguration;
import org.springframework.stereotype.Service;

import com.dataserve.pdf.db.ReportsDAO;
import com.dataserve.pdf.dto.BarcodeDto;
import com.dataserve.pdf.dto.DepartmentsReportDto;
import com.dataserve.pdf.dto.PrintReportDto;
import com.dataserve.pdf.dto.StorageReportDto;

import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.export.Exporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import com.dataserve.pdf.dto.UsersPermissionsReportDto;

@Service
public class PdfGeneratorService {
	private static final String DEPARTMENT_REPORT_NAME = "reports/DepartmentsReport.jasper";
	private static final String DEPARTMENT_REPORT_NAME_EXCEL = "reports/DepartmentsReport-excel.jasper";
	private static final String PRINT_BARCODE_REPORT_NAME = "reports/PrintAuditReport.jasper";
	private static final String PRINT_BARCODE_REPORT_NAME_EXCEL = "reports/PrintAuditReport-excel.jasper";
	private static final String STORAGE_REPORT_NAME = "reports/StorageAuditReport.jasper";
	private static final String STORAGE_REPORT_NAME_excel = "reports/StorageAuditReport-excel.jasper";
	private static final String BARCODE_REPORT_NAME = "barcode.jasper";
	private static final String MULTI_BARCODES_REPORT_NAME = "barcodeS.jasper";
	private static final String USERS_PERMISSIONS_REPORT_NAME = "reports/UsersPermissionsReport.jasper";
	
	// public byte[] generateBarcode(String serial) throws Exception {
	// 	try (InputStream report = getClass().getClassLoader().getResourceAsStream(BARCODE_REPORT_NAME); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
	// 		Map<String, Object> parameters = new HashMap<String, Object>();
	// 		parameters.put("serial", serial);
	// 		JasperPrint print = JasperFillManager.fillReport(report, parameters, new JREmptyDataSource());
	// 		return export(print);
	// 	} catch (Throwable e) {
	// 		throw new Exception("Error generating data for barcodes", e);
	// 	}
	// }

	public byte[] generateBarcode(String serial, String ummAlQuraDate, String gregorianDate, String classArName) throws Exception {
    try (
        InputStream report = getClass().getClassLoader().getResourceAsStream(BARCODE_REPORT_NAME);
        ByteArrayOutputStream out = new ByteArrayOutputStream()
    ) {
        if (report == null) {
            throw new Exception("Barcode report file not found: " + BARCODE_REPORT_NAME);
        }

        Map<String, Object> parameters = new HashMap<>();
        parameters.put("serial", serial);
        parameters.put("ummAlQuraDate", ummAlQuraDate);
        parameters.put("gregorianDate", gregorianDate);
        parameters.put("classArName", classArName);

        JasperPrint print = JasperFillManager.fillReport(report, parameters, new JREmptyDataSource());
        return export(print);

    } catch (Throwable e) {
        throw new Exception("Error generating data for barcodes", e);
    }
}

	
	public byte[] generateDepartmentReport(
			Map<String, Object> parameters, 
			Integer departmentId, 
			String requestingUserName, 
			String requestedForUserId,
			Date fromDate,
			Date toDate) throws Exception {
		JRBeanCollectionDataSource beanColDataSource = null;
		try (ReportsDAO dao = new ReportsDAO();
			 InputStream report = getClass().getClassLoader().getResourceAsStream(DEPARTMENT_REPORT_NAME)) {
			List<DepartmentsReportDto> data = dao.fetchDepartmentReportData(departmentId, requestedForUserId, fromDate, toDate);
			beanColDataSource = new JRBeanCollectionDataSource(data);
			JasperPrint print = JasperFillManager.fillReport(report, parameters, beanColDataSource);
			return export(print);
		} catch (Throwable e) {
			throw new Exception("Error generating data for Report", e);
		}
	}

	public byte[] generateDepartmentReportExcel(
			Map<String, Object> parameters,
			Integer departmentId,
			String requestingUserName,
			String requestedForUserId,
			Date fromDate,
			Date toDate) throws Exception {

		JRBeanCollectionDataSource beanColDataSource;
		try (ReportsDAO dao = new ReportsDAO();
			 InputStream report = getClass().getClassLoader().getResourceAsStream(DEPARTMENT_REPORT_NAME_EXCEL)) {

			List<DepartmentsReportDto> data = dao.fetchDepartmentReportData(departmentId, requestedForUserId, fromDate, toDate);
			beanColDataSource = new JRBeanCollectionDataSource(data);
			JasperPrint print = JasperFillManager.fillReport(report, parameters, beanColDataSource);

			ByteArrayOutputStream out = new ByteArrayOutputStream();
			JRXlsxExporter exporter = new JRXlsxExporter();
			exporter.setExporterInput(new SimpleExporterInput(print));
			exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(out));

			SimpleXlsxReportConfiguration config = new SimpleXlsxReportConfiguration();
//			config.setDetectCellType(true);
//			config.setWhitePageBackground(false);
//			config.setOnePagePerSheet(false);
//			exporter.setConfiguration(config);

			config.setDetectCellType(true);
			config.setCollapseRowSpan(false); // Avoids merged cell collapses
			config.setOnePagePerSheet(false);
			config.setWhitePageBackground(false);
			config.setRemoveEmptySpaceBetweenRows(true);
			config.setIgnoreGraphics(false); // allow logo/image
//			exporter.setConfiguration(config);

			exporter.exportReport();
			return out.toByteArray();

		} catch (Throwable e) {
			throw new Exception("Error generating Excel report", e);
		}
	}



	public byte[] generateStorageReport(
			Map<String, Object> parameters,
			Integer unitTypeId, 
			Integer actionTypeId, 
			Date fromDate, 
			Date toDate, 
			Integer departmentId, 
			String currentUserId) throws Exception {
		try (InputStream report = getClass().getClassLoader().getResourceAsStream(STORAGE_REPORT_NAME);) {
			List<HashMap<String, Object>> storageData = generateStorageAuditData(unitTypeId, actionTypeId, fromDate, toDate, currentUserId, departmentId);
			JRBeanCollectionDataSource beanColDataSource = new JRBeanCollectionDataSource(storageData);
			JasperPrint print = JasperFillManager.fillReport(report, parameters, beanColDataSource);
			return export(print);
		} catch (JRException e) {
			throw new Exception("Error generating Report printout", e);
		} catch (Throwable e) {
			throw new Exception("Error generating data for Report", e);
		}
	}

	public byte[] generateStorageReportExcel(
			Map<String, Object> parameters,
			Integer unitTypeId,
			Integer actionTypeId,
			Date fromDate,
			Date toDate,
			Integer departmentId,
			String currentUserId) throws Exception {

		try (InputStream report = getClass().getClassLoader().getResourceAsStream(STORAGE_REPORT_NAME_excel)) {
			List<HashMap<String, Object>> storageData = generateStorageAuditData(unitTypeId, actionTypeId, fromDate, toDate, currentUserId, departmentId);
			JRBeanCollectionDataSource beanColDataSource = new JRBeanCollectionDataSource(storageData);
			JasperPrint print = JasperFillManager.fillReport(report, parameters, beanColDataSource);

			ByteArrayOutputStream out = new ByteArrayOutputStream();
			JRXlsxExporter exporter = new JRXlsxExporter();
			exporter.setExporterInput(new SimpleExporterInput(print));
			exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(out));

			SimpleXlsxReportConfiguration config = new SimpleXlsxReportConfiguration();
//			config.setDetectCellType(true);
//			config.setOnePagePerSheet(false);
//			config.setWhitePageBackground(false);
//			exporter.setConfiguration(config);

			config.setDetectCellType(true);
			config.setCollapseRowSpan(false); // Avoids merged cell collapses
			config.setOnePagePerSheet(false);
			config.setWhitePageBackground(false);
			config.setRemoveEmptySpaceBetweenRows(true);
			config.setIgnoreGraphics(false); // allow logo/image
//			exporter.setConfiguration(config);

			exporter.exportReport();
			return out.toByteArray();

		} catch (Exception e) {
			throw new Exception("Error generating Excel report", e);
		}
	}


	public byte[] generatePrintBarcodeReport(
			Map<String, Object> parameters,
			Integer unitTypeId, 
			Date fromDate, 
			Date toDate, 
			String requestedForUserId, 
			Integer departmentId, 
			String currentUserId) throws Exception {
		try (InputStream report = getClass().getClassLoader().getResourceAsStream(PRINT_BARCODE_REPORT_NAME);) {
			List<HashMap<String, Object>> data = generatePrintAuditData(unitTypeId, fromDate, toDate, requestedForUserId, departmentId);
			JRBeanCollectionDataSource beanColDataSource = new JRBeanCollectionDataSource(data);
			JasperPrint print = JasperFillManager.fillReport(report, parameters, beanColDataSource);
			return export(print);
		} catch (JRException e) {
			throw new Exception("Error generating Report printout", e);
		} catch (Throwable e) {
			throw new Exception("Error generating data for Report", e);
		}
	}

	public byte[] generatePrintBarcodeExcel(
			Map<String, Object> parameters,
			Integer unitTypeId,
			Date fromDate,
			Date toDate,
			String requestedForUserId,
			Integer departmentId,
			String currentUserId) throws Exception {

		try (InputStream report = getClass().getClassLoader().getResourceAsStream(PRINT_BARCODE_REPORT_NAME_EXCEL)) {
			List<HashMap<String, Object>> data = generatePrintAuditData(unitTypeId, fromDate, toDate, requestedForUserId, departmentId);
			JRBeanCollectionDataSource beanColDataSource = new JRBeanCollectionDataSource(data);
			JasperPrint print = JasperFillManager.fillReport(report, parameters, beanColDataSource);

			ByteArrayOutputStream out = new ByteArrayOutputStream();
			JRXlsxExporter exporter = new JRXlsxExporter();

			exporter.setExporterInput(new SimpleExporterInput(print));
			exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(out));

			SimpleXlsxReportConfiguration config = new SimpleXlsxReportConfiguration();
//			config.setDetectCellType(true);
//			config.setOnePagePerSheet(false);
//			config.setWhitePageBackground(false);
//			exporter.setConfiguration(config);

			config.setDetectCellType(true);
			config.setCollapseRowSpan(false); // Avoids merged cell collapses
			config.setOnePagePerSheet(false);
			config.setWhitePageBackground(false);
			config.setRemoveEmptySpaceBetweenRows(true);
			config.setIgnoreGraphics(false); // allow logo/image
//			exporter.setConfiguration(config);
			

			exporter.exportReport();
			return out.toByteArray();

		} catch (Exception e) {
			throw new Exception("Error generating Excel report", e);
		}
	}


	private List<HashMap<String, Object>> generatePrintAuditData(Integer unitTypeId, Date fromDate, Date toDate, String requestedForUserId, Integer departmentId) throws Exception {
		try (ReportsDAO dao = new ReportsDAO();) {
			Set<PrintReportDto> printReportBeans = dao.fetchAllPrintAuditLogs(unitTypeId, fromDate, toDate, requestedForUserId, departmentId);
			List<HashMap<String, Object>> list = new ArrayList<HashMap<String, Object>>();
			for (PrintReportDto tempData : printReportBeans) {
				HashMap<String, Object> data = new HashMap<String, Object>();
				data.put("unitTypeAr", tempData.getUnitTypeAr());
				data.put("serial", tempData.getSerial());
				data.put("numberOfPrints", tempData.getNumberOfPrints());
				data.put("printDate", tempData.getPrintDate().toString());
				data.put("printedByNameAr", tempData.getPrintedByNameAr());
				list.add(data);
			}
			return list;
		} catch (Exception e) {
			throw new Exception("Error getting beans of List", e);
		}
	}

	private List<HashMap<String, Object>> generateStorageAuditData(Integer unitTypeId, Integer actionTypeId, Date fromDate, Date toDate, String currentUserId, Integer departmentId) throws Exception {
		try (ReportsDAO dao = new ReportsDAO();) {
			Set<StorageReportDto> storageAudits = dao.fetchAllStorageAuditLogs(unitTypeId, actionTypeId, fromDate, toDate, currentUserId, departmentId);
			ArrayList<HashMap<String, Object>> list = new ArrayList<HashMap<String, Object>>();
			for (StorageReportDto tempData : storageAudits) {
				HashMap<String, Object> data = new HashMap<String, Object>();
				data.put("unitNameAr", tempData.getUnitNameAr());
				data.put("unitSerial", tempData.getUnitSerial());
				data.put("actionNameAr", tempData.getActionNameAr());
				data.put("transactionDate", tempData.getTransactionDate().toString());
				data.put("userDisplayNameAr", tempData.getUserDisplayNameAr());
				list.add(data);
			}
			return list;
		} catch (Exception e) {
			throw new Exception("Error getting beans of List", e);
		}
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	private byte[] export(final JasperPrint print) throws JRException {
		Exporter exporter = new JRPdfExporter();
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(out));
		exporter.setExporterInput(new SimpleExporterInput(print));
		exporter.exportReport();
		return out.toByteArray();
	}

	// public byte[] generateBarcodes(String[] serials) throws Exception {
	// 	try (InputStream report = getClass().getClassLoader().getResourceAsStream(MULTI_BARCODES_REPORT_NAME); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
	// 		Map<String, Object> parameters = new HashMap<String, Object>();
	// 		List<BarcodeDto> serialsList = new ArrayList<>();
	// 		for (String s : serials) {
	// 			serialsList.add(new BarcodeDto(s.substring(0, 3) + "-" + s.substring(3)));
	// 		}
	// 		JRBeanCollectionDataSource data = new JRBeanCollectionDataSource(serialsList);
	// 		JasperPrint print = JasperFillManager.fillReport(report, parameters, data);
	// 		return export(print);
	// 	} catch (Throwable e) {
	// 		throw new Exception("Error generating data for barcodes", e);
	// 	}
	// }

	public byte[] generateBarcodes(String[] serials, String ummAlQuraDate, String gregorianDate) throws Exception {
		try (InputStream report = getClass().getClassLoader().getResourceAsStream(MULTI_BARCODES_REPORT_NAME);
			ByteArrayOutputStream out = new ByteArrayOutputStream()) {

			if (report == null) {
				throw new Exception("Barcode report not found: " + MULTI_BARCODES_REPORT_NAME);
			}

			Map<String, Object> parameters = new HashMap<>();

			if (ummAlQuraDate != null && !ummAlQuraDate.trim().isEmpty()) {
				parameters.put("ummAlQuraDate", ummAlQuraDate);
			}
			if (gregorianDate != null && !gregorianDate.trim().isEmpty()) {
				parameters.put("gregorianDate", gregorianDate);
			}

			List<BarcodeDto> serialsList = new ArrayList<>();
			for (String s : serials) {
				serialsList.add(new BarcodeDto(s.substring(0, 3) + "-" + s.substring(3)));
			}

			JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(serialsList);

			JasperPrint print = JasperFillManager.fillReport(report, parameters, dataSource);
			return export(print);

		} catch (Throwable e) {
			throw new Exception("Error generating barcode report", e);
		}
	}


	public byte[] generateUsersPermissionsReport(
			Map<String, Object> parameters, 
			Integer departmentId, 
			String requestedForUserId,
			String userIds) throws Exception {
		JRBeanCollectionDataSource beanColDataSource = null;
		try (ReportsDAO dao = new ReportsDAO(); InputStream report = getClass().getClassLoader().getResourceAsStream(USERS_PERMISSIONS_REPORT_NAME)) {
			List<UsersPermissionsReportDto> data = dao.fetchUsersPermissionsData(departmentId, requestedForUserId, userIds);
			beanColDataSource = new JRBeanCollectionDataSource(data);
			JasperPrint print = JasperFillManager.fillReport(report, parameters, beanColDataSource);
			return export(print);
		} catch (Throwable e) {
			throw new Exception("Error generating data for user permissions Report", e);
		}
	}
	
	public String getArchiveCenterCode() throws Exception{
		try {
			ReportsDAO dao = new ReportsDAO();
			return dao.getArchiveCenterCode();
		}catch (Throwable e) {
			throw new Exception("Error getArchiveCenterCode", e);
		}
	}

	
}
