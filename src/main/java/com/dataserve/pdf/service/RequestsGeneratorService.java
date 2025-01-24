package com.dataserve.pdf.service;

import com.dataserve.pdf.db.RequestsReportDAO;
import com.dataserve.pdf.dto.*;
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
import java.util.*;
import org.springframework.beans.factory.annotation.Value;

@Service
public class RequestsGeneratorService {
	@Value("${reports-site-name}")
	String siteName;
	
	private static final String VIEW_REQUEST_REPORT_NAME = "reports/RequestViewReport.jasper";
	private static final String LOAN_REQUEST_REPORT_NAME = "reports/RequestLoanReport.jasper";
	private static final String COPY_REQUEST_REPORT_NAME = "reports/RequestCopyReport.jasper";

	private static final String VIEW_CORR_TYPE_ID = "1";
	private static final String LOAN_CORR_TYPE_ID = "2";
	private static final String COPY_CORR_TYPE_ID = "3";

    public byte[] generateViewRequestReport(String corrId, String corrTypeId, String requestingUserName, String requestingUserDisplayName) throws Exception {
        JRBeanCollectionDataSource beanColDataSource;
		String reportName;
		// Determine the report name based on corrTypeId
		switch (corrTypeId) {
			case VIEW_CORR_TYPE_ID:
				reportName = VIEW_REQUEST_REPORT_NAME;
				break;
			case LOAN_CORR_TYPE_ID:
				reportName = LOAN_REQUEST_REPORT_NAME;
				break;
			case COPY_CORR_TYPE_ID:
				reportName = COPY_REQUEST_REPORT_NAME;
				break;
			default:
				throw new IllegalArgumentException("Invalid corrTypeId: " + corrTypeId);
		}
        try (InputStream report = getClass().getClassLoader().getResourceAsStream(reportName)) {
            RequestsReportDAO dao = new RequestsReportDAO();

            // Fetch data from the database
            RequestsReportDto mainDetails = dao.fetchRequestsReportData(corrId, corrTypeId);

			beanColDataSource = new JRBeanCollectionDataSource(Collections.singletonList(mainDetails));

			// Fetch route details and use only the first row
			RequestCreatorManagerRouteDetailsDto routeDetails = dao.fetchRequestCreatorManagerRouteDetails(corrId);
			mainDetails.setManagerCreateUser(routeDetails.getManagerCreateUser());
			mainDetails.setManagerRouteDateHijri(routeDetails.getRouteDateHijri());

			// Fetch manager route details
			ArchiveCenterManagerRouteDetailsDto managerRouteDetails = dao.fetchArchiveCenterManagerRouteDetails(corrId);
			mainDetails.setCenterArchiveCreateUser(managerRouteDetails.getRouteUser());
			mainDetails.setCenterArchiveRouteDateHijri(managerRouteDetails.getRouteDateHijri());
			
			String currentUserDisplayName= dao.getCurrentUserDisplayName(requestingUserName);


			// Set parameters
			Map<String, Object> parameters = new HashMap<>();
			parameters.put("statmentReportNo", corrId);
			parameters.put("archiveCenterDeptCode", dao.getArchiveCenterCode());
			parameters.put("SITE_NAME", siteName);
			parameters.put("P_PrintedBy", currentUserDisplayName);


			// Fill the report using the bean as a data source
            JasperPrint print = JasperFillManager.fillReport(report, parameters, beanColDataSource);

            return export(print);
        } catch (Throwable e) {
            throw new Exception("Error generating data for Report", e);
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
