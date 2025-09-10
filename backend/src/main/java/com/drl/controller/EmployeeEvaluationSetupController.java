package com.drl.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.drl.config.AppConstantUtil;
import com.drl.service.EvaluationSetupService;
import com.drl.utils.EmployeeEvaluationSetupDTO;

@RestController
@RequestMapping(AppConstantUtil.EVALUATION_SETUP)
public class EmployeeEvaluationSetupController {
	
	@Autowired
    private EvaluationSetupService evaluationSetupService;

    @PostMapping("/create")
    public ResponseEntity<String> createEvaluationSetup(@RequestBody EmployeeEvaluationSetupDTO evaluationSetupRequest) {
        
        // Call the service method to handle the business logic
        return evaluationSetupService.createEvaluationSetups(evaluationSetupRequest);
    }
}

