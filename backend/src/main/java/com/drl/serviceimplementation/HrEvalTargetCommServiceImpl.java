package com.drl.serviceimplementation;


import com.drl.entities.HrEvalTargetComm;
import com.drl.repositry.HrEvalTargetCommRepository;
import com.drl.service.HrEvalTargetCommService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HrEvalTargetCommServiceImpl implements HrEvalTargetCommService {

    @Autowired
    private HrEvalTargetCommRepository repository;

    @Override
    public HrEvalTargetComm getById(Integer id) {
        return repository.findById(id).orElseThrow(() -> new RuntimeException("Record not found with ID: " + id));
    }

    @Override
    public HrEvalTargetComm update(HrEvalTargetComm comm) {
        if (!repository.existsById(comm.getId())) {
            throw new RuntimeException("Cannot update. Record not found.");
        }
        return repository.save(comm);
    }

    @Override
    public void deleteById(Integer id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Record not found.");
        }
        repository.deleteById(id);
    }

    @Override
    public List<HrEvalTargetComm> getAll() {
        return repository.findAll();
    }
    
    @Override
    public HrEvalTargetComm create(HrEvalTargetComm comm) {
        return repository.save(comm);
    }

}
