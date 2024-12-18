package com.dataserve.pdf.service;

import com.dataserve.pdf.db.DestructionReportDAO;
import com.dataserve.pdf.db.ReportsDAO;
import com.dataserve.pdf.db.RequestsReportDAO;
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
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.sql.Date;
import java.util.*;

@Service
public class RequestsGeneratorService {
	private static final String VIEW_REQUEST_REPORT_NAME = "reports/RequestViewReport.jasper";


	public byte[] generateViewRequestReport(
			String corrId,
			String requestingUserName) throws Exception {
		Map<String,Object> parameters;
		try (InputStream report = getClass().getClassLoader().getResourceAsStream(VIEW_REQUEST_REPORT_NAME)) {
			RequestsReportDAO dao = new RequestsReportDAO();
			String archiveCenterDeptCode = dao.getArchiveCenterCode();
			parameters = getViewRequestReportParameters(archiveCenterDeptCode,corrId);

			JasperPrint print = JasperFillManager.fillReport(report, parameters,new JREmptyDataSource());
			return export(print);
		} catch (Throwable e) {
			throw new Exception("Error generating data for Report", e);
		}
	}


	private Map<String, Object> getViewRequestReportParameters(String archiveCenterDeptCode,String corrId) throws Exception {
		try {
			Map<String, Object> params = new HashMap<>();
			params.put("statmentReportNo", corrId);
			params.put("statmentReportDate", "2023-12-18");
			params.put("archiveCenterDeptCode", archiveCenterDeptCode);
			params.put("loanPeriod", "15");
			params.put("loanUsernameName", "John Doe");
			params.put("documentNo", "Doc123");
			params.put("documentDate", "2023-12-01");
			params.put("requestDetails", "Details about the request");
			return params;
		} catch (Exception e) {
			throw new Exception("Error getting report parameters!", e);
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

}
