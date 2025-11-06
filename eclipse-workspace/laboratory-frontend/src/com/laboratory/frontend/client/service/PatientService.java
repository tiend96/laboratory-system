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
import com.laboratory.frontend.client.service.callback.PatientCallback;
import com.laboratory.frontend.client.model.Patient;
import java.util.List;
import java.util.ArrayList;

public class PatientService {
		
	private static String url = "http://localhost:8080/api/patients";
	
	public void getAllPatients(PatientCallback callback) {
		
		
		RequestBuilder builder = new RequestBuilder(RequestBuilder.GET, url);
		
		try {
			builder.sendRequest(null, new RequestCallback() {
				@Override
				public void onResponseReceived(Request request, Response response) {
					
					try {
						String jsonText = response.getText();
						List<Patient> patients = parsePatients(jsonText);
						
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
	
	
	public void searchPatients(String searchTerm, PatientCallback callback) {
	    
	    String searchUrl = url + "?search=" + searchTerm;
	    
	    RequestBuilder builder = new RequestBuilder(RequestBuilder.GET, searchUrl);
	    
	    try {
	        builder.sendRequest(null, new RequestCallback() {
	            @Override
	            public void onResponseReceived(Request request, Response response) {
	                
	                try {
	                    String jsonText = response.getText();
	                    List<Patient> patients = parsePatients(jsonText);
	                    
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
	
	public void createPatient(Patient patient, PatientCallback callback) {
		
		RequestBuilder builder = new RequestBuilder(RequestBuilder.POST, url);
		
		builder.setHeader("Content-Type", "application/json");
		
		try {
			
			JSONObject jsonObject = new JSONObject();
			jsonObject.put("firstName", new JSONString(patient.getFirstName()));
			jsonObject.put("lastName", new JSONString(patient.getLastName()));
			jsonObject.put("dateOfBirth", new JSONString(patient.getDateOfBirth()));
			jsonObject.put("gender", new JSONString(patient.getGender()));
			
			String jsonData = jsonObject.toString();
			
			builder.sendRequest(jsonData, new RequestCallback() {
				@Override
				public void onResponseReceived(Request request, Response response) {
					
					if(response.getStatusCode() == 200 || response.getStatusCode() == 201) {
						try {
							String jsonText = response.getText();
							JSONValue jsonValue = JSONParser.parseStrict(jsonText);
							JSONObject patientJson = jsonValue.isObject();
							
							if(patientJson != null) {
								Long id = (long) patientJson.get("id").isNumber().doubleValue();
								String firstName = patientJson.get("firstName").isString().stringValue();
								String lastName = patientJson.get("lastName").isString().stringValue();
								String dateOfBirth = patientJson.get("dateOfBirth").isString().stringValue();
								String gender = patientJson.get("gender").isString().stringValue();
								
								Patient createdPatient = new Patient(id, firstName, lastName, dateOfBirth, gender);
								
								List<Patient> result = new ArrayList<>();
								result.add(createdPatient);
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
	
	public void updatePatient(Long id, Patient patient, PatientCallback callback) {
	    String editUrl = url + "/" + id;
	    
	    RequestBuilder builder = new RequestBuilder(RequestBuilder.PUT, editUrl);
	    builder.setHeader("Content-Type", "application/json");
	    
	    String jsonData = patientToJson(patient);
	    
	    try {
	        builder.sendRequest(jsonData, new RequestCallback() {
	            @Override
	            public void onResponseReceived(Request request, Response response) {
	                if (response.getStatusCode() == 200) {
	                    try {
	                        String jsonText = response.getText();
	                        JSONValue jsonValue = JSONParser.parseStrict(jsonText);
	                        JSONObject patientJson = jsonValue.isObject();
	                        
	                        if(patientJson != null) {
	                            Long id = (long) patientJson.get("id").isNumber().doubleValue();
	                            String firstName = patientJson.get("firstName").isString().stringValue();
	                            String lastName = patientJson.get("lastName").isString().stringValue();
	                            String dateOfBirth = patientJson.get("dateOfBirth").isString().stringValue();
	                            String gender = patientJson.get("gender").isString().stringValue();
	                            
	                            Patient updatedPatient = new Patient(id, firstName, lastName, dateOfBirth, gender);
	                            
	                            List<Patient> result = new ArrayList<>();
	                            result.add(updatedPatient);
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
	
	public void deletePatient(Long id, PatientCallback callback) {
		String deleteURL = url + "/" + id;
		
		RequestBuilder builder = new RequestBuilder(RequestBuilder.DELETE, deleteURL);
		
		try {
			
			builder.sendRequest(null, new RequestCallback() {
				
				@Override
				public void onResponseReceived(Request request, Response response) {
					if (response.getStatusCode() == 200) {
						callback.onSuccess(new ArrayList<Patient>());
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
	
	private String patientToJson(Patient patient) {
	    JSONObject jsonObject = new JSONObject();
	    
	    if (patient.getId() != null) {
	        jsonObject.put("id", new JSONString(String.valueOf(patient.getId())));
	    }
	    jsonObject.put("firstName", new JSONString(patient.getFirstName()));
	    jsonObject.put("lastName", new JSONString(patient.getLastName()));
	    jsonObject.put("patientNumber", new JSONString(patient.getPatientNumber()));
	    jsonObject.put("dateOfBirth", new JSONString(patient.getDateOfBirth()));
	    jsonObject.put("gender", new JSONString(patient.getGender()));
	    
	    return jsonObject.toString();
	}
	
	private List<Patient> parsePatients(String jsonText) {
		
		List<Patient> patients = new ArrayList<>();
        
        JSONValue jsonValue = JSONParser.parseStrict(jsonText);
        JSONArray jsonArray = jsonValue.isArray();
	
			
		if(jsonArray != null) {
			for(int i = 0; i < jsonArray.size(); i++) {
				JSONObject patientJson = jsonArray.get(i).isObject();
				
				if(patientJson != null) {
					Long id = (long) patientJson.get("id").isNumber().doubleValue();
					String firstName = patientJson.get("firstName").isString().stringValue();
					String lastName = patientJson.get("lastName").isString().stringValue();
					String patientNumber = patientJson.get("patientNumber").isString().stringValue();
					String dateOfBirth = patientJson.get("dateOfBirth").isString().stringValue();
					String gender = patientJson.get("gender").isString().stringValue();
					
					Patient patient = new Patient(id, firstName, lastName, 
							patientNumber, dateOfBirth, gender);
					
					patients.add(patient);
					
					}
				}
		}
		return patients;
	}
}
