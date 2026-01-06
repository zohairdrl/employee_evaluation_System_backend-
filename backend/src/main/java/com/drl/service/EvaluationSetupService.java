package com.drl.service;

import lombok.RequiredArgsConstructor;

import org.apache.http.HttpStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.drl.entities.EmpEvaluationSetup;
import com.drl.entities.EvaluationGrades;
import com.drl.entities.EvaluationSetupEvaluator;
import com.drl.entities.EvaluationSetupFactor;
import com.drl.entities.EvaluatorEvaluation;
import com.drl.entities.HrEmployee;
import com.drl.entities.HrEvaluationCampaign;
import com.drl.entities.HrEvaluationFactor;
import com.drl.entities.User;
import com.drl.repositry.EmpEvaluationSetupRepository;
import com.drl.repositry.EvaluationGradeRepository;
import com.drl.repositry.EvaluationSetupEvaluatorRepository;
import com.drl.repositry.EvaluationSetupFactorRepository;
import com.drl.repositry.EvaluatorEvaluationRepository;
import com.drl.repositry.HrEmployeeRepository;
import com.drl.repositry.HrEvaluationCampaignRepository;
import com.drl.repositry.HrEvaluationFactorRepository;
import com.drl.repositry.UserRepository;
import com.drl.utils.EmployeeEvaluationSetupDTO;
import com.drl.utils.EvaluationGradesDTO;
import com.drl.utils.EvaluationSetupResponse;
import com.drl.utils.EvaluatorDTO;
import com.drl.utils.HrEmployeeDto;
import com.drl.utils.Utils;

