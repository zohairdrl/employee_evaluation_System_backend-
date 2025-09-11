package com.drl.repositry;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.drl.entities.EvaluationSetupEvaluator;
import com.drl.utils.EvaluatorDTO;

@Repository
public interface EvaluationSetupEvaluatorRepository extends JpaRepository<EvaluationSetupEvaluator, Integer> {

	@Query(value = "select e.txt_user_name as userName, s.evaluator_level from sysmgr_tbl_users e join hr_tbl_evaluation_setup_evaluators s "
			+ "on s.ser_user_id = e.ser_user_id "
			+ "where s.ser_evaluation_setup_id = :ser_evaluation_setup_id "
			+ "", nativeQuery = true)
	List<EvaluatorDTO> findEvaluatorsBySetupId(@Param (value = "ser_evaluation_setup_id") Integer id);
    //boolean existsByEvaluationSetupIdAndEvaluatorIdAndEvaluatorLevel(Integer evaluationSetupId,
                                                                   // Integer evaluatorId,
                                                                   // Integer evaluatorLevel);
}

