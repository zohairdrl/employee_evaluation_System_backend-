package com.drl.repositry;

import org.springframework.data.jpa.repository.JpaRepository;
import com.drl.entities.HrGrade;

import java.util.Optional;

public interface HrGradeRepository extends JpaRepository<HrGrade, Integer> {
	
	Optional<HrGrade> findByGrade(String grade);

	void deleteByGrade(String grade);
}
