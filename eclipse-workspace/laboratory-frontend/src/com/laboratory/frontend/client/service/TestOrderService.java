package com.laboratory.frontend.client.service;

import com.google.gwt.http.client.Request;
import com.google.gwt.http.client.RequestBuilder;
import com.google.gwt.http.client.RequestCallback;
import com.google.gwt.http.client.RequestException;
import com.google.gwt.http.client.Response;
import com.google.gwt.json.client.JSONArray;
import com.google.gwt.json.client.JSONNumber;
import com.google.gwt.json.client.JSONObject;
import com.google.gwt.json.client.JSONParser;
import com.google.gwt.json.client.JSONString;
import com.google.gwt.json.client.JSONValue;
import com.google.gwt.user.client.ui.Label;
import com.laboratory.frontend.client.service.callback.DoctorCallback;
import com.laboratory.frontend.client.service.callback.TestOrderCallback;
import com.laboratory.frontend.client.model.Doctor;
import com.laboratory.frontend.client.model.TestOrder;
import java.util.List;
import java.util.ArrayList;

public class TestOrderService {
	
	private static String url = "http://localhost:8080/api/orders";

    public void getAllTestOrders(TestOrderCallback callback) {
    	
    	RequestBuilder builder = new RequestBuilder(RequestBuilder.GET, url);
    	
    	try {
    		builder.sendRequest(null, new RequestCallback() {
    			@Override
    			public void onResponseReceived(Request request, Response response) {
    				try {
    					String jsonText = response.getText();
    					List<TestOrder> orders = parseTestOrders(jsonText);
    					callback.onSuccess(orders);
    				}catch(Exception e) {
    					callback.onError("Parse-Fehler: " + e.getMessage());
    				}
    			}
    			@Override 
				public void onError(Request request, Throwable exception) {
					callback.onError("Request-Fehler: " + exception.getMessage());
    			}
    		});
    		
    		
    	}catch(RequestException e) {
    		callback.onError("Exception: " + e.getMessage());
    	}
    	
    }
    
