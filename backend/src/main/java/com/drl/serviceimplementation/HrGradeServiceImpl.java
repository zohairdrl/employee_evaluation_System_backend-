package com.drl.serviceimplementation;


import com.drl.entities.HrGrade;
import com.drl.repositry.HrGradeRepository;
import com.drl.service.HrGradeService;

import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class HrGradeServiceImpl implements HrGradeService {

    @Autowired
    private HrGradeRepository repository;

    @Override
    public HrGrade createGrade(HrGrade grade) {
        LocalDateTime now = LocalDateTime.now();
        grade.setCreatedDate(now);
		grade.setCreatedUserId(1);
		grade.setModifiedUserId(1);
		grade.setMachineIp("");
        
        grade.setStatus(true);
        grade.setModifiedDate(now);
        return repository.save(grade);
    }

    @Override
    public HrGrade updateGrade(HrGrade grade) {
        HrGrade existing = repository.findById(grade.getId())
            .orElseThrow(() -> new RuntimeException("Grade with ID " + grade.getId() + " not found."));
        grade.setCreatedDate(existing.getCreatedDate()); // preserve original createdDate
        grade.setModifiedDate(LocalDateTime.now());
		grade.setModifiedUserId(2);
		grade.setMachineIp("");
        return repository.save(grade);
    }

    @Override
    public List<HrGrade> getAllGrades() {
        return repository.findAll();
    }

    @Override
    @Transactional
    public void deleteGradeByName(String gradeName) {
        repository.deleteByGrade(gradeName);
    }
}
