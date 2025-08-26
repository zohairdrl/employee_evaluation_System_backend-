package com.drl.entities;


import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "hr_tbl_grade", schema = "public")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HrGrade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ser_grade_id")
    private Integer id;

    @Column(name = "txt_grade", length = 10)
    private String grade;

    @Column(name = "num_start_marks", precision = 5, scale = 2)
    private BigDecimal startMarks;

    @Column(name = "num_end_marks", precision = 5, scale = 2)
    private BigDecimal endMarks;

    @Column(name = "txt_expression", length = 20)
    private String expression;

    @Column(name = "txt_remarks", length = 500)
    private String remarks;

    @Column(name = "bln_status")
    private Boolean status;

    @Column(name = "txt_machine_ip", length = 20)
    private String machineIp;

    @Column(name = "ser_modified_user_id")
    private Integer modifiedUserId;

    @Column(name = "ser_created_user_id")
    private Integer createdUserId;

    @Column(name = "dte_createddate")
    private LocalDateTime createdDate;

    @Column(name = "dte_modifieddate")
    private LocalDateTime modifiedDate;
}
