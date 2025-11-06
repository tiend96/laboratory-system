package com.laboratory.frontend.client.view;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.google.gwt.event.dom.client.ClickEvent;
import com.google.gwt.event.dom.client.ClickHandler;
import com.google.gwt.event.dom.client.KeyUpEvent;
import com.google.gwt.event.dom.client.KeyUpHandler;
import java.util.Collections;

import com.google.gwt.user.client.ui.Button;
import com.google.gwt.user.client.ui.DialogBox;
import com.google.gwt.user.client.ui.FlexTable;
import com.google.gwt.user.client.ui.Grid;
import com.google.gwt.user.client.ui.HorizontalPanel;
import com.google.gwt.user.client.ui.HTMLTable.Cell;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.ListBox;
import com.google.gwt.user.client.ui.TextBox;
import com.google.gwt.user.client.ui.VerticalPanel;
import com.laboratory.frontend.client.model.Doctor;
import com.laboratory.frontend.client.model.Patient;
import com.laboratory.frontend.client.model.TestOrder;
import com.laboratory.frontend.client.service.DoctorService;
import com.laboratory.frontend.client.service.PatientService;
import com.laboratory.frontend.client.service.TestOrderService;
import com.laboratory.frontend.client.service.callback.DoctorCallback;
import com.laboratory.frontend.client.service.callback.TestOrderCallback;
import com.laboratory.frontend.client.service.callback.PatientCallback;

public class TestOrderView extends VerticalPanel {
	
	private FlexTable testOrderTable;
    private Label statusLabel;
    private TextBox searchBox;

    private TestOrderService testOrderService;
    private PatientService patientService;
    private DoctorService doctorService;
    
    
    private List<TestOrder> currentOrders = new ArrayList<>();
    private boolean orderNumberAscending = true;
    private boolean orderDateAscending = true;
    private boolean priorityAscending = true;

    private int statusSortCycleIndex = 0; 
    private final List<String> statusSortCycle;
    
    public TestOrderView() {
    	testOrderService = new TestOrderService();
    	patientService = new PatientService();    
        doctorService = new DoctorService();

    	statusSortCycle = new ArrayList<>();
        statusSortCycle.add("default");
        
        statusSortCycle.add("Ausstehend");
        statusSortCycle.add("In Bearbeitung");
        statusSortCycle.add("Abgeschlossen");
        statusSortCycle.add("Storniert");
        
    	buildUI();
    	loadTestOrders();
    	
    }
    
    private void buildUI() {
    	
    	this.setSpacing(15);
    	Label title = new Label("Auftrags-Liste");
    	this.add(title);
    	
    	HorizontalPanel topPanel = new HorizontalPanel();
    	topPanel.setSpacing(10);
    	
    	searchBox = new TextBox();
    	searchBox.setWidth("300px");
    	searchBox.getElement().setAttribute("placeholder", "Suche nach Aufträge von Patienten oder Doktoren");	    	
    	
    	searchBox.addKeyUpHandler(new KeyUpHandler() {
    		@Override
    		public void onKeyUp(KeyUpEvent event) {
    			String searchTerm = searchBox.getText().trim();
    			performSearch(searchTerm);
    		}
    	});
    	
    	Button addTestOrderButton = new Button("Neuer Auftrag");
    	addTestOrderButton.addClickHandler(new ClickHandler(){
    		@Override
    		public void onClick(ClickEvent event) {
    			showAddTestOrderDialog();
    		}
    	});
    	
    	Button editTestOrderButton = new Button("Auftrag Bearbeiten");
    	editTestOrderButton.addClickHandler(new ClickHandler(){
    		@Override
    		public void onClick(ClickEvent event) {
    			//showEditTestOrderDialog();
    		}
    	});
    	
    	Button deleteTestOrderButton = new Button("Auftrag entfernen");
    	deleteTestOrderButton.addClickHandler(new ClickHandler(){
    		@Override
    		public void onClick(ClickEvent event) {
    			showDeleteTestOrderDialog();
    		}
    	});
    	
    	topPanel.add(searchBox);
    	topPanel.add(addTestOrderButton);
    	topPanel.add(editTestOrderButton);
    	//topPanel.add(deleteTestOrderButton);
    	
    	this.add(topPanel);
    	
    	testOrderTable = new FlexTable();
    	testOrderTable.setBorderWidth(1);
    	
    	createTableHeader();
    	
    	this.add(testOrderTable);
    	
    	statusLabel = new Label("");
    	this.add(statusLabel);
    }
    
