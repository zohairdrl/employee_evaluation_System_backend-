package com.drl.repositry;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.drl.entities.EvaluationSetupEvaluator;

@Repository
public interface EvaluationSetupEvaluatorRepository extends JpaRepository<EvaluationSetupEvaluator, Integer> {

    //boolean existsByEvaluationSetupIdAndEvaluatorIdAndEvaluatorLevel(Integer evaluationSetupId,
                                                                   // Integer evaluatorId,
                                                                   // Integer evaluatorLevel);
}

