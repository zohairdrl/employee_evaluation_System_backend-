package com.drl.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.drl.config.AppConstantUtil;
import com.drl.entities.HrEmployee;
import com.drl.entities.HrEvaluationFactor;
import com.drl.service.HrEmployeeService;
import com.drl.utils.HrEmployeeDto;

@RestController
@RequestMapping(AppConstantUtil.EMPLOYEE_PATH)
public class HrEmployeeController {

    @Autowired
    private HrEmployeeService service;

    @GetMapping("/list")
    public List<HrEmployeeDto> getAllEmployees() {
        return service.listAllEmployees();
    }
    
	
	  @GetMapping("/getActive") public ResponseEntity<?>  getActiveCampaign(@RequestParam String group) throws Exception {
	   try 
	  { 
		  List<HrEmployeeDto> employeeList = service.getEmployeeByGroup(group); 
		if (employeeList.isEmpty()) { 
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "No active campaigns found with the given name")); 
			} return ResponseEntity.ok(employeeList); 
			} 
			catch (Exception e) { 
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "An error occurred while fetching active campaigns")); 
			}
	  }
	 
	  @GetMapping("/getByEvaluators/{campaignId}")
	  public ResponseEntity<?> getEmployeeByEvaluators(@PathVariable Integer campaignId) {
		  try 
		  { 
			  List<HrEmployeeDto> employeeList = service.getEmployeeByEvaluatrors(campaignId); 
			if (employeeList.isEmpty()) { 
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "No active campaigns found with the given name")); 
				} return ResponseEntity.ok(employeeList); 
				} 
				catch (Exception e) { 
					System.out.println(e);
				return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "An error occurred while fetching active campaigns")); 
				}
	  }
	  

}
