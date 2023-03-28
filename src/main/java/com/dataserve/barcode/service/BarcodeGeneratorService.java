package com.dataserve.barcode.service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;

@Service
public class BarcodeGeneratorService {
	
	public byte[] generateBarcode(String serial) throws Exception {
		try (InputStream report = getClass().getClassLoader().getResourceAsStream("barcodes.jasper"); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
			Map<String, Object> parameters = new HashMap<String, Object>();
			parameters.put("serial", serial);
			JasperPrint print = JasperFillManager.fillReport(report, parameters, new JREmptyDataSource());
			JRPdfExporter exporter = new JRPdfExporter();
			exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(out));
			exporter.setExporterInput(new SimpleExporterInput(print));
		    exporter.exportReport();
		    return out.toByteArray();
		} catch (Throwable e) {
			throw new Exception("Error generating data for barcodes", e);
		}
	}

}
