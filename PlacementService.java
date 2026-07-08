package com.placement.service;

import java.sql.Date;
import java.util.List;

import com.placement.bean.Application;
import com.placement.bean.Company;
import com.placement.bean.Student;
import com.placement.dao.ApplicationDAO;
import com.placement.dao.CompanyDAO;
import com.placement.dao.StudentDAO;
import com.placement.util.ActiveApplicationsExistException;
import com.placement.util.EligibilityViolationException;
import com.placement.util.ValidationException;

public class PlacementService {

    StudentDAO studentDAO = new StudentDAO();
    CompanyDAO companyDAO = new CompanyDAO();
    ApplicationDAO applicationDAO = new ApplicationDAO();

    public Student viewStudentDetails(String studentRegNo) {
        try {
			try {
				return StudentDAO.findStudent(studentRegNo);
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return null;
    }

    public List<Student> viewAllStudents() {
        return studentDAO.viewAllStudents();
    }

    public boolean registerNewStudent(Student student) throws ValidationException {

        if (student.getStudentRegNo() == null ||
            student.getFullName() == null ||
            student.getBranch() == null ||
            student.getEmail() == null ||
            student.getMobile() == null ||
            student.getCurrentSemester() <= 0 ||
            student.getCgpa().doubleValue() < 0 ||
            student.getCgpa().doubleValue() > 10) {

            throw new ValidationException();
        }

        if (StudentDAO.findStudent(student.getStudentRegNo()) != null) {
            throw new ValidationException();
        }

        student.setStatus("ACTIVE");

        return studentDAO.insertStudent(student);
    }

    public Company viewCompanyDetails(String companyID) {
        return companyDAO.findCompany(companyID);
    }

    public List<Company> viewAllCompanies() {
        return companyDAO.viewAllCompanies();
    }

    public boolean registerCompanyDrive(Company company) throws ValidationException {

        if (company.getCompanyID() == null ||
            company.getCompanyName() == null ||
            company.getJobRole() == null ||
            company.getEligibleBranches() == null ||
            company.getCtcLpa().doubleValue() <= 0 ||
            company.getMinimumCgpa().doubleValue() < 0 ||
            company.getMinimumCgpa().doubleValue() > 10 ||
            company.getDriveDate() == null) {

            throw new ValidationException();
        }

        if (companyDAO.findCompany(company.getCompanyID()) != null) {
            throw new ValidationException();
        }

        company.setStatus("OPEN");

        return companyDAO.insertCompany(company);
    }

    public boolean applyForCompany(String studentRegNo, String companyID, Date appliedDate)
            throws ValidationException, EligibilityViolationException {

        return true;
    }

    public boolean scheduleInterview(int applicationID, Date interviewDate,
                                     String interviewSlot, String panelName)
            throws ValidationException {

        return true;
    }

    public boolean recordInterviewOutcome(int applicationID, String finalOutcome)
            throws ValidationException {

        return applicationDAO.updateApplicationOutcome(applicationID,
                finalOutcome, finalOutcome);
    }

    public List<Application> listApplicationsByStudent(String studentRegNo) {
        return applicationDAO.findApplicationsByStudent(studentRegNo);
    }

    public List<Application> listApplicationsByCompany(String companyID) {
        return applicationDAO.findApplicationsByCompany(companyID);
    }

    public boolean removeStudent(String studentRegNo)
            throws ValidationException, ActiveApplicationsExistException {

        if (applicationDAO.findActiveApplicationsForStudent(studentRegNo) != null) {
            throw new ActiveApplicationsExistException();
        }

        return studentDAO.deleteStudent(studentRegNo);
    }

    public boolean removeCompany(String companyID)
            throws ValidationException, ActiveApplicationsExistException {

        if (applicationDAO.findActiveApplicationsForCompany(companyID) != null) {
            throw new ActiveApplicationsExistException();
        }

        return companyDAO.deleteCompany(companyID);
    }
}