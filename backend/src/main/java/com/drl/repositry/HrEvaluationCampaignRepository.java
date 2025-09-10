package com.drl.repositry;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.drl.entities.HrEvaluationCampaign;

@Repository
public interface HrEvaluationCampaignRepository extends JpaRepository<HrEvaluationCampaign, Integer> {

	boolean existsByName(String name);

	// You can add custom query methods here if needed
	Optional<HrEvaluationCampaign> findById(Integer id);

	Optional<HrEvaluationCampaign> findByName(String name);
	
    List<HrEvaluationCampaign> findByStatusTrue();

}
