package com.drl.service;

import com.drl.entities.HrEvalTargetComm;
import java.util.List;

public interface HrEvalTargetCommService {
    HrEvalTargetComm getById(Integer id);
    HrEvalTargetComm update(HrEvalTargetComm comm);
    void deleteById(Integer id);
    List<HrEvalTargetComm> getAll();
    HrEvalTargetComm create(HrEvalTargetComm comm);

}
