package com.dataserve.pdf.db;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

import com.dataserve.pdf.dto.ArchiveFolderReportDto;
import com.dataserve.pdf.dto.DepartmentsReportDto;
import com.dataserve.pdf.dto.PrintReportDto;
import com.dataserve.pdf.dto.StorageReportDto;
import com.dataserve.pdf.db.DatabaseException;
import com.dataserve.pdf.dto.UsersPermissionsReportDto;

public class ReportsDAO extends AbstractDAO {

	public ReportsDAO() throws Exception {
		super();
	}
	
	public List<DepartmentsReportDto> fetchDepartmentReportData(Integer departmentId, String requestedForUserId, Date fromDate, Date toDate) throws Exception {
		String sql = getDepartmentReportQuery(departmentId, fromDate, toDate, requestedForUserId);
		
		try {
			stmt = con.prepareStatement(sql.toString());
			rs = stmt.executeQuery();
			List<DepartmentsReportDto> result = new ArrayList<DepartmentsReportDto>();
			while (rs.next()) {
				DepartmentsReportDto bean = new DepartmentsReportDto();
				bean.setClassName(rs.getString("CLASS_NAME"));
				bean.setDepartmentName(rs.getString("DEPT_NAME"));
				bean.setStorageCenterName(rs.getString("CENTER_NAME"));
				bean.setUserName(rs.getString("USER_NAME"));
				bean.setNumberOfFiles(rs.getInt("NUM_OF_FILES"));
				bean.setNumberOfPages(rs.getInt("NUM_OF_PAGES"));
				result.add(bean);
			}
			return result;
		} catch (Exception e) {
			throw new Exception("Error fetching Departments report data", e);
		}
		
	}
	
	public ArchiveFolderReportDto fetchArchiveFolderReportData(int departmentId, int storageCenterId) throws Exception {
		ArchiveFolderReportDto bean = new ArchiveFolderReportDto();
		try {
			StringBuilder sql = new StringBuilder(150);
			sql.append("SELECT COUNT(FOLDER_ID) FROM FOLDERS_STATUS WHERE DEPT_ID = " + departmentId + " ");
			if (storageCenterId != 0) {
				sql.append("AND CENTER_ID = " + storageCenterId + " ");
			}
			
			stmt = con.prepareStatement(sql.toString() + "CLASS_STATUS = 'CLASSIFIED'");
			rs = stmt.executeQuery();
			if (rs.next()) {
				bean.setClassifiedCount(rs.getInt(1));
			}
			
			return bean;
		} catch (Exception e) {
			throw new Exception("Error fetching archive report data", e);
		}
	}
	
	public Set<PrintReportDto> fetchAllPrintAuditLogs() throws Exception {
		return fetchAllPrintAuditLogs(null, null, null, null, null);
	}
	
	public Set<PrintReportDto> fetchAllPrintAuditLogs(Integer unitTypeId , Date fromDate, Date toDate ,String requestedForUserId , Integer departmentId) throws Exception {
		Set<PrintReportDto> printAuditLogs = new LinkedHashSet<PrintReportDto>();
		
		Timestamp fromDateSql = null;
		if (fromDate != null) fromDateSql = new java.sql.Timestamp(fromDate.getTime());
		
		Timestamp toDateSql = null;
		if (toDate != null)  toDateSql = new java.sql.Timestamp(toDate.getTime());
		
		try {						
			stmt = con.prepareStatement(getAuditReportQuery(unitTypeId, fromDateSql, toDateSql, requestedForUserId, departmentId));

			rs = stmt.executeQuery();
			while (rs.next()) {
				PrintReportDto bean = new PrintReportDto();
				bean.setPrintDate(rs.getTimestamp("TRANSACTION_DATE"));
				bean.setNumberOfPrints(rs.getInt("NUMBER_OF_PRINTS"));
				bean.setPrintedByLDAPName(rs.getString("USER_NAME"));
				bean.setPrintedByNameAr(rs.getNString("USER_NAME_AR"));
				bean.setPrintedByNameEn(rs.getString("USER_NAME_EN"));
				bean.setUnitTypeAr(rs.getNString("STORAGE_TYPE_NAME_AR"));
				bean.setUnitTypeEn(rs.getString("STORAGE_TYPE_NAME_EN"));
				
				switch (rs.getInt("PRINTED_UNIT_TYPE_ID")) {
					case 0 : bean.setSerial(rs.getInt("CENTER_ID")); break;
					case 1 : bean.setSerial(rs.getInt("INVENTORY_SERIAL")); break;
					case 2 : bean.setSerial(rs.getInt("LINE_SERIAL")); break;
					case 3 : bean.setSerial(rs.getInt("SHELF_SERIAL")); break;
					case 4 : bean.setSerial(rs.getInt("BOX_SERIAL")); break;
					case 5 : bean.setSerial(rs.getInt("FOLDER_SERIAL")); break;
				}
						
				printAuditLogs.add(bean);
			}
			
			return printAuditLogs;
		} catch (Exception e) {
			throw new Exception("Error fetching record from table PRINT_AUDIT", e);
		}
	}
	
