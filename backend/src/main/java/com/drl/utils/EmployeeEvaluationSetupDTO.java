package com.drl.utils;

import java.util.List;
import java.util.Map;

import com.drl.entities.EvaluationGrades;
import com.drl.entities.EvaluatorEvaluation;
import com.drl.entities.EvaluatorEvaluationDocument;
import com.drl.entities.HrEmployee;
import com.drl.entities.HrEvaluationFactor;

import lombok.Data;

@Data
public class EmployeeEvaluationSetupDTO {
	
	private String evaluationCampaign;	
	private String finishDate;
	private String createdDate;
    private String calculationMethod;
	private List<HrEmployee> emplist;	
	private List<HrEvaluationFactor> factorlist;	
	private List<EvaluatorDTO> evaluatorlist;
	private List<EvaluationGradesDTO> gradelist;
	private Map<String, List<EvaluatorEvaluationDTO>> evualtions;
	private List<EvaluatorEvaluationDocumentDTO> documentlist;
		
}
