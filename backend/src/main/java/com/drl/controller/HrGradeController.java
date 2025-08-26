package com.drl.controller;

import com.drl.entities.HrGrade;
import com.drl.service.HrGradeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/grade")
public class HrGradeController {

    @Autowired
    private HrGradeService gradeService;

    @PostMapping("/create")
    public ResponseEntity<?> createGrade(@RequestBody HrGrade grade) {
        HrGrade created = gradeService.createGrade(grade);
        return ResponseEntity.ok("Grade created successfully with ID: " + created.getId());
    }

    @PutMapping("/update")
    public ResponseEntity<?> updateGrade(@RequestBody HrGrade grade) {
        HrGrade updated = gradeService.updateGrade(grade);
        return ResponseEntity.ok("Grade updated successfully.");
    }

    @GetMapping("/list")
    public ResponseEntity<List<HrGrade>> listGrades() {
        return ResponseEntity.ok(gradeService.getAllGrades());
    }

    @DeleteMapping("/delete/{gradeName}")
    public ResponseEntity<?> deleteGrade(@PathVariable String gradeName) {
        gradeService.deleteGradeByName(gradeName);
        return ResponseEntity.ok("Grade deleted successfully.");
    }
}
