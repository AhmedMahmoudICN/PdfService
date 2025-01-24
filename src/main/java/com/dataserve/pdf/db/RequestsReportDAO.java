package com.dataserve.pdf.db;

import com.dataserve.pdf.dto.*;

import com.dataserve.pdf.db.DatabaseException;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class RequestsReportDAO extends AbstractDAO{


	public RequestsReportDAO() throws Exception {
		super();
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

	public RequestsReportDto fetchRequestsReportData(String corrId, String corrType) throws SQLException {
		String SQL = "SELECT DMS_FILES.FILE_ID, create_user.UserArname AS CREATE_USER, CORR_DETAILS.ADDED_DATE, " +
				"manager_create_user.UserArname AS MANAGER_CREATE_USER, CORR_DETAILS.LOAN_VIEW_PERIOD " +
				"FROM req.CORR_DETAILS " +
				"INNER JOIN dbo.USERS create_user ON create_user.USER_ID = CORR_DETAILS.ADDED_USER " +
				"INNER JOIN dbo.DMS_FILES ON DMS_FILES.FILE_ID = CORR_DETAILS.FILE_ID " +
				"INNER JOIN dbo.DEPARTMENTS create_user_dept ON create_user_dept.DEPT_ID = create_user.DEPARTMENT_ID " +
				"INNER JOIN dbo.USERS manager_create_user ON manager_create_user.USER_ID = create_user_dept.MANAGER_USER_ID " +
				"WHERE CORR_DETAILS.CORR_TYPE_ID = ? AND CORR_DETAILS.CORR_ID = ?";

		try (PreparedStatement stmt = con.prepareStatement(SQL)) {
			stmt.setString(1, corrType);
			stmt.setString(2, corrId);

			try (ResultSet rs = stmt.executeQuery()) {
				RequestsReportDto dto = new RequestsReportDto();
				while (rs.next()) {
					dto.setFileId(rs.getInt("FILE_ID"));
					dto.setCreateUser(rs.getString("CREATE_USER"));
					dto.setAddedDate(rs.getTimestamp("ADDED_DATE")); // Hijri conversion happens here
					dto.setManagerCreateUser(rs.getString("MANAGER_CREATE_USER"));
					dto.setLoanViewPeriod(rs.getInt("LOAN_VIEW_PERIOD"));
				}
				return dto;
			}
		}
	}


	public RequestCreatorManagerRouteDetailsDto fetchRequestCreatorManagerRouteDetails(String corrId) throws SQLException {
		String SQL = "SELECT manager_create_user.UserArname AS MANAGER_CREATE_USER, ROUTES.ROUTE_DATE " +
				"FROM req.CORR_DETAILS " +
				"INNER JOIN dbo.USERS create_user ON create_user.USER_ID = CORR_DETAILS.ADDED_USER " +
				"INNER JOIN req.ROUTES ON ROUTES.CORR_ID = CORR_DETAILS.CORR_ID " +
				"INNER JOIN dbo.DEPARTMENTS create_user_dept ON create_user_dept.DEPT_ID = create_user.DEPARTMENT_ID " +
				"INNER JOIN dbo.USERS manager_create_user ON manager_create_user.USER_ID = create_user_dept.MANAGER_USER_ID " +
				"AND manager_create_user.USER_ID = ROUTES.FROM_EMPLOYEE_ID " +
				"INNER JOIN req.CORR_INBOX from_corr_inbox ON from_corr_inbox.ID = ROUTES.FROM_CORR_INBOX_ID " +
				"INNER JOIN req.CORR_INBOX to_corr_inbox ON to_corr_inbox.ID = ROUTES.TO_CORR_INBOX_ID " +
				"INNER JOIN req.INBOX from_inbox ON from_inbox.ID = from_corr_inbox.INBOX_ID " +
				"INNER JOIN req.INBOX to_inbox ON to_inbox.ID = to_corr_inbox.INBOX_ID " +
				"INNER JOIN wf.WF_STEPS from_wf_steps ON from_wf_steps.ID = from_corr_inbox.WF_STEP_ID " +
				"INNER JOIN wf.WF_STEPS to_wf_steps ON to_wf_steps.ID = to_corr_inbox.WF_STEP_ID " +
				"INNER JOIN wf.WF_STEP_PARTICIPANTS from_wf_step_participant ON from_wf_step_participant.WF_STEPS_ID = from_wf_steps.ID " +
				"WHERE from_wf_step_participant.STEP_PARTICIPANTS_TYPE_ID = 4 " +
				"AND ROUTES.ROUTE_DATE IS NOT NULL "+
				"AND CORR_DETAILS.CORR_ID = ?";

		try (PreparedStatement stmt = con.prepareStatement(SQL)) {
			stmt.setString(1, corrId);

			try (ResultSet rs = stmt.executeQuery()) {
				RequestCreatorManagerRouteDetailsDto dto = new RequestCreatorManagerRouteDetailsDto();
				while (rs.next()) {
					dto.setManagerCreateUser(rs.getString("MANAGER_CREATE_USER"));
					dto.setRouteDate(rs.getTimestamp("ROUTE_DATE"));

				}
				return dto;
			}
		}
	}


	public ArchiveCenterManagerRouteDetailsDto fetchArchiveCenterManagerRouteDetails(String corrId) throws SQLException {
		String SQL = "SELECT route_user.UserArname AS MANAGERMANAGERCREATEUSER, ROUTES.ROUTE_DATE AS MANAGERMANAGERROUTEDATE " +
				"FROM req.CORR_DETAILS " +
				"INNER JOIN req.ROUTES ON ROUTES.CORR_ID = CORR_DETAILS.CORR_ID " +
				"INNER JOIN dbo.USERS route_user ON route_user.USER_ID = ROUTES.FROM_EMPLOYEE_ID " +
				"INNER JOIN req.CORR_INBOX from_corr_inbox ON from_corr_inbox.ID = ROUTES.FROM_CORR_INBOX_ID " +
				"INNER JOIN req.CORR_INBOX to_corr_inbox ON to_corr_inbox.ID = ROUTES.TO_CORR_INBOX_ID " +
				"INNER JOIN req.INBOX from_inbox ON from_inbox.ID = from_corr_inbox.INBOX_ID " +
				"INNER JOIN req.INBOX to_inbox ON to_inbox.ID = to_corr_inbox.INBOX_ID " +
				"INNER JOIN wf.WF_STEPS from_wf_steps ON from_wf_steps.ID = from_corr_inbox.WF_STEP_ID " +
				"INNER JOIN wf.WF_STEPS to_wf_steps ON to_wf_steps.ID = to_corr_inbox.WF_STEP_ID " +
				"INNER JOIN wf.WF_STEP_PARTICIPANTS from_wf_step_participant ON from_wf_step_participant.WF_STEPS_ID = from_wf_steps.ID " +
				"WHERE from_wf_step_participant.STEP_PARTICIPANTS_TYPE_ID = 3 " +
				"AND from_inbox.INBOX_TYPE_ID = 3 " +
				"AND from_inbox.WF_ROLE_TYPE_ID IS NOT NULL " +
				"AND from_inbox.WF_ROLE_TYPE_ID = 2 " +
				"AND ROUTES.ROUTE_DATE IS NOT NULL " +
				"AND CORR_DETAILS.CORR_ID = ?";

		try (PreparedStatement stmt = con.prepareStatement(SQL)) {
			stmt.setString(1, corrId);

			try (ResultSet rs = stmt.executeQuery()) {
				ArchiveCenterManagerRouteDetailsDto dto = new ArchiveCenterManagerRouteDetailsDto();
				if (rs.next()) {
					dto.setRouteUser(rs.getString("MANAGERMANAGERCREATEUSER"));
					dto.setRouteDate(rs.getTimestamp("MANAGERMANAGERROUTEDATE"));
				}
				return dto;
			}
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