	public Set<StorageReportDto> fetchAllStorageAuditLogs() throws Exception {
		return fetchAllStorageAuditLogs(null, null, null, null, null, null);
	}
	
	public Set<StorageReportDto> fetchAllStorageAuditLogs(Integer unitTypeId , Integer actionTypeId, Date fromDate, Date toDate, String currentUserId , Integer departmentId) throws Exception {
		Set<StorageReportDto> storageBean = new LinkedHashSet<StorageReportDto>();
		java.sql.Timestamp fromDateSql = null;
		
		if (fromDate != null) {
			fromDateSql = new java.sql.Timestamp(fromDate.getTime());
		}
		
		java.sql.Timestamp toDateSql = null;
		if (toDate != null) {
			toDateSql = new java.sql.Timestamp(toDate.getTime());
		}
		
		try {
			String query = getStorageReportQuery(unitTypeId, actionTypeId, fromDateSql, toDateSql, currentUserId, departmentId);
			stmt = con.prepareStatement(query);
			rs = stmt.executeQuery();
			while (rs.next()) {
				StorageReportDto bean = new StorageReportDto();
				bean.setId(rs.getInt("STORAGE_AUDIT_ID"));
				bean.setTransactionDate(rs.getTimestamp("TRANSACTION_DATE"));
				bean.setActionNameAr(rs.getNString("ACTION_TYPE_NAME_AR"));
				bean.setActionNameEn(rs.getString("ACTION_TYPE_NAME_EN"));
				bean.setUnitNameAr(rs.getNString("STORAGE_TYPE_NAME_AR"));
				bean.setUnitNameEn(rs.getString("STORAGE_TYPE_NAME_EN"));
				bean.setUserDisplayNameAr(rs.getNString("USER_NAME_AR"));
				bean.setUserDisplayNameEn(rs.getString("USER_NAME_EN"));
				bean.setUserName(rs.getString("USER_NAME"));

				switch (rs.getInt("UNIT_TYPE_ID")) {
					case 0: bean.setUnitSerial(rs.getInt("CENTER_ID")); break;
					case 1: bean.setUnitSerial(rs.getInt("INVENTORY_SERIAL")); break;
					case 2: bean.setUnitSerial(rs.getInt("LINE_SERIAL")); break;
					case 3: bean.setUnitSerial(rs.getInt("SHELF_SERIAL")); break;
					case 4: bean.setUnitSerial(rs.getInt("BOX_SERIAL")); break;
					case 5: bean.setUnitSerial(rs.getInt("FOLDER_SERIAL")); break;
				}				
				storageBean.add(bean);				
			}
			return storageBean;
		} catch (SQLException e) {
			throw new Exception("Error fetching record from table STORAGE_AUDIT", e);
		}
	}
	
