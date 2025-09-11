package com.drl.repositry;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.drl.entities.EmpEvaluationSetup;
import com.drl.entities.HrEmployee;
import com.drl.entities.HrEvaluationCampaign;
import com.drl.utils.EmployeeEvaluationSetupDTO;


public interface EmpEvaluationSetupRepository extends JpaRepository<EmpEvaluationSetup, Integer> {
	
    
	public abstract boolean existsByCampaign_CampaignIdAndEmployee_EmpId(Integer campaignId, Integer empId);

	@Query(value = "select distinct(c.txt_name) from hr_tbl_evaluation_setup s\r\n"
			+ "join hr_tbl_evaluation_campaign c on c.ser_evaluation_campaign_id = s.ser_evaluation_campaign_id ", nativeQuery = true)
    List<String> findbyCampaignSetups(); 
	
	@Query(value = "select distinct(c.txt_name) from hr_tbl_evaluation_setup s\r\n"
			+ "join hr_tbl_evaluation_campaign c on c.ser_evaluation_campaign_id = s.ser_evaluation_campaign_id "
			+ "where s.ser_evaluation_setup_id = :id", nativeQuery = true)
	String findByID(@Param(value = "id") Integer id);
	
	@Query(value = "	select e.* from hr_tbl_employee e join hr_tbl_evaluation_setup s on s.ser_employee_id = e.ser_employee_id "
			+ "where s.ser_evaluation_setup_id = :ser_emp_id "
			+ "", nativeQuery = true)
	List<HrEmployee> findByEmpId(@Param(value = "ser_emp_id") Integer id);
	
    Optional<EmpEvaluationSetup> findByCampaignAndEmployee(HrEvaluationCampaign campaign, HrEmployee employee);


}
