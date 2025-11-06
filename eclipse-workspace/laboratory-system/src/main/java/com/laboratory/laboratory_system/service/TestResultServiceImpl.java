package com.laboratory.laboratory_system.service;

import org.springframework.stereotype.Service;
import com.laboratory.laboratory_system.entity.TestOrder;
import com.laboratory.laboratory_system.repository.TestOrderRepository;
import com.laboratory.laboratory_system.entity.TestResult;
import com.laboratory.laboratory_system.repository.TestResultRepository;

import java.util.List;

@Service
public class TestResultServiceImpl implements TestResultService {
	
	private final TestOrderRepository testOrderRepository;
	private final TestResultRepository testResultRepository;
	
	public TestResultServiceImpl(
	        TestOrderRepository testOrderRepository,
	        TestResultRepository testResultRepository
	){
	    this.testOrderRepository = testOrderRepository;
	    this.testResultRepository = testResultRepository;
	}

	@Override
	public TestResult saveTestResult(TestResult testResult) {
		
		if(testResult == null) {
			throw new RuntimeException("test result can not be empty");
		}
		
		if(testResult.getTestOrder() != null && testResult.getTestOrder().getId() != null ) {
			TestOrder testOrder = testOrderRepository.findById(testResult.getTestOrder().getId())
					.orElseThrow( () -> new RuntimeException("TestOrder not Found"));
			testResult.setTestOrder(testOrder);
		}
		
		
		return testResultRepository.save(testResult);
	}

	@Override
	public List<TestResult> getAllTestResults() {
		return testResultRepository.findAll();
	}

	@Override
	public TestResult getTestResultById(Long id) {
		
		return testResultRepository.findById(id)
				.orElseThrow( () -> new RuntimeException("There is no test result with id: " + id));
	}

	@Override
	public void deleteTestResult(Long id) {
		if(!testResultRepository.existsById(id)) {
			throw new RuntimeException("Cannot delete. Test order does not exist by id: " + id);
		}
		testResultRepository.deleteById(id);
	}
	
	

}
