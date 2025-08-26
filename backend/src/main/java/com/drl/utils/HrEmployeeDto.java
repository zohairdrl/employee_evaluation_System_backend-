package com.drl.utils;


import lombok.*;

import java.math.BigDecimal;
import java.sql.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HrEmployeeDto {
    private Integer id;
    private String employeeId;
    private String applicantId;
    private String name;
    private String nicNo;
    private String fatherName;
    private String surName;
    private Date dob;
    private String materialStatus;
    private String phoneNo1;
    private String phoneNo2;
    private String mobileNo;
    private String emailAddress;
    private String presentAddress;
    private String permanentAddress;
    private Date applicationDate;
    private String gender;
    private String religion;
    private BigDecimal salary;
    private String status;
    private String statusReason;
    private Integer designationId;
    private Boolean activeStatus;
    private Integer departmentId;
    private Integer salaryDurationTypeId;
    private String nationality;
    private String domicile;
}

