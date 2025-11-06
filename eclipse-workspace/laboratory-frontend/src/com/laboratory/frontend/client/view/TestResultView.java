package com.laboratory.frontend.client.view;

import java.util.List;

import com.gargoylesoftware.htmlunit.javascript.host.Window;
import com.google.gwt.user.client.ui.Button;
import com.google.gwt.user.client.ui.FlexTable;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.VerticalPanel;
import com.laboratory.frontend.client.model.TestResult;
import com.laboratory.frontend.client.service.TestResultService;
import com.laboratory.frontend.client.service.callback.TestResultCallback;


public class TestResultView extends VerticalPanel {
	
	private FlexTable testResultTable;
    private Label statusLabel;
    
    private TestResultService testResultService;
    
    public TestResultView() {
    	testResultService = new TestResultService();
    	buildUI();
    	loadTestOrders();
    }
    
    private void buildUI() {
    	
    	this.setSpacing(15);
    	Label title = new Label("Resultaten-Liste");
    	this.add(title);
    	
    	testResultTable = new FlexTable();
    	testResultTable.setBorderWidth(1);
    	
    	createTableHeader();
    	
    	this.add(testResultTable);
    	
    	statusLabel = new Label("");
    	this.add(statusLabel);
    }
    
    
    
    private void createTableHeader() {
        testResultTable.setText(0, 0, "ID");
        testResultTable.setText(0, 1, "Auftragsnummer");
        testResultTable.setText(0, 2, "Abschlussdatum");
        testResultTable.setText(0, 3, "Kommentare");     
        testResultTable.setText(0, 4, "Testergebnisse");
        testResultTable.setText(0, 5, "PDF");
    }
    
    
    private void loadTestOrders() {
    	
    	testResultService.getAllTestResults(new TestResultCallback() {
    		 
    		@Override
    		public void onSuccess(List<TestResult> testResults) {
    			displayTestOrder(testResults);
    			statusLabel.setText(testResults.size() + " Aufträge geladen.");
    		}
    		
    		@Override
    		public void onError(String errorMessage) {
    			statusLabel.setText("Fehler: " + errorMessage);
    		}
    	});
    }
    
    private void displayTestOrder(List<TestResult> testResults) {
    	while (testResultTable.getRowCount() > 1) {
    		testResultTable.removeRow(1);
    	}
    	
    	for (int i = 0; i < testResults.size(); i++) {
    		TestResult testResult = testResults.get(i);
    		
    		int row = i + 1;
            testResultTable.setText(row, 0, String.valueOf(testResult.getId()));
            testResultTable.setText(row, 1, testResult.getTestOrder());
            testResultTable.setText(row, 2, testResult.getCompletionDate());
            testResultTable.setText(row, 3, testResult.getComments());
            testResultTable.setText(row, 4, testResult.getResultEntries());
            
            Button pdfButton = new Button("📄 PDF");
            final Long resultId = testResult.getId(); // final für ClickHandler
            pdfButton.addClickHandler(event -> {
                com.google.gwt.user.client.Window.open(
                    "http://localhost:8080/api/results/" + resultId + "/pdf", 
                    "_blank", 
                    ""
                );
            });
            
            testResultTable.setWidget(row, 5, pdfButton);
    	
    	}
    	
    	
    	
    	
    }

}