	private String getStorageReportQuery(Integer unitTypeId , Integer actionTypeId, Date fromDate, Date toDate, String currentUserId , Integer departmentId){
		StringBuilder sb = new StringBuilder(1500);
		sb.append("SELECT SA.STORAGE_AUDIT_ID STORAGE_AUDIT_ID,\n");
		sb.append("SA.UNIT_TYPE_ID UNIT_TYPE_ID,\n");
		sb.append("SA.TRANSACTION_DATE TRANSACTION_DATE,\n");
		sb.append("USERS.UsernameLDAP USER_NAME,\n");
		sb.append("USERS.UserArname USER_NAME_AR,\n");
		sb.append("USERS.UserEnName USER_NAME_EN,\n");
		sb.append("ST.STORAGE_TYPE_NAME_AR STORAGE_TYPE_NAME_AR,\n");
		sb.append("ST.STORAGE_TYPE_NAME_EN STORAGE_TYPE_NAME_EN,\n");
		sb.append("AT.ACTION_TYPE_NAME_AR ACTION_TYPE_NAME_AR,\n");
		sb.append("AT.ACTION_TYPE_NAME_EN ACTION_TYPE_NAME_EN,\n");
		sb.append("SC.CENTER_ID CENTER_ID,\n");
		sb.append("INV.SERIAL INVENTORY_SERIAL,\n");
		sb.append("LIN.SERIAL LINE_SERIAL,\n");
		sb.append("SHE.SERIAL SHELF_SERIAL,\n");
		sb.append("BOX.SERIAL BOX_SERIAL,\n");
		sb.append("FOL.SERIAL FOLDER_SERIAL\n");
		sb.append("FROM STORAGE_AUDIT SA\n");
		sb.append("LEFT JOIN USERS USERS ON (SA.USER_ID = USERS.USER_ID)\n");
		sb.append("LEFT JOIN ACTION_TYPES AT ON (SA.ACTION_TYPE_ID = AT.ACTION_TYPE_ID)\n");
		sb.append("LEFT JOIN STORAGE_TYPES ST ON (SA.UNIT_TYPE_ID = ST.STORAGE_TYPE_ID)\n");
		sb.append("LEFT JOIN STORAGE_CENTER SC ON (SA.UNIT_ID = SC.CENTER_ID AND SA.UNIT_TYPE_ID = 0)\n");
		sb.append("LEFT JOIN INVENTORY INV ON (SA.UNIT_ID = INV.INVENTORY_ID AND SA.UNIT_TYPE_ID = 1)\n");
		sb.append("LEFT JOIN LINE LIN ON (SA.UNIT_ID = LIN.LINE_ID AND SA.UNIT_TYPE_ID = 2)\n");
		sb.append("LEFT JOIN SHELF SHE ON (SA.UNIT_ID = SHE.SHELF_ID AND SA.UNIT_TYPE_ID = 3)\n");
		sb.append("LEFT JOIN BOX BOX ON (SA.UNIT_ID = BOX.BOX_ID AND SA.UNIT_TYPE_ID = 4)\n");
		sb.append("LEFT JOIN FOLDER FOL ON (SA.UNIT_ID = FOL.FOLDER_ID AND SA.UNIT_TYPE_ID = 5)\n");
		
		List<String> conditions = new ArrayList<String>();
		
		if (unitTypeId != null){ conditions.add("SA.UNIT_TYPE_ID = " + unitTypeId);}
		if (actionTypeId != null){ conditions.add("SA.ACTION_TYPE_ID = " + actionTypeId );}
		if (fromDate != null){ conditions.add("CAST(SA.TRANSACTION_DATE AS DATE) >=  CAST('" + fromDate+ "' AS DATE)");}
		if (toDate!= null) { conditions.add("CAST(SA.TRANSACTION_DATE AS DATE) <=  CAST('" + toDate+ "' AS DATE)");}	
		if (currentUserId != null){ conditions.add("USERS.UsernameLDAP = '" + currentUserId + "'");}
		if (departmentId != null){
			conditions.add("USERS.DEPARTMENT_ID = " + departmentId.toString().replace(".", "").replace(",", ""));
		}
		
		if (conditions.size() > 0) {
			sb.append("WHERE ");
			for (int i = 0; i < conditions.size(); i++) {
				sb.append(conditions.get(i) + "\n");
				if (i != conditions.size() - 1) {
					sb.append("AND ");
				}
			}
		}
		
		return sb.toString();
	}
	
