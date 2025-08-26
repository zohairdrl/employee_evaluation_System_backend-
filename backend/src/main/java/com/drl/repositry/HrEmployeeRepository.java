package com.drl.repositry;

import com.drl.utils.HrEmployeeDto;
import com.drl.entities.HrEmployee;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface HrEmployeeRepository extends CrudRepository<HrEmployee, Integer> {

    @Query("SELECT new com.drl.utils.HrEmployeeDto(e.id, e.employeeId, e.applicantId, e.name, e.nicNo, " +
            "e.fatherName, e.surName, e.dob, e.materialStatus, e.phoneNo1, e.phoneNo2, e.mobileNo, " +
            "e.emailAddress, e.presentAddress, e.permanentAddress, e.applicationDate, e.gender, " +
            "e.religion, e.salary, e.status, e.statusReason, e.designationId, e.activeStatus, " +
            "e.departmentId, e.salaryDurationTypeId, e.nationality, e.domicile) " +
            "FROM HrEmployee e")
    List<HrEmployeeDto> findAllProjected();
}
