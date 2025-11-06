package com.laboratory.frontend.client.service.callback;

import java.util.List;

import com.laboratory.frontend.client.model.TestOrder;

public interface TestOrderCallback {
	
	void onSuccess(List<TestOrder> testOrder);
	
	void onError(String errorMessage);

}
