package com.laboratory.laboratory_system.service;

import com.laboratory.laboratory_system.entity.TestType;
import com.laboratory.laboratory_system.repository.TestTypeRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TestTypeServiceImpl implements TestTypeService {
	
	private final TestTypeRepository testTypeRepository;
	
	public TestTypeServiceImpl(TestTypeRepository testTypeRepository) {
	        this.testTypeRepository = testTypeRepository;
	    }

	@Override
	public TestType saveTestType(TestType testType) {
		if(testType == null) {
			throw new RuntimeException ("testType field is empty");
		}
		return testTypeRepository.save(testType);
	}

	@Override
	public List<TestType> getAllTestTypes() {
		return testTypeRepository.findAll();
	}

	@Override
	public TestType getTestTypeById(Long id) {
		return testTypeRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Test not found by id: " + id));
	}

	@Override
	public void deleteTestType(Long id) {
		if(!testTypeRepository.existsById(id)) {
			throw new RuntimeException("Can not delete. There is no testType with Id: " + id);
		}
		testTypeRepository.deleteById(id);
		
	}


}
