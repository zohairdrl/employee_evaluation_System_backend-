package com.drl.repositry;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.drl.entities.EmpEvaluationSetup;
import com.drl.entities.HrEmployee;
import com.drl.entities.HrEvaluationCampaign;


public interface EmpEvaluationSetupRepository extends JpaRepository<EmpEvaluationSetup, Integer> {
	
    
	public abstract boolean existsByCampaign_CampaignIdAndEmployee_EmpId(Integer campaignId, Integer empId);

    
    Optional<EmpEvaluationSetup> findByCampaignAndEmployee(HrEvaluationCampaign campaign, HrEmployee employee);


}
