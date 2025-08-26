package com.drl.service;

import com.drl.utils.HrEmployeeDto;
import com.drl.repositry.HrEmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HrEmployeeService {

    @Autowired
    private HrEmployeeRepository repository;

    public List<HrEmployeeDto> listAllEmployees() {
        return repository.findAllProjected();
    }
}
