package com.placement.dao;

import com.placement.bean.Application;
import com.placement.util.DBUtil;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ApplicationDAO {

    public int generateApplicationID() {
        try (Connection con = DBUtil.getDBConnection()) {
            return generateApplicationID(con);
        } catch (SQLException e) {
            System.out.println("Error generating application id: " + e.getMessage());
        }
        return -1;
    }

    public int generateApplicationID(Connection con) throws SQLException {
        String sql = "SELECT NVL(MAX(APPLICATION_ID),810000) + 1 AS NEXT_ID FROM APPLICATION_TBL";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("NEXT_ID");
            }
        }
        return -1;
    }

    public boolean insertApplication(Application application) {
        try (Connection con = DBUtil.getDBConnection()) {
            return insertApplication(con, application);
        } catch (SQLException e) {
            System.out.println("Error inserting application: " + e.getMessage());
        }
        return false;
    }

    public boolean insertApplication(Connection con, Application application) throws SQLException {
        String sql = "INSERT INTO APPLICATION_TBL " +
                "(APPLICATION_ID, STUDENT_REG_NO, COMPANY_ID, APPLIED_DATE, APPLICATION_STATUS, " +
                "INTERVIEW_DATE, INTERVIEW_SLOT, INTERVIEW_PANEL, FINAL_OUTCOME) VALUES (?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, application.getApplicationID());
            ps.setString(2, application.getStudentRegNo());
            ps.setString(3, application.getCompanyID());
            ps.setDate(4, application.getAppliedDate());
            ps.setString(5, application.getApplicationStatus());
            ps.setDate(6, application.getInterviewDate());
            ps.setString(7, application.getInterviewSlot());
            ps.setString(8, application.getInterviewPanel());
            ps.setString(9, application.getFinalOutcome());
            return ps.executeUpdate() > 0;
        }
    }

    // ---------- Lookups ----------

    public Application findApplication(int applicationID) {
        String sql = "SELECT * FROM APPLICATION_TBL WHERE APPLICATION_ID = ?";
        try (Connection con = DBUtil.getDBConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, applicationID);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding application: " + e.getMessage());
        }
        return null;
    }

    public List<Application> findApplicationsByStudent(String studentRegNo) {
        List<Application> list = new ArrayList<>();
        String sql = "SELECT * FROM APPLICATION_TBL WHERE STUDENT_REG_NO = ? ORDER BY APPLICATION_ID";
        try (Connection con = DBUtil.getDBConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, studentRegNo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error listing applications by student: " + e.getMessage());
        }
        return list;
    }

    public List<Application> findApplicationsByCompany(String companyID) {
        List<Application> list = new ArrayList<>();
        String sql = "SELECT * FROM APPLICATION_TBL WHERE COMPANY_ID = ? ORDER BY APPLICATION_ID";
        try (Connection con = DBUtil.getDBConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, companyID);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error listing applications by company: " + e.getMessage());
        }
        return list;
    }

    public Application findExistingApplication(String studentRegNo, String companyID) {
        String sql = "SELECT * FROM APPLICATION_TBL WHERE STUDENT_REG_NO = ? AND COMPANY_ID = ?";
        try (Connection con = DBUtil.getDBConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, studentRegNo);
            ps.setString(2, companyID);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding existing application: " + e.getMessage());
        }
        return null;
    }

    public List<Application> findInterviewConflicts(String studentRegNo, Date interviewDate, String interviewSlot) {
        List<Application> list = new ArrayList<>();
        String sql = "SELECT * FROM APPLICATION_TBL WHERE STUDENT_REG_NO = ? AND INTERVIEW_DATE = ? " +
                "AND INTERVIEW_SLOT = ? AND APPLICATION_STATUS = 'INTERVIEW_SCHEDULED'";
        try (Connection con = DBUtil.getDBConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, studentRegNo);
            ps.setDate(2, interviewDate);
            ps.setString(3, interviewSlot);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error checking interview conflicts: " + e.getMessage());
        }
        return list;
    }

    // ---------- Updates ----------

    public boolean updateApplicationInterview(int applicationID, Date interviewDate, String interviewSlot,
                                               String panel, String newStatus) {
        try (Connection con = DBUtil.getDBConnection()) {
            return updateApplicationInterview(con, applicationID, interviewDate, interviewSlot, panel, newStatus);
        } catch (SQLException e) {
            System.out.println("Error updating interview: " + e.getMessage());
        }
        return false;
    }

    public boolean updateApplicationInterview(Connection con, int applicationID, Date interviewDate,
                                               String interviewSlot, String panel, String newStatus) throws SQLException {
        String sql = "UPDATE APPLICATION_TBL SET INTERVIEW_DATE = ?, INTERVIEW_SLOT = ?, " +
                "INTERVIEW_PANEL = ?, APPLICATION_STATUS = ? WHERE APPLICATION_ID = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, interviewDate);
            ps.setString(2, interviewSlot);
            ps.setString(3, panel);
            ps.setString(4, newStatus);
            ps.setInt(5, applicationID);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateApplicationOutcome(int applicationID, String finalOutcome, String newStatus) {
        String sql = "UPDATE APPLICATION_TBL SET FINAL_OUTCOME = ?, APPLICATION_STATUS = ? WHERE APPLICATION_ID = ?";
        try (Connection con = DBUtil.getDBConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, finalOutcome);
            ps.setString(2, newStatus);
            ps.setInt(3, applicationID);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error updating outcome: " + e.getMessage());
        }
        return false;
    }

    // ---------- Active application checks (for safe deletion) ----------

    public List<Application> findActiveApplicationsForStudent(String studentRegNo) {
        List<Application> list = new ArrayList<>();
        String sql = "SELECT * FROM APPLICATION_TBL WHERE STUDENT_REG_NO = ? " +
                "AND APPLICATION_STATUS IN ('APPLIED','SHORTLISTED','INTERVIEW_SCHEDULED')";
        try (Connection con = DBUtil.getDBConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, studentRegNo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error checking active applications for student: " + e.getMessage());
        }
        return list;
    }

    public List<Application> findActiveApplicationsForCompany(String companyID) {
        List<Application> list = new ArrayList<>();
        String sql = "SELECT * FROM APPLICATION_TBL WHERE COMPANY_ID = ? " +
                "AND APPLICATION_STATUS IN ('APPLIED','SHORTLISTED','INTERVIEW_SCHEDULED')";
        try (Connection con = DBUtil.getDBConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, companyID);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error checking active applications for company: " + e.getMessage());
        }
        return list;
    }

    private Application mapRow(ResultSet rs) throws SQLException {
        Application a = new Application();
        a.setApplicationID(rs.getInt("APPLICATION_ID"));
        a.setStudentRegNo(rs.getString("STUDENT_REG_NO"));
        a.setCompanyID(rs.getString("COMPANY_ID"));
        a.setAppliedDate(rs.getDate("APPLIED_DATE"));
        a.setApplicationStatus(rs.getString("APPLICATION_STATUS"));
        a.setInterviewDate(rs.getDate("INTERVIEW_DATE"));
        a.setInterviewSlot(rs.getString("INTERVIEW_SLOT"));
        a.setInterviewPanel(rs.getString("INTERVIEW_PANEL"));
        a.setFinalOutcome(rs.getString("FINAL_OUTCOME"));
        return a;
    }
}
