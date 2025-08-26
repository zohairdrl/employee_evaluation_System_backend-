package com.drl.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.drl.service.HrEmployeeService;
import com.drl.utils.HrEmployeeDto;

@RestController
@RequestMapping("/api/employees")
public class HrEmployeeController {

    @Autowired
    private HrEmployeeService service;

    @GetMapping("/list")
    public List<HrEmployeeDto> getAllEmployees() {
        return service.listAllEmployees();
    }
}
