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
import com.drl.entities.HrEmployee;
import com.drl.entities.HrEvaluationCampaign;
import com.drl.entities.HrEvaluationFactor;
import com.drl.service.EvaluationSetupService;
import com.drl.utils.EmployeeEvaluationSetupDTO;
import com.drl.utils.EvaluatorDTO;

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
    
    @GetMapping("/getcampaignsetups")
    public ResponseEntity<List<HrEvaluationCampaign>> getCampaignSetups() {
    	return evaluationSetupService.getAllCampaignSetups();
	}
    
      
    @GetMapping("/getemployeebysetup/{campaignId}")
    public ResponseEntity<List<HrEmployee>> getEmployeeBySetupId(@PathVariable Integer campaignId) {
        return evaluationSetupService.getSetupById(campaignId);                
    }
 
    
    @GetMapping("/getfactorsbyemp/{empid}")
    public ResponseEntity<List<HrEvaluationFactor>> getFactorsByEmpId(@PathVariable Integer empid) {
        return evaluationSetupService.getFactorsByEmpId(empid);                
    }
    
    
    @GetMapping("/getevaluatorsbyemp/{employeeid}")
    public ResponseEntity<List<EvaluatorDTO>> getEvaluatorsByEmp(@PathVariable Integer employeeid) {
        return evaluationSetupService.getEvaluatorsByEmpId(employeeid);                
    }
}

