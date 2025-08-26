package com.drl.service;

import com.drl.entities.HrGrade;

import java.util.List;

public interface HrGradeService {
	
	HrGrade createGrade(HrGrade grade);

	HrGrade updateGrade(HrGrade grade);

	List<HrGrade> getAllGrades();

	void deleteGradeByName(String gradeName);
}
