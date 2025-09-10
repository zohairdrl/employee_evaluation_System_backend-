package com.drl.repositry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.drl.entities.EvaluationSetupFactor;

@Repository
public interface EvaluationSetupFactorRepository extends JpaRepository<EvaluationSetupFactor, Integer> {

    //boolean existsByEvaluationSetupIdAndFactorId(Integer id, Integer factorId);

}