	private String getAuditReportQuery(Integer unitTypeId , Date fromDate, Date toDate, String requestedForUserId , Integer departmentId){
		StringBuilder sb = new StringBuilder(1500);
		sb.append("SELECT PA.PRINTED_UNIT_TYPE_ID PRINTED_UNIT_TYPE_ID,\n");
		sb.append("MAX(PA.TRANSACTION_DATE) TRANSACTION_DATE,\n");
		sb.append("MAX(PA.NUMBER_OF_PRINTS) NUMBER_OF_PRINTS,\n");
		sb.append("USERS.UsernameLDAP USER_NAME,\n");
		sb.append("USERS.UserArname USER_NAME_AR,\n");
		sb.append("USERS.UserEnName USER_NAME_EN,\n");
		sb.append("ST.STORAGE_TYPE_NAME_AR STORAGE_TYPE_NAME_AR,\n");
		sb.append("ST.STORAGE_TYPE_NAME_EN STORAGE_TYPE_NAME_EN,\n");
		sb.append("SC.CENTER_ID CENTER_ID,\n");
		sb.append("INV.SERIAL INVENTORY_SERIAL,\n");
		sb.append("LIN.SERIAL LINE_SERIAL,\n");
		sb.append("SHE.SERIAL SHELF_SERIAL,\n");
		sb.append("BOX.SERIAL BOX_SERIAL,\n");
		sb.append("FOL.SERIAL FOLDER_SERIAL\n");
		sb.append("FROM PRINT_AUDIT PA\n");
		sb.append("LEFT JOIN USERS USERS ON (PA.USER_ID = USERS.USER_ID)\n");
		sb.append("LEFT JOIN STORAGE_TYPES ST ON (PA.PRINTED_UNIT_TYPE_ID = ST.STORAGE_TYPE_ID)\n");
		sb.append("LEFT JOIN STORAGE_CENTER SC ON (PA.PRINTED_UNIT_ID = SC.CENTER_ID AND PA.PRINTED_UNIT_TYPE_ID = 0)\n");
		sb.append("LEFT JOIN INVENTORY INV ON (PA.PRINTED_UNIT_ID = INV.INVENTORY_ID AND PA.PRINTED_UNIT_TYPE_ID = 1)\n");
		sb.append("LEFT JOIN LINE LIN ON (PA.PRINTED_UNIT_ID = LIN.LINE_ID AND PA.PRINTED_UNIT_TYPE_ID = 2)\n");
		sb.append("LEFT JOIN SHELF SHE ON (PA.PRINTED_UNIT_ID = SHE.SHELF_ID AND PA.PRINTED_UNIT_TYPE_ID = 3)\n");
		sb.append("LEFT JOIN BOX BOX ON (PA.PRINTED_UNIT_ID = BOX.BOX_ID AND PA.PRINTED_UNIT_TYPE_ID = 4)\n");
		sb.append("LEFT JOIN FOLDER FOL ON (PA.PRINTED_UNIT_ID = FOL.FOLDER_ID AND PA.PRINTED_UNIT_TYPE_ID = 5)\n");
		
		
		List<String> conditions = new ArrayList<String>();
		
		if (unitTypeId != null){ conditions.add("PA.PRINTED_UNIT_TYPE_ID = " + unitTypeId);}
		if (fromDate != null){ conditions.add("CAST(PA.TRANSACTION_DATE AS DATE) >= CAST('" + fromDate+ "' AS DATE)");}
		if (toDate!= null) { conditions.add("CAST(PA.TRANSACTION_DATE AS DATE) <= CAST('" + toDate+ "' AS DATE)");}	
		if (requestedForUserId != null){ conditions.add("USERS.UsernameLDAP = '" + requestedForUserId + "'");}	
		if (departmentId != null) {
			conditions.add("USERS.DEPARTMENT_ID = " + departmentId.toString().replace(".", "").replace(",", ""));
		}
		
		if (conditions.size() > 0) {
			sb.append("WHERE ");
			for (int i = 0; i < conditions.size(); i++) {
				sb.append(conditions.get(i) + "\n");
				if (i != conditions.size() - 1) {
					sb.append("AND ");
				}
			}
		}
		
		sb.append("GROUP BY PA.PRINTED_UNIT_TYPE_ID,\n");
		sb.append("USERS.UsernameLDAP,\n");
		sb.append("USERS.UserArname,\n");
		sb.append("USERS.UserEnName,\n");
		sb.append("ST.STORAGE_TYPE_NAME_AR,\n");
		sb.append("ST.STORAGE_TYPE_NAME_EN,\n");
		sb.append("SC.CENTER_ID,\n");
		sb.append("INV.SERIAL,\n");
		sb.append("LIN.SERIAL,\n");
		sb.append("SHE.SERIAL,\n");
		sb.append("BOX.SERIAL,\n");
		sb.append("FOL.SERIAL;");
		
		return sb.toString();
	}
	
