package com.laboratory.frontend.client.service;

import com.google.gwt.http.client.Request;
import com.google.gwt.http.client.RequestBuilder;
import com.google.gwt.http.client.RequestCallback;
import com.google.gwt.http.client.RequestException;
import com.google.gwt.http.client.Response;
import com.google.gwt.json.client.JSONArray;
import com.google.gwt.json.client.JSONObject;
import com.google.gwt.json.client.JSONParser;
import com.google.gwt.json.client.JSONValue;
import com.google.gwt.user.client.ui.Label;
import com.laboratory.frontend.client.service.callback.TestResultCallback;
import com.laboratory.frontend.client.model.TestResult;
import java.util.List;
import java.util.ArrayList;


public class TestResultService {
	
	private static String url = "http://localhost:8080/api/results";

    public void getAllTestResults(TestResultCallback callback) {
    	
    	RequestBuilder builder = new RequestBuilder(RequestBuilder.GET, url);
    	
    	try {
    		builder.sendRequest(null, new RequestCallback() {
    			@Override
    			public void onResponseReceived(Request request, Response response) {
    				try {
    					String jsonText = response.getText();
    					List<TestResult> orders = parseTestResults(jsonText);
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
    
    private List<TestResult> parseTestResults(String jsonText){
    	
    	List<TestResult> results = new ArrayList<>();
    	JSONValue jsonValue = JSONParser.parseStrict(jsonText);
    	JSONArray jsonArray = jsonValue.isArray();
    	
    	if (jsonArray != null) {
    		for (int i = 0; i < jsonArray.size(); i++) {
    			JSONObject orderJson = jsonArray.get(i).isObject();
    			
    			if(orderJson != null) {
    				Long id = null;
    				JSONValue idValue = orderJson.get("id");
    				if (idValue != null && idValue.isNumber() != null) {
    				    id = (long) idValue.isNumber().doubleValue();
    				}

    				String completionDate = "";
    				JSONValue completionDateValue = orderJson.get("completionDate");
    				if (completionDateValue != null && completionDateValue.isString() != null) {
    				    completionDate = completionDateValue.isString().stringValue();
    				}

    				String comments = "";
    				JSONValue commentsValue = orderJson.get("comments");
    				if (commentsValue != null && commentsValue.isString() != null) {
    				    comments = commentsValue.isString().stringValue();
    				}
					
					String testOrderNumber = "";
					JSONValue testOrderNumberValue = orderJson.get("testOrderNumber");
					if(testOrderNumberValue != null && testOrderNumberValue.isString() != null) {
						testOrderNumber = testOrderNumberValue.isString().stringValue();
					}
					
					String resultEntries = "";
					
					JSONValue resultEntriesValue = orderJson.get("resultEntries");
					if(resultEntriesValue != null) {
						JSONArray resultEntriesArray = resultEntriesValue.isArray();
						if(resultEntriesArray != null) {
							StringBuilder sb = new StringBuilder();
							for (int j = 0; j < resultEntriesArray.size(); j++) {
								JSONObject resultEntryJson = resultEntriesArray.get(j).isObject();
								if(resultEntryJson != null) {
									String parameterName = "";
									JSONValue parameterNameValue = resultEntryJson.get("parameterName");
									if(parameterNameValue != null && parameterNameValue.isString() != null) {
										parameterName = parameterNameValue.isString().stringValue();
									}
									
									String value = "";
									JSONValue valueValue = resultEntryJson.get("value");
									if(valueValue != null && valueValue.isString() != null) {
										value = valueValue.isString().stringValue();
									}
									
									String unit = "";
									JSONValue unitValue = resultEntryJson.get("unit");
									if(unitValue != null && unitValue.isString() != null) {
										unit = unitValue.isString().stringValue();
									}
									
									String referenceRange = "";
									JSONValue referenceRangeValue = resultEntryJson.get("referenceRange");
									if(referenceRangeValue != null && referenceRangeValue.isString() != null) {
										referenceRange = referenceRangeValue.isString().stringValue();
									}
									

                                    if (sb.length() > 0) {
                                        sb.append("; ");
                                    }
                                    sb.append(parameterName).append(": ").append(value);
                                    
                                    if (unit != null && !unit.isEmpty()) {
                                    	sb.append(" ").append(unit);
								}
                                    if(referenceRange != null && !referenceRange.isEmpty()) {
                                    	sb.append(" (").append(referenceRange).append(")");
                                    }
                                    JSONValue abnormalValue = resultEntryJson.get("abnormal");
                                    if (abnormalValue != null && abnormalValue.isBoolean() != null) {
	                                    Boolean isAbnormal = abnormalValue.isBoolean().booleanValue();
	                                    if(isAbnormal) {
	                                    	sb.append(" [ABNORMAL]");
	                                    }
								}
							}
						}
						
						resultEntries = sb.toString();
							
						}
					}
					
					TestResult result = new TestResult(
							id,
							completionDate,
							comments,
							testOrderNumber,
							resultEntries
							);
					
					results.add(result);
					
    			}
    			  			
    		}
    	}
    	
    	return results;
    }

}
