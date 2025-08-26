package com.drl.repositry;


import com.drl.entities.HrEvaluationTarget;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface HrEvaluationTargetRepository extends JpaRepository<HrEvaluationTarget, Integer> {
	Optional<HrEvaluationTarget> findByTargetName(String targetName);
	void deleteByTargetName(String targetName);

}
