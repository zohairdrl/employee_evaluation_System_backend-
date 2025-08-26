package com.drl.repositry;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.drl.entities.HrEvaluationFactor;

@Repository
public interface HrEvaluationFactorRepository extends JpaRepository<HrEvaluationFactor, Integer> {

	boolean existsByName(String name); // Optional: to prevent duplicates

	void deleteByName(String name); // Use the Java field name here
}
