package com.drl.controller;

import com.drl.entities.HrEvaluationTarget;
import com.drl.service.HrEvaluationTargetService;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
@RestController
@RequestMapping("/api/targets")
@RequiredArgsConstructor
public class HrEvaluationTargetController {

    private final HrEvaluationTargetService service;

    @PostMapping("/create")
    public ResponseEntity<Map<String, String>> create(@RequestBody HrEvaluationTarget dto) {
        try {
            service.createTarget(dto);
            return buildResponse("success", "Evaluation target created successfully.", HttpStatus.CREATED);
        } catch (Exception e) {
            return buildResponse("error", "Failed to create evaluation target: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/update")
    public ResponseEntity<Map<String, String>> update(@RequestBody HrEvaluationTarget dto) {
        try {
            service.updateTarget(dto);
            return buildResponse("success", "Evaluation target updated successfully.", HttpStatus.OK);
        } catch (Exception e) {
            return buildResponse("error", "Failed to update evaluation target: " + e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/delete/{name}")
    public ResponseEntity<Map<String, String>> deleteByName(@PathVariable String name) {
        try {
            String result = service.deleteTarget(name);
            if (result.contains("not found")) {
                return buildResponse("error", result, HttpStatus.NOT_FOUND);
            }
            return buildResponse("success", result, HttpStatus.OK);
        } catch (Exception e) {
            return buildResponse("error", "Error deleting evaluation target: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/list")
    public ResponseEntity<?> listAll() {
        try {
            List<HrEvaluationTarget> targets = service.getAllTargets();
            if (targets.isEmpty()) {
                return buildResponse("error", "No evaluation targets found.", HttpStatus.NOT_FOUND);
            }
            return ResponseEntity.ok(targets);
        } catch (Exception e) {
            return buildResponse("error", "Failed to fetch evaluation targets: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Reusable response builder
    private ResponseEntity<Map<String, String>> buildResponse(String status, String message, HttpStatus httpStatus) {
        Map<String, String> response = new HashMap<>();
        response.put("status", status);
        response.put("message", message);
        return new ResponseEntity<>(response, httpStatus);
    }
}
