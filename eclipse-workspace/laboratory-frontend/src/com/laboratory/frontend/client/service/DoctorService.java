package com.laboratory.frontend.client.service;

import com.google.gwt.http.client.Request;
import com.google.gwt.http.client.RequestBuilder;
import com.google.gwt.http.client.RequestCallback;
import com.google.gwt.http.client.RequestException;
import com.google.gwt.http.client.Response;
import com.google.gwt.json.client.JSONArray;
import com.google.gwt.json.client.JSONObject;
import com.google.gwt.json.client.JSONParser;
import com.google.gwt.json.client.JSONString;
import com.google.gwt.json.client.JSONValue;
import com.google.gwt.user.client.ui.Label;
import com.laboratory.frontend.client.service.callback.DoctorCallback;
import com.laboratory.frontend.client.service.callback.PatientCallback;
import com.laboratory.frontend.client.model.Doctor;
import com.laboratory.frontend.client.model.Patient;

import java.util.List;
import java.util.ArrayList;

public class DoctorService {
	
	private static String url = "http://localhost:8080/api/doctors";
	
	RequestBuilder builder = new RequestBuilder(RequestBuilder.GET, url);
	
	public void getAllDoctors(DoctorCallback callback) {
			
			
			RequestBuilder builder = new RequestBuilder(RequestBuilder.GET, url);
			
			try {
				builder.sendRequest(null, new RequestCallback() {
					@Override
					public void onResponseReceived(Request request, Response response) {
						
						try {
							String jsonText = response.getText();
							List<Doctor> patients = parseDoctors(jsonText);
							
							callback.onSuccess(patients);
						} catch (Exception e) {
			                    callback.onError("Parse-Fehler: " + e.getMessage());
							}
					}
					@Override 
					public void onError(Request request, Throwable exception) {
						callback.onError("Request-Fehler: " + exception.getMessage());
					}
				});
				
				} catch (RequestException e) {
					callback.onError("Exception: " + e.getMessage());
			}
			
	}
	
	public void searchDoctors(String searchTerm, DoctorCallback callback) {
		
		String searchUrl = url + "?search=" + searchTerm;
		
		RequestBuilder builder = new RequestBuilder(RequestBuilder.GET, searchUrl);
		
		try {
			builder.sendRequest(null, new RequestCallback(){
				@Override
				public void onResponseReceived(Request request, Response response) {
					try {
						String jsonText = response.getText();
						List<Doctor> doctors = parseDoctors(jsonText);
						
						callback.onSuccess(doctors);
					}catch(Exception e) {
						callback.onError("Parse-Fehler: " + e.getMessage());
					}
				}
				
				@Override
				public void onError(Request request, Throwable exception) {
					callback.onError("Request-Fehler: " + exception.getMessage());
				}
			});
			
		}catch(Exception e) {
			callback.onError("Exception: " + e.getMessage());
			
		}
		
	}
	
public void createDoctor(Doctor doctor, DoctorCallback callback) {
		
		RequestBuilder builder = new RequestBuilder(RequestBuilder.POST, url);
		
		builder.setHeader("Content-Type", "application/json");
		
		try {
			
			JSONObject jsonObject = new JSONObject();
			jsonObject.put("firstName", new JSONString(doctor.getFirstName()));
			jsonObject.put("lastName", new JSONString(doctor.getLastName()));
			jsonObject.put("practiceName", new JSONString(doctor.getPracticeName()));
			jsonObject.put("email", new JSONString(doctor.getEmail()));
			jsonObject.put("phone", new JSONString(doctor.getPhone()));
			
			String jsonData = jsonObject.toString();
			
			builder.sendRequest(jsonData, new RequestCallback() {
				@Override
				public void onResponseReceived(Request request, Response response) {
					
					if(response.getStatusCode() == 200 || response.getStatusCode() == 201) {
						try {
							String jsonText = response.getText();
							JSONValue jsonValue = JSONParser.parseStrict(jsonText);
							JSONObject doctorJson = jsonValue.isObject();
							
							if(doctorJson != null) {
								Long id = (long) doctorJson.get("id").isNumber().doubleValue();
								String firstName = doctorJson.get("firstName").isString().stringValue();
								String lastName = doctorJson.get("lastName").isString().stringValue();
								String practiceName = doctorJson.get("practiceName").isString().stringValue();
								String email = doctorJson.get("email").isString().stringValue();
								String phone = doctorJson.get("phone").isString().stringValue();
								
								Doctor createdDoctor = new Doctor(id, firstName, lastName, practiceName, email, phone);	
								
								List<Doctor> result = new ArrayList<>();
								result.add(createdDoctor);
								callback.onSuccess(result);
							}
							
						}catch(Exception e) {
							callback.onError("Parse-Fehler: " + e.getMessage());
						}
					} else {
						callback.onError("Fehler beim Erstellen: HTTP " + response.getStatusCode());
					}
				}
				@Override 
	            public void onError(Request request, Throwable exception) {
	                callback.onError("Request-Fehler: " + exception.getMessage());
	            }
			});
			
		}catch(Exception e) {
			callback.onError("Exception: " + e.getMessage());
		}
	
	}

