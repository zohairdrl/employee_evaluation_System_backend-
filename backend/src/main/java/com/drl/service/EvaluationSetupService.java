package com.drl.service;

import lombok.RequiredArgsConstructor;

import org.apache.http.HttpStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.drl.entities.EmpEvaluationSetup;
import com.drl.entities.EvaluationSetupEvaluator;
import com.drl.entities.EvaluationSetupFactor;
import com.drl.entities.HrEmployee;
import com.drl.entities.HrEvaluationCampaign;
import com.drl.entities.HrEvaluationFactor;
import com.drl.entities.User;
import com.drl.repositry.EmpEvaluationSetupRepository;
import com.drl.repositry.EvaluationSetupEvaluatorRepository;
import com.drl.repositry.EvaluationSetupFactorRepository;
import com.drl.repositry.HrEmployeeRepository;
import com.drl.repositry.HrEvaluationCampaignRepository;
import com.drl.repositry.HrEvaluationFactorRepository;
import com.drl.repositry.UserRepository;
import com.drl.utils.EmployeeEvaluationSetupDTO;
import com.drl.utils.EvaluatorDTO;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EvaluationSetupService {
	
	private final HrEvaluationFactorRepository factorRepository;
	private final UserRepository userRepoistory;
	private final HrEmployeeRepository employeeRepository;
	private final HrEvaluationCampaignRepository evaluationCampaignRepository;
    private final EmpEvaluationSetupRepository evaluationSetupRepository;
    private final EvaluationSetupFactorRepository factorSetupRepository;
    private final EvaluationSetupEvaluatorRepository evaluatorRepository;

    /**
     * Save or update multiple Employee Evaluation Setups
     */
   
    @Transactional
    public ResponseEntity<String> createEvaluationSetups(EmployeeEvaluationSetupDTO dto) {

        try{
        	// Validate campaign       
        Optional<HrEvaluationCampaign> campaign = evaluationCampaignRepository.findByName(dto.getEvaluationCampaign());
        if(campaign.isEmpty() || !campaign.get().getStatus()) {
        	 return ResponseEntity.status(HttpStatus.SC_BAD_REQUEST)
                     .body("Campaign is not founded with Active Status");
        }
        if (dto.getEmplist() == null || dto.getEmplist().isEmpty()) {
            return ResponseEntity.status(HttpStatus.SC_BAD_REQUEST)
                    .body("No employees provided for evaluation setup.");
        }

        for (HrEmployee employee : dto.getEmplist()) {
            // 🔹 Check if setup already exists
        	employee = employeeRepository.findByEmployeeId(employee.getEmployeeId());
        	if(!employee.getStatusReason().equals("Working")) {
        		 return ResponseEntity.status(HttpStatus.SC_BAD_REQUEST)
                         .body("Employee "+employee.getName()+" not Working status");
        	}
            EmpEvaluationSetup setup = evaluationSetupRepository
                    .findByCampaignAndEmployee(campaign.get(), employee)
                    .orElse(null);

            if (setup == null) {
                // Create new setup
                setup = new EmpEvaluationSetup();
                setup.setCampaign(campaign.get());
                setup.setEmployee(employee);
                setup = evaluationSetupRepository.save(setup);
            } else {
            	return ResponseEntity.status(HttpStatus.SC_BAD_REQUEST)
                        .body("Evaluation Setup of Employee "+employee.getName()+" already created");
            }

            // 🔹 Save Factors
            if (dto.getFactorlist() != null && !dto.getFactorlist().isEmpty()) {
                for (HrEvaluationFactor factor : dto.getFactorlist()) {
                	factor = factorRepository.findByName(factor.getName());
                	if(!factor.getStatus().equals("true")) {
                	    throw new IllegalArgumentException("Factor "+factor.getName()+" is not Active");

                	}
                	
                    EvaluationSetupFactor esf = new EvaluationSetupFactor();
                    esf.setEvaluationSetup(setup);
                    esf.setFactor(factor);
                    factorSetupRepository.save(esf);
                }
            }

            // 🔹 Save Evaluators
            if (dto.getEvaluatorlist() != null && !dto.getEvaluatorlist().isEmpty()) {
                for (EvaluatorDTO evaluatorDTO : dto.getEvaluatorlist()) {
                    Optional<User> evaluator = userRepoistory.findByTxtUserName(evaluatorDTO.getUserName());
                    EvaluationSetupEvaluator ese = new EvaluationSetupEvaluator();
                    ese.setEvaluationSetup(setup);
                    ese.setEvaluator(evaluator.get());
                    ese.setEvaluatorLevel(evaluatorDTO.getEvaluatorLevel());

                    evaluatorRepository.save(ese);
                }
            }
        }

      return ResponseEntity.status(HttpStatus.SC_CREATED)
                .body("Evaluation Setup Created/Updated Successfully!");}
     catch (DataIntegrityViolationException e) {
        // This catches database integrity issues like foreign key violations
        return ResponseEntity.status(HttpStatus.SC_BAD_REQUEST)
                .body("Invalid foreign key reference. Please check the provided campaign ID.");
     }catch (Exception e) {
        // Catch any other unexpected exception
        return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR)
                .body("An unexpected error occurred.");
    }
        
    }



    /**
     * Get all setups
     */
    public ResponseEntity<List<EmpEvaluationSetup>> getAllSetups() {
        return ResponseEntity.ok(evaluationSetupRepository.findAll());
    }

    /**
     * Get setup by ID
     */
    public ResponseEntity<EmpEvaluationSetup> getSetupById(Integer id) {
        return evaluationSetupRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.SC_NOT_FOUND)
                        .body(null));
    }
}
