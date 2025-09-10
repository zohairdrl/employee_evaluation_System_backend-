package com.drl.utils;

import java.util.List;

import com.drl.entities.HrEmployee;
import com.drl.entities.HrEvaluationFactor;

import lombok.Data;

@Data
public class EmployeeEvaluationSetupDTO {
	
	private int serEvaluationCampaignId;
	
	private List<HrEmployee> emplist;
	
	private List<HrEvaluationFactor> factorlist;
	
	private List<EvaluatorDTO> evaluatorlist;
		
}
