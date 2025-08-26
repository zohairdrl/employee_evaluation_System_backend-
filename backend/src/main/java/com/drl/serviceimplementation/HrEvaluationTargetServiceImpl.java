package com.drl.serviceimplementation;


import com.drl.entities.HrEvaluationTarget;
import com.drl.repositry.HrEvaluationTargetRepository;
import com.drl.service.HrEvaluationTargetService;

import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class HrEvaluationTargetServiceImpl implements HrEvaluationTargetService {

    @Autowired
    private HrEvaluationTargetRepository repository;

    @Override
    public HrEvaluationTarget createTarget(HrEvaluationTarget target) {
        target.setCreatedDate(LocalDateTime.now());
        target.setModifiedDate(LocalDateTime.now());
        return repository.save(target);
    }

    @Override
    public HrEvaluationTarget updateTarget(HrEvaluationTarget target) {
        Optional<HrEvaluationTarget> optional = repository.findById(target.getId());
        if (optional.isPresent()) {
            HrEvaluationTarget existing = optional.get();
            existing.setTargetName(target.getTargetName());
            existing.setDescription(target.getDescription());
            existing.setAchievement(target.getAchievement());
            existing.setTotalMarks(target.getTotalMarks());
            existing.setMarksObtained(target.getMarksObtained());
            existing.setModifiedDate(LocalDateTime.now());
            return repository.save(existing);
        }
        throw new RuntimeException("Target not found with ID " + target.getId());
    }



    
    @Override
    @Transactional
    public String deleteTarget(String name) {
        Optional<HrEvaluationTarget> targetOpt = repository.findByTargetName(name);
        if (targetOpt.isEmpty()) {
            return "Target with name '" + name + "' not found.";
        }
        repository.deleteByTargetName(name);
        return "Evaluation target with name '" + name + "' deleted successfully.";
    }

    @Override
    public List<HrEvaluationTarget> getAllTargets() {
        return repository.findAll();
    }
}
