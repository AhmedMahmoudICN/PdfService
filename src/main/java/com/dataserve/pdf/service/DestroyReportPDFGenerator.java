package com.dataserve.pdf.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.dataserve.pdf.dto.DmsFilesReportBean;
import com.dataserve.pdf.dto.DmsStatementReportBean;
import com.dataserve.pdf.db.ConnectionManager;
import com.dataserve.pdf.db.DatabaseException;
import com.dataserve.pdf.db.DestructionReportDAO;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.export.Exporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import org.springframework.beans.factory.annotation.Value;

@Service
public class DestroyReportPDFGenerator {
	@Value("${reports-site-name}")
	String siteName;
	
	private final String REPORT_NAME = "reports/FilesDestroyStatmentReport.jasper";

	public DestroyReportPDFGenerator() throws DatabaseException {
	
	}
	public byte[] generateFilesDestroyStatmentReport(String userIdStr, String fileIdsIdsStr, String statmentReportNo , String statmentReportDate, Locale local ) throws Exception {
		InputStream report = null;
		JRBeanCollectionDataSource beanColDataSource = null;
		String fileIds = fileIdsIdsStr.replace("[", "").replace("]", "");

		try {
			DestructionReportDAO dao = new DestructionReportDAO();
			List<DmsFilesReportBean> data = dao.fetchFilesDestroyStatmentData(fileIds, local);
			String archiveCenterDeptCode = dao.getArchiveCenterCode();
			beanColDataSource = new JRBeanCollectionDataSource(data);
			
			statmentReportNo = dao.getNextStatmentNumber()+"";
			String currentUserDisplayName= dao.getCurrentUserDisplayName(userIdStr);

			Map<String, Object> parameters = getReportParameters(userIdStr, statmentReportNo , statmentReportDate, archiveCenterDeptCode, currentUserDisplayName );
			
			
			report = getClass().getClassLoader().getResourceAsStream(REPORT_NAME);
			JasperPrint print = JasperFillManager.fillReport(report, parameters, beanColDataSource);
			return export(print);
			
		} catch (JRException e) {
			throw new Exception("Error generating Report printout", e);
		} catch (Throwable e) {
			throw new Exception("Error generating data for Report", e);
		}finally {
			if (report != null) {
				try {
					report.close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}

		}
	}

	
	public byte[] generateDestroyStatmentReport(String userIdStr, int statmentId, Locale local ) throws Exception {
		InputStream report = null;
		JRBeanCollectionDataSource beanColDataSource = null;

		try {
			DestructionReportDAO dao = new DestructionReportDAO();
			DmsStatementReportBean reportBean  = dao.fetchDestroyStatmentData(statmentId, local);
			List<DmsFilesReportBean> data = reportBean.getDmsFiles();
			String archiveCenterDeptCode = dao.getArchiveCenterCode();
			String currentUserDisplayName= dao.getCurrentUserDisplayName(userIdStr);
			beanColDataSource = new JRBeanCollectionDataSource(data);
			Map<String, Object> parameters = getReportParameters(userIdStr, reportBean.getStatmentNumber() , reportBean.getStatmentDateStr(), archiveCenterDeptCode, currentUserDisplayName );

			report = getClass().getClassLoader().getResourceAsStream(REPORT_NAME);
			JasperPrint print = JasperFillManager.fillReport(report, parameters, beanColDataSource);
			return export(print);

		}catch (JRException e) {
			throw new Exception("Error generating Report printout", e);
		} catch (Throwable e) {
			throw new Exception("Error generating data for Report", e);
		}finally {
			if (report != null) {
				try {
					report.close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}

		}
	}
	private Map<String, Object> getReportParameters(String userIdStr, String statmentReportNo, String statmentReportDate, String archiveCenterDeptCode, String currentUserDisplayName) {
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("userIdStr", userIdStr);
		params.put("statmentReportNo", statmentReportNo);
		params.put("statmentReportDate", statmentReportDate);
		params.put("archiveCenterDeptCode", archiveCenterDeptCode);
		params.put("SITE_NAME", siteName);
		params.put("P_PrintedBy", currentUserDisplayName);

		return params;
	}
	
	
	
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public byte[] export(final JasperPrint print) throws JRException {
		
		Exporter exporter = new JRPdfExporter();
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(out));
		exporter.setExporterInput(new SimpleExporterInput(print));
		exporter.exportReport();
		return out.toByteArray();

	}
}
