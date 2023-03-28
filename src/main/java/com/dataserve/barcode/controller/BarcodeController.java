package com.dataserve.barcode.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.dataserve.barcode.service.BarcodeGeneratorService;

@Controller
public class BarcodeController {
	@Autowired
	BarcodeGeneratorService service;
	
	private Logger logger = LoggerFactory.getLogger(BarcodeController.class);
	
	@PostMapping(path = "/generateBarcode", produces = MediaType.APPLICATION_PDF_VALUE)
	public ResponseEntity<byte[]> generateBarcode(@RequestParam String serial) {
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
}