	public void updateDoctor(Long id, Doctor doctor, DoctorCallback callback) {
		String editUrl = url + "/" + id;
		
		RequestBuilder builder = new RequestBuilder(RequestBuilder.PUT, editUrl);
		builder.setHeader("Content-Type", "application/json");
		
		String jsonData = DoctorToJson(doctor);
			    
			    try {
			        builder.sendRequest(jsonData, new RequestCallback() {
			            @Override
			            public void onResponseReceived(Request request, Response response) {
			                if (response.getStatusCode() == 200) {
			                    try {
			                        String jsonText = response.getText();
			                        JSONValue jsonValue = JSONParser.parseStrict(jsonText);
			                        JSONObject doctorJson = jsonValue.isObject();
			                        
			                        if(doctorJson != null) {
			                            Long id = (long) doctorJson.get("id").isNumber().doubleValue();
			                            String firstName = doctorJson.get("firstName").isString().stringValue();
			                            String lastName = doctorJson.get("lastName").isString().stringValue();
			                            String practiceName = doctorJson.get("practiceName").isString().stringValue();
			                            String email = doctorJson.get("email").isString().stringValue();
			                            String phone = doctorJson.get("phone").isString().stringValue();
			                            
			                            Doctor updatedDoctor = new Doctor(id, firstName, lastName, practiceName, email, phone);
			                            
			                            List<Doctor> result = new ArrayList<>();
			                            result.add(updatedDoctor);
			                            callback.onSuccess(result);
			                        }
			                    } catch(Exception e) {
			                        callback.onError("Parse-Fehler: " + e.getMessage());
			                    }
			                } else {
			                    callback.onError("Update fehlgeschlagen: HTTP " + response.getStatusCode());
			                }
			            }
			            
			            @Override
			            public void onError(Request request, Throwable exception) {
			                callback.onError("Netzwerkfehler: " + exception.getMessage());
			            }
			        });
			    } catch (RequestException e) {
			        callback.onError("Request Exception: " + e.getMessage());
			    }
	}
	
	private String DoctorToJson(Doctor doctor) {
	    JSONObject jsonObject = new JSONObject();
	    
	    if (doctor.getId() != null) {
	        jsonObject.put("id", new JSONString(String.valueOf(doctor.getId())));
	    }
	    jsonObject.put("firstName", new JSONString(doctor.getFirstName()));
	    jsonObject.put("lastName", new JSONString(doctor.getLastName()));
	    jsonObject.put("practiceName", new JSONString(doctor.getPracticeName()));
	    jsonObject.put("email", new JSONString(doctor.getEmail()));
	    jsonObject.put("phone", new JSONString(doctor.getPhone()));
	    
	    return jsonObject.toString();
	}
	

	public void deleteDoctor(Long id, DoctorCallback callback) {
		String deleteURL = url + "/" + id;
		
		RequestBuilder builder = new RequestBuilder(RequestBuilder.DELETE, deleteURL);
		
		try {
			
			builder.sendRequest(null, new RequestCallback() {
				
				@Override
				public void onResponseReceived(Request request, Response response) {
					if (response.getStatusCode() == 200) {
						callback.onSuccess(new ArrayList<Doctor>());
					} else {
						callback.onError("Löschen fehlgeschlagen: HTPP " + response.getStatusCode());
					}
				}
				
				@Override 
				public void onError(Request request, Throwable exception){
					callback.onError("Netzwerkfehler: " + exception.getMessage());
					
				}
			});
			
		}catch(RequestException e) {
			callback.onError("Request Exception: " + e.getMessage());
		}
	}
	
	
	private List<Doctor> parseDoctors(String jsonText){
		
		List<Doctor> doctors = new ArrayList<>();
		
		JSONValue jsonValue = JSONParser.parseStrict(jsonText);
		JSONArray jsonArray = jsonValue.isArray();
		
		if(jsonArray != null) {
			for(int i = 0; i < jsonArray.size(); i++) {
				JSONObject doctorJson = jsonArray.get(i).isObject();
				
				if(doctorJson != null) {
					Long id = (long) doctorJson.get("id").isNumber().doubleValue();
					String firstName = doctorJson.get("firstName").isString().stringValue();
					String lastName = doctorJson.get("lastName").isString().stringValue();
					String practiceName = doctorJson.get("practiceName").isString().stringValue();
					String email = doctorJson.get("email").isString().stringValue();
					String phone = doctorJson.get("phone").isString().stringValue();
					
					Doctor doctor = new Doctor(id, firstName, lastName, practiceName, email, phone);
					doctors.add(doctor);
				}
			}
		}
		return doctors;
	}
	

}
