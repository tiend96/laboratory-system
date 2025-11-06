package com.laboratory.laboratory_system.service;

import java.util.List;

import com.laboratory.laboratory_system.entity.ResultEntry;

public interface ResultEntryService {
	
	ResultEntry saveResultEntry(ResultEntry resultEntry);
	
	List<ResultEntry> getAllResultEntry();
	
	ResultEntry getResultEntryById(Long id);
	
	void deleteResultEntry(Long id);
	

}
