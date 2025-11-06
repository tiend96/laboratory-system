package com.laboratory.frontend.client.service.callback;

import java.util.List;

import com.laboratory.frontend.client.model.TestResult;

public interface TestResultCallback {
	
	void onSuccess(List<TestResult> testResult);
	
	void onError(String errorMessage);


}