    private void showDeleteTestOrderDialog() {
        if (currentOrders == null || currentOrders.isEmpty()) {
            statusLabel.setText("Keine Aufträge zum Löschen vorhanden.");
            return;
        }
        
        final DialogBox dialogBox = new DialogBox();
        dialogBox.setText("Auftrag zum Löschen auswählen");
        dialogBox.setAnimationEnabled(true);
        dialogBox.setGlassEnabled(true);
        
        VerticalPanel dialogPanel = new VerticalPanel();
        dialogPanel.setSpacing(10);
        
        Label infoLabel = new Label("Bitte wählen Sie einen Auftrag zum Löschen aus:");
        dialogPanel.add(infoLabel);
        
        final ListBox orderListBox = new ListBox();
        orderListBox.setWidth("500px");
        orderListBox.addItem("-- Bitte wählen --", "");
        
        List<TestOrder> sortedOrders = new ArrayList<>(currentOrders);
        Collections.sort(sortedOrders, new Comparator<TestOrder>() {
            @Override
            public int compare(TestOrder o1, TestOrder o2) {
                return o1.getOrderNumber().compareTo(o2.getOrderNumber());
            }
        });
        
        for (TestOrder order : sortedOrders) {
            String displayText = order.getOrderNumber() + " - " + order.getPatientName() + 
                               " (" + order.getStatus() + ")";
            orderListBox.addItem(displayText, String.valueOf(order.getId()));
        }
        
        dialogPanel.add(orderListBox);
        
        HorizontalPanel buttonPanel = new HorizontalPanel();
        buttonPanel.setSpacing(10);
        
        Button deleteButton = new Button("Löschen");
        Button cancelButton = new Button("Abbrechen");
        
        deleteButton.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                int selectedIndex = orderListBox.getSelectedIndex();
                
                if (selectedIndex <= 0) {
                    statusLabel.setText("Bitte wählen Sie einen Auftrag aus.");
                    return;
                }
                
                String selectedIdStr = orderListBox.getValue(selectedIndex);
                Long selectedId = Long.parseLong(selectedIdStr);
                
                TestOrder selectedOrder = null;
                for (TestOrder o : currentOrders) {
                    if (o.getId().equals(selectedId)) {
                        selectedOrder = o;
                        break;
                    }
                }
                
                if (selectedOrder != null) {
                    dialogBox.hide();
                    showConfirmDeleteDialog(selectedOrder);
                } else {
                    statusLabel.setText("Fehler: Auftrag nicht gefunden.");
                }
            }
        });
        
        cancelButton.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                dialogBox.hide();
            }
        });
        
        buttonPanel.add(deleteButton);
        buttonPanel.add(cancelButton);
        dialogPanel.add(buttonPanel);
        
        dialogBox.setWidget(dialogPanel);
        dialogBox.center();
        dialogBox.show();
    }
    
    private void showConfirmDeleteDialog(final TestOrder testOrder) {
        final DialogBox confirmDialog = new DialogBox();
        
        confirmDialog.setText("Löschen bestätigen");
        confirmDialog.setAnimationEnabled(true);
        confirmDialog.setGlassEnabled(true);
        
        VerticalPanel dialogPanel = new VerticalPanel();
        dialogPanel.setSpacing(15);
        
        Label warningLabel = new Label("WARNUNG: Diese Aktion kann nicht rückgängig gemacht werden!");
        warningLabel.getElement().getStyle().setColor("red");
        warningLabel.getElement().getStyle().setProperty("fontWeight", "bold");
        dialogPanel.add(warningLabel);
        
        Label confirmLabel = new Label("Möchten Sie folgenden Auftrag wirklich löschen?");
        dialogPanel.add(confirmLabel);
        
        Grid orderInfoGrid = new Grid(6, 2);
        orderInfoGrid.setWidget(0, 0, new Label("Auftragsnummer:"));
        orderInfoGrid.setWidget(0, 1, new Label(testOrder.getOrderNumber()));
        orderInfoGrid.setWidget(1, 0, new Label("Auftragsdatum:"));
        orderInfoGrid.setWidget(1, 1, new Label(formatGermanDate(testOrder.getOrderDate())));
        orderInfoGrid.setWidget(2, 0, new Label("Status:"));
        orderInfoGrid.setWidget(2, 1, new Label(testOrder.getStatus()));
        orderInfoGrid.setWidget(3, 0, new Label("Priorität:"));
        orderInfoGrid.setWidget(3, 1, new Label(testOrder.getPriority()));
        orderInfoGrid.setWidget(4, 0, new Label("Patient:"));
        orderInfoGrid.setWidget(4, 1, new Label(testOrder.getPatientName()));
        orderInfoGrid.setWidget(5, 0, new Label("Doktor:"));
        orderInfoGrid.setWidget(5, 1, new Label(testOrder.getDoctorName()));
        
        dialogPanel.add(orderInfoGrid);
        
        HorizontalPanel buttonPanel = new HorizontalPanel();
        buttonPanel.setSpacing(10);
        
        Button confirmButton = new Button("Ja, löschen");
        confirmButton.getElement().getStyle().setBackgroundColor("#d9534f");
        confirmButton.getElement().getStyle().setColor("white");
        
        Button cancelButton = new Button("Abbrechen");
        
        confirmButton.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                testOrderService.deleteTestOrder(testOrder.getId(), new TestOrderCallback() {
                    @Override
                    public void onSuccess(List<TestOrder> orders) {
                        confirmDialog.hide();
                        statusLabel.setText("Auftrag \"" + testOrder.getOrderNumber() + 
                                          "\" wurde erfolgreich gelöscht.");
                        loadTestOrders();
                    }
                    
                    @Override
                    public void onError(String errorMessage) {
                        statusLabel.setText("Fehler beim Löschen: " + errorMessage);
                    }
                });
            }
        });
        
        cancelButton.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                confirmDialog.hide();
            }
        });
        
        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);
        dialogPanel.add(buttonPanel);
        
        confirmDialog.setWidget(dialogPanel);
        confirmDialog.center();
        confirmDialog.show();
    }
    
    private void showAddTestOrderDialog() {
    	final DialogBox dialogBox = new DialogBox();
    	dialogBox.setText("Neuen Auftrag anlegen");
    	dialogBox.setAnimationEnabled(true);
    	dialogBox.setGlassEnabled(true);
    	
    	VerticalPanel dialogPanel = new VerticalPanel();
    	dialogPanel.setSpacing(10);
    	
    	Grid orderGrid = new Grid(3,2);
        
        orderGrid.setWidget(0, 0, new Label("Priorität:"));
        final ListBox priorityListBox = new ListBox();
        priorityListBox.addItem("NORMAL");
        priorityListBox.addItem("DRINGEND");
        priorityListBox.addItem("SOFORT");
        orderGrid.setWidget(0, 1, priorityListBox);
        
        orderGrid.setWidget(1, 0, new Label("Sample Typ:"));
        final ListBox sampleTypeListBox = new ListBox();
        sampleTypeListBox.addItem("Blut");
        sampleTypeListBox.addItem("Urin");
        sampleTypeListBox.addItem("Gewebe");
        sampleTypeListBox.addItem("Stuhl");
        sampleTypeListBox.addItem("Abstrich");
        orderGrid.setWidget(1, 1, sampleTypeListBox);
        
        orderGrid.setWidget(2, 0, new Label("Tests:"));
        final TextBox testTypeIdsBox = new TextBox();
        testTypeIdsBox.getElement().setAttribute("placeholder", "Test-IDs: z.B. 1,2,3");
        orderGrid.setWidget(2, 1, testTypeIdsBox);
        
        dialogPanel.add(orderGrid);
        
        Label patientLabel = new Label("Patient:");
        patientLabel.getElement().getStyle().setProperty("fontWeight", "bold" );
        patientLabel.getElement().getStyle().setProperty("marginTop","15px");
        dialogPanel.add(patientLabel);
        
        final ListBox patientListBox = new ListBox();
        patientListBox.setWidth("300px");
        patientListBox.addItem("Lädt...","0");
        dialogPanel.add(patientListBox);
        
        final Grid newPatientGrid = new Grid(5,2);
        newPatientGrid.setVisible(false);
        
        newPatientGrid.setWidget(0, 0, new Label("Vorname:"));
        final TextBox patientFirstNameBox = new TextBox();
        newPatientGrid.setWidget(0, 1, patientFirstNameBox);
        
        newPatientGrid.setWidget(1, 0, new Label("Nachname:"));
        final TextBox patientLastNameBox = new TextBox();
        newPatientGrid.setWidget(1, 1, patientLastNameBox);
        
        newPatientGrid.setWidget(2, 0, new Label("Geburtsdatum:"));

        final ListBox dayBox = new ListBox();
        final ListBox monthBox = new ListBox();
        final ListBox yearBox = new ListBox();
        
        dayBox.addItem("Tag", "");
        for (int i = 1; i <= 31; i++) {
            String day = (i < 10) ? "0" + i : String.valueOf(i);
            dayBox.addItem(day, day);
        }
        
        String[] months = {"Januar", "Februar", "März", "April", "Mai", "Juni", 
                "Juli", "August", "September", "Oktober", "November", "Dezember"};
        
        for (int i = 0; i < months.length; i++) {
            String monthValue = (i + 1 < 10) ? "0" + (i + 1) : String.valueOf(i + 1);
            monthBox.addItem(months[i], monthValue);
        }
        
        yearBox.addItem("Jahr", "");
        for (int i = 2024; i >= 1920; i--) {
            yearBox.addItem(String.valueOf(i), String.valueOf(i));
        }

        
        HorizontalPanel datePanel = new HorizontalPanel();
        datePanel.setSpacing(5);
        
        datePanel.add(dayBox);      
        datePanel.add(monthBox);   
        datePanel.add(yearBox);
        
        newPatientGrid.setWidget(2, 1, datePanel);
        
        
        newPatientGrid.setWidget(3, 0, new Label("Geschlecht:"));
        final ListBox genderBox = new ListBox();
        genderBox.addItem("Bitte wählen", "");
        genderBox.addItem("Männlich", "M");
        genderBox.addItem("Weiblich", "W");
        genderBox.addItem("Divers", "D");
        newPatientGrid.setWidget(3, 1, genderBox);
        
        dialogPanel.add(newPatientGrid);
        
        Label doctorLabel = new Label("Einsendender Arzt:");
        doctorLabel.getElement().getStyle().setProperty("fontWeight", "bold");
        doctorLabel.getElement().getStyle().setProperty("marginTop", "15px");
        dialogPanel.add(doctorLabel);
        
        final ListBox doctorListBox = new ListBox();
        doctorListBox.setWidth("300px");
        doctorListBox.addItem("Lädt...", "0");
        dialogPanel.add(doctorListBox);
        
        final Grid newDoctorGrid = new Grid(5, 2);
        newDoctorGrid.setVisible(false);
        
        newDoctorGrid.setWidget(0, 0, new Label("Vorname:"));
        final TextBox doctorFirstNameBox = new TextBox();
        newDoctorGrid.setWidget(0, 1, doctorFirstNameBox);
        
        newDoctorGrid.setWidget(1, 0, new Label("Nachname:"));
        final TextBox doctorLastNameBox = new TextBox();
        newDoctorGrid.setWidget(1, 1, doctorLastNameBox);
        
        newDoctorGrid.setWidget(2, 0, new Label("Praxisname:"));
        final TextBox doctorPracticeNameBox = new TextBox();
        newDoctorGrid.setWidget(2, 1, doctorPracticeNameBox);
        
        newDoctorGrid.setWidget(3, 0, new Label("E-Mail:"));
        final TextBox doctorEmailBox = new TextBox();
        newDoctorGrid.setWidget(3, 1, doctorEmailBox);
        
        newDoctorGrid.setWidget(4, 0, new Label("Telefon:"));
        final TextBox doctorPhoneBox = new TextBox();
        newDoctorGrid.setWidget(4, 1, doctorPhoneBox);
        
        dialogPanel.add(newDoctorGrid);
    
        patientService.getAllPatients(new PatientCallback() {
        	@Override
        	public void onSuccess(List<Patient> patients) {
        		patientListBox.clear();
        		for (Patient patient : patients) {
        			String displayText = patient.getFirstName() + " " + patient.getLastName()
        							   + " (*" + formatGermanDate(patient.getDateOfBirth()) + ")";
        			patientListBox.addItem(displayText, String.valueOf(patient.getId()));
        		}
        		patientListBox.addItem("➕ Neuen Patienten anlegen...", "-1");
        	}
        	
        	 @Override
             public void onError(String error) {
                 statusLabel.setText("Fehler beim Laden der Patienten: " + error);
             }
        	
        });
        
        
        doctorService.getAllDoctors(new DoctorCallback() {
            @Override
            public void onSuccess(List<Doctor> doctors) {
                doctorListBox.clear();
                for (Doctor doctor : doctors) {
                    String displayText = "Dr. " + doctor.getFirstName() + " " + doctor.getLastName() 
                                       + " (" + doctor.getPracticeName() + ")";
                    doctorListBox.addItem(displayText, String.valueOf(doctor.getId()));
                }
                doctorListBox.addItem("➕ Neuen Arzt anlegen...", "-1");
            }
            
            @Override
            public void onError(String error) {
                statusLabel.setText("Fehler beim Laden der Ärzte: " + error);
            }
        });
        
        patientListBox.addChangeHandler(event -> {
            String selectedValue = patientListBox.getSelectedValue();
            boolean isNewPatient = "-1".equals(selectedValue);
            newPatientGrid.setVisible(isNewPatient);
        });
        
        doctorListBox.addChangeHandler(event -> {
            String selectedValue = doctorListBox.getSelectedValue();
            boolean isNewDoctor = "-1".equals(selectedValue);
            newDoctorGrid.setVisible(isNewDoctor);
        });
        
        HorizontalPanel buttonPanel = new HorizontalPanel();
        buttonPanel.setSpacing(10);
        
        Button saveButton = new Button("Auftrag erstellen");
        Button cancelButton = new Button("Abbrechen");
        
        saveButton.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                
                String testTypeIdsStr = testTypeIdsBox.getText().trim();
                if (testTypeIdsStr.isEmpty()) {
                    statusLabel.setText("Fehler: Mindestens ein Test erforderlich!");
                    return;
                }
                
                String patientValue = patientListBox.getSelectedValue();
                String doctorValue = doctorListBox.getSelectedValue();
                
                if ("0".equals(patientValue) || "0".equals(doctorValue)) {
                    statusLabel.setText("Bitte warten, Daten werden geladen...");
                    return;
                }
                
                String status = "PENDING";
                String priority = priorityListBox.getSelectedValue();
                String sampleType = sampleTypeListBox.getSelectedValue();
                
                // ========== FALL 1: Beide existieren bereits ==========
                if (!"-1".equals(patientValue) && !"-1".equals(doctorValue)) {
                    Long patientId = Long.parseLong(patientValue);
                    Long doctorId = Long.parseLong(doctorValue);
                    
                    createTestOrderDirectly(status, priority, sampleType,
                                          patientId, doctorId, testTypeIdsStr, dialogBox);
                }
                // ========== FALL 2: Neuer Patient ==========
                else if ("-1".equals(patientValue)) {
                    String firstName = patientFirstNameBox.getText().trim();
                    String lastName = patientLastNameBox.getText().trim();
                    String day = dayBox.getSelectedValue();
                    String month = monthBox.getSelectedValue();
                    String year = yearBox.getSelectedValue();
                    String gender = genderBox.getSelectedValue();
                    
                    if (firstName.isEmpty() || lastName.isEmpty() || 
                        day.isEmpty() || month.isEmpty() || year.isEmpty() || gender.isEmpty()) {
                        statusLabel.setText("Fehler: Alle Patientendaten erforderlich!");
                        return;
                    }
                    
                    String birthDate = year + "-" + month + "-" + day;
                    
                    createPatientThenOrder(firstName, lastName, birthDate, gender,
                                         doctorValue, doctorFirstNameBox, doctorLastNameBox,
                                         doctorPracticeNameBox, doctorEmailBox, doctorPhoneBox,
                                         status, priority, sampleType,
                                         testTypeIdsStr, dialogBox);
                }
                // ========== FALL 3: Neuer Arzt (Patient existiert) ==========
                else if ("-1".equals(doctorValue)) {
                    String firstName = doctorFirstNameBox.getText().trim();
                    String lastName = doctorLastNameBox.getText().trim();
                    String practiceName = doctorPracticeNameBox.getText().trim();
                    String email = doctorEmailBox.getText().trim();
                    String phone = doctorPhoneBox.getText().trim();
                    
                    if (firstName.isEmpty() || lastName.isEmpty() || practiceName.isEmpty()) {
                        statusLabel.setText("Fehler: Arztdaten unvollständig!");
                        return;
                    }
                    
                    Long patientId = Long.parseLong(patientValue);
                    
                    createDoctorThenOrder(firstName, lastName, practiceName, email, phone,
                                        patientId, status, priority, sampleType,
                                        testTypeIdsStr, dialogBox);
                }
            }
        });

        cancelButton.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                dialogBox.hide();
            }
        });

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        dialogPanel.add(buttonPanel);

        dialogBox.setWidget(dialogPanel);
        dialogBox.center();
        dialogBox.show();
    }
    
    private void createTestOrderDirectly(String status, String priority,
    									 String sampleType, Long patientId, Long doctorId,
    									 String testTypeIdsStr, DialogBox dialogBox) {
    	
    	List<Long> testTypeIds = parseTestTypeIds(testTypeIdsStr);
    	
    	 TestOrder newOrder = new TestOrder(status, priority, sampleType,
                 patientId, doctorId, testTypeIds);
    	 
    	 testOrderService.createTestOrder(newOrder, new TestOrderCallback() {
    	        @Override
    	        public void onSuccess(List<TestOrder> result) {
    	            dialogBox.hide();
    	            statusLabel.setText("✓ Auftrag erfolgreich erstellt!");
    	            loadTestOrders();
    	        }
    	        
    	        @Override
    	        public void onError(String error) {
    	            statusLabel.setText("Fehler beim Erstellen: " + error);
    	        }
    	    });
    }
    
    private void createPatientThenOrder(String firstName, String lastName, String birthDate,
            String gender, String doctorValue,
            TextBox doctorFirstNameBox, TextBox doctorLastNameBox,
            TextBox doctorPracticeNameBox, TextBox doctorEmailBox,
            TextBox doctorPhoneBox, String status,
            String priority, String sampleType, String testTypeIdsStr,
            DialogBox dialogBox) {

			Patient newPatient = new Patient(null, firstName, lastName, birthDate, gender);
			
			patientService.createPatient(newPatient, new PatientCallback() {
			@Override
			public void onSuccess(List<Patient> patients) {
			Long patientId = patients.get(0).getId();
			
			if ("-1".equals(doctorValue)) {

			String docFirstName = doctorFirstNameBox.getText().trim();
			String docLastName = doctorLastNameBox.getText().trim();
			String practiceName = doctorPracticeNameBox.getText().trim();
			String email = doctorEmailBox.getText().trim();
			String phone = doctorPhoneBox.getText().trim();
			
			if (docFirstName.isEmpty() || docLastName.isEmpty() || practiceName.isEmpty()) {
			statusLabel.setText("Fehler: Arztdaten unvollständig!");
			return;
			}
			
			createDoctorThenOrder(docFirstName, docLastName, practiceName, email, phone,
			             patientId, status, priority, sampleType,
			             testTypeIdsStr, dialogBox);
			} else {
			Long doctorId = Long.parseLong(doctorValue);
			createTestOrderDirectly(status, priority, sampleType,
			                patientId, doctorId, testTypeIdsStr, dialogBox);
				}
			}
			
			@Override
			public void onError(String error) {
			statusLabel.setText("Fehler beim Anlegen des Patienten: " + error);
					}
				});
			}
        
    private void createDoctorThenOrder(String firstName, String lastName, String practiceName,
            String email, String phone, Long patientId,
            String status, String priority,
            String sampleType, String testTypeIdsStr, DialogBox dialogBox) {

			Doctor newDoctor = new Doctor(null, firstName, lastName, practiceName, email, phone);
			
			doctorService.createDoctor(newDoctor, new DoctorCallback() {
			@Override
			public void onSuccess(List<Doctor> doctors) {
			Long doctorId = doctors.get(0).getId();
			
			createTestOrderDirectly(status, priority, sampleType,
			             patientId, doctorId, testTypeIdsStr, dialogBox);
			}
			
			@Override
			public void onError(String error) {
			statusLabel.setText("Fehler beim Anlegen des Arztes: " + error);
					}
				});
			}
    
    private List<Long> parseTestTypeIds(String idsStr) {
        List<Long> ids = new ArrayList<>();
        if (idsStr != null && !idsStr.trim().isEmpty()) {
            String[] parts = idsStr.split(",");
            for (String part : parts) {
                try {
                    ids.add(Long.parseLong(part.trim()));
                } catch (NumberFormatException e) {
                }
            }
        }
        return ids;
    }
   
    
	private void performSearch(String searchTerm) {
			
			if(searchTerm.isEmpty()) {
				loadTestOrders();
				return;
			}
			
			testOrderService.searchTestOrders(searchTerm, new TestOrderCallback() {
				
				@Override
				public void onSuccess(List<TestOrder> testOrders) {
					displayTestOrder(testOrders);
					
					if(testOrders.isEmpty()) {
						statusLabel.setText("Keine Aufträge gefunden für: " + searchTerm);
					} else {
						statusLabel.setText(testOrders.size() + " Aufträge gefunden.");
					}
				}
				
				@Override
				public void onError(String errorMessage) {
					statusLabel.setText("Fehleder bei der Suche: " + errorMessage);
				}
				
			});
		}
    
    private void createTableHeader() {
        testOrderTable.setText(0, 0, "Auftragsnummer ↕");
        testOrderTable.setText(0, 1, "Auftragsdatum ↕");
        testOrderTable.setText(0, 2, "Status ↕");
        testOrderTable.setText(0, 3, "Priorität ↕");
        testOrderTable.setText(0, 4, "Sample Typ");
        testOrderTable.setText(0, 5, "Patient");
        testOrderTable.setText(0, 6, "Doktor");
        testOrderTable.setText(0, 7, "Tests");
        
        testOrderTable.getCellFormatter().addStyleName(0, 1, "clickable-header");
        testOrderTable.getCellFormatter().addStyleName(0, 2, "clickable-header");
        testOrderTable.getCellFormatter().addStyleName(0, 3, "clickable-header");
        testOrderTable.getCellFormatter().addStyleName(0, 4, "clickable-header");
        
        testOrderTable.addClickHandler(event -> {
            Cell cell = testOrderTable.getCellForEvent(event);
            if (cell != null && cell.getRowIndex() == 0) {
                int column = cell.getCellIndex();
                switch(column) {
                    case 0: 
                        sortByOrderNumber();
                        break;
                    case 1: 
                        sortByOrderDate();
                        break;
                    case 2: 
                        sortByStatus();
                        break;

                    case 3: 
                        sortByPriority();
                        break;
                }
            }
        });
    }
    
    private void sortByOrderNumber() {
        Collections.sort(currentOrders, new Comparator<TestOrder>() {
            @Override
            public int compare(TestOrder o1, TestOrder o2) {
                if (orderNumberAscending) {
                    return o1.getOrderNumber().compareTo(o2.getOrderNumber());
                } else {
                    return o2.getOrderNumber().compareTo(o1.getOrderNumber());
                }
            }
        });
        orderNumberAscending = !orderNumberAscending;
        displayTestOrder(currentOrders);
    }

    private void sortByOrderDate() {
        Collections.sort(currentOrders, new Comparator<TestOrder>() {
            @Override
            public int compare(TestOrder o1, TestOrder o2) {
                if (orderDateAscending) {
                    return o1.getOrderDate().compareTo(o2.getOrderDate());
                } else {
                    return o2.getOrderDate().compareTo(o1.getOrderDate());
                }
            }
        });
        orderDateAscending = !orderDateAscending;
        displayTestOrder(currentOrders);
    }

    private void sortByStatus() {
        statusSortCycleIndex = (statusSortCycleIndex + 1) % statusSortCycle.size();
        
        final String priorityStatus = statusSortCycle.get(statusSortCycleIndex);
        
        Collections.sort(currentOrders, new Comparator<TestOrder>() {
            @Override
            public int compare(TestOrder o1, TestOrder o2) {
                if ("default".equals(priorityStatus)) {
                    return o1.getId().compareTo(o2.getId());
                }

                String status1 = o1.getStatus();
                String status2 = o2.getStatus();
                
                boolean isO1Priority = status1.equals(priorityStatus);
                boolean isO2Priority = status2.equals(priorityStatus);

                if (isO1Priority && !isO2Priority) {
                    return -1; 
                }
                if (!isO1Priority && isO2Priority) {
                    return 1;  
                }
                
                return o1.getOrderDate().compareTo(o2.getOrderDate());
            }
        });

        displayTestOrder(currentOrders);
        
        if ("default".equals(priorityStatus)) {
            statusLabel.setText("Sortierung zurückgesetzt. " + currentOrders.size() + " Aufträge geladen.");
        } else {
            statusLabel.setText("Sortiert nach: '" + priorityStatus + "'.");
        }
    }

    private void sortByPriority() {
        Collections.sort(currentOrders, new Comparator<TestOrder>() {
            @Override
            public int compare(TestOrder o1, TestOrder o2) {
                if (priorityAscending) {
                    return o1.getPriority().compareTo(o2.getPriority());
                } else {
                    return o2.getPriority().compareTo(o1.getPriority());
                }
            }
        });
        priorityAscending = !priorityAscending;
        displayTestOrder(currentOrders);
    }
    
    private void loadTestOrders() {
    	
    	testOrderService.getAllTestOrders(new TestOrderCallback() {
    		 
    		@Override
    		public void onSuccess(List<TestOrder> testOrders) {
    			currentOrders = testOrders;
    			displayTestOrder(testOrders);
    			statusLabel.setText(testOrders.size() + " Aufträge geladen.");
    		}
    		
    		@Override
    		public void onError(String errorMessage) {
    			statusLabel.setText("Fehler: " + errorMessage);
    		}
    	});
    }
    
    private void displayTestOrder(List<TestOrder> testOrders) {
        while (testOrderTable.getRowCount() > 1) {
            testOrderTable.removeRow(1);
        }

        for (int i = 0; i < testOrders.size(); i++) {
            TestOrder testOrder = testOrders.get(i);

            int row = i + 1;
            testOrderTable.setText(row, 0, testOrder.getOrderNumber());
            testOrderTable.setText(row, 1, formatGermanDate(testOrder.getOrderDate()));
            
            // ✨ Status-Zelle mit Edit-Button ✨
            HorizontalPanel statusPanel = new HorizontalPanel();
            statusPanel.setSpacing(10);
            
            // Status-Label
            Label statusLabel = new Label(testOrder.getStatus());
            statusLabel.getElement().getStyle().setProperty("fontWeight", "bold");
            statusPanel.add(statusLabel);
            
            // Edit-Button
            Button editButton = new Button("Bearbeiten");
            editButton.addClickHandler(new ClickHandler() {
                @Override
                public void onClick(ClickEvent event) {
                    showEditStatusDialog(testOrder);
                }
            });
            statusPanel.add(editButton);
            
            testOrderTable.setWidget(row, 2, statusPanel);
            
            testOrderTable.setText(row, 3, testOrder.getPriority());
            testOrderTable.setText(row, 4, testOrder.getSampleType());
            testOrderTable.setText(row, 5, testOrder.getPatientName());
            testOrderTable.setText(row, 6, testOrder.getDoctorName());
            testOrderTable.setText(row, 7, testOrder.getTestTypeNames());
        }
    }
    
    private void showEditStatusDialog(TestOrder testOrder) {
        final DialogBox dialogBox = new DialogBox();
        dialogBox.setText("Status bearbeiten");
        dialogBox.setAnimationEnabled(true);
        dialogBox.setGlassEnabled(true);
        
        VerticalPanel dialogPanel = new VerticalPanel();
        dialogPanel.setSpacing(15);
        
        // Auftragsinformationen anzeigen
        Grid infoGrid = new Grid(3, 2);
        infoGrid.setWidget(0, 0, new Label("Auftragsnummer:"));
        Label orderNumberLabel = new Label(testOrder.getOrderNumber());
        orderNumberLabel.getElement().getStyle().setProperty("fontWeight", "bold");
        infoGrid.setWidget(0, 1, orderNumberLabel);
        
        infoGrid.setWidget(1, 0, new Label("Patient:"));
        infoGrid.setWidget(1, 1, new Label(testOrder.getPatientName()));
        
        infoGrid.setWidget(2, 0, new Label("Aktueller Status:"));
        Label currentStatusLabel = new Label(testOrder.getStatus());
        currentStatusLabel.getElement().getStyle().setProperty("fontWeight", "bold");
        currentStatusLabel.getElement().getStyle().setProperty("color", "#0066cc");
        infoGrid.setWidget(2, 1, currentStatusLabel);
        
        dialogPanel.add(infoGrid);
        
        // Trennlinie
        Label separator = new Label("─────────────────────────");
        separator.getElement().getStyle().setProperty("color", "#cccccc");
        dialogPanel.add(separator);
        
        // Status-Auswahl
        Label selectLabel = new Label("Neuer Status:");
        selectLabel.getElement().getStyle().setProperty("fontWeight", "bold");
        selectLabel.getElement().getStyle().setProperty("marginTop", "10px");
        dialogPanel.add(selectLabel);
        
        final ListBox statusListBox = new ListBox();
        statusListBox.setWidth("300px");
        statusListBox.addItem("Ausstehend", "Ausstehend");
        statusListBox.addItem("In Bearbeitung", "In Bearbeitung");
        statusListBox.addItem("Abgeschlossen", "Abgeschlossen");
        statusListBox.addItem("Storniert", "Storniert");
        
        // Setze aktuellen Status als ausgewählt
        String currentStatus = testOrder.getStatus();
        for (int i = 0; i < statusListBox.getItemCount(); i++) {
            if (statusListBox.getValue(i).equals(currentStatus)) {
                statusListBox.setSelectedIndex(i);
                break;
            }
        }
        
        dialogPanel.add(statusListBox);
        
        // Buttons
        HorizontalPanel buttonPanel = new HorizontalPanel();
        buttonPanel.setSpacing(10);
        buttonPanel.getElement().getStyle().setProperty("marginTop", "20px");
        
        Button saveButton = new Button("Speichern");
        saveButton.setWidth("120px");
        saveButton.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                String newStatus = statusListBox.getSelectedValue();
                
                if (newStatus.equals(currentStatus)) {
                    statusLabel.setText("Status wurde nicht geändert.");
                    dialogBox.hide();
                    return;
                }
                
                saveButton.setEnabled(false);
                saveButton.setText("Speichert...");
                
                testOrderService.updateOrderStatus(testOrder.getId(), newStatus, new TestOrderCallback() {
                    @Override
                    public void onSuccess(List<TestOrder> result) {
                        dialogBox.hide();
                        statusLabel.setText("Status erfolgreich geändert zu: " + newStatus);
                        loadTestOrders(); 
                    }
                    
                    @Override
                    public void onError(String error) {
                        statusLabel.setText("Fehler beim Ändern des Status: " + error);
                        saveButton.setEnabled(true);
                        saveButton.setText("Speichern");
                    }
                });
            }
        });
        
        Button cancelButton = new Button("Abbrechen");
        cancelButton.setWidth("120px");
        cancelButton.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                dialogBox.hide();
            }
        });
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        dialogPanel.add(buttonPanel);
        
        dialogBox.setWidget(dialogPanel);
        dialogBox.center();
        dialogBox.show();
    }
    
    
    
    private String formatGermanDate(String isoDate) {
        if (isoDate == null || isoDate.isEmpty()) {
            return "";
        }
        
        try {
            String[] parts = isoDate.split("-");
            
            if (parts.length == 3) {
                String year = parts[0];   // "1990"
                String month = parts[1];  // "06"
                String day = parts[2];    // "15"
                
                return day + "." + month + "." + year;
            }
            
            return isoDate; 
        } catch (Exception e) {
            return isoDate;
        }
    }

}