	private String getDepartmentReportQuery(Integer departmentId , Date fromDate, Date toDate, String requestedForUserId){
		StringBuilder sql = new StringBuilder(800);
		sql.append("SELECT DEPT.DEPT_AR_NAME DEPT_NAME, ");
		sql.append("CENTER.NAME_AR CENTER_NAME, ");
		sql.append("CLASSES.CLASS_AR_NAME CLASS_NAME, ");
		sql.append("USERS.UserArname USER_NAME, ");
		sql.append("COUNT(FILES.FILE_ID) NUM_OF_FILES, ");
		sql.append("ISNULL(SUM(NO_PAGES), 0) NUM_OF_PAGES ");
		sql.append("FROM DEPARTMENTS DEPT ");
		sql.append("LEFT JOIN STORAGE_CENTER CENTER ON (DEPT.DEPT_ID = CENTER.DEPT_ID) ");
		sql.append("LEFT JOIN FOLDER FOLDER ON (CENTER.CENTER_ID = FOLDER.CENTER_ID) ");
		sql.append("LEFT JOIN DMS_FILES FILES ON (FOLDER.FOLDER_ID = FILES.FOLDER_ID) ");
		sql.append("LEFT JOIN USERS USERS ON (FILES.USER_ID = USERS.USER_ID) ");
		sql.append("JOIN CLASSIFICTIONS CLASSES ON (FILES.DOCUMENT_CLASS = CLASSES.SYMPOLIC_NAME) ");		
		
		List<String> conditions = new ArrayList<String>();
		
		if (departmentId != null){ conditions.add("DEPT.DEPT_ID = " + departmentId + " ");}
		if (requestedForUserId != null && !requestedForUserId.equalsIgnoreCase("")){
			Pattern pattern = Pattern.compile("\\d+");
			if (pattern.matcher(requestedForUserId).matches()) {
				conditions.add("USERS.USER_ID = " + requestedForUserId + " ");
			} else {
				conditions.add("USERS.UsernameLDAP = '" + requestedForUserId + "' ");
			}
		}	
		if (fromDate != null){ conditions.add("CAST(FILES.CREATED_DATE AS DATE) >= CAST('" + fromDate+ "' AS DATE) ");}
		if (toDate!= null) { conditions.add("CAST(FILES.CREATED_DATE AS DATE) <= CAST('" + toDate+ "' AS DATE) ");}	
		
		if (conditions.size() > 0) {
			sql.append("WHERE ");
			for (int i = 0; i < conditions.size(); i++) {
				sql.append(conditions.get(i) + "\n");
				if (i != conditions.size() - 1) {
					sql.append("AND ");
				}
			}
		}
		
		sql.append("\nGROUP BY DEPT.DEPT_AR_NAME, CENTER.NAME_AR, CLASSES.CLASS_AR_NAME, USERS.UserArname");
		sql.append("\nORDER BY DEPT.DEPT_AR_NAME, CENTER.NAME_AR, USERS.UserArname, CLASSES.CLASS_AR_NAME");
		return sql.toString();
	}
	
