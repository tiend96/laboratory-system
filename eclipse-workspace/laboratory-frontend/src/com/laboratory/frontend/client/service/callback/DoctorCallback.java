package com.laboratory.frontend.client.service.callback;


import java.util.List;
import com.laboratory.frontend.client.model.Doctor;

public interface DoctorCallback {

	void onSuccess(List<Doctor> doctors);
	
	void onError(String errorMessage);
}
