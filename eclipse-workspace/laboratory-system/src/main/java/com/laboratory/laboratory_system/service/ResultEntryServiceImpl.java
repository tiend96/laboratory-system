package com.laboratory.laboratory_system.service;

import com.laboratory.laboratory_system.entity.TestResult;
import com.laboratory.laboratory_system.entity.ResultEntry;
import com.laboratory.laboratory_system.repository.TestResultRepository;
import com.laboratory.laboratory_system.repository.ResultEntryRepository;

import java.util.List;

import org.springframework.stereotype.Service;
@Service
public class ResultEntryServiceImpl implements ResultEntryService {
	
	private final TestResultRepository testResultRepository;
	private final ResultEntryRepository resultEntryRepository;
	
	public ResultEntryServiceImpl(
			TestResultRepository testResultRepository,
			ResultEntryRepository resultEntryRepository) {
		this.testResultRepository = testResultRepository;
		this.resultEntryRepository = resultEntryRepository;
	}

	@Override
	public ResultEntry saveResultEntry(ResultEntry resultEntry) {
		
		if(resultEntry == null) {
			throw new RuntimeException("resultEntry can not be empty.");
		}
		if(resultEntry.getTestResult() != null && resultEntry.getTestResult().getId() != null ) {
			TestResult testResult = testResultRepository.findById(resultEntry.getTestResult().getId()).
					orElseThrow( () -> new RuntimeException("No TestResult available."));
			resultEntry.setTestResult(testResult);
		}
		
		return resultEntryRepository.save(resultEntry);
	}

	@Override
	public List<ResultEntry> getAllResultEntry() {
		return resultEntryRepository.findAll();
	}

	@Override
	public ResultEntry getResultEntryById(Long id) {
		return resultEntryRepository.findById(id).
				orElseThrow( () -> new RuntimeException("resultEntry can not be empty."));
	}

	@Override
	public void deleteResultEntry(Long id) {
		if(!resultEntryRepository.existsById(id)) {
			throw new RuntimeException("Cannot delete. No ResultEntry by id: " + id);
		}
		resultEntryRepository.deleteById(id);
		
	}

}
