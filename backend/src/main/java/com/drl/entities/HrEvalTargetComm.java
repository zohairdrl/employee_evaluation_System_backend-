package com.drl.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "hr_tbl_eval_target_comm", schema = "public")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HrEvalTargetComm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ser_eval_target_comm_id")
    private Integer id;

    @Column(name = "ser_employee_id")
    private BigDecimal employeeId;


    @Column(name = "ser_evaluation_campaign_id")
    private BigDecimal evaluationCampaignId;

    @Column(name = "bln_is_discussed")
    private Boolean isDiscussed;

    @Column(name = "dte_date")
    private LocalDate date;

    @Column(name = "txt_remarks", length = 1500)
    private String remarks;
}
