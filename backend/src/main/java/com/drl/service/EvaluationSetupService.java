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
import com.drl.utils.EmployeeEvaluationSetupDTO;
import com.drl.utils.EvaluatorDTO;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EvaluationSetupService {

    private final EmpEvaluationSetupRepository evaluationSetupRepository;
    private final EvaluationSetupFactorRepository factorRepository;
    private final EvaluationSetupEvaluatorRepository evaluatorRepository;

    /**
     * Save or update multiple Employee Evaluation Setups
     */
   
    @Transactional
    public ResponseEntity<String> createEvaluationSetups(EmployeeEvaluationSetupDTO dto) {

        try{
        	// Validate campaign
        
        HrEvaluationCampaign campaign = new HrEvaluationCampaign();
        campaign.setCampaignId(dto.getSerEvaluationCampaignId());

        if (dto.getEmplist() == null || dto.getEmplist().isEmpty()) {
            return ResponseEntity.status(HttpStatus.SC_BAD_REQUEST)
                    .body("No employees provided for evaluation setup.");
        }

        for (HrEmployee employee : dto.getEmplist()) {

            // 🔹 Check if setup already exists
            EmpEvaluationSetup setup = evaluationSetupRepository
                    .findByCampaignAndEmployee(campaign, employee)
                    .orElse(null);

            if (setup == null) {
                // Create new setup
                setup = new EmpEvaluationSetup();
                setup.setCampaign(campaign);
                setup.setEmployee(employee);
                setup = evaluationSetupRepository.save(setup);
            } else {
                // Clear old factors & evaluators before updating
                factorRepository.deleteAll(setup.getFactors());
                evaluatorRepository.deleteAll(setup.getEvaluators());
            }

            // 🔹 Save Factors
            if (dto.getFactorlist() != null && !dto.getFactorlist().isEmpty()) {
                for (HrEvaluationFactor factor : dto.getFactorlist()) {
                    EvaluationSetupFactor esf = new EvaluationSetupFactor();
                    esf.setEvaluationSetup(setup);
                    esf.setFactor(factor);
                    factorRepository.save(esf);
                }
            }

            // 🔹 Save Evaluators
            if (dto.getEvaluatorlist() != null && !dto.getEvaluatorlist().isEmpty()) {
                for (EvaluatorDTO evaluatorDTO : dto.getEvaluatorlist()) {
                    User evaluator = new User();
                    evaluator.setSerUserId(evaluatorDTO.getEvaluatorId());

                    EvaluationSetupEvaluator ese = new EvaluationSetupEvaluator();
                    ese.setEvaluationSetup(setup);
                    ese.setEvaluator(evaluator);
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
