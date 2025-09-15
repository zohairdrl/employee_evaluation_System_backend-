package com.drl.service;

import lombok.RequiredArgsConstructor;

import org.apache.http.HttpStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatusCode;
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
     * Get all Campaign setups
     */
    public ResponseEntity<List<HrEvaluationCampaign>> getAllCampaignSetups() {
    	try {
    		List<HrEvaluationCampaign> campList = evaluationSetupRepository.findbyCampaignSetups();
    			if(campList!=null) {
    				return ResponseEntity.status(HttpStatus.SC_OK).body(campList);
    			}
    			else {
    				return ResponseEntity.status(HttpStatus.SC_OK).body(null);
    			}
    		}
    	catch(Exception e) {
    		System.out.print(e);
			return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).body(null);
    	}
    }

    /**
     * Get Employee by CampaignID
     */
    public ResponseEntity<List<HrEmployee>> getSetupById(Integer campaignId) {       
    	try{    
        List<HrEmployee> emplist = evaluationSetupRepository.findEmployeeBySetupID(campaignId);       
       if(emplist!=null) {
    	   return ResponseEntity.status(HttpStatus.SC_OK)
                   .body(emplist); 
       }
       else {
    	   return ResponseEntity.status(HttpStatus.SC_OK)
                   .body(null); 
       }
    }
    	catch(Exception e) {
    		return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR)
                    .body(null); 
    	}
    }             
    

    /**
     * Get Factors by EmployeeID
     */   
    public ResponseEntity<List<HrEvaluationFactor>> getFactorsByEmpId(Integer empId) {       
    	try{    
        List<HrEvaluationFactor> emplist = evaluationSetupRepository.getFactorsByEmpId(empId);       
       if(emplist!=null) {
    	   return ResponseEntity.status(HttpStatus.SC_OK)
                   .body(emplist); 
       }
       else {
    	   return ResponseEntity.status(HttpStatus.SC_OK)
                   .body(null); 
       }
    }
    	catch(Exception e) {
    		return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR)
                    .body(null); 
    	}
    } 
    
    
    /**
     * Get Evaluators by EmployeeID
     */   
    public ResponseEntity<List<EvaluatorDTO>> getEvaluatorsByEmpId(Integer empId) {       
    	try{    
        List<EvaluatorDTO> emplist = evaluationSetupRepository.getEvaluatorsByEmpId(empId);       
       if(emplist!=null) {
    	   return ResponseEntity.status(HttpStatus.SC_OK)
                   .body(emplist); 
       }
       else {
    	   return ResponseEntity.status(HttpStatus.SC_OK)
                   .body(null); 
       }
    }
    	catch(Exception e) {
    		return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR)
                    .body(null); 
    	}
    }          
}
