package com.dataserve.pdf.db;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.dataserve.pdf.dto.DmsFilesReportBean;
import com.dataserve.pdf.dto.DmsStatementReportBean;
import com.dataserve.pdf.dto.User;
import com.dataserve.pdf.db.ConnectionManager;
import com.dataserve.pdf.db.DatabaseException;
import com.dataserve.pdf.util.DBConfigManager;
import com.dataserve.pdf.util.DateUtil;

public class DestructionReportDAO extends AbstractDAO{


	public DestructionReportDAO() throws Exception {
		super();
	}

	
	public List<DmsFilesReportBean> fetchFilesDestroyStatmentData(String fileIds, Locale locale) throws DatabaseException{

		try{
			
			String SQL = " SELECT  "
					+ "	( select sum(CLASS_DEPT.SAVE_PERIOD)  as TEMP_SAVE_PERIOD_COUNT  "
					+ "		from dbo.CLASS_DEPT "
					+ "		INNER JOIN dbo.CLASSIFICTIONS on  CLASSIFICTIONS.CLASSIFICATION_ID = CLASS_DEPT.CLASSIFICATION_ID"
					+ "		INNER JOIN dbo.DMS_FILES on DMS_FILES.DOCUMENT_CLASS = CLASSIFICTIONS.SYMPOLIC_NAME"
					+ "		where DMS_FILES_OUTER.FILE_ID = DMS_FILES.FILE_ID	"
					+ "		group by  DMS_FILES.FILE_ID ) AS temp_save_period_sum , " 
					// + " CLASS_DEPT.SAVE_PERIOD AS temp_save_period_sum  ,  "
					+" DMS_FILES_OUTER.DOCUMENT_ID, DMS_FILES_OUTER.FILE_ID, DMS_FILES_OUTER.FOLDER_ID, DMS_FILES_OUTER.DOCUMENT_CLASS, "
					+ " DMS_FILES_OUTER.DEPT_ID, DMS_FILES_OUTER.USER_ID, DMS_FILES_OUTER.NO_PAGES ,  " 
					+ "	DMS_FILES_OUTER.CREATED_DATE AS CREATE_DATE , DMS_FILES_OUTER.MODIFIED_DATE , DMS_FILES_OUTER.DOCUMENT_NAME , "

					+" DEPARTMENTS.DEPT_CODE , DEPARTMENTS.DEPT_AR_NAME, DEPARTMENTS.DEPT_EN_NAME,  "
					+" USERS.UserArname, USERS.UserEnName,  "
					+" CLASSIFICTIONS.CLASS_AR_NAME, CLASSIFICTIONS.CLASS_EN_NAME, CLASSIFICTIONS.CLASSIFICATION_ID, CLASSIFICTIONS.SYMPOLIC_NAME,"
					+ " CLASSIFICTIONS.CLASS_CODE ,   " 
					+" CLASS_DEPT.SAVE_PERIOD, " 
//					+" STORAGE_CENTER_TYPE.TYPE_AR, STORAGE_CENTER_TYPE.TYPE_EN,"
					+ " DMS_DESTROY_STATUS.DESTROY_STATUS_ID , DMS_DESTROY_STATUS.DESTROY_STATUS_NAME_AR, DMS_DESTROY_STATUS.DESTROY_STATUS_NAME_EN, "
					+" FOLDER.SERIAL FOLDER_NO, BOX.SERIAL BOX_NO "
					+ " FROM "   
					+" dbo.DMS_FILES AS DMS_FILES_OUTER"
					+" INNER JOIN dbo.CLASSIFICTIONS on  CLASSIFICTIONS.SYMPOLIC_NAME = DMS_FILES_OUTER.DOCUMENT_CLASS "
//					+" INNER JOIN dbo.STORAGE_CENTER_TYPE on STORAGE_CENTER_TYPE.STORAGE_CENTER_TYPE_ID = CLASSIFICTIONS.SAVE_TYPE "
					
					+" INNER JOIN dbo.CLASS_DEPT on CLASS_DEPT.CLASSIFICATION_ID = CLASSIFICTIONS.CLASSIFICATION_ID " 
					+" and CLASS_DEPT.DEPT_ID = DMS_FILES_OUTER.DEPT_ID "
					+" INNER JOIN dbo.DEPARTMENTS on DEPARTMENTS.DEPT_ID = CLASS_DEPT.DEPT_ID "
					
					+" INNER JOIN dbo.USERS on USERS.USER_ID = DMS_FILES_OUTER.USER_ID "
					
					+" LEFT JOIN dbo.FOLDER ON FOLDER.FOLDER_ID = DMS_FILES_OUTER.FOLDER_ID"
					+" LEFT JOIN dbo.BOX on BOX.BOX_ID = FOLDER.BOX_ID"
					
					+" LEFT JOIN dbo.DMS_DESTROY_STATUS on  DMS_DESTROY_STATUS.DESTROY_STATUS_ID = DMS_FILES_OUTER.DESTROY_STATUS_ID "
					+" WHERE  "
					
					// + " DEPARTMENTS.IS_ARCHIVE_CENTER = 1"
					// + " AND "
					+ " DMS_FILES_OUTER.FILE_ID IN ("+fileIds+")"
					+ " ORDER BY DEPARTMENTS.DEPT_ID ";
			stmt = con.prepareStatement(SQL);
			rs = stmt.executeQuery();
			List<DmsFilesReportBean> dmsFiles = new ArrayList<DmsFilesReportBean>();
			while(rs.next()){
				DmsFilesReportBean file = new DmsFilesReportBean();
				
				file.setFileId(rs.getInt("FILE_ID"));
				file.setCreateDate(rs.getTimestamp("CREATE_DATE"));
				file.setModifiedDate(rs.getTimestamp("MODIFIED_DATE"));
				file.setSavePeriod(rs.getInt("SAVE_PERIOD"));
				file.setFolerNo(rs.getInt("FOLDER_NO"));
				file.setBoxNo(rs.getInt("BOX_NO"));
				file.setDocumentId(rs.getString("DOCUMENT_ID"));
				file.setDepartmentCode(rs.getString("DEPT_CODE"));
				if (Locale.ENGLISH.equals(locale)) {
					file.setDepartmentName(rs.getString("DEPT_EN_NAME"));
				}else
					file.setDepartmentName(rs.getString("DEPT_AR_NAME"));

				file.setClassificationSymbolicName(rs.getString("SYMPOLIC_NAME"));
				
				if (Locale.ENGLISH.equals(locale)) {
					file.setClassificationName(rs.getString("CLASS_EN_NAME"));
				}else
					file.setClassificationName(rs.getString("CLASS_AR_NAME"));
				
				file.setClassificationCode(rs.getString("CLASS_CODE"));
//				HijrahDate hijrahDate1 = HijrahChronology.INSTANCE.date(file.getCreateDate().toLocalDateTime());
				LocalDate muslimDate = DateUtil.toMuslim(file.getCreateDate().toLocalDateTime());
				file.setCreateYearHijri(muslimDate.getYear()+"");
				file.setDocumentTitle(rs.getString("DOCUMENT_NAME"));
				file.setNoPages(rs.getInt("NO_PAGES"));
				file.setTempSavePeriodAllDeptSum(rs.getInt("temp_save_period_sum"));
				
				// use create date to calculate destruction process
				if(DBConfigManager.useDestructionCreateDate()){
					file.setFileYearHijri(file.getCreateYearHijri());
				}else{
					// get custom property Date from audit property table
					int customHijrYear = getCustomPopertyDateHijriYear(rs.getInt("FILE_ID") ,DBConfigManager.getDestructionCustomProperty(), true);				
					file.setFileYearHijri(customHijrYear+"");										
				}				
//				file.print();
				dmsFiles.add(file);
				
			}
			
			return dmsFiles;
		} catch (SQLException e) {
			throw new DatabaseException("Error fetchFilesDestroyStatmentData", e);
		} 
	}
	public DmsStatementReportBean fetchDestroyStatmentData(int statmentId , Locale locale) throws DatabaseException {

		try{
			String SQL = "SELECT DESTRUCTION_STATMENT_ID, DESTRUCTION_STATMENT_NUMBER, DESTRUCTION_STATMENT_DATE, CREATE_DATE"
						+" ,USERS.UserArname ADDED_USER_AR_NAME , USERS.UserEnName ADDED_USER_EN_NAME"
						+" 	FROM"
						+" 	dbo.DMS_DESTRUCTION_STATMENT DMS_DEST_STAT"
						+" 	INNER JOIN dbo.USERS USERS ON  USERS.USER_ID = DMS_DEST_STAT.USER_ID"
						+ " WHERE DESTRUCTION_STATMENT_ID = ?";


			stmt = con.prepareStatement(SQL);
			stmt.setInt(1, statmentId);
			rs = stmt.executeQuery();
			DmsStatementReportBean destructionStatement = new DmsStatementReportBean();
			if(rs.next()){
				destructionStatement.setStatmentId(rs.getInt("DESTRUCTION_STATMENT_ID"));
				destructionStatement.setStatmentNumber(rs.getString("DESTRUCTION_STATMENT_NUMBER"));
				
				destructionStatement.setCreateDate(rs.getTimestamp("CREATE_DATE"));
				LocalDate muslimCreateDate = DateUtil.toMuslim(destructionStatement.getCreateDate().toLocalDateTime());
				destructionStatement.setCreateDateStr(muslimCreateDate+"");
				
				destructionStatement.setStatmentDate(rs.getTimestamp("DESTRUCTION_STATMENT_DATE"));
				LocalDate muslimDestructionStatmentDate = DateUtil.toMuslim(destructionStatement.getCreateDate().toLocalDateTime());
				destructionStatement.setStatmentDateStr(muslimCreateDate+"");
	
				User user = new User();
				user.setUserArName(rs.getString("ADDED_USER_AR_NAME"));
				user.setUserEnName(rs.getString("ADDED_USER_EN_NAME"));
				destructionStatement.setAddedUser(user);
				destructionStatement.setDmsFiles(getDestructionStatementFiles(statmentId ,  locale));
				
			}
			
			return destructionStatement;
		} catch (SQLException e) {
			throw new DatabaseException("Error getDestructionStatementDetail", e);
		} 
	}
	public List<DmsFilesReportBean> getDestructionStatementFiles(int statmentId, Locale locale) throws DatabaseException{
		try{
			
			String SQL = " SELECT  "
					/*+ "	( select sum(CLASS_DEPT.SAVE_PERIOD)  as TEMP_SAVE_PERIOD_COUNT  "
					+ "		from dbo.CLASS_DEPT "
					+ "		INNER JOIN dbo.CLASSIFICTIONS on  CLASSIFICTIONS.CLASSIFICATION_ID = CLASS_DEPT.CLASSIFICATION_ID"
					+ "		INNER JOIN dbo.DMS_FILES on DMS_FILES.DOCUMENT_CLASS = CLASSIFICTIONS.SYMPOLIC_NAME"
					+ "		where DMS_FILES_OUTER.FILE_ID = DMS_FILES.FILE_ID	"
					+ "		group by  DMS_FILES.FILE_ID ) AS temp_save_period_sum , "*/    
					+ " CLASS_DEPT.SAVE_PERIOD AS temp_save_period_sum , "
					+" DMS_FILES_OUTER.DOCUMENT_ID, DMS_FILES_OUTER.FILE_ID, DMS_FILES_OUTER.FOLDER_ID, DMS_FILES_OUTER.DOCUMENT_CLASS, "
					+ " DMS_FILES_OUTER.DEPT_ID, DMS_FILES_OUTER.USER_ID, DMS_FILES_OUTER.NO_PAGES ,  " 
					+ "	DMS_FILES_OUTER.CREATED_DATE AS CREATE_DATE , DMS_FILES_OUTER.MODIFIED_DATE , DMS_FILES_OUTER.DOCUMENT_NAME , "

					+" DEPARTMENTS.DEPT_CODE , DEPARTMENTS.DEPT_AR_NAME, DEPARTMENTS.DEPT_EN_NAME,  "
					+" USERS.UserArname, USERS.UserEnName,  "
					+" CLASSIFICTIONS.CLASS_AR_NAME, CLASSIFICTIONS.CLASS_EN_NAME, CLASSIFICTIONS.CLASSIFICATION_ID, CLASSIFICTIONS.SYMPOLIC_NAME,"
					+ " CLASSIFICTIONS.CLASS_CODE ,   " 
					+" CLASS_DEPT.SAVE_PERIOD, " 
//					+" STORAGE_CENTER_TYPE.TYPE_AR, STORAGE_CENTER_TYPE.TYPE_EN,"
					+ " DMS_DESTROY_STATUS.DESTROY_STATUS_ID , DMS_DESTROY_STATUS.DESTROY_STATUS_NAME_AR, DMS_DESTROY_STATUS.DESTROY_STATUS_NAME_EN, "
					+" FOLDER.SERIAL FOLDER_NO, BOX.SERIAL BOX_NO "
					+ " FROM "   
					+" dbo.DMS_FILES AS DMS_FILES_OUTER"
					+ " INNER JOIN dbo.DMS_DESTRUCTION_STATMENT ON DMS_DESTRUCTION_STATMENT.DESTRUCTION_STATMENT_ID =  DMS_FILES_OUTER.DESTRUCTION_STATMENT_ID"
					+" INNER JOIN dbo.CLASSIFICTIONS on  CLASSIFICTIONS.SYMPOLIC_NAME = DMS_FILES_OUTER.DOCUMENT_CLASS "
//					+" INNER JOIN dbo.STORAGE_CENTER_TYPE on STORAGE_CENTER_TYPE.STORAGE_CENTER_TYPE_ID = CLASSIFICTIONS.SAVE_TYPE "
					
					+" INNER JOIN dbo.CLASS_DEPT on CLASS_DEPT.CLASSIFICATION_ID = CLASSIFICTIONS.CLASSIFICATION_ID " 
//					+" and CLASS_DEPT.DEPT_ID = DMS_FILES_OUTER.DEPT_ID "
					+" INNER JOIN dbo.DEPARTMENTS on DEPARTMENTS.DEPT_ID = CLASS_DEPT.DEPT_ID "
					
					+" INNER JOIN dbo.USERS on USERS.USER_ID = DMS_FILES_OUTER.USER_ID "
					
					+" LEFT JOIN dbo.FOLDER ON FOLDER.FOLDER_ID = DMS_FILES_OUTER.FOLDER_ID"
					+" LEFT JOIN dbo.BOX on BOX.BOX_ID = FOLDER.BOX_ID"
					
					+" LEFT JOIN dbo.DMS_DESTROY_STATUS on  DMS_DESTROY_STATUS.DESTROY_STATUS_ID = DMS_FILES_OUTER.DESTROY_STATUS_ID "
					+" WHERE  "
					+ " DMS_FILES_OUTER.DESTRUCTION_STATMENT_ID = ?"
					+ " AND "
					+ " DEPARTMENTS.IS_ARCHIVE_CENTER = 1" 
					+ " ORDER BY DEPARTMENTS.DEPT_ID ";
			stmt = con.prepareStatement(SQL);
			stmt.setInt(1,statmentId);
			rs = stmt.executeQuery();
			List<DmsFilesReportBean> dmsFiles = new ArrayList<DmsFilesReportBean>();
			while(rs.next()){
				DmsFilesReportBean file = new DmsFilesReportBean();
				
				file.setFileId(rs.getInt("FILE_ID"));
				file.setCreateDate(rs.getTimestamp("CREATE_DATE"));
				file.setModifiedDate(rs.getTimestamp("MODIFIED_DATE"));
				file.setSavePeriod(rs.getInt("SAVE_PERIOD"));
				file.setFolerNo(rs.getInt("FOLDER_NO"));
				file.setBoxNo(rs.getInt("BOX_NO"));
				file.setDocumentId(rs.getString("DOCUMENT_ID"));
				file.setDepartmentCode(rs.getString("DEPT_CODE"));
				if (Locale.ENGLISH.equals(locale)) {
					file.setDepartmentName(rs.getString("DEPT_EN_NAME"));
				}else
					file.setDepartmentName(rs.getString("DEPT_AR_NAME"));

				file.setClassificationSymbolicName(rs.getString("SYMPOLIC_NAME"));
				
				if (Locale.ENGLISH.equals(locale)) {
					file.setClassificationName(rs.getString("CLASS_EN_NAME"));
				}else
					file.setClassificationName(rs.getString("CLASS_AR_NAME"));
				
				file.setClassificationCode(rs.getString("CLASS_CODE"));
//				HijrahDate hijrahDate1 = HijrahChronology.INSTANCE.date(file.getCreateDate().toLocalDateTime());
				LocalDate muslimDate = DateUtil.toMuslim(file.getCreateDate().toLocalDateTime());
				file.setCreateYearHijri(muslimDate.getYear()+"");
				file.setDocumentTitle(rs.getString("DOCUMENT_NAME"));
				file.setNoPages(rs.getInt("NO_PAGES"));
				file.setTempSavePeriodAllDeptSum(rs.getInt("temp_save_period_sum"));
				
				// use create date to calculate destruction process
				if(DBConfigManager.useDestructionCreateDate()){
					file.setFileYearHijri(file.getCreateYearHijri());
				}else{
					// get custom property Date from audit property table
					int customHijrYear = getCustomPopertyDateHijriYear(rs.getInt("FILE_ID") ,DBConfigManager.getDestructionCustomProperty(), true);				
					file.setFileYearHijri(customHijrYear+"");										
				}				
//				file.print();
				dmsFiles.add(file);
				
			}
			
			return dmsFiles;
		} catch (SQLException e) {
			throw new DatabaseException("Error fetchFilesDestroyStatmentData", e);
		} 
	}
	public List<DmsFilesReportBean> fetchArchiveCenterTransferFilesData(String fileIds, Locale locale) throws DatabaseException{
		
		
		try{
			
			String SQL = " SELECT  "  
					+" DMS_FILES.DOCUMENT_ID, DMS_FILES.FILE_ID, DMS_FILES.FOLDER_ID, DMS_FILES.DOCUMENT_CLASS, "
					+ "DMS_FILES.DEPT_ID, DMS_FILES.USER_ID, DMS_FILES.NO_PAGES ,  " 
					+ "	DMS_FILES.CREATED_DATE AS CREATE_DATE , DMS_FILES.MODIFIED_DATE , DMS_FILES.DOCUMENT_NAME , "

					+" DEPARTMENTS.DEPT_CODE , DEPARTMENTS.DEPT_AR_NAME, DEPARTMENTS.DEPT_EN_NAME,  "
					+" USERS.UserArname, USERS.UserEnName,  "
					+" CLASSIFICTIONS.CLASS_AR_NAME, CLASSIFICTIONS.CLASS_EN_NAME, CLASSIFICTIONS.CLASSIFICATION_ID, CLASSIFICTIONS.SYMPOLIC_NAME,"
					+ " CLASSIFICTIONS.CLASS_CODE ,   " 
					+" CLASS_DEPT.SAVE_PERIOD, " 
//					+" STORAGE_CENTER_TYPE.TYPE_AR, STORAGE_CENTER_TYPE.TYPE_EN,"
					+ " DMS_TRANSFER_STATUS.TRANSFER_STATUS_ID , DMS_TRANSFER_STATUS.TRANSFER_STATUS_NAME_AR, DMS_TRANSFER_STATUS.TRANSFER_STATUS_NAME_EN, "
					+" FOLDER.SERIAL FOLDER_NO, BOX.SERIAL BOX_NO"
					+ " FROM "   
					+" dbo.DMS_FILES AS DMS_FILES"
					+" INNER JOIN dbo.CLASSIFICTIONS on  CLASSIFICTIONS.SYMPOLIC_NAME = DMS_FILES.DOCUMENT_CLASS "
//					+" INNER JOIN dbo.STORAGE_CENTER_TYPE on STORAGE_CENTER_TYPE.STORAGE_CENTER_TYPE_ID = CLASSIFICTIONS.SAVE_TYPE "
					+" INNER JOIN dbo.CLASS_DEPT on CLASS_DEPT.CLASSIFICATION_ID = CLASSIFICTIONS.CLASSIFICATION_ID " 
					+" and CLASS_DEPT.DEPT_ID = DMS_FILES.DEPT_ID "
					+" INNER JOIN dbo.DEPARTMENTS on DEPARTMENTS.DEPT_ID = CLASS_DEPT.DEPT_ID "
					+" INNER JOIN dbo.USERS on USERS.USER_ID = DMS_FILES.USER_ID "
					
					+" LEFT JOIN dbo.FOLDER ON FOLDER.FOLDER_ID = DMS_FILES.FOLDER_ID"
					+" LEFT JOIN dbo.BOX on BOX.BOX_ID = FOLDER.BOX_ID"
					
					+" LEFT JOIN dbo.DMS_TRANSFER_STATUS on  DMS_TRANSFER_STATUS.TRANSFER_STATUS_ID = DMS_FILES.TRANSFER_STATUS_ID "
					+" WHERE  "
//					+" STORAGE_CENTER_TYPE.STORAGE_CENTER_TYPE_ID = 1 "
//					+ " AND "
					+ " DMS_FILES.FILE_ID IN ("+fileIds+")"
					+ " ORDER BY DEPARTMENTS.DEPT_ID ";
			stmt = con.prepareStatement(SQL);
			rs = stmt.executeQuery();
			List<DmsFilesReportBean> dmsFiles = new ArrayList<DmsFilesReportBean>();
			while(rs.next()){
				DmsFilesReportBean file = new DmsFilesReportBean();
				
				file.setFileId(rs.getInt("FILE_ID"));
				file.setCreateDate(rs.getTimestamp("CREATE_DATE"));
				file.setSavePeriod(rs.getInt("SAVE_PERIOD"));
				file.setFolerNo(rs.getInt("FOLDER_NO"));
				file.setBoxNo(rs.getInt("BOX_NO"));
				file.setDocumentId(rs.getString("DOCUMENT_ID"));
				file.setDepartmentCode(rs.getString("DEPT_CODE"));
				if (Locale.ENGLISH.equals(locale)) {
					file.setDepartmentName(rs.getString("DEPT_EN_NAME"));
				}else
					file.setDepartmentName(rs.getString("DEPT_AR_NAME"));
				file.setClassificationSymbolicName(rs.getString("SYMPOLIC_NAME"));
				if (Locale.ENGLISH.equals(locale)) {
					file.setClassificationName(rs.getString("CLASS_EN_NAME"));
				}else
					file.setClassificationName(rs.getString("CLASS_AR_NAME"));
				file.setClassificationCode(rs.getString("CLASS_CODE"));
//				HijrahDate hijrahDate1 = HijrahChronology.INSTANCE.date(file.getCreateDate().toLocalDateTime());
				LocalDate muslimDate = DateUtil.toMuslim(file.getCreateDate().toLocalDateTime());
				file.setCreateYearHijri(muslimDate.getYear()+"");
				file.setDocumentTitle(rs.getString("DOCUMENT_NAME"));
				file.setNoPages(rs.getInt("NO_PAGES"));
				file.setSavePeriod(rs.getInt("SAVE_PERIOD"));
				
				// use create date to calculate destruction process
				if(DBConfigManager.useDestructionCreateDate()){
					file.setFileYearHijri(file.getCreateYearHijri());
				}else{
					// get custom property Date from audit property table
//					int customHijrYear = getCustomPopertyDateHijriYear(rs.getInt("DMS_AUDIT_ID") ,ConfigManager.getTransferCustomProperty(), false);
					int customHijrYear = getCustomPopertyDateHijriYear(rs.getInt("FILE_ID") ,DBConfigManager.getTransferCustomProperty(), false);				

					file.setFileYearHijri(customHijrYear+"");					
				}
		
//				file.print();
				dmsFiles.add(file);
				
			}
			
			return dmsFiles;
		} catch (SQLException e) {
			throw new DatabaseException("Error fetchArchiveCenterTransferFilesData", e);
		} 
	}
	
