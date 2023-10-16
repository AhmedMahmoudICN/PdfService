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
	
	public static String getDatabaseServerName() {
		return props.getProperty("database-server-name");
	}
	
	public static int getDatabasePortNumber() {
		return Integer.parseInt(props.getProperty("database-port-number", "1433"));
	}
	
	public static String getDatabaseName() {
		return props.getProperty("database-name");
	}
	
	public static String getDatabaseUsername() {
		return props.getProperty("database-username");
	}
	
	public static String getDatabasePassword() {
		return props.getProperty("database-password");
	}
}
