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
public class TransferStatmentReportGenerator {
	@Value("${reports-site-name}")
	String siteName;
	
	public TransferStatmentReportGenerator() throws DatabaseException {
//		try {
//			dbConnection.initConn();
//		} catch (DatabaseException e) {
//			throw new DatabaseException("Error to open data base connection", e);
//		}
	}
	public byte[] generateTransferStatmentReport(String userIdStr, String fileIdsIdsStr, String statmentReportNo , 
			String statmentReportDate, String reportName, Locale locale ) throws Exception {
		String REPORT_NAME = "reports/"+reportName+".jasper";
		InputStream report = null;
		JRBeanCollectionDataSource beanColDataSource = null;
		String fileIds = fileIdsIdsStr.replace("[", "").replace("]", "");

		try {
			List<DmsFilesReportBean> data = null;
			DestructionReportDAO dao = new DestructionReportDAO();
			if (reportName.equals("ArchiveCenterTransferStatmentReport")) {
				data = dao.fetchArchiveCenterTransferFilesData(fileIds, locale);
				statmentReportNo = dao.getNextArchiveCenterStatmentNumber()+"";
			} else if(reportName.equals("NationalCenterTransferStatmentReport")){
				statmentReportNo =  dao.getNextNationalCenterStatmentNumber()+"";
				data = dao.fetchNationalCenterTransferFilesData(fileIds, locale);
			} else if(reportName.equals("ArchiveCenterTransferdStatmentReport")){
				data = dao.fetchArchiveCenterTransferdFilesData(locale);
			} else if(reportName.equals("NationalCenterTransferdStatmentReport")){
				data = dao.fetchNationalCenterTransferdFilesData(locale);
			}
			String archiveCenterDeptCode = dao.getArchiveCenterCode();
			String currentUserDisplayName= dao.getCurrentUserDisplayName(userIdStr);
			beanColDataSource = new JRBeanCollectionDataSource(data);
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

	
	public byte[] generateTransferStatmentDetailReport(String userIdStr, int  statmentId
			, String reportName, Locale locale ) throws Exception {
		String REPORT_NAME = "reports/"+reportName+".jasper";
		InputStream report = null;
		JRBeanCollectionDataSource beanColDataSource = null;

		try {
			List<DmsFilesReportBean> data = null;
			DmsStatementReportBean reportBean = null;
			DestructionReportDAO dao = new DestructionReportDAO();
			if (reportName.equals("ArchiveCenterTransferStatmentReport")) {
				reportBean = new DmsStatementReportBean();
				reportBean  = dao.fetchArchiveStatmentData(statmentId , locale);
				data = reportBean.getDmsFiles();			 
			} else if(reportName.equals("NationalCenterTransferStatmentReport")){
				reportBean = new DmsStatementReportBean();
				reportBean  = dao.fetchNationalStatmentData(statmentId , locale);
				data = reportBean.getDmsFiles();			

			} 
			String archiveCenterDeptCode = dao.getArchiveCenterCode();
			String currentUserDisplayName= dao.getCurrentUserDisplayName(userIdStr);
			beanColDataSource = new JRBeanCollectionDataSource(data);
			Map<String, Object> parameters = getReportParameters(userIdStr, reportBean.getStatmentNumber() , reportBean.getStatmentDateStr(), archiveCenterDeptCode, currentUserDisplayName );

			report = getClass().getClassLoader().getResourceAsStream(REPORT_NAME);
			JasperPrint print = JasperFillManager.fillReport(report, parameters, beanColDataSource);
			return export(print);
			

			

		} 
		catch (JRException e) {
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
	private Map<String, Object> getReportParameters(String userIdStr, String statmentReportNo, String statmentReportDate, String archiveCenterDeptCode,String currentUserDisplayName) {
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