    public void searchTestOrders(String searchTerm, TestOrderCallback callback) {
    	
	String searchUrl = url + "?search=" + searchTerm;
			
			RequestBuilder builder = new RequestBuilder(RequestBuilder.GET, searchUrl);
			
			try {
				builder.sendRequest(null, new RequestCallback(){
					@Override
					public void onResponseReceived(Request request, Response response) {
						try {
							String jsonText = response.getText();
							List<TestOrder> testOrder = parseTestOrders(jsonText);
							
							callback.onSuccess(testOrder);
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
    
	public void createTestOrder(TestOrder testOrder, TestOrderCallback callback) {
			
			RequestBuilder builder = new RequestBuilder(RequestBuilder.POST, url);
			
			builder.setHeader("Content-Type", "application/json");
			
			try {
				
				JSONObject jsonObject = new JSONObject();
				jsonObject.put("status", new JSONString(testOrder.getStatus()));
				jsonObject.put("priority", new JSONString(testOrder.getPriority()));
				jsonObject.put("sampleType", new JSONString(testOrder.getSampleType()));
				
				jsonObject.put("patientId", new JSONNumber(testOrder.getPatientId()));
				jsonObject.put("doctorId", new JSONNumber (testOrder.getDoctorId()));
				
				JSONArray testTypeIdsArray = new JSONArray();
		        List<Long> ids = testOrder.getTestTypeIds();
		        for (int i = 0; i < ids.size(); i++) {
		            testTypeIdsArray.set(i, new JSONNumber(ids.get(i)));
		        }
		        jsonObject.put("testTypeIds", testTypeIdsArray);
				
				String jsonData = jsonObject.toString();
				
				builder.sendRequest(jsonData, new RequestCallback() {
					@Override
					public void onResponseReceived(Request request, Response response) {
						
						if(response.getStatusCode() == 200 || response.getStatusCode() == 201) {
							try {
								String jsonText = response.getText();

								List<TestOrder> result = parseTestOrders("[" + jsonText + "]");
		                        
		                        callback.onSuccess(result);
								
								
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
    
    private List<TestOrder> parseTestOrders(String jsonText){
    	
    	List<TestOrder> orders = new ArrayList<>();
    	JSONValue jsonValue = JSONParser.parseStrict(jsonText);
    	JSONArray jsonArray = jsonValue.isArray();
    	
    	if (jsonArray != null) {
    		for (int i = 0; i < jsonArray.size(); i++) {
    			JSONObject orderJson = jsonArray.get(i).isObject();
    			
    			if(orderJson != null) {
    				Long id = (long) orderJson.get("id").isNumber().doubleValue();
					String orderNumber = orderJson.get("orderNumber").isString().stringValue();
					String orderDate = orderJson.get("orderDate").isString().stringValue();
					String status = orderJson.get("status").isString().stringValue();
					String priority = orderJson.get("priority").isString().stringValue();
					String sampleType = orderJson.get("sampleType").isString().stringValue();
					
					String patientName = "";
					
					JSONValue patientValue = orderJson.get("patient");
					if(patientValue != null) {
						JSONObject patientJson = patientValue.isObject();
						if(patientJson != null) {
							String firstName = patientJson.get("firstName").isString().stringValue();
							String lastName = patientJson.get("lastName").isString().stringValue();
							patientName = firstName + " " + lastName;
						}
					}
					
					String doctorName = "";
					JSONValue doctorValue = orderJson.get("doctor");
					if(doctorValue != null) {
						JSONObject doctorJson = doctorValue.isObject();
						if(doctorJson != null) {
							String firstName = doctorJson.get("firstName").isString().stringValue();
							String lastName = doctorJson.get("lastName").isString().stringValue();
							doctorName = firstName + " " + lastName;
						}
					}
					
					String testTypeNames = "";
					
					JSONValue testTypesValue = orderJson.get("testTypes");
					if(testTypesValue != null) {
						JSONArray testTypesArray = testTypesValue.isArray();
						if(testTypesArray != null) {
							StringBuilder sb = new StringBuilder();
							for (int j = 0; j < testTypesArray.size(); j++) {
								JSONObject testTypeJson = testTypesArray.get(j).isObject();
								if(testTypeJson != null) {
									JSONValue nameValue = testTypeJson.get("name");
								
									if (nameValue != null && nameValue.isString() != null) {
	                                    String name = nameValue.isString().stringValue();
	                                    
	                                    if (sb.length() > 0) {
	                                        sb.append(", ");
	                                    }
	                                    sb.append(name);
									}
								}
							}
							
							testTypeNames = sb.toString();
							
						}
					}
					
					TestOrder order = new TestOrder(
							id,
							orderNumber,
							orderDate,
							status,
							priority,
							sampleType,
							patientName,
							doctorName,
							testTypeNames
							);
					
					orders.add(order);
					
    			}
    			  			
    		}
    	}
    	
    	return orders;
    }
    
    public void updateOrderStatus(Long testOrderId, String newStatus, TestOrderCallback callback) {
        
    	String updateUrl = url + "/" + testOrderId + "/status?newStatus=" + newStatus;
    	
        RequestBuilder builder = new RequestBuilder(RequestBuilder.PUT, updateUrl);
        builder.setHeader("Content-Type", "application/json");
        
        try {
            builder.sendRequest(null, new RequestCallback() {
                @Override
                public void onResponseReceived(Request request, Response response) {
                    if (response.getStatusCode() == 200) {
                        try {
                            JSONValue jsonValue = JSONParser.parseStrict(response.getText());
                            List<TestOrder> result = new ArrayList<>();
                            result.add(parseTestOrder(jsonValue.isObject()));
                            callback.onSuccess(result);
                        } catch (Exception e) {
                            callback.onError("Fehler beim Parsen der Antwort: " + e.getMessage());
                        }
                    } else {
                        callback.onError("Server-Fehler: " + response.getStatusCode());
                    }
                }
                
                @Override
                public void onError(Request request, Throwable exception) {
                    callback.onError("Netzwerkfehler: " + exception.getMessage());
                }
            });
        } catch (RequestException e) {
            callback.onError("Request-Fehler: " + e.getMessage());
        }
    }
    
    public void deleteTestOrder(Long testOrderId, TestOrderCallback callback) {
        
        String deleteUrl = url + "/" + testOrderId;
        
        RequestBuilder builder = new RequestBuilder(RequestBuilder.DELETE, deleteUrl);
        
        try {
            builder.sendRequest(null, new RequestCallback() {
                @Override
                public void onResponseReceived(Request request, Response response) {
                    if (response.getStatusCode() == 200) {
                        callback.onSuccess(new ArrayList<>());
                    } else {
                        callback.onError("Server-Fehler: " + response.getStatusCode());
                    }
                }
                
                @Override
                public void onError(Request request, Throwable exception) {
                    callback.onError("Netzwerkfehler: " + exception.getMessage());
                }
            });
        } catch (RequestException e) {
            callback.onError("Request-Fehler: " + e.getMessage());
        }
    }
    
    private TestOrder parseTestOrder(JSONObject json) {
        Long id = (long) json.get("id").isNumber().doubleValue();
        String orderNumber = json.get("orderNumber").isString().stringValue();
        String orderDate = json.get("orderDate").isString().stringValue();
        String status = json.get("status").isString().stringValue();
        String priority = json.get("priority").isString().stringValue();
        String sampleType = json.get("sampleType").isString().stringValue();
        

        JSONObject patientObj = json.get("patient").isObject();
        String patientName = patientObj.get("firstName").isString().stringValue() + " " +
                           patientObj.get("lastName").isString().stringValue();      

        JSONObject doctorObj = json.get("doctor").isObject();
        String doctorName = "Dr. " + doctorObj.get("firstName").isString().stringValue() + " " +
                          doctorObj.get("lastName").isString().stringValue();
        
        JSONArray testTypesArray = json.get("testTypes").isArray();
        StringBuilder testTypeNames = new StringBuilder();
        for (int i = 0; i < testTypesArray.size(); i++) {
            JSONObject testType = testTypesArray.get(i).isObject();
            if (i > 0) testTypeNames.append(", ");
            testTypeNames.append(testType.get("name").isString().stringValue());
        }
        
        return new TestOrder(id, orderNumber, orderDate, status, priority, 
                           sampleType, patientName, doctorName, testTypeNames.toString());
    }

}
