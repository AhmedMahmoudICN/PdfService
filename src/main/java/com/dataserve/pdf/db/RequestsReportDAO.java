package com.dataserve.pdf.db;

import com.dataserve.pdf.dto.DmsFilesReportBean;
import com.dataserve.pdf.dto.DmsStatementReportBean;
import com.dataserve.pdf.dto.User;
import com.dataserve.pdf.util.DBConfigManager;
import com.dataserve.pdf.util.DateUtil;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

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
}
