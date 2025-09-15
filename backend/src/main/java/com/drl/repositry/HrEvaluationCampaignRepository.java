package com.drl.repositry;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.drl.entities.HrEvaluationCampaign;

@Repository
public interface HrEvaluationCampaignRepository extends JpaRepository<HrEvaluationCampaign, Integer> {

	boolean existsByName(String name);

	// You can add custom query methods here if needed
	Optional<HrEvaluationCampaign> findById(Integer id);

	Optional<HrEvaluationCampaign> findByName(String name);
	
    List<HrEvaluationCampaign> findByStatusTrue();
    
    @Query(value = "select distinct c from hr_tbl_evaluation_campaign c "
    		+ "join hr_tbl_evaluation_setup s on s.ser_evaluation_campaign_id = c.ser_evaluation_campaign_id "
    		+ "join hr_tbl_evaluation_setup_evaluators e on e.ser_evaluation_setup_id = s.ser_evaluation_setup_id "
    		+ "where e.ser_user_id = :ser_user_id")
    List<HrEvaluationCampaign> findByEvaluators(@Param("ser_user_id") Integer userId);

}