import java.sql.SQLException;
import java.time.LocalDateTime;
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
    private final EvaluationGradeRepository gradeRepository;
    private final EvaluatorEvaluationRepository evaluatorEvlauationRepository;
    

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
                setup.setFinsihDate(dto.getFinishDate());
                setup.setCalculationMethod(dto.getCalculationMethod());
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
                        ese.setBlnEvaluate("false");
                        ese.setEvaluatorLevel(evaluatorDTO.getEvaluatorLevel());

                        evaluatorRepository.save(ese);
                    }
                }
                
                //Save Evaluation Setup Grades
                if(dto.getGradelist()!= null && !dto.getGradelist().isEmpty()) {
                	for(EvaluationGradesDTO gradeDto: dto.getGradelist()) {
                        EvaluationGrades grade = new EvaluationGrades();
                        grade.setGrade(gradeDto.getGrade());
                        grade.setInitialMarks(gradeDto.getInitialMarks());
                        grade.setFinalMarks(gradeDto.getFinalMarks());
                        grade.setDescription(gradeDto.getDescription());                        
                        // attach parent setup entity
                        grade.setEvaluationSetup(setup);
                		gradeRepository.save(grade);
                	}
                }
            }
    }

    @Transactional
    public void updateEvaluationSetup(EmployeeEvaluationSetupDTO dto) {
    	try{
    		HrEmployee emp = null ;
    	if(!dto.getEmplist().isEmpty()) {
    	 emp = dto.getEmplist().get(0);
    	 //emp = employeeRepository.findByEmployeeId(emp.getEmployeeId());
    	System.out.println("emp id is :::::::::::::::"+emp.getEmpId());    	}
        Optional<HrEvaluationCampaign> campaign = evaluationCampaignRepository.findByName(dto.getEvaluationCampaign());
        // Find setup record
        Optional<EmpEvaluationSetup> optionalSetup = evaluationSetupRepository.findByCampaignAndEmployee(campaign.get(), emp);
        if (optionalSetup.isEmpty()) {
        	
            throw new IllegalStateException("Campaign is not found with Active Status");
        }
        EmpEvaluationSetup setup = optionalSetup.get();
        // Check if it's safe to delete
        boolean canDelete = evaluatorEvlauationRepository.shouldProceedWithEvaluation(setup.getId());
        if (canDelete) {
        	//Update the factors 
        	if (dto.getFactorlist() != null && !dto.getFactorlist().isEmpty()) {
        		factorSetupRepository.deleteBySetupId(setup.getId());        		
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
            	evaluatorRepository.deleteBySetupId(setup.getId());
                for (EvaluatorDTO evaluatorDTO : dto.getEvaluatorlist()) {
                    User evaluator = userRepoistory.findByTxtUserName(evaluatorDTO.getUserName())
                            .orElseThrow(() -> new IllegalArgumentException("Evaluator not found: " + evaluatorDTO.getUserName()));
                    EvaluationSetupEvaluator ese = new EvaluationSetupEvaluator();
                    ese.setEvaluationSetup(setup);
                    ese.setEvaluator(evaluator);
                    ese.setBlnEvaluate("false");
                    ese.setEvaluatorLevel(evaluatorDTO.getEvaluatorLevel());
                    evaluatorRepository.save(ese);
                }
            }       	        	       	
        }else {
            throw new IllegalStateException("Cannot update setup. It is being used in evaluations.");
        }
    	}catch(Exception e) {
    		e.printStackTrace();
            throw new IllegalStateException("Internal Server Error");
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
    public ResponseEntity<List<HrEmployeeDto>> getSetupById(Integer campaignId) {       
    	try{    
        List<HrEmployeeDto> emplist = evaluationSetupRepository.findEmployeeBySetupID(campaignId);       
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
    public ResponseEntity<List<HrEvaluationFactor>> getFactorsByEmpId(Integer empId, Integer campaignId) {       
    	try{    
        List<HrEvaluationFactor> emplist = evaluationSetupRepository.getFactorsByEmpId(empId, campaignId);       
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
    public ResponseEntity<List<EvaluatorDTO>> getEvaluatorsByEmpId(Integer empId, Integer campaignId) {       
    	try{    
        List<EvaluatorDTO> emplist = evaluationSetupRepository.getEvaluatorsByEmpId(empId, campaignId);       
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
    public ResponseEntity<List<EvaluationSetupResponse>> getEmpbyEvaluators() {       
    	try{  
    		int ser_user_id = Utils.getCurrentUser().getSerUserId();
        List<EvaluationSetupResponse> emplist = evaluationSetupRepository.findByEvaluators_serUserId(ser_user_id);       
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
     * Delete the employee from emplyeeevaluationSetup
     */
    @Transactional
    public ResponseEntity<Object> deleteEmployeeSrtup(Integer employeeId, Integer campaignId) {
        try {
            HrEmployee employee = new HrEmployee();
            employee.setEmpId(employeeId);

            HrEvaluationCampaign campaign = new HrEvaluationCampaign();
            campaign.setCampaignId(campaignId);

            // Find setup record
            Optional<EmpEvaluationSetup> optionalSetup = evaluationSetupRepository.findByCampaignAndEmployee(campaign, employee);

            if (optionalSetup.isEmpty()) {
                return ResponseEntity.status(HttpStatus.SC_NOT_FOUND)
                                     .body("Employee setup not found for the given employeeId and campaignId.");
            }

            EmpEvaluationSetup setup = optionalSetup.get();

            // Check if it's safe to delete
            boolean canDelete = evaluatorEvlauationRepository.shouldProceedWithEvaluation(setup.getId());
            if (canDelete) {
            	int a = evaluatorRepository.deleteBySetupId(setup.getId());
            	a = factorSetupRepository.deleteBySetupId(setup.getId());
                evaluationSetupRepository.delete(setup);
                return ResponseEntity.ok("Employee setup deleted successfully.");
            } else {
                return ResponseEntity.status(HttpStatus.SC_CONFLICT)
                                     .body("Cannot delete setup. It is being used in evaluations.");
            }

        } catch (Exception e) {
            // Log error (you should use a logger in production)
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR)
                                 .body("An error occurred while trying to delete the employee setup.");
        }
    }

    
    
    public ResponseEntity<Object> deleteFactorsSetup(Integer employeeId, Integer campaignId, Integer factorId) {
        try {
            HrEmployee employee = new HrEmployee();
            employee.setEmpId(employeeId);

            HrEvaluationCampaign campaign = new HrEvaluationCampaign();
            campaign.setCampaignId(campaignId);

            // Find setup record
            Optional<EmpEvaluationSetup> optionalSetup = evaluationSetupRepository.findByCampaignAndEmployee(campaign, employee);

            if (optionalSetup.isEmpty()) {
                return ResponseEntity.status(HttpStatus.SC_NOT_FOUND)
                                     .body("Employee setup not found for the given employeeId and campaignId.");
            }

            EmpEvaluationSetup setup = optionalSetup.get();

            // Check if it's safe to delete
            boolean canDelete = evaluatorEvlauationRepository.shouldProceedWithEvaluation(setup.getId());
            if (canDelete) {
            	factorSetupRepository.deleteFctorsBySetupId(setup.getId(), factorId );
                return ResponseEntity.ok("Factor deleted successfully.");
            } else {
                return ResponseEntity.status(HttpStatus.SC_CONFLICT)
                                     .body("Cannot delete Factor. It is being used in evaluations.");
            }

        } catch (Exception e) {
            // Log error (you should use a logger in production)
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR)
                                 .body("An error occurred while trying to delete the Factor.");
        }
    }
    
    
    public ResponseEntity<Object> deleteEvaluators(Integer employeeId, Integer campaignId, String user_name) {
        try {
            HrEmployee employee = new HrEmployee();
            employee.setEmpId(employeeId);

            HrEvaluationCampaign campaign = new HrEvaluationCampaign();
            campaign.setCampaignId(campaignId);

            // Find setup record
            Optional<EmpEvaluationSetup> optionalSetup = evaluationSetupRepository.findByCampaignAndEmployee(campaign, employee);

            if (optionalSetup.isEmpty()) {
                return ResponseEntity.status(HttpStatus.SC_NOT_FOUND)
                                     .body("Employee setup not found for the given employeeId and campaignId.");
            }

            EmpEvaluationSetup setup = optionalSetup.get();

            // Check if it's safe to delete
            boolean canDelete = evaluatorEvlauationRepository.shouldProceedWithEvaluation(setup.getId());
            if (canDelete) {
            	Optional<User> user = userRepoistory.findByTxtUserName(user_name);
            	evaluatorRepository.deleteevaluatorsBySetupId(setup.getId(), user.get().getSerUserId());
            	
                return ResponseEntity.ok("Evaluators setup deleted successfully.");
            } else {
                return ResponseEntity.status(HttpStatus.SC_CONFLICT)
                                     .body("Cannot delete setup. It is being used in evaluations.");
            }

        } catch (Exception e) {
            // Log error (you should use a logger in production)
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR)
                                 .body("An error occurred while trying to delete the Evaluator.");
        }
    }


}
