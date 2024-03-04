package com.dataserve.pdf.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Hashtable;

import javax.naming.InitialContext;

public abstract class AbstractDAO implements AutoCloseable {
	protected Connection con;
	protected PreparedStatement stmt;
	protected ResultSet rs;
	
	private static final String DATASOURCE_NAME = "ARCHIVE";
	
	public AbstractDAO() throws Exception {
		try {
			if ((this.con == null) || (this.con.isClosed())) {
//				// Create a sql server data source object. 
//		        SQLServerDataSource ds = new SQLServerDataSource();
//		        
//		        /* If you want to use sql server account authentication.*/
//		        ds.setIntegratedSecurity(false);
//		        ds.setUser(ConfigManager.getDatabaseUsername());
//		        ds.setPassword(ConfigManager.getDatabasePassword());
//		                    
//		        // Set ds server name or ip.
//		        ds.setServerName(ConfigManager.getDatabaseServerName());
//		        // Set sql server listening port number.
//		        ds.setPortNumber(ConfigManager.getDatabasePortNumber()); 
//		        // Set the database name.
//		        ds.setDatabaseName(ConfigManager.getDatabaseName());
//				this.con = ds.getConnection();
				
				InitialContext initContext;
		        javax.sql.DataSource source = null;
		        Hashtable<String, String> hashtable = new Hashtable<String, String>();
		        hashtable.put("java.naming.factory.initial", "com.ibm.websphere.naming.WsnInitialContextFactory");
		        initContext = new InitialContext(hashtable);
		        source = (javax.sql.DataSource)initContext.lookup(DATASOURCE_NAME);
		        this.con = source.getConnection();
			}
		} catch (Exception e) {
			throw new Exception("Error getting connection to database", e);
		} 
	}

	@Override
	public void close() {
		try {
			if (this.rs != null) {
				this.rs.close();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		try {
			if (stmt != null) {
				stmt.close();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		if (this.con != null) {
			try {
				this.con.close();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}
}
