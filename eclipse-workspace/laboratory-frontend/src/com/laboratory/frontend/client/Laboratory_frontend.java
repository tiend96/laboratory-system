package com.laboratory.frontend.client;

import com.google.gwt.core.client.EntryPoint;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.RootPanel;
import com.google.gwt.user.client.ui.VerticalPanel;
import com.laboratory.frontend.client.view.DoctorView;
import com.laboratory.frontend.client.view.PatientView;
import com.laboratory.frontend.client.view.TestOrderView;
import com.laboratory.frontend.client.view.TestResultView;
import com.google.gwt.user.client.ui.HorizontalPanel;
import com.google.gwt.user.client.ui.Button;
import com.google.gwt.event.dom.client.ClickHandler;
import com.google.gwt.event.dom.client.ClickEvent;
import com.google.gwt.user.client.ui.FlexTable;

import com.google.gwt.http.client.Request;
import com.google.gwt.http.client.RequestBuilder;
import com.google.gwt.http.client.RequestCallback;
import com.google.gwt.http.client.RequestException;
import com.google.gwt.http.client.Response;
import com.google.gwt.json.client.JSONArray;
import com.google.gwt.json.client.JSONObject;
import com.google.gwt.json.client.JSONParser;
import com.google.gwt.json.client.JSONValue;

public class Laboratory_frontend implements EntryPoint {
	
	private VerticalPanel contentArea;
    
	@Override
	public void onModuleLoad() {
	    VerticalPanel mainLayout = new VerticalPanel();
	    
	    mainLayout.setSpacing(20);
	    mainLayout.setWidth("100%");
	    
	    Label header = new Label("Laboratory Order Management System");
	    mainLayout.add(header);
	    
	    HorizontalPanel navigation = new HorizontalPanel();
	    navigation.setSpacing(10);
	    
	    Button patientsBtn = new Button("Patienten");
	    Button doctorsBtn = new Button("Ärzte");
	    Button ordersBtn = new Button("Aufträge");
	    Button resultsBtn = new Button("Ergebnisse");
	    
	    navigation.add(patientsBtn);
	    
	    patientsBtn.addClickHandler(new ClickHandler() {
	        @Override
	        public void onClick(ClickEvent event) {
	            showPatientsView();
	        }
	    });
	    
	    
	    navigation.add(doctorsBtn);
	    
	    doctorsBtn.addClickHandler(new ClickHandler() {
	        @Override
	        public void onClick(ClickEvent event) {
	            showDoctorsView();
	        }
	    });
	    
	    navigation.add(ordersBtn);
	    
	    ordersBtn.addClickHandler(new ClickHandler() {
	        @Override
	        public void onClick(ClickEvent event) {
	            showOrdersView();
	        }
	    });
	    
	    navigation.add(resultsBtn);
	    
	    resultsBtn.addClickHandler(new ClickHandler() {
	        @Override
	        public void onClick(ClickEvent event) {
	            showResultsView();
	        }
	    });
	    
	    mainLayout.add(navigation);
	    
	    contentArea = new VerticalPanel(); 
	    contentArea.setSpacing(10);
	    contentArea.setWidth("100%");
	    
	    Label welcomeMsg = new Label("Willkommen! Wähle oben eine Kategorie aus.");
	    contentArea.add(welcomeMsg);
	    
	    mainLayout.add(contentArea);
	    
	    Label footer = new Label("🔗 Backend: http://localhost:8080 | GWT Laboratory System v1.0");
	    mainLayout.add(footer);
	    
	    RootPanel.get().add(mainLayout);	    
	}
	
	private void showPatientsView() {
		contentArea.clear();
		PatientView patientView = new PatientView();
		contentArea.add(patientView);
	}
		
	
	private void showDoctorsView() {
	    contentArea.clear();
	    
	    DoctorView doctorView = new DoctorView();
	    
	    contentArea.add(doctorView);
	}
	
	private void showOrdersView() {
	    contentArea.clear();
	    
	    TestOrderView testOrderView = new TestOrderView();
	    
	    contentArea.add(testOrderView);
	}
	
	private void showResultsView() {
	    contentArea.clear();
	    
	    TestResultView testResultView = new TestResultView();
	    
	    contentArea.add(testResultView);
	}
	
	
}