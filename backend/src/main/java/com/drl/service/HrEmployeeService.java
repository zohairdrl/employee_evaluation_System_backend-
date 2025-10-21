package com.drl.service;

import com.drl.utils.HrEmployeeDto;
import com.drl.utils.Utils;
import com.drl.entities.HrEmployee;
import com.drl.repositry.HrEmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class HrEmployeeService {

    @Autowired
    private HrEmployeeRepository repository;

    public List<HrEmployeeDto> listAllEmployees() {
        return new ArrayList<>();//repository.findAllProjected();
    }
    
    public List<HrEmployeeDto> getEmployeeByGroup(String group){
    	return repository.getEmployeeByGroup("Working", group);
    	
    }
    
    public List<HrEmployeeDto> getEmployeeByEvaluatrors(int campaignId){
    	int userId = Utils.getCurrentUser().getSerUserId();
    	return repository.getEmployeebyEvaluator(userId, campaignId);    	   	
    }
    
    
}