	public List<DmsFilesReportBean> fetchNationalCenterTransferFilesData(String fileIds, Locale locale) throws DatabaseException{
		
		
		try{
			String SQL = " SELECT  "
					+ "	( select sum(CLASS_DEPT.SAVE_PERIOD)  as PERMANAT_SAVE_PERIOD_COUNT  "
					+ "		from dbo.CLASS_DEPT "
					+ "		INNER JOIN dbo.CLASSIFICTIONS on  CLASSIFICTIONS.CLASSIFICATION_ID = CLASS_DEPT.CLASSIFICATION_ID"
					+ "		INNER JOIN dbo.DMS_FILES on DMS_FILES.DOCUMENT_CLASS = CLASSIFICTIONS.SYMPOLIC_NAME"
					+ "		where DMS_FILES_OUTER.FILE_ID = DMS_FILES.FILE_ID	"
					+ "		group by  DMS_FILES.FILE_ID ) AS permanent_save_period_sum , "      
					+" DMS_FILES_OUTER.DOCUMENT_ID, DMS_FILES_OUTER.FILE_ID, DMS_FILES_OUTER.FOLDER_ID, DMS_FILES_OUTER.DOCUMENT_CLASS, "
					+ "DMS_FILES_OUTER.DEPT_ID, DMS_FILES_OUTER.USER_ID, DMS_FILES_OUTER.NO_PAGES ,  " 
					+ "	DMS_FILES_OUTER.CREATED_DATE AS CREATE_DATE , DMS_FILES_OUTER.MODIFIED_DATE , DMS_FILES_OUTER.DOCUMENT_NAME , "

					+" DEPARTMENTS.DEPT_CODE , DEPARTMENTS.DEPT_AR_NAME, DEPARTMENTS.DEPT_EN_NAME,  "
					+" USERS.UserArname, USERS.UserEnName,  "
					+" CLASSIFICTIONS.CLASS_AR_NAME, CLASSIFICTIONS.CLASS_EN_NAME, CLASSIFICTIONS.CLASSIFICATION_ID, CLASSIFICTIONS.SYMPOLIC_NAME,"
					+ " CLASSIFICTIONS.CLASS_CODE ,   " 
					+" CLASS_DEPT.SAVE_PERIOD, " 
//					+" STORAGE_CENTER_TYPE.TYPE_AR, STORAGE_CENTER_TYPE.TYPE_EN,"
					+ " DMS_TRANSFER_STATUS.TRANSFER_STATUS_ID , DMS_TRANSFER_STATUS.TRANSFER_STATUS_NAME_AR, DMS_TRANSFER_STATUS.TRANSFER_STATUS_NAME_EN, "
					+" FOLDER.SERIAL FOLDER_NO, BOX.SERIAL BOX_NO"
					+ " FROM "   
					+" dbo.DMS_FILES AS DMS_FILES_OUTER"
					+" INNER JOIN dbo.CLASSIFICTIONS on  CLASSIFICTIONS.SYMPOLIC_NAME = DMS_FILES_OUTER.DOCUMENT_CLASS "
//					+" INNER JOIN dbo.STORAGE_CENTER_TYPE on STORAGE_CENTER_TYPE.STORAGE_CENTER_TYPE_ID = CLASSIFICTIONS.SAVE_TYPE "
					+" INNER JOIN dbo.CLASS_DEPT on CLASS_DEPT.CLASSIFICATION_ID = CLASSIFICTIONS.CLASSIFICATION_ID " 
					+" and CLASS_DEPT.DEPT_ID = DMS_FILES_OUTER.DEPT_ID "
					+" INNER JOIN dbo.DEPARTMENTS on DEPARTMENTS.DEPT_ID = CLASS_DEPT.DEPT_ID "
					+" INNER JOIN dbo.USERS on USERS.USER_ID = DMS_FILES_OUTER.USER_ID "
					
					+" LEFT JOIN dbo.FOLDER ON FOLDER.FOLDER_ID = DMS_FILES_OUTER.FOLDER_ID"
					+" LEFT JOIN dbo.BOX on BOX.BOX_ID = FOLDER.BOX_ID"
					
					+" LEFT JOIN dbo.DMS_TRANSFER_STATUS on  DMS_TRANSFER_STATUS.TRANSFER_STATUS_ID = DMS_FILES_OUTER.TRANSFER_STATUS_ID "
					+" WHERE  "
//					+" STORAGE_CENTER_TYPE.STORAGE_CENTER_TYPE_ID = 1 "
					+ " DMS_FILES_OUTER.FILE_ID IN ("+fileIds+")"
					+ " ORDER BY DEPARTMENTS.DEPT_ID ";
			stmt = con.prepareStatement(SQL);
			rs = stmt.executeQuery();
			List<DmsFilesReportBean> dmsFiles = new ArrayList<DmsFilesReportBean>();
			while(rs.next()){
				DmsFilesReportBean file = new DmsFilesReportBean();
				
				file.setFileId(rs.getInt("FILE_ID"));
				file.setCreateDate(rs.getTimestamp("CREATE_DATE"));
				file.setSavePeriod(rs.getInt("SAVE_PERIOD"));
				file.setFolerNo(rs.getInt("FOLDER_NO"));
				file.setBoxNo(rs.getInt("BOX_NO"));
				file.setDocumentId(rs.getString("DOCUMENT_ID"));
				file.setDepartmentCode(rs.getString("DEPT_CODE"));
				if (Locale.ENGLISH.equals(locale)) {
					file.setDepartmentName(rs.getString("DEPT_EN_NAME"));
				}else
					file.setDepartmentName(rs.getString("DEPT_AR_NAME"));
				file.setClassificationSymbolicName(rs.getString("SYMPOLIC_NAME"));
				if (Locale.ENGLISH.equals(locale)) {
					file.setClassificationName(rs.getString("CLASS_EN_NAME"));
				}else
					file.setClassificationName(rs.getString("CLASS_AR_NAME"));
				file.setClassificationCode(rs.getString("CLASS_CODE"));
//				HijrahDate hijrahDate1 = HijrahChronology.INSTANCE.date(file.getCreateDate().toLocalDateTime());
				LocalDate muslimDate = DateUtil.toMuslim(file.getCreateDate().toLocalDateTime());
				file.setCreateYearHijri(muslimDate.getYear()+"");
				file.setDocumentTitle(rs.getString("DOCUMENT_NAME"));
				file.setNoPages(rs.getInt("NO_PAGES"));
				file.setPermanentSavePeriodAllDeptSum(rs.getInt("permanent_save_period_sum"));
				
				// use create date to calculate destruction process
				if(DBConfigManager.useDestructionCreateDate()){
					file.setFileYearHijri(file.getCreateYearHijri());
				}else{
					// get custom property Date from audit property table
//					int customHijrYear = getCustomPopertyDateHijriYear(rs.getInt("DMS_AUDIT_ID") ,ConfigManager.getTransferCustomProperty(), false);				
					int customHijrYear = getCustomPopertyDateHijriYear(rs.getInt("FILE_ID") ,DBConfigManager.getTransferCustomProperty(), false);				

					file.setFileYearHijri(customHijrYear+"");					
				}
				
//				file.print();
				dmsFiles.add(file);
				
			}
			
			return dmsFiles;
		} catch (SQLException e) {
			throw new DatabaseException("Error fetchNationalCenterTransferFilesData", e);
		}
	}
	
	
	public List<DmsFilesReportBean> fetchArchiveCenterTransferdFilesData(Locale locale) throws DatabaseException{
		
		
		try{
			
			String SQL = " SELECT  "  
					+" DMS_FILES.DOCUMENT_ID, DMS_FILES.FILE_ID, DMS_FILES.FOLDER_ID, DMS_FILES.DOCUMENT_CLASS, "
					+ "DMS_FILES.DEPT_ID, DMS_FILES.USER_ID, DMS_FILES.NO_PAGES ,  " 
					+ "	DMS_FILES.CREATED_DATE AS CREATE_DATE , DMS_FILES.MODIFIED_DATE , DMS_FILES.DOCUMENT_NAME , "
					+" DEPARTMENTS.DEPT_CODE , DEPARTMENTS.DEPT_AR_NAME, DEPARTMENTS.DEPT_EN_NAME,  "
					+" USERS.UserArname, USERS.UserEnName,  "
					+" CLASSIFICTIONS.CLASS_AR_NAME, CLASSIFICTIONS.CLASS_EN_NAME, CLASSIFICTIONS.CLASSIFICATION_ID, CLASSIFICTIONS.SYMPOLIC_NAME,"
					+ " CLASSIFICTIONS.CLASS_CODE ,   " 
					+" CLASS_DEPT.SAVE_PERIOD, " 
//					+" STORAGE_CENTER_TYPE.TYPE_AR, STORAGE_CENTER_TYPE.TYPE_EN,"
					+ " DMS_TRANSFER_STATUS.TRANSFER_STATUS_ID , DMS_TRANSFER_STATUS.TRANSFER_STATUS_NAME_AR, DMS_TRANSFER_STATUS.TRANSFER_STATUS_NAME_EN, "
					+" FOLDER.SERIAL FOLDER_NO, BOX.SERIAL BOX_NO"
					+ " FROM "   
					+" dbo.DMS_FILES AS DMS_FILES"
					+" INNER JOIN dbo.CLASSIFICTIONS on  CLASSIFICTIONS.SYMPOLIC_NAME = DMS_FILES.DOCUMENT_CLASS "
//					+" INNER JOIN dbo.STORAGE_CENTER_TYPE on STORAGE_CENTER_TYPE.STORAGE_CENTER_TYPE_ID = CLASSIFICTIONS.SAVE_TYPE "
					+" INNER JOIN dbo.CLASS_DEPT on CLASS_DEPT.CLASSIFICATION_ID = CLASSIFICTIONS.CLASSIFICATION_ID " 
					+" and CLASS_DEPT.DEPT_ID = DMS_FILES.DEPT_ID "
					+" INNER JOIN dbo.DEPARTMENTS on DEPARTMENTS.DEPT_ID = CLASS_DEPT.DEPT_ID "
					+" INNER JOIN dbo.USERS on USERS.USER_ID = DMS_FILES.USER_ID "
					
					+" LEFT JOIN dbo.FOLDER ON FOLDER.FOLDER_ID = DMS_FILES.FOLDER_ID"
					+" LEFT JOIN dbo.BOX on BOX.BOX_ID = FOLDER.BOX_ID"
					
					+" LEFT JOIN dbo.DMS_TRANSFER_STATUS on  DMS_TRANSFER_STATUS.TRANSFER_STATUS_ID = DMS_FILES.TRANSFER_STATUS_ID "
					+" WHERE  "
					+ " DMS_FILES.TRANSFER_STATUS_ID = 2"
					+ " ORDER BY DEPARTMENTS.DEPT_ID ";
			stmt = con.prepareStatement(SQL);
			rs = stmt.executeQuery();
			List<DmsFilesReportBean> dmsFiles = new ArrayList<DmsFilesReportBean>();
			while(rs.next()){
				DmsFilesReportBean file = new DmsFilesReportBean();
				
				file.setFileId(rs.getInt("FILE_ID"));
				file.setCreateDate(rs.getTimestamp("CREATE_DATE"));
				file.setSavePeriod(rs.getInt("SAVE_PERIOD"));
				file.setFolerNo(rs.getInt("FOLDER_NO"));
				file.setBoxNo(rs.getInt("BOX_NO"));
				file.setDocumentId(rs.getString("DOCUMENT_ID"));
				file.setDepartmentCode(rs.getString("DEPT_CODE"));
				if (Locale.ENGLISH.equals(locale)) {
					file.setDepartmentName(rs.getString("DEPT_EN_NAME"));
				}else
					file.setDepartmentName(rs.getString("DEPT_AR_NAME"));
				file.setClassificationSymbolicName(rs.getString("SYMPOLIC_NAME"));
				if (Locale.ENGLISH.equals(locale)) {
					file.setClassificationName(rs.getString("CLASS_EN_NAME"));
				}else
					file.setClassificationName(rs.getString("CLASS_AR_NAME"));
				file.setClassificationCode(rs.getString("CLASS_CODE"));
//				HijrahDate hijrahDate1 = HijrahChronology.INSTANCE.date(file.getCreateDate().toLocalDateTime());
				LocalDate muslimDate = DateUtil.toMuslim(file.getCreateDate().toLocalDateTime());
				file.setCreateYearHijri(muslimDate.getYear()+"");
				file.setDocumentTitle(rs.getString("DOCUMENT_NAME"));
				file.setNoPages(rs.getInt("NO_PAGES"));
				file.setSavePeriod(rs.getInt("SAVE_PERIOD"));
				
				// use create date to calculate destruction process
				if(DBConfigManager.useDestructionCreateDate()){
					file.setFileYearHijri(file.getCreateYearHijri());
				}else{
					// get custom property Date from audit property table
//					int customHijrYear = getCustomPopertyDateHijriYear(rs.getInt("DMS_AUDIT_ID") ,ConfigManager.getTransferCustomProperty(), false);				
					int customHijrYear = getCustomPopertyDateHijriYear(rs.getInt("FILE_ID") ,DBConfigManager.getTransferCustomProperty(), false);				

					file.setFileYearHijri(customHijrYear+"");					
				}
			
				
				
//				file.print();
				dmsFiles.add(file);
				
			}
			
			return dmsFiles;
		} catch (SQLException e) {
			throw new DatabaseException("Error fetchArchiveCenterTransferdFilesData", e);
		}
	}
	
	
	public List<DmsFilesReportBean> fetchNationalCenterTransferdFilesData(Locale locale) throws DatabaseException{
		
		
		try{
			String SQL = " SELECT  "
					+ "	( select sum(CLASS_DEPT.SAVE_PERIOD)  as PERMANAT_SAVE_PERIOD_COUNT  "
					+ "		from dbo.CLASS_DEPT "
					+ "		INNER JOIN dbo.CLASSIFICTIONS on  CLASSIFICTIONS.CLASSIFICATION_ID = CLASS_DEPT.CLASSIFICATION_ID"
					+ "		INNER JOIN dbo.DMS_FILES on DMS_FILES.DOCUMENT_CLASS = CLASSIFICTIONS.SYMPOLIC_NAME"
					+ "		where DMS_FILES_OUTER.FILE_ID = DMS_FILES.FILE_ID	"
					+ "		group by  DMS_FILES.FILE_ID ) AS permanent_save_period_sum , "      
					+" DMS_FILES_OUTER.DOCUMENT_ID, DMS_FILES_OUTER.FILE_ID, DMS_FILES_OUTER.FOLDER_ID, DMS_FILES_OUTER.DOCUMENT_CLASS, "
					+ "DMS_FILES_OUTER.DEPT_ID, DMS_FILES_OUTER.USER_ID, DMS_FILES_OUTER.NO_PAGES ,  "
					+ "	DMS_FILES_OUTER.CREATED_DATE AS CREATE_DATE , DMS_FILES_OUTER.MODIFIED_DATE , DMS_FILES_OUTER.DOCUMENT_NAME , "

					+" DEPARTMENTS.DEPT_CODE , DEPARTMENTS.DEPT_AR_NAME, DEPARTMENTS.DEPT_EN_NAME,  "
					+" USERS.UserArname, USERS.UserEnName,  "
					+" CLASSIFICTIONS.CLASS_AR_NAME, CLASSIFICTIONS.CLASS_EN_NAME, CLASSIFICTIONS.CLASSIFICATION_ID, CLASSIFICTIONS.SYMPOLIC_NAME,"
					+ " CLASSIFICTIONS.CLASS_CODE ,   " 
					+" CLASS_DEPT.SAVE_PERIOD, " 
//					+" STORAGE_CENTER_TYPE.TYPE_AR, STORAGE_CENTER_TYPE.TYPE_EN,"
					+ " DMS_TRANSFER_STATUS.TRANSFER_STATUS_ID , DMS_TRANSFER_STATUS.TRANSFER_STATUS_NAME_AR, DMS_TRANSFER_STATUS.TRANSFER_STATUS_NAME_EN, "
					+" FOLDER.SERIAL FOLDER_NO, BOX.SERIAL BOX_NO"
					+ " FROM "   
					+" dbo.DMS_FILES AS DMS_FILES_OUTER"
					+" INNER JOIN dbo.CLASSIFICTIONS on  CLASSIFICTIONS.SYMPOLIC_NAME = DMS_FILES_OUTER.DOCUMENT_CLASS "
//					+" INNER JOIN dbo.STORAGE_CENTER_TYPE on STORAGE_CENTER_TYPE.STORAGE_CENTER_TYPE_ID = CLASSIFICTIONS.SAVE_TYPE "
					+" INNER JOIN dbo.CLASS_DEPT on CLASS_DEPT.CLASSIFICATION_ID = CLASSIFICTIONS.CLASSIFICATION_ID " 
					+" and CLASS_DEPT.DEPT_ID = DMS_FILES_OUTER.DEPT_ID "
					+" INNER JOIN dbo.DEPARTMENTS on DEPARTMENTS.DEPT_ID = CLASS_DEPT.DEPT_ID "
					+" INNER JOIN dbo.USERS on USERS.USER_ID = DMS_FILES_OUTER.USER_ID "
					
					+" LEFT JOIN dbo.FOLDER ON FOLDER.FOLDER_ID = DMS_FILES_OUTER.FOLDER_ID"
					+" LEFT JOIN dbo.BOX on BOX.BOX_ID = FOLDER.BOX_ID"
					
					+" LEFT JOIN dbo.DMS_TRANSFER_STATUS on  DMS_TRANSFER_STATUS.TRANSFER_STATUS_ID = DMS_FILES_OUTER.TRANSFER_STATUS_ID "
					+" WHERE  "
					+ " DMS_FILES_OUTER.TRANSFER_STATUS_ID = 4"
					+ " ORDER BY DEPARTMENTS.DEPT_ID ";
			stmt = con.prepareStatement(SQL);
			rs = stmt.executeQuery();
			List<DmsFilesReportBean> dmsFiles = new ArrayList<DmsFilesReportBean>();
			while(rs.next()){
				DmsFilesReportBean file = new DmsFilesReportBean();
				
				file.setFileId(rs.getInt("FILE_ID"));
				file.setCreateDate(rs.getTimestamp("CREATE_DATE"));
				file.setSavePeriod(rs.getInt("SAVE_PERIOD"));
				file.setFolerNo(rs.getInt("FOLDER_NO"));
				file.setBoxNo(rs.getInt("BOX_NO"));
				file.setDocumentId(rs.getString("DOCUMENT_ID"));
				file.setDepartmentCode(rs.getString("DEPT_CODE"));
				if (Locale.ENGLISH.equals(locale)) {
					file.setDepartmentName(rs.getString("DEPT_EN_NAME"));
				}else
					file.setDepartmentName(rs.getString("DEPT_AR_NAME"));
				file.setClassificationSymbolicName(rs.getString("SYMPOLIC_NAME"));
				if (Locale.ENGLISH.equals(locale)) {
					file.setClassificationName(rs.getString("CLASS_EN_NAME"));
				}else
					file.setClassificationName(rs.getString("CLASS_AR_NAME"));
				file.setClassificationCode(rs.getString("CLASS_CODE"));
//				HijrahDate hijrahDate1 = HijrahChronology.INSTANCE.date(file.getCreateDate().toLocalDateTime());
				LocalDate muslimDate = DateUtil.toMuslim(file.getCreateDate().toLocalDateTime());
				file.setCreateYearHijri(muslimDate.getYear()+"");
				file.setDocumentTitle(rs.getString("DOCUMENT_NAME"));
				file.setNoPages(rs.getInt("NO_PAGES"));
				file.setPermanentSavePeriodAllDeptSum(rs.getInt("permanent_save_period_sum"));
				
				// use create date to calculate destruction process
				if(DBConfigManager.useDestructionCreateDate()){
					file.setFileYearHijri(file.getCreateYearHijri());
				}else{
					// get custom property Date from audit property table
//					int customHijrYear = getCustomPopertyDateHijriYear(rs.getInt("DMS_AUDIT_ID") ,ConfigManager.getTransferCustomProperty(),false);				
					int customHijrYear = getCustomPopertyDateHijriYear(rs.getInt("FILE_ID") ,DBConfigManager.getTransferCustomProperty(), false);				

					file.setFileYearHijri(customHijrYear+"");										
				}
			
				
				
//				file.print();
				dmsFiles.add(file);
				
			}
			
			return dmsFiles;
		} catch (SQLException e) {
			throw new DatabaseException("Error fetchNationalCenterTransferFilesData", e);
		} 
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
	private int getCustomPopertyDateHijriYear(int fileId, String propertyName, boolean isDestruction) throws DatabaseException{
		if(isDestruction){
			if(DBConfigManager.getDestructionCustomProperty() == null || DBConfigManager.getDestructionCustomProperty().equalsIgnoreCase("")){
				return 0;
			}
		}else{ 
			if(DBConfigManager.getTransferCustomProperty() == null || DBConfigManager.getTransferCustomProperty().equalsIgnoreCase("")){
				return 0;
			}
	}
		
		PreparedStatement stmt2 = null;
		ResultSet rs2 =null;
		try{
			String SQL = " SELECT DMS_PROPERTIES_AUDIT.PROPERTY_NAME ,  DMS_PROPERTIES_AUDIT.PROPERTY_VALUE  "
					+ "	FROM      "
					+ "	dbo.DMS_PROPERTIES_AUDIT   "
					+ "	WHERE    "
					+ "	DMS_PROPERTIES_AUDIT.DMS_AUDIT_ID = ( select max(DMS_AUDIT.DMS_AUDIT_ID) as DMS_AUDIT_ID   "
					+ "	from dbo.DMS_AUDIT   "
					+ "	INNER JOIN dbo.DMS_PROPERTIES_AUDIT on DMS_AUDIT.DMS_AUDIT_ID = DMS_PROPERTIES_AUDIT.DMS_AUDIT_ID  "
					+ "	where file_id = ? )  "
					+ "	AND  "
					+ "	DMS_PROPERTIES_AUDIT.PROPERTY_NAME = ?  " ;
					
			stmt2 = con.prepareStatement(SQL);
			stmt2.setInt(1, fileId);
			stmt2.setString(2, propertyName );
			rs2 = stmt2.executeQuery();
			
			if(rs2.next()){
				String datePropValu = rs2.getString("PROPERTY_VALUE");
				if( datePropValu !=null && !datePropValu.equalsIgnoreCase("") && !datePropValu.equalsIgnoreCase("null") ){
					int customYearHijri = DateUtil.toMuslim(java.sql.Date.valueOf(datePropValu.substring(0, 10)).toLocalDate()).getYear();
					return customYearHijri;
				}else{
					return 0;
				}
				
			}
			
			return 0;
			
		} catch (SQLException e) {
			throw new DatabaseException("Error getCustomTransferFieldDateHijriYear", e);
		} finally {
	    	try {
				if (rs2 != null) {
					rs2.close();
				}

				if (stmt2 != null) {
					stmt2.close();
				}
				
			} catch (SQLException unexpected) {
				throw new DatabaseException("Error fetchFilesDestroyStatmentData", unexpected);
			}
	    }
				
	}
	
	
	public DmsStatementReportBean fetchArchiveStatmentData(int statmentId , Locale locale) throws DatabaseException {
		
		
		try{
			String SQL = "SELECT ARCHIVE_CENTER_STATMENT_ID, ARCHIVE_CENTER_STATMENT_NUMBER, ARCHIVE_CENTER_STATMENT_DATE, CREATE_DATE"
						+" ,USERS.UserArname ADDED_USER_AR_NAME , USERS.UserEnName ADDED_USER_EN_NAME"
						+" 	FROM"
						+" 	dbo.DMS_TRANSFER_ARCHIVE_CENTER_STATMENT DMS_DEST_STAT"
						+" 	INNER JOIN dbo.USERS USERS ON  USERS.USER_ID = DMS_DEST_STAT.USER_ID"
						+ " WHERE ARCHIVE_CENTER_STATMENT_ID = ?";


			stmt = con.prepareStatement(SQL);
			stmt.setInt(1, statmentId);
			rs = stmt.executeQuery();
			DmsStatementReportBean destructionStatement = new DmsStatementReportBean();
			if(rs.next()){
				destructionStatement.setStatmentId(rs.getInt("ARCHIVE_CENTER_STATMENT_ID"));
				destructionStatement.setStatmentNumber(rs.getString("ARCHIVE_CENTER_STATMENT_NUMBER"));
				
				destructionStatement.setCreateDate(rs.getTimestamp("CREATE_DATE"));
				LocalDate muslimCreateDate = DateUtil.toMuslim(destructionStatement.getCreateDate().toLocalDateTime());
				destructionStatement.setCreateDateStr(muslimCreateDate+"");
				
				destructionStatement.setStatmentDate(rs.getTimestamp("ARCHIVE_CENTER_STATMENT_DATE"));
				LocalDate muslimDestructionStatmentDate = DateUtil.toMuslim(destructionStatement.getCreateDate().toLocalDateTime());
				destructionStatement.setStatmentDateStr(muslimCreateDate+"");
	
				User user = new User();
				user.setUserArName(rs.getString("ADDED_USER_AR_NAME"));
				user.setUserEnName(rs.getString("ADDED_USER_EN_NAME"));
				destructionStatement.setAddedUser(user);
				destructionStatement.setDmsFiles(getArchiveCenterStatementFiles(statmentId ,  locale));
				
			}
			
			return destructionStatement;
		} catch (SQLException e) {
			throw new DatabaseException("Error fetchArchiveStatmentData", e);
		} 
	}
	
	
public DmsStatementReportBean fetchNationalStatmentData(int statmentId , Locale locale) throws DatabaseException {

		
		
		try{
			String SQL = "SELECT NATIONAL_CENTER_STATMENT_ID, NATIONAL_CENTER_STATMENT_NUMBER, NATIONAL_CENTER_STATMENT_DATE, CREATE_DATE"
						+" ,USERS.UserArname ADDED_USER_AR_NAME , USERS.UserEnName ADDED_USER_EN_NAME"
						+" 	FROM"
						+" 	dbo.DMS_TRANSFER_NATIONAL_CENTER_STATMENT DMS_DEST_STAT"
						+" 	INNER JOIN dbo.USERS USERS ON  USERS.USER_ID = DMS_DEST_STAT.USER_ID"
						+ " WHERE NATIONAL_CENTER_STATMENT_ID = ?";


			stmt = con.prepareStatement(SQL);
			stmt.setInt(1, statmentId);
			rs = stmt.executeQuery();
			DmsStatementReportBean destructionStatement = new DmsStatementReportBean();
			if(rs.next()){
				destructionStatement.setStatmentId(rs.getInt("NATIONAL_CENTER_STATMENT_ID"));
				destructionStatement.setStatmentNumber(rs.getString("NATIONAL_CENTER_STATMENT_NUMBER"));
				
				destructionStatement.setCreateDate(rs.getTimestamp("CREATE_DATE"));
				LocalDate muslimCreateDate = DateUtil.toMuslim(destructionStatement.getCreateDate().toLocalDateTime());
				destructionStatement.setCreateDateStr(muslimCreateDate+"");
				
				destructionStatement.setStatmentDate(rs.getTimestamp("NATIONAL_CENTER_STATMENT_DATE"));
				LocalDate muslimDestructionStatmentDate = DateUtil.toMuslim(destructionStatement.getCreateDate().toLocalDateTime());
				destructionStatement.setStatmentDateStr(muslimCreateDate+"");
	
				User user = new User();
				user.setUserArName(rs.getString("ADDED_USER_AR_NAME"));
				user.setUserEnName(rs.getString("ADDED_USER_EN_NAME"));
				destructionStatement.setAddedUser(user);
				destructionStatement.setDmsFiles(getNationalCenterTransferFiles(statmentId ,  locale));
				
			}
			
			return destructionStatement;
		} catch (SQLException e) {
			throw new DatabaseException("Error fetchNationalStatmentData", e);
		} 
	}


public List<DmsFilesReportBean> getArchiveCenterStatementFiles(int statmentId, Locale locale) throws DatabaseException{
	
	PreparedStatement stmt2 = null;
	ResultSet rs2 =null;
	try{
		
		String SQL = " SELECT  "  
				+" DMS_FILES.DOCUMENT_ID, DMS_FILES.FILE_ID, DMS_FILES.FOLDER_ID, DMS_FILES.DOCUMENT_CLASS, "
				+ "DMS_FILES.DEPT_ID, DMS_FILES.USER_ID, DMS_FILES.NO_PAGES ,  " 
				+ "	DMS_FILES.CREATED_DATE AS CREATE_DATE , DMS_FILES.MODIFIED_DATE , DMS_FILES.DOCUMENT_NAME , "

				+" DEPARTMENTS.DEPT_CODE , DEPARTMENTS.DEPT_AR_NAME, DEPARTMENTS.DEPT_EN_NAME,  "
				+" USERS.UserArname, USERS.UserEnName,  "
				+" CLASSIFICTIONS.CLASS_AR_NAME, CLASSIFICTIONS.CLASS_EN_NAME, CLASSIFICTIONS.CLASSIFICATION_ID, CLASSIFICTIONS.SYMPOLIC_NAME,"
				+ " CLASSIFICTIONS.CLASS_CODE ,   " 
				+" CLASS_DEPT.SAVE_PERIOD, " 
//				+" STORAGE_CENTER_TYPE.TYPE_AR, STORAGE_CENTER_TYPE.TYPE_EN,"
				+ " DMS_TRANSFER_STATUS.TRANSFER_STATUS_ID , DMS_TRANSFER_STATUS.TRANSFER_STATUS_NAME_AR, DMS_TRANSFER_STATUS.TRANSFER_STATUS_NAME_EN, "
				+" FOLDER.SERIAL FOLDER_NO, BOX.SERIAL BOX_NO"
				+ " FROM "   
				+" dbo.DMS_FILES AS DMS_FILES"
				+" INNER JOIN dbo.CLASSIFICTIONS on  CLASSIFICTIONS.SYMPOLIC_NAME = DMS_FILES.DOCUMENT_CLASS "
//				+" INNER JOIN dbo.STORAGE_CENTER_TYPE on STORAGE_CENTER_TYPE.STORAGE_CENTER_TYPE_ID = CLASSIFICTIONS.SAVE_TYPE "
				+" INNER JOIN dbo.CLASS_DEPT on CLASS_DEPT.CLASSIFICATION_ID = CLASSIFICTIONS.CLASSIFICATION_ID " 
				+" and CLASS_DEPT.DEPT_ID = DMS_FILES.DEPT_ID "
				+" INNER JOIN dbo.DEPARTMENTS on DEPARTMENTS.DEPT_ID = CLASS_DEPT.DEPT_ID "
				+" INNER JOIN dbo.USERS on USERS.USER_ID = DMS_FILES.USER_ID "
				
				+" LEFT JOIN dbo.FOLDER ON FOLDER.FOLDER_ID = DMS_FILES.FOLDER_ID"
				+" LEFT JOIN dbo.BOX on BOX.BOX_ID = FOLDER.BOX_ID"
				
				+" LEFT JOIN dbo.DMS_TRANSFER_STATUS on  DMS_TRANSFER_STATUS.TRANSFER_STATUS_ID = DMS_FILES.TRANSFER_STATUS_ID "
				+" WHERE  "
				+ " DMS_FILES .ARCHIVE_CENTER_STATMENT_ID  IS NOT NULL "
				+ " AND "
				+ " DMS_FILES.ARCHIVE_CENTER_STATMENT_ID = ?"
				
				+ " ORDER BY DEPARTMENTS.DEPT_ID ";
		stmt2 = con.prepareStatement(SQL);
		stmt2.setInt(1, statmentId);
		rs2 = stmt2.executeQuery();
		List<DmsFilesReportBean> dmsFiles = new ArrayList<DmsFilesReportBean>();
		while(rs2.next()){
			DmsFilesReportBean file = new DmsFilesReportBean();
			
			file.setFileId(rs2.getInt("FILE_ID"));
			file.setCreateDate(rs2.getTimestamp("CREATE_DATE"));
			file.setSavePeriod(rs2.getInt("SAVE_PERIOD"));
			file.setFolerNo(rs2.getInt("FOLDER_NO"));
			file.setBoxNo(rs2.getInt("BOX_NO"));
			file.setDocumentId(rs2.getString("DOCUMENT_ID"));
			file.setDepartmentCode(rs2.getString("DEPT_CODE"));
			if (Locale.ENGLISH.equals(locale)) {
				file.setDepartmentName(rs2.getString("DEPT_EN_NAME"));
			}else
				file.setDepartmentName(rs2.getString("DEPT_AR_NAME"));
			file.setClassificationSymbolicName(rs2.getString("SYMPOLIC_NAME"));
			if (Locale.ENGLISH.equals(locale)) {
				file.setClassificationName(rs2.getString("CLASS_EN_NAME"));
			}else
				file.setClassificationName(rs2.getString("CLASS_AR_NAME"));
			file.setClassificationCode(rs2.getString("CLASS_CODE"));
//			HijrahDate hijrahDate1 = HijrahChronology.INSTANCE.date(file.getCreateDate().toLocalDateTime());
			LocalDate muslimDate = DateUtil.toMuslim(file.getCreateDate().toLocalDateTime());
			file.setCreateYearHijri(muslimDate.getYear()+"");
			file.setDocumentTitle(rs2.getString("DOCUMENT_NAME"));
			file.setNoPages(rs2.getInt("NO_PAGES"));
			file.setSavePeriod(rs2.getInt("SAVE_PERIOD"));
			
			// use create date to calculate destruction process
			if(DBConfigManager.useDestructionCreateDate()){
				file.setFileYearHijri(file.getCreateYearHijri());
			}else{
				// get custom property Date from audit property table
//				int customHijrYear = getCustomPopertyDateHijriYear(rs2.getInt("DMS_AUDIT_ID") ,ConfigManager.getTransferCustomProperty(), false);				
				int customHijrYear = getCustomPopertyDateHijriYear(rs2.getInt("FILE_ID") ,DBConfigManager.getTransferCustomProperty(), false);				

				file.setFileYearHijri(customHijrYear+"");					
			}
	
//			file.print();
			dmsFiles.add(file);
			
		}
		
		return dmsFiles;
	} catch (SQLException e) {
		throw new DatabaseException("Error fetchArchiveCenterTransferFilesData", e);
	} finally {
    	try {
			if (rs2 != null) {
				rs2.close();
			}

			if (stmt2 != null) {
				stmt2.close();
			}
			
		} catch (SQLException unexpected) {
			throw new DatabaseException("Error fetchFilesDestroyStatmentData", unexpected);
		}
    }
}


public List<DmsFilesReportBean> getNationalCenterTransferFiles(int statmentId, Locale locale) throws DatabaseException{
	System.out.println("getNationalCenterTransferFiles : statmentId "+statmentId);
	
	
	try{
		String SQL = " SELECT  "
				+ "	( select sum(CLASS_DEPT.SAVE_PERIOD)  as PERMANAT_SAVE_PERIOD_COUNT  "
				+ "		from dbo.CLASS_DEPT "
				+ "		INNER JOIN dbo.CLASSIFICTIONS on  CLASSIFICTIONS.CLASSIFICATION_ID = CLASS_DEPT.CLASSIFICATION_ID"
				+ "		INNER JOIN dbo.DMS_FILES on DMS_FILES.DOCUMENT_CLASS = CLASSIFICTIONS.SYMPOLIC_NAME"
				+ "		where DMS_FILES_OUTER.FILE_ID = DMS_FILES.FILE_ID	"
				+ "		group by  DMS_FILES.FILE_ID ) AS permanent_save_period_sum , "      
				+" DMS_FILES_OUTER.DOCUMENT_ID, DMS_FILES_OUTER.FILE_ID, DMS_FILES_OUTER.FOLDER_ID, DMS_FILES_OUTER.DOCUMENT_CLASS, "
				+ "DMS_FILES_OUTER.DEPT_ID, DMS_FILES_OUTER.USER_ID, DMS_FILES_OUTER.NO_PAGES ,  " 
				+ "	DMS_FILES_OUTER.CREATED_DATE AS CREATE_DATE , DMS_FILES_OUTER.MODIFIED_DATE , DMS_FILES_OUTER.DOCUMENT_NAME , "

//				+" DMS_AUDIT.DATE AS CREATE_DATE,  DATEADD(year,CLASS_DEPT.SAVE_PERIOD, DMS_AUDIT.DATE) AS CREATE_DATE_ADD , DMS_AUDIT.DMS_AUDIT_ID, "
				+" DEPARTMENTS.DEPT_CODE , DEPARTMENTS.DEPT_AR_NAME, DEPARTMENTS.DEPT_EN_NAME,  "
				+" USERS.UserArname, USERS.UserEnName,  "
				+" CLASSIFICTIONS.CLASS_AR_NAME, CLASSIFICTIONS.CLASS_EN_NAME, CLASSIFICTIONS.CLASSIFICATION_ID, CLASSIFICTIONS.SYMPOLIC_NAME,"
				+ " CLASSIFICTIONS.CLASS_CODE ,   " 
				+" CLASS_DEPT.SAVE_PERIOD, " 
				+" STORAGE_CENTER_TYPE.TYPE_AR, STORAGE_CENTER_TYPE.TYPE_EN,"
				+ " DMS_TRANSFER_STATUS.TRANSFER_STATUS_ID , DMS_TRANSFER_STATUS.TRANSFER_STATUS_NAME_AR, DMS_TRANSFER_STATUS.TRANSFER_STATUS_NAME_EN, "
				+" FOLDER.SERIAL FOLDER_NO, BOX.SERIAL BOX_NO"
//				+ " DMS_PROPERTIES_AUDIT.PROPERTY_VALUE "
				+ " FROM "   
				+" dbo.DMS_FILES AS DMS_FILES_OUTER"
				+" INNER JOIN dbo.CLASSIFICTIONS on  CLASSIFICTIONS.SYMPOLIC_NAME = DMS_FILES_OUTER.DOCUMENT_CLASS "
				+" INNER JOIN dbo.STORAGE_CENTER_TYPE on STORAGE_CENTER_TYPE.STORAGE_CENTER_TYPE_ID = CLASSIFICTIONS.SAVE_TYPE "
				+" INNER JOIN dbo.CLASS_DEPT on CLASS_DEPT.CLASSIFICATION_ID = CLASSIFICTIONS.CLASSIFICATION_ID " 
				+" and CLASS_DEPT.DEPT_ID = DMS_FILES_OUTER.DEPT_ID "
//				+" INNER JOIN dbo.DMS_AUDIT on DMS_AUDIT.DOCUMENT_ID = DMS_FILES_OUTER.DOCUMENT_ID "
				+" INNER JOIN dbo.DEPARTMENTS on DEPARTMENTS.DEPT_ID = CLASS_DEPT.DEPT_ID "
				+" INNER JOIN dbo.USERS on USERS.USER_ID = DMS_FILES_OUTER.USER_ID "
				
				+" LEFT JOIN dbo.FOLDER ON FOLDER.FOLDER_ID = DMS_FILES_OUTER.FOLDER_ID"
				+" LEFT JOIN dbo.BOX on BOX.BOX_ID = FOLDER.BOX_ID"
				
				+" LEFT JOIN dbo.DMS_TRANSFER_STATUS on  DMS_TRANSFER_STATUS.TRANSFER_STATUS_ID = DMS_FILES_OUTER.TRANSFER_STATUS_ID "
//				+ " LEFT JOIN dbo.DMS_PROPERTIES_AUDIT on DMS_PROPERTIES_AUDIT.DMS_AUDIT_ID =DMS_AUDIT.DMS_AUDIT_ID "
				+" WHERE  "
				+ " DMS_FILES_OUTER.NATIONAL_CENTER_STATMENT_ID IS NOT NULL "
				+ " AND "
				+ " DMS_FILES_OUTER.NATIONAL_CENTER_STATMENT_ID = ? "
				+ " ORDER BY DEPARTMENTS.DEPT_ID ";
		stmt = con.prepareStatement(SQL);
		stmt.setInt(1, statmentId);
		rs = stmt.executeQuery();
		List<DmsFilesReportBean> dmsFiles = new ArrayList<DmsFilesReportBean>();
		while(rs.next()){
			DmsFilesReportBean file = new DmsFilesReportBean();
			
			file.setFileId(rs.getInt("FILE_ID"));
			file.setCreateDate(rs.getTimestamp("CREATE_DATE"));
			file.setSavePeriod(rs.getInt("SAVE_PERIOD"));
			file.setFolerNo(rs.getInt("FOLDER_NO"));
			file.setBoxNo(rs.getInt("BOX_NO"));
			file.setDocumentId(rs.getString("DOCUMENT_ID"));
			file.setDepartmentCode(rs.getString("DEPT_CODE"));
			if (Locale.ENGLISH.equals(locale)) {
				file.setDepartmentName(rs.getString("DEPT_EN_NAME"));
			}else
				file.setDepartmentName(rs.getString("DEPT_AR_NAME"));
			file.setClassificationSymbolicName(rs.getString("SYMPOLIC_NAME"));
			if (Locale.ENGLISH.equals(locale)) {
				file.setClassificationName(rs.getString("CLASS_EN_NAME"));
			}else
				file.setClassificationName(rs.getString("CLASS_AR_NAME"));
			file.setClassificationCode(rs.getString("CLASS_CODE"));
//			HijrahDate hijrahDate1 = HijrahChronology.INSTANCE.date(file.getCreateDate().toLocalDateTime());
			LocalDate muslimDate = DateUtil.toMuslim(file.getCreateDate().toLocalDateTime());
			file.setCreateYearHijri(muslimDate.getYear()+"");
			file.setDocumentTitle(rs.getString("DOCUMENT_NAME"));
			file.setNoPages(rs.getInt("NO_PAGES"));
			file.setPermanentSavePeriodAllDeptSum(rs.getInt("permanent_save_period_sum"));
			
			// use create date to calculate destruction process
			if(DBConfigManager.useDestructionCreateDate()){
				file.setFileYearHijri(file.getCreateYearHijri());
			}else{
				// get custom property Date from audit property table
				int customHijrYear = getCustomPopertyDateHijriYear(rs.getInt("FILE_ID") ,DBConfigManager.getDestructionCustomProperty(), false);				
//				int customHijrYear = getCustomPopertyDateHijriYear(rs.getInt("DMS_AUDIT_ID") ,ConfigManager.getTransferCustomProperty(), false);				
				file.setFileYearHijri(customHijrYear+"");					
			}
			
//			file.print();
			dmsFiles.add(file);
			
		}
		
		return dmsFiles;
	} catch (SQLException e) {
		throw new DatabaseException("Error fetchNationalCenterTransferFilesData", e);
	} 
}
public int getNextStatmentNumber() throws DatabaseException {
	
	
	try{
		String SQL = " select  count(DESTRUCTION_STATMENT_ID) + 1  AS DESTRUCTION_STATMENT_NUMBER " + 
				"	from dbo.DMS_DESTRUCTION_STATMENT " + 
				"	where YEAR(CREATE_DATE) = ? ";
		
		stmt = con.prepareStatement(SQL);
		stmt.setInt(1, DateUtil.getCurrentYear());
		rs = stmt.executeQuery();
		if(rs.next()) {
			return rs.getInt("DESTRUCTION_STATMENT_NUMBER");
		}
		else {
			return 1;
		}
	}catch (SQLException e) {
		throw new DatabaseException("Error getNextStatmentNumber", e);
	}
}

public int getNextArchiveCenterStatmentNumber() throws DatabaseException {
	
	
	try{
		String SQL = " select  count(ARCHIVE_CENTER_STATMENT_ID) + 1  AS ARCHIVE_CENTER_STATMENT_NUMBER " + 
				"	from dbo.DMS_TRANSFER_ARCHIVE_CENTER_STATMENT " + 
				"	where YEAR(CREATE_DATE) = ? ";
		
		stmt = con.prepareStatement(SQL);
		stmt.setInt(1, DateUtil.getCurrentYear());
		rs = stmt.executeQuery();
		if(rs.next()) {
			return rs.getInt("ARCHIVE_CENTER_STATMENT_NUMBER");
		}
		else {
			return 1;
		}
	}catch (SQLException e) {
		throw new DatabaseException("Error getNextArchiveCenterStatmentNumber", e);
	} 
}

public int getNextNationalCenterStatmentNumber() throws DatabaseException {
	
	
	try{
		String SQL = " select  count(NATIONAL_CENTER_STATMENT_ID) + 1  AS NATIONAL_CENTER_STATMENT_NUMBER " + 
				"	from dbo.DMS_TRANSFER_NATIONAL_CENTER_STATMENT " + 
				"	where YEAR(CREATE_DATE) = ? ";
		
		stmt = con.prepareStatement(SQL);
		stmt.setInt(1, DateUtil.getCurrentYear());
		rs = stmt.executeQuery();
		if(rs.next()) {
			return rs.getInt("NATIONAL_CENTER_STATMENT_NUMBER");
		}
		else {
			return 1;
		}
	}catch (SQLException e) {
		throw new DatabaseException("Error getNextNationalCenterStatmentNumber", e);
	} 
}

public String getCurrentUserDisplayName(String curretUserId) throws DatabaseException {
	
	
	try{
		
		String SQL = " SELECT UserArname " + 
					" FROM     dbo.USERS " + 
					" WHERE UsernameLDAP = ? " ;
				
		stmt = con.prepareStatement(SQL);
		stmt.setString(1, curretUserId);
		rs = stmt.executeQuery();
		if(rs.next()){
			return rs.getString("UserArname");
			
		}
		
		return "";
	} catch (SQLException e) {
		throw new DatabaseException("Error getCurrentUserDisplayName", e);
	} 
    
}
}
