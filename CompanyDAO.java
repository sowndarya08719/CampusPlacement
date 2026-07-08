package com.placement.dao;

import com.placement.bean.Company;
import com.placement.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * CompanyDAO manages persistence for COMPANY_TBL. It supports registering companies,
 * retrieving company details, listing all companies, listing only OPEN drives,
 * and updating drive status.
 */
public class CompanyDAO {

    public Company findCompany(String companyID) {
        String sql = "SELECT * FROM COMPANY_TBL WHERE COMPANY_ID = ?";
        try (Connection con = DBUtil.getDBConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, companyID);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding company: " + e.getMessage());
        }
        return null;
    }

    public List<Company> viewAllCompanies() {
        List<Company> list = new ArrayList<>();
        String sql = "SELECT * FROM COMPANY_TBL ORDER BY COMPANY_ID";
        try (Connection con = DBUtil.getDBConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error listing companies: " + e.getMessage());
        }
        return list;
    }

    public List<Company> viewOpenCompanies() {
        List<Company> list = new ArrayList<>();
        String sql = "SELECT * FROM COMPANY_TBL WHERE STATUS = 'OPEN' ORDER BY COMPANY_ID";
        try (Connection con = DBUtil.getDBConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error listing open drives: " + e.getMessage());
        }
        return list;
    }

    public boolean insertCompany(Company company) {
        String sql = "INSERT INTO COMPANY_TBL " +
                "(COMPANY_ID, COMPANY_NAME, JOB_ROLE, CTC_LPA, ELIGIBLE_BRANCHES, MINIMUM_CGPA, DRIVE_DATE, STATUS) " +
                "VALUES (?,?,?,?,?,?,?,?)";
        try (Connection con = DBUtil.getDBConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, company.getCompanyID());
            ps.setString(2, company.getCompanyName());
            ps.setString(3, company.getJobRole());
            ps.setBigDecimal(4, company.getCtcLpa());
            ps.setString(5, company.getEligibleBranches());
            ps.setBigDecimal(6, company.getMinimumCgpa());
            ps.setDate(7, company.getDriveDate());
            ps.setString(8, company.getStatus());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error inserting company: " + e.getMessage());
        }
        return false;
    }

    public boolean updateCompanyStatus(String companyID, String status) {
        String sql = "UPDATE COMPANY_TBL SET STATUS = ? WHERE COMPANY_ID = ?";
        try (Connection con = DBUtil.getDBConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, companyID);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error updating company status: " + e.getMessage());
        }
        return false;
    }

    public boolean deleteCompany(String companyID) {
        String sql = "DELETE FROM COMPANY_TBL WHERE COMPANY_ID = ?";
        try (Connection con = DBUtil.getDBConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, companyID);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error deleting company: " + e.getMessage());
        }
        return false;
    }

    private Company mapRow(ResultSet rs) throws SQLException {
        Company c = new Company();
        c.setCompanyID(rs.getString("COMPANY_ID"));
        c.setCompanyName(rs.getString("COMPANY_NAME"));
        c.setJobRole(rs.getString("JOB_ROLE"));
        c.setCtcLpa(rs.getBigDecimal("CTC_LPA"));
        c.setEligibleBranches(rs.getString("ELIGIBLE_BRANCHES"));
        c.setMinimumCgpa(rs.getBigDecimal("MINIMUM_CGPA"));
        c.setDriveDate(rs.getDate("DRIVE_DATE"));
        c.setStatus(rs.getString("STATUS"));
        return c;
    }
}
