package com.drl.repositry;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.drl.entities.EvaluationSetupFactor;
import com.drl.entities.HrEvaluationFactor;

@Repository
public interface EvaluationSetupFactorRepository extends JpaRepository<EvaluationSetupFactor, Integer> {

	@Query(value = "select e.* from hr_tbl_evaluation_factor e join hr_tbl_evaluation_setup_factors s on s.ser_evaluation_factor_id = e.ser_evaluation_factor_id "
			+ "where s.ser_evaluation_setup_id = :ser_evaluation_setup_id "
			+ "", nativeQuery = true)
	List<HrEvaluationFactor> findByEvaluationSetupID(@Param (value = "ser_evaluation_setup_id") Integer id);
    //boolean existsByEvaluationSetupIdAndFactorId(Integer id, Integer factorId);

}
