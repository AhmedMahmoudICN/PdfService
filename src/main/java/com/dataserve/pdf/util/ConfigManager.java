package com.dataserve.pdf.util;

import java.io.InputStream;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ConfigManager {
	private static Logger logger = LoggerFactory.getLogger(ConfigManager.class);
	private static Properties props;

	static {
		props = new Properties();
		try (InputStream is = ConfigManager.class.getClassLoader().getResourceAsStream("application.properties")) {
			props.load(is);
		} catch (Exception e) {
			logger.error("Failed to load application.properties", e);
		}		
	}
	
	}
