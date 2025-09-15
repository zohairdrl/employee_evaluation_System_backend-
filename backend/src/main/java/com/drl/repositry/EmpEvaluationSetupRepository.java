package com.drl.repositry;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.drl.entities.EmpEvaluationSetup;
import com.drl.entities.HrEmployee;
import com.drl.entities.HrEvaluationCampaign;
import com.drl.entities.HrEvaluationFactor;
import com.drl.entities.User;
import com.drl.utils.EmployeeEvaluationSetupDTO;
import com.drl.utils.EvaluatorDTO;


public interface EmpEvaluationSetupRepository extends JpaRepository<EmpEvaluationSetup, Integer> {
	
    public abstract boolean existByCampaign_CampaignId(Integer campaignId);
	
	public abstract boolean existsByCampaign_CampaignIdAndEmployee_EmpId(Integer campaignId, Integer empId);


	@Query(value = "select *  from hr_tbl_evaluation_campaign where ser_evaluation_campaign_id "
			+ " in (select distinct(ser_evaluation_campaign_id) from hr_tbl_evaluation_setup) ", nativeQuery = true)
    List<HrEvaluationCampaign> findbyCampaignSetups(); 
	


	@Query(value = "select * from hr_tbl_employee where ser_employee_id in ("
			+ "select ser_employee_id from hr_tbl_evaluation_setup where ser_evaluation_campaign_id = :campaignId)"
			+ "", nativeQuery = true)
	List<HrEmployee> findEmployeeBySetupID(@Param(value = "campaignId") Integer campaignId);
	
	

	@Query(value = "select * from hr_tbl_evaluation_factor where ser_evaluation_factor_id in ("
			+ "select ser_evaluation_factor_id from hr_tbl_evaluation_setup_factors where "
			+ "ser_evaluation_setup_id in (select ser_evaluation_setup_id from hr_tbl_evaluation_setup "
			+ "where ser_employee_id = :employeeId))", nativeQuery = true)
	List<HrEvaluationFactor> getFactorsByEmpId(@Param(value = "employeeId") Integer empId);

	
	
	@Query(value = "select u.txt_user_name as userName, e.evaluator_level from Sysmgr_tbl_users u join hr_tbl_evaluation_setup_evaluators e "
			+ " on u.ser_user_id = e.ser_user_id"
			+ " where u.ser_user_id in ("
			+ " select ser_user_id from hr_tbl_evaluation_setup_evaluators where "
			+ " ser_evaluation_setup_id in (select ser_evaluation_setup_id from hr_tbl_evaluation_setup "
			+ " where ser_employee_id = :employeeId))", nativeQuery = true)
	List<EvaluatorDTO> getEvaluatorsByEmpId(@Param(value = "employeeId") Integer empId);


	
	@Query(value = "	select e.* from hr_tbl_employee e join hr_tbl_evaluation_setup s on s.ser_employee_id = e.ser_employee_id "
			+ "where s.ser_evaluation_setup_id = :ser_emp_id "
			+ "", nativeQuery = true)
	List<HrEmployee> findByEmpId(@Param(value = "ser_emp_id") Integer id);
	
    Optional<EmpEvaluationSetup> findByCampaignAndEmployee(HrEvaluationCampaign campaign, HrEmployee employee);


}
