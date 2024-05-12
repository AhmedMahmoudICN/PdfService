package com.dataserve.pdf.util;

import java.util.Properties;
import java.util.Set;

import com.dataserve.pdf.dto.ConfigBean;
import com.dataserve.pdf.db.ConnectionManager;
import com.dataserve.pdf.db.DatabaseException;
import com.dataserve.pdf.db.ConfigDAO;

public class DestructionConfigManager {

private static Properties props;
	
//	## Mail Server Props 
//	## Mail Sender config
	private static  String emailName;
	private static  String emailPassword;
	private static  String emailProvider;
	private static  int emailPort;
	
//	# Use 1 to read email from DB userLDAPName , 2 to read email for  DB UserEmail Column 
	private static String userEmailSource;
//	# used when read email for  DB UserEmail Column 
	private static String emailDomain ;
	
	// Security
	private static String disableBackendAccessCheck;
	private static String superUserName;
	
//	## Destruction Report Date Config
//	#Use 1 to use create file date  ,  empty or any another value to use distruction custom date
	private static String useDestructionCreateDate;
	private static String destructionCustomProperty;
	
//	## Destruction Report Date Config
//	#Use 1 to use create file date  ,  empty or any another value to use distruction custom date
	private static String useTransferCreateDate;
	private static String transferCustomProperty;
	
// ## destruction nationl ceneter statement requests
	private static String useDestructionNationCenterStatementRequest;
	
//	Letter information
	private static String letterType;
	private static String lettertNumber;
	private static String letterDocumentClass;
	
	
	static {
		props = new Properties();
		loadProps();
	}
	
	public static void loadProps() {
		try {
			ConnectionManager dbConnection= new ConnectionManager();
			dbConnection.initConn();
			ConfigDAO dao = new ConfigDAO(dbConnection);
			Set<ConfigBean> beans = dao.fetchAllConfigs();
			for (ConfigBean b : beans) {
				props.put(b.getName(), b.getValue());
			}
			
			if (props != null) {

				emailName  =  props.getProperty("EMAIL");
				emailPassword =  props.getProperty("EMAIL_PASSWORD");
				emailProvider = props.getProperty("EMAIL_PROVIDER");
				emailPort = Integer.parseInt(props.getProperty("EMAIL_PORT"));
				
				userEmailSource =  props.getProperty("USER_EMAIL_SOURCE"); 
				emailDomain  = props.getProperty("EMAIL_DOMAIN");
				
				disableBackendAccessCheck = props.getProperty("SECURITY_DISABLE_BACKEND_ACCESS_CHECK");
				superUserName = props.getProperty("SECURITY_SUPER_USER_NAME");
				
				
				useDestructionCreateDate = props.getProperty("USE_DESTRUCTION_CREATE_DATE");
				destructionCustomProperty = props.getProperty("DESTRUCTION_CUSTOM_DATE_PROPERTY");
				useTransferCreateDate = props.getProperty("USE_TRANSFER_CREATE_DATE");
				transferCustomProperty = props.getProperty("TRANSFER_CUSTOM_DATE_PROPERTY");
				
				useDestructionNationCenterStatementRequest = props.getProperty("DESTRUCTION_NATIONAL_TRANSFER_STATEMENT_WITH_COMMITTEE");
				
				letterType = props.getProperty("TRANSFER_DESTRORY_LETTER_TYPE_PROPERTY_NAME");
				lettertNumber = props.getProperty("TRANSFER_DESTRORY_LETTER_NUMBER_PROPERTY_NAME");
				letterDocumentClass = props.getProperty("TRANSFER_DESTRORY_LETTER_CLASS_NAME");
//				System.out.println("Configurations have been loaded successfully!");
			} else {
				System.err.println("Failed to open the configuration file");
			}
		} catch (SecurityException e) {
			System.err.println("Failed to access resources folder due to the following error: " + e.getMessage());
			e.printStackTrace();
		} catch(DatabaseException e){
			try {
				throw new DatabaseException("Error to open data base connection", e);
			} catch (DatabaseException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
		} catch(Exception e){
			System.err.println("Failed to initiate config due to the following error: " + e.getMessage());
			e.printStackTrace();
		} finally {
			
		}
	}

	
	public static String getSuperUserName() {
		return superUserName;
	}
	
	public static boolean isAccessCheckDisabled() {
		return "1".equals(disableBackendAccessCheck);
	}


	public static boolean useDestructionCreateDate() {
		return "1".equals(useDestructionCreateDate);
	}


	public static String getDestructionCustomProperty() {
		return destructionCustomProperty;
	}

	public static boolean useTransferCreateDate() {
		return "1".equals(useTransferCreateDate);
	}
	public static boolean useDestructionNationCenterStatementRequest() {
		return "1".equals(useDestructionNationCenterStatementRequest);
	}
	

	public static String getTransferCustomProperty() {
		return transferCustomProperty;
	}


	public static String getEmailName() {
		return emailName;
	}


	public static String getEmailPassword() {
		return emailPassword;
	}


	public static String getEmailProvider() {
		return emailProvider;
	}


	public static int getEmailPort() {
		return emailPort;
	}


	public static String getUserEmailSource() {
		return userEmailSource;
	}


	public static String getEmailDomain() {
		return emailDomain;
	}


	public static String getLetterType() {
		return letterType;
	}


	public static String getLettertNumber() {
		return lettertNumber;
	}


	public static String getLetterDocumentClass() {
		return letterDocumentClass;
	}
	
	
	
	
}
