package com.drl.controller;

import com.drl.entities.HrEvalTargetComm;
import com.drl.service.HrEvalTargetCommService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/eval-target-comments")
public class HrEvalTargetCommController {

	@PostMapping("/create")
	public ResponseEntity<String> createEvaluationComment(@RequestBody HrEvalTargetComm comment) {
	    try {
	        service.create(comment);
	        return ResponseEntity.ok("✔️ Comment created successfully.");
	    } catch (Exception e) {
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                .body("❌ Failed to create comment: " + e.getMessage());
	    }
	}

    @Autowired
    private HrEvalTargetCommService service;

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Integer id) {
        try {
            HrEvalTargetComm data = service.getById(id);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "✔️ Record retrieved successfully.",
                "data", data
            ));
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                "success", false,
                "message", ex.getMessage()
            ));
        }
    }


    @PutMapping("/update")
    public ResponseEntity<String> updateEvaluationComment(@RequestBody HrEvalTargetComm updatedComment) {
        try {
            HrEvalTargetComm existing = service.getById(updatedComment.getId());

            if (existing == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("❌ Comment with ID " + updatedComment.getId() + " not found.");
            }

            // Set fields to be updated
            existing.setEmployeeId(updatedComment.getEmployeeId());
            existing.setEvaluationCampaignId(updatedComment.getEvaluationCampaignId());
            existing.setIsDiscussed(updatedComment.getIsDiscussed());
            existing.setDate(updatedComment.getDate());
            existing.setRemarks(updatedComment.getRemarks());

            service.update(existing);

            return ResponseEntity.ok("✔️ Comment updated successfully.");

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Failed to update comment: " + e.getMessage());
        }
    }


    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteEvaluationComment(@PathVariable Integer id) {
        try {
            service.deleteById(id);
            return ResponseEntity.ok("✔️ Comment deleted successfully.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Failed to delete comment: " + e.getMessage());
        }
    }


    @GetMapping("/list")
    public List<HrEvalTargetComm> getAll() {
        return service.getAll();
    }
}
