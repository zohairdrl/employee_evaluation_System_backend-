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
    

    @Transactional(rollbackFor = Exception.class)  // rollback on ANY exception
    public void createEvaluationSetups(EmployeeEvaluationSetupDTO dto) {

            // Validate campaign       
            Optional<HrEvaluationCampaign> campaign = evaluationCampaignRepository.findByName(dto.getEvaluationCampaign());
            if (campaign.isEmpty() || !campaign.get().getStatus()) {
                throw new IllegalStateException("Campaign is not found with Active Status");
            }
            if (dto.getEmplist() == null || dto.getEmplist().isEmpty()) {
                throw new IllegalArgumentException("No employees provided for evaluation setup.");
            }

            for (HrEmployee employee : dto.getEmplist()) {
                employee = employeeRepository.findByEmployeeId(employee.getEmployeeId());
                if (!"Working".equals(employee.getStatusReason())) {
                    throw new IllegalStateException("Employee " + employee.getName() + " not in Working status");
                }

                EmpEvaluationSetup setup = evaluationSetupRepository
                        .findByCampaignAndEmployee(campaign.get(), employee)
                        .orElse(null);

                if (setup != null) {
                    throw new IllegalStateException("Evaluation Setup of Employee " + employee.getName() + " already created");
                }

                // Create new setup
                setup = new EmpEvaluationSetup();
                setup.setCampaign(campaign.get());
                setup.setEmployee(employee);
                setup = evaluationSetupRepository.save(setup);

                // Save Factors
                if (dto.getFactorlist() != null && !dto.getFactorlist().isEmpty()) {
                    for (HrEvaluationFactor factor : dto.getFactorlist()) {
                        factor = factorRepository.findByName(factor.getName());
                        if (!factor.getStatus()) {
                            throw new IllegalStateException("Factor " + factor.getName() + " is not Active");
                        }

                        EvaluationSetupFactor esf = new EvaluationSetupFactor();
                        esf.setEvaluationSetup(setup);
                        esf.setFactor(factor);
                        factorSetupRepository.save(esf);
                    }
                }

                // Save Evaluators
                if (dto.getEvaluatorlist() != null && !dto.getEvaluatorlist().isEmpty()) {
                    for (EvaluatorDTO evaluatorDTO : dto.getEvaluatorlist()) {
                        User evaluator = userRepoistory.findByTxtUserName(evaluatorDTO.getUserName())
                                .orElseThrow(() -> new IllegalArgumentException("Evaluator not found: " + evaluatorDTO.getUserName()));

                        EvaluationSetupEvaluator ese = new EvaluationSetupEvaluator();
                        ese.setEvaluationSetup(setup);
                        ese.setEvaluator(evaluator);
                        ese.setEvaluatorLevel(evaluatorDTO.getEvaluatorLevel());

                        evaluatorRepository.save(ese);
                    }
                }
            }

    }


    /**
     * Get all setups
     */
    public List<String> getAllCampaignSetups() {
    	try {
        return evaluationSetupRepository.findbyCampaignSetups();}
    	catch(Exception e) {
    		System.out.print(e);
    		return null;
    	}
    }

    /**
     * Get setup by ID
     */
    public ResponseEntity<EmployeeEvaluationSetupDTO> getSetupById(Integer id) {
        EmployeeEvaluationSetupDTO dto = new EmployeeEvaluationSetupDTO();
        dto.setEvaluationCampaign(evaluationSetupRepository.findByID(id));
        
        List<HrEmployee> empList = evaluationSetupRepository.findByEmpId(id);
        if(empList!=null) {
        	dto.setEmplist(empList);
        }
        List<HrEvaluationFactor> factorList = factorSetupRepository.findByEvaluationSetupID(id);
        if(factorList!=null) {
        	dto.setFactorlist(factorList);
        }
        List<EvaluatorDTO> evaluatorsList = evaluatorRepository.findEvaluatorsBySetupId(id);
        if(evaluatorsList!=null) {
        	dto.setEvaluatorlist(evaluatorsList);
        }
        return ResponseEntity.status(HttpStatus.SC_OK)
                .body(dto); 
    }   
                
}
