package com.drl.controller;

import java.util.List;

import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
    	try {
        // Call the service method to handle the business logic
    		evaluationSetupService.createEvaluationSetups(evaluationSetupRequest);
    		return ResponseEntity.status(HttpStatus.SC_CREATED)
                    .body("Evaluation Setup Created Successfully!");
        
    } catch (IllegalArgumentException | IllegalStateException e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    } catch (Exception e) {
        return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR)
                .body("An unexpected error occurred");
    	}
	}
    
    @GetMapping("/getCampaignSetups")
    public ResponseEntity<List<String>> getCampaignSetups() {
    	try {
        // Call the service method to handle the business logic
    		 List<String> campaignsSetups = (List<String>) evaluationSetupService.getAllCampaignSetups();
    		return ResponseEntity.status(HttpStatus.SC_OK)
                    .body(campaignsSetups);
        
    } catch (Exception e) {
        return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR)
                .body(null);
    	}
	}
    
       
    @GetMapping("/getCampaignSetupById/{id}")
    public ResponseEntity<EmployeeEvaluationSetupDTO> getSetupById(@PathVariable Integer id) {
        return evaluationSetupService.getSetupById(id);                
    }
}

