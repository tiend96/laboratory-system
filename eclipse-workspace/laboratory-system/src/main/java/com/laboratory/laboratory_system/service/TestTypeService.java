package com.laboratory.laboratory_system.service;

import com.laboratory.laboratory_system.entity.TestType;
import java.util.List;

public interface TestTypeService {
	
	TestType saveTestType(TestType testType);
	
	List<TestType> getAllTestTypes();
	
	TestType getTestTypeById(Long id);
	
	void deleteTestType(Long id);

}