	public String getArchiveCenterCode() throws DatabaseException {
			
			
			try{
				
				String SQL = " SELECT "
						+ " DEPARTMENTS.DEPT_CODE "
						+ "FROM "   
						+" dbo.DEPARTMENTS "	
						+" WHERE  "
						+" DEPARTMENTS.IS_ARCHIVE_CENTER = 1 ";
						
				stmt = con.prepareStatement(SQL);
				rs = stmt.executeQuery();
				if(rs.next()){
					return rs.getString("DEPT_CODE");
					
				}
				
				return "";
			} catch (SQLException e) {
				throw new DatabaseException("Error getArchiveCenterCode", e);
			} 
	        
		}
	public List<UsersPermissionsReportDto> fetchUsersPermissionsData(Integer departmentId, String requestedForUserId,
			String userIds) throws Exception{
		String sql = getUsersPermissionsReportQuery(departmentId, requestedForUserId, userIds);
		
		try {
			stmt = con.prepareStatement(sql.toString());
			rs = stmt.executeQuery();
			List<UsersPermissionsReportDto> result = new ArrayList<UsersPermissionsReportDto>();
			while (rs.next()) {
				if( ! ckeckPermissionExist(result, rs.getInt("PermissionID"), rs.getInt("USER_ID")) ) {
					UsersPermissionsReportDto bean = new UsersPermissionsReportDto();
					bean.setPermisssionName(rs.getString("PermissionArName"));
					bean.setUserName(rs.getString("UserArname"));
					bean.setPermisssionId(rs.getInt("PermissionID"));
					bean.setUserId(rs.getInt("USER_ID"));
					result.add(bean);
				}
				
			}
			return result;
		} catch (Exception e) {
			throw new Exception("Error fetching Departments report data", e);
		}
	}

	private String getUsersPermissionsReportQuery(Integer departmentId, String requestedForUserId, String userIds) {
		StringBuilder sql = new StringBuilder(800);
		
		sql.append("SELECT    PERMISSIONS.PermissionID , PermissionArName ,  "); 
		sql.append("GROUPS.GROUPARNAME , USERS.UserArname , USERS.USER_ID , PERMISSIONS.MODULE_ID FROM GROUP_PERMISSIONS ");
		sql.append("INNER JOIN PERMISSIONS ON ( PERMISSIONS.PermissionID = GROUP_PERMISSIONS.PERMISSION_ID) ");
		sql.append(" INNER JOIN GROUPS ON (GROUPS.GROUP_ID = GROUP_PERMISSIONS.GROUP_ID ) ");
		sql.append("INNER JOIN USERS_GROUPS ON (USERS_GROUPS.GROUP_ID = GROUPS.GROUP_ID) ");
		sql.append("INNER JOIN USERS ON ( USERS.USER_ID = USERS_GROUPS.USER_ID)  ");
		List<String> conditions = new ArrayList<String>();
		if (userIds != null && !userIds.equalsIgnoreCase("")){ 
			conditions.add("USERS.USER_ID IN ( " + userIds + " ) ");
			}
//		if (departmentId != null){ conditions.add("DEPT.DEPT_ID = " + departmentId + " ");}
//		if (requestedForUserId != null){
//			Pattern pattern = Pattern.compile("\\d+");
//			if (pattern.matcher(requestedForUserId).matches()) {
//				conditions.add("USERS.USER_ID = " + requestedForUserId + " ");
//			} else {
//				conditions.add("USERS.UsernameLDAP = '" + requestedForUserId + "' ");
//			}
//		}	
		
		if (conditions.size() > 0) {
			sql.append("WHERE ");
			for (int i = 0; i < conditions.size(); i++) {
				sql.append(conditions.get(i) + "\n");
				if (i != conditions.size() - 1) {
					sql.append("AND ");
				}
			}
		}
		
		sql.append(" ORDER BY USERS.UserArname , PERMISSIONS.MODULE_ID ");		
		return sql.toString();
	}
	
	private boolean ckeckPermissionExist(List<UsersPermissionsReportDto> permissions , int permissionId, int userId ) {
		boolean exists = false;
		for (UsersPermissionsReportDto p : permissions) {
		    if (p.getPermisssionId() == permissionId && p.getUserId() == userId) { 
		        exists = true;
		        break;
		    }
		}
		return exists;
	}
}
