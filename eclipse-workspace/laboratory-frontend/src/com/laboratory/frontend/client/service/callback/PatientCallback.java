package com.laboratory.frontend.client.service.callback;

import java.util.List;

import com.laboratory.frontend.client.model.Patient;


public interface PatientCallback {
	
	void onSuccess(List<Patient> patients);
	
	void onError(String errorMessage);

}
