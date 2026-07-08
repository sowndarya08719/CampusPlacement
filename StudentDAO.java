package com.placement.dao;


import com.placement.bean.Student;
import com.placement.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * StudentDAO encapsulates all persistence operations related to STUDENT_TBL.
 * It provides methods to insert new students, retrieve student details, list all
 * students, update their status, and delete records when there are no active applications.
 */
public class StudentDAO {

    public static Student findStudent(String studentRegNo) {
        String sql = "SELECT * FROM STUDENT_TBL WHERE STUDENT_REG_NO = ?";
        try (Connection con = DBUtil.getDBConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, studentRegNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding student: " + e.getMessage());
        }
        return null;
    }

    public List<Student> viewAllStudents() {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM STUDENT_TBL ORDER BY STUDENT_REG_NO";
        try (Connection con = DBUtil.getDBConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error listing students: " + e.getMessage());
        }
        return list;
    }

    public boolean insertStudent(Student student) {
        String sql = "INSERT INTO STUDENT_TBL " +
                "(STUDENT_REG_NO, FULL_NAME, BRANCH, CURRENT_SEMESTER, CGPA, EMAIL, MOBILE, STATUS) " +
                "VALUES (?,?,?,?,?,?,?,?)";
        try (Connection con = DBUtil.getDBConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, student.getStudentRegNo());
            ps.setString(2, student.getFullName());
            ps.setString(3, student.getBranch());
            ps.setInt(4, student.getCurrentSemester());
            ps.setBigDecimal(5, student.getCgpa());
            ps.setString(6, student.getEmail());
            ps.setString(7, student.getMobile());
            ps.setString(8, student.getStatus());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error inserting student: " + e.getMessage());
        }
        return false;
    }

    public boolean updateStudentStatus(String studentRegNo, String status) {
        String sql = "UPDATE STUDENT_TBL SET STATUS = ? WHERE STUDENT_REG_NO = ?";
        try (Connection con = DBUtil.getDBConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, studentRegNo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error updating student status: " + e.getMessage());
        }
        return false;
    }

    public boolean deleteStudent(String studentRegNo) {
        String sql = "DELETE FROM STUDENT_TBL WHERE STUDENT_REG_NO = ?";
        try (Connection con = DBUtil.getDBConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, studentRegNo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error deleting student: " + e.getMessage());
        }
        return false;
    }

    private static Student mapRow(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setStudentRegNo(rs.getString("STUDENT_REG_NO"));
        s.setFullName(rs.getString("FULL_NAME"));
        s.setBranch(rs.getString("BRANCH"));
        s.setCurrentSemester(rs.getInt("CURRENT_SEMESTER"));
        s.setCgpa(rs.getBigDecimal("CGPA"));
        s.setEmail(rs.getString("EMAIL"));
        s.setMobile(rs.getString("MOBILE"));
        s.setStatus(rs.getString("STATUS"));
        return s;
    }
}
