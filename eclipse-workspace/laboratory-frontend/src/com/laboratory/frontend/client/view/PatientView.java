package com.laboratory.frontend.client.view;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import com.google.gwt.user.client.ui.Button;
import com.google.gwt.user.client.ui.DialogBox;
import com.google.gwt.user.client.ui.FlexTable;
import com.google.gwt.user.client.ui.Grid;
import com.google.gwt.user.client.ui.HorizontalPanel;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.VerticalPanel;
import com.laboratory.frontend.client.service.PatientService;
import com.laboratory.frontend.client.service.callback.PatientCallback;
import com.laboratory.frontend.client.model.Patient;

import com.google.gwt.user.client.ui.TextBox;
import com.google.gwt.event.dom.client.KeyUpHandler;
import com.google.gwt.event.dom.client.ClickEvent;
import com.google.gwt.event.dom.client.ClickHandler;
import com.google.gwt.event.dom.client.KeyUpEvent;
import com.google.gwt.user.client.ui.ListBox;

public class PatientView extends VerticalPanel {
	
	private FlexTable patientTable;
    private Label statusLabel;
    private TextBox searchBox;
    
    private PatientService patientService;
    private List<Patient> allPatients;
    
    public PatientView() {
    	patientService = new PatientService();
    	buildUI();
    	loadPatients();
    }
    
    private void buildUI() {
    	
    	this.setSpacing(15);
    	Label title = new Label("Patienten-Liste");
    	this.add(title);
    	
    	HorizontalPanel topPanel = new HorizontalPanel();
        topPanel.setSpacing(10);
    	
    	searchBox = new TextBox();
        searchBox.setWidth("350px");
        searchBox.getElement().setAttribute("placeholder", "Suche nach Name, Patientennummer oder Geburtstag");
        
        searchBox.addKeyUpHandler(new KeyUpHandler() {
            @Override
            public void onKeyUp(KeyUpEvent event) {
                String searchTerm = searchBox.getText().trim();
                performSearch(searchTerm);
            }
        });
        
        Button addPatientButton = new Button("Neuer Patient");
        addPatientButton.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                showAddPatientDialog(); 
            }
        });
        
        
        Button editPatientButton = new Button("Patient bearbeiten");
        editPatientButton.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                showSelectPatientDialog();
            }
        });
        
        Button deletePatientButton = new Button("Patienten entfernen");
        deletePatientButton.addClickHandler(new ClickHandler() {
        	@Override public void onClick(ClickEvent event) {
        		showDeletePatientDialog();
        	}
        });
        
        topPanel.add(searchBox);
        topPanel.add(addPatientButton);
        topPanel.add(editPatientButton);
        topPanel.add(deletePatientButton);
        
        
        this.add(topPanel);
    	
    	patientTable = new FlexTable();
    	patientTable.setBorderWidth(1);
    	
    	createTableHeader();
    	
    	this.add(patientTable);
    	
    	statusLabel = new Label("");
    	this.add(statusLabel);
    }
    
    private void showDeletePatientDialog() {
    	if (allPatients == null || allPatients.isEmpty()) {
    		statusLabel.setText("Keine Patienten zum Löschen vorhanden.");
    		return;
    	}
    	
    	final DialogBox dialogBox = new DialogBox();
    	dialogBox.setText("Patient zum Löschen auswählen");
    	dialogBox.setAnimationEnabled(true);
    	dialogBox.setGlassEnabled(true);
    	
    	VerticalPanel dialogPanel = new VerticalPanel();
    	dialogPanel.setSpacing(10);
    	
    	Label infoLabel = new Label("Bitte wählen Sie einen Patienten zum Löschen aus:");
    	dialogPanel.add(infoLabel);
    	
    	final ListBox patientListBox = new ListBox();
    	patientListBox.setWidth("400px");
    	patientListBox.addItem("-- Bitte wählen --", "");
    	
    	List<Patient> sortedPatients = new ArrayList<>(allPatients);
    	Collections.sort(sortedPatients, new Comparator<Patient>() {
    		@Override
    		public int compare(Patient p1, Patient p2) {
    			int lastNameCompare = p1.getLastName().compareToIgnoreCase(p2.getLastName());
    			if (lastNameCompare != 0) {
    				return lastNameCompare;
    			}
    			return p1.getFirstName().compareToIgnoreCase(p2.getFirstName());
    			}
    	});
    	
    	for (Patient patient : sortedPatients) {
    		String displayText = patient.getLastName() + ", " + patient.getFirstName() + " (PN: " + patient.getPatientNumber() + ")";
    		patientListBox.addItem(displayText, String.valueOf(patient.getId()));
    	}
    	
    	dialogPanel.add(patientListBox);
    	
    	HorizontalPanel buttonPanel = new HorizontalPanel();
    	buttonPanel.setSpacing(10);
    	
    	Button deleteButton = new Button("Löschen");
    	Button cancelButton = new Button("Abbrechen");
    	
    	deleteButton.addClickHandler(new ClickHandler() {
    		@Override
    		public void onClick(ClickEvent event) {
    			int selectedIndex = patientListBox.getSelectedIndex();
    			
    			if (selectedIndex <= 0) {
    				statusLabel.setText("Bitte wählen Sie einen Patienten aus.");
    				return;
    			}
    			
    			String selectedIdStr = patientListBox.getValue(selectedIndex);
    			Long selectedId = Long.parseLong(selectedIdStr);
    			
    			Patient selectedPatient = null;
    			for (Patient p : allPatients) {
    				if( p.getId().equals(selectedId)) {
    					selectedPatient = p;
    					break;
    				}
    			}
    			
    			if (selectedPatient != null) {
    				dialogBox.hide();
    				showConfirmDeleteDialog(selectedPatient);
    			} else {
    				statusLabel.setText("Fehler: Patient nicht gefunden.");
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
    
    private void showConfirmDeleteDialog(final Patient patient) {
    	final DialogBox confirmDialog = new DialogBox();
    	
    	confirmDialog.setText("Löschen bestätigen");
    	confirmDialog.setAnimationEnabled(true);
    	confirmDialog.setGlassEnabled(true);
    	
    	VerticalPanel dialogPanel = new VerticalPanel();
    	dialogPanel.setSpacing(15);
    	
    	Label warningLabel = new Label("WARNUNG: Diese Aktion kann nicht rückgängig gemacht werden!");
    	warningLabel.getElement().getStyle().setColor("red");
    	warningLabel.getElement().getStyle().setProperty("fontWeight","bold");
    	dialogPanel.add(warningLabel);
    	
    	Label confirmLabel = new Label("Möchten Sie folgenden Patienten wirklich löschen?");
    	dialogPanel.add(confirmLabel);
    	
    	Grid patientInfoGrid = new Grid(5,2);
    	patientInfoGrid.setWidget(0, 0, new Label("Vorname:"));
        patientInfoGrid.setWidget(0, 1, new Label(patient.getFirstName()));
        patientInfoGrid.setWidget(1, 0, new Label("Nachname:"));
        patientInfoGrid.setWidget(1, 1, new Label(patient.getLastName()));
        patientInfoGrid.setWidget(2, 0, new Label("Patientennummer:"));
        patientInfoGrid.setWidget(2, 1, new Label(patient.getPatientNumber()));
        patientInfoGrid.setWidget(3, 0, new Label("Geburtsdatum:"));
        patientInfoGrid.setWidget(3, 1, new Label(formatGermanDate(patient.getDateOfBirth())));
        patientInfoGrid.setWidget(4, 0, new Label("Geschlecht:"));
        patientInfoGrid.setWidget(4, 1, new Label(patient.getGender()));
        
        dialogPanel.add(patientInfoGrid);
        
        HorizontalPanel buttonPanel = new HorizontalPanel();
        buttonPanel.setSpacing(10);
        
        Button confirmButton = new Button("Ja, löschen");
        confirmButton.getElement().getStyle().setBackgroundColor("#d9534f");
        confirmButton.getElement().getStyle().setColor("red");
        
        Button cancelButton = new Button("Abbrechen");
        
        confirmButton.addClickHandler(new ClickHandler() {
        	@Override
        	public void onClick(ClickEvent event) {
        		patientService.deletePatient(patient.getId(), new PatientCallback() {
        			@Override
        			public void onSuccess(List<Patient> patients) {
        				confirmDialog.hide();
        				statusLabel.setText("Patient \"" + patient.getFirstName() + " " + 
                                patient.getLastName() + "\" wurde erfolgreich gelöscht.");
        				loadPatients();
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
    
    
    private void showSelectPatientDialog() {
        if (allPatients == null || allPatients.isEmpty()) {
            statusLabel.setText("Keine Patienten zum Bearbeiten vorhanden.");
            return;
        }
        
        final DialogBox dialogBox = new DialogBox();
        dialogBox.setText("Patient zum Bearbeiten auswählen");
        dialogBox.setAnimationEnabled(true);
        dialogBox.setGlassEnabled(true);
        
        VerticalPanel dialogPanel = new VerticalPanel();
        dialogPanel.setSpacing(10);
        
        Label infoLabel = new Label("Bitte wählen Sie einen Patienten aus:");
        dialogPanel.add(infoLabel);
        
        final ListBox patientListBox = new ListBox();
        patientListBox.setWidth("400px");
        patientListBox.addItem("-- Bitte wählen --", "");
        
        List<Patient> sortedPatients = new java.util.ArrayList<>(allPatients);
        Collections.sort(sortedPatients, new Comparator<Patient>() {
            @Override
            public int compare(Patient p1, Patient p2) {
                int lastNameCompare = p1.getLastName().compareToIgnoreCase(p2.getLastName());
                if (lastNameCompare != 0) {
                    return lastNameCompare;
                }
                return p1.getFirstName().compareToIgnoreCase(p2.getFirstName());
            }
        });
        
        for (Patient patient : sortedPatients) {
            String displayText = patient.getLastName() + ", " + patient.getFirstName() + 
                               " (PN: " + patient.getPatientNumber() + ")";
            patientListBox.addItem(displayText, String.valueOf(patient.getId()));
        }
        
        dialogPanel.add(patientListBox);
        
        HorizontalPanel buttonPanel = new HorizontalPanel();
        buttonPanel.setSpacing(10);
        
        Button selectButton = new Button("Bearbeiten");
        Button cancelButton = new Button("Abbrechen");
        
        selectButton.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                int selectedIndex = patientListBox.getSelectedIndex();
                
                if (selectedIndex <= 0) {
                    statusLabel.setText("Bitte wählen Sie einen Patienten aus.");
                    return;
                }
                
                String selectedIdStr = patientListBox.getValue(selectedIndex);
                Long selectedId = Long.parseLong(selectedIdStr);
                
                Patient selectedPatient = null;
                for (Patient p : allPatients) {
                    if (p.getId().equals(selectedId)) {
                        selectedPatient = p;
                        break;
                    }
                }
                
                if (selectedPatient != null) {
                    dialogBox.hide();
                    showEditPatientDialog(selectedPatient);
                } else {
                    statusLabel.setText("Fehler: Patient nicht gefunden.");
                }
            }
        });
        
        cancelButton.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                dialogBox.hide();
            }
        });
        
        buttonPanel.add(selectButton);
        buttonPanel.add(cancelButton);
        dialogPanel.add(buttonPanel);
        
        dialogBox.setWidget(dialogPanel);
        dialogBox.center();
        dialogBox.show();
    }
    
    private void showAddPatientDialog() {
    	final DialogBox dialogBox = new DialogBox();
    	dialogBox.setText("Neuen Patienten anlegen");
    	dialogBox.setAnimationEnabled(true);
    	dialogBox.setGlassEnabled(true);
    	
    	VerticalPanel dialogPanel = new VerticalPanel();
    	dialogPanel.setSpacing(10);
    	
    	Grid formGrid = new Grid(4, 2);
    	formGrid.setWidget(0, 0, new Label("Vorname:"));
    	final TextBox firstNameBox = new TextBox();
    	formGrid.setWidget(0, 1, firstNameBox);
    	
    	formGrid.setWidget(1, 0, new Label("Nachname:"));
        final TextBox lastNameBox = new TextBox();
        formGrid.setWidget(1, 1, lastNameBox);
        
        formGrid.setWidget(2, 0, new Label("Geburtsdatum:"));
        final TextBox dateOfBirthBox = new TextBox();
        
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
        
        formGrid.setWidget(2, 1, datePanel);
        
        formGrid.setWidget(3, 0, new Label("Geschlecht:"));
        final ListBox genderBox = new ListBox();
        genderBox.addItem("Bitte wählen", "");
        genderBox.addItem("Männlich", "M");
        genderBox.addItem("Weiblich", "W");
        genderBox.addItem("Divers", "D");
        
        
        formGrid.setWidget(3, 1, genderBox);
        
        dialogPanel.add(formGrid);
        
        HorizontalPanel buttonPanel = new HorizontalPanel();
        buttonPanel.setSpacing(10);
        
        Button saveButton = new Button("Speichern");
        Button cancelButton = new Button("Abbrechen");
        
        saveButton.addClickHandler(new ClickHandler() {
        	@Override
        	public void onClick(ClickEvent event) {
        		String firstName = firstNameBox.getText().trim();
                String lastName = lastNameBox.getText().trim();
                
                String day = dayBox.getValue(dayBox.getSelectedIndex());
                String month = monthBox.getValue(monthBox.getSelectedIndex());
                String year = yearBox.getValue(yearBox.getSelectedIndex());
                String gender = genderBox.getValue(genderBox.getSelectedIndex());
                
                if (firstName.isEmpty() || lastName.isEmpty() 
                        || gender.isEmpty()) {
                        statusLabel.setText("Fehler: Alle Felder müssen ausgefüllt werden!");
                        return;
                    }
                
                if (firstName.isEmpty() || lastName.isEmpty() ) {
                    statusLabel.setText("Fehler: Name und Patientennummer müssen ausgefüllt werden!");
                    return;
                }
                
                if (day.isEmpty() || month.isEmpty() || year.isEmpty()) {
                    statusLabel.setText("Fehler: Bitte vollständiges Geburtsdatum auswählen!");
                    return;
                }
                
                if (gender.isEmpty()) {
                    statusLabel.setText("Fehler: Bitte Geschlecht auswählen!");
                    return;
                }
                
                String dateOfBirth = year + "-" + month + "-" + day;
                
                
                Patient newPatient = new Patient(null, firstName, lastName,
                		 dateOfBirth, gender);
                
                patientService.createPatient(newPatient, new PatientCallback() {
                	@Override
                	public void onSuccess(List<Patient> patients) {
                		dialogBox.hide();
                		statusLabel.setText("Patient erfolgreich angelegt.");
                		loadPatients();
                	}
                	
                	 @Override
                	 public void onError(String errorMessage) {
                		 statusLabel.setText("Fehler beim Anlegen " + errorMessage);
                	 }
                });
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
    
    private void showEditPatientDialog(final Patient patient) {
        final DialogBox dialogBox = new DialogBox();
        dialogBox.setText("Patient bearbeiten");
        dialogBox.setAnimationEnabled(true);
        dialogBox.setGlassEnabled(true);
        
        VerticalPanel dialogPanel = new VerticalPanel();
        dialogPanel.setSpacing(10);
        
        Grid formGrid = new Grid(4, 2);
        formGrid.setWidget(0, 0, new Label("Vorname:"));
        final TextBox firstNameBox = new TextBox();
        firstNameBox.setText(patient.getFirstName());
        formGrid.setWidget(0, 1, firstNameBox);
        
        formGrid.setWidget(1, 0, new Label("Nachname:"));
        final TextBox lastNameBox = new TextBox();
        lastNameBox.setText(patient.getLastName());
        formGrid.setWidget(1, 1, lastNameBox);
        
        formGrid.setWidget(2, 0, new Label("Geburtsdatum:"));
        HorizontalPanel datePanel = new HorizontalPanel();
        datePanel.setSpacing(5);
        
        String[] dateParts = patient.getDateOfBirth().split("-");
        String existingYear = dateParts[0];
        String existingMonth = dateParts[1];
        String existingDay = dateParts[2];
        
        final ListBox dayBox = new ListBox();
        dayBox.addItem("Tag", "");
        for (int i = 1; i <= 31; i++) {
            String day = (i < 10) ? "0" + i : String.valueOf(i);
            dayBox.addItem(day, day);
            if (day.equals(existingDay)) {
                dayBox.setSelectedIndex(i);
            }
        }
        
        final ListBox monthBox = new ListBox();
        monthBox.addItem("Monat", "");
        String[] months = {"Januar", "Februar", "März", "April", "Mai", "Juni", 
                          "Juli", "August", "September", "Oktober", "November", "Dezember"};
        for (int i = 0; i < months.length; i++) {
            String monthValue = (i + 1 < 10) ? "0" + (i + 1) : String.valueOf(i + 1);
            monthBox.addItem(months[i], monthValue);
            if (monthValue.equals(existingMonth)) {
                monthBox.setSelectedIndex(i + 1);
            }
        }
        
        final ListBox yearBox = new ListBox();
        yearBox.addItem("Jahr", "");
        int yearIndex = 1;
        for (int i = 2024; i >= 1920; i--) {
            yearBox.addItem(String.valueOf(i), String.valueOf(i));
            if (String.valueOf(i).equals(existingYear)) {
                yearBox.setSelectedIndex(yearIndex);
            }
            yearIndex++;
        }
        
        datePanel.add(dayBox);
        datePanel.add(monthBox);
        datePanel.add(yearBox);
        formGrid.setWidget(2, 1, datePanel);
        
        formGrid.setWidget(3, 0, new Label("Geschlecht:"));
        final ListBox genderBox = new ListBox();
        genderBox.addItem("Bitte wählen", "");
        genderBox.addItem("Männlich", "M");
        genderBox.addItem("Weiblich", "W");
        genderBox.addItem("Divers", "D");
        
        for (int i = 0; i < genderBox.getItemCount(); i++) {
            if (genderBox.getValue(i).equals(patient.getGender())) {
                genderBox.setSelectedIndex(i);
                break;
            }
        }
        
        formGrid.setWidget(3, 1, genderBox);
        
        dialogPanel.add(formGrid);
        
        HorizontalPanel buttonPanel = new HorizontalPanel();
        buttonPanel.setSpacing(10);
        
        Button saveButton = new Button("Speichern");
        Button cancelButton = new Button("Abbrechen");
        
        saveButton.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                String firstName = firstNameBox.getText().trim();
                String lastName = lastNameBox.getText().trim();
                
                String day = dayBox.getValue(dayBox.getSelectedIndex());
                String month = monthBox.getValue(monthBox.getSelectedIndex());
                String year = yearBox.getValue(yearBox.getSelectedIndex());
                String gender = genderBox.getValue(genderBox.getSelectedIndex());
                
                if (firstName.isEmpty() || lastName.isEmpty()) {
                    statusLabel.setText("Fehler: Name und Patientennummer müssen ausgefüllt werden!");
                    return;
                }
                
                if (day.isEmpty() || month.isEmpty() || year.isEmpty()) {
                    statusLabel.setText("Fehler: Bitte vollständiges Geburtsdatum auswählen!");
                    return;
                }
                
                if (gender.isEmpty()) {
                    statusLabel.setText("Fehler: Bitte Geschlecht auswählen!");
                    return;
                }
                
                String dateOfBirth = year + "-" + month + "-" + day;
                
                Patient updatedPatient = new Patient(null, firstName, lastName, patient.getPatientNumber(),
                         dateOfBirth, gender);
                
                patientService.updatePatient(patient.getId(), updatedPatient, new PatientCallback() {
                    @Override
                    public void onSuccess(List<Patient> patients) {
                        dialogBox.hide();
                        statusLabel.setText("Patient erfolgreich aktualisiert.");
                        loadPatients();
                    }
                    
                    @Override
                    public void onError(String errorMessage) {
                        statusLabel.setText("Fehler beim Aktualisieren: " + errorMessage);
                    }
                });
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
    
    private void performSearch(String searchTerm) {
        
        if (searchTerm.isEmpty()) {
            loadPatients();
            return;
        }
        
        patientService.searchPatients(searchTerm, new PatientCallback() {
            
            @Override
            public void onSuccess(List<Patient> patients) {
                displayPatients(patients);
                
                if (patients.isEmpty()) {
                    statusLabel.setText("Keine Patienten gefunden für: " + searchTerm);
                } else {
                    statusLabel.setText(patients.size() + " Patienten gefunden.");
                }
            }
            
            @Override
            public void onError(String errorMessage) {
                statusLabel.setText("Fehler bei der Suche: " + errorMessage);
            }
        });
    }
    
    
    
    private void createTableHeader() {
        patientTable.setText(0, 0, "Patientennummer");
        patientTable.setText(0, 1, "Vorname");
        patientTable.setText(0, 2, "Nachname");
        patientTable.setText(0, 3, "Geburtsdatum");
        patientTable.setText(0, 4, "Geschlecht");
    }
    
    private void loadPatients() {
    	
    	patientService.getAllPatients(new PatientCallback() {
    		 
    		@Override
    		public void onSuccess(List<Patient> patients) {
    			allPatients = patients;
    			displayPatients(patients);
    			statusLabel.setText(patients.size() + " Patienten geladen.");
    		}
    		
    		@Override
    		public void onError(String errorMessage) {
    			statusLabel.setText("Fehler: " + errorMessage);
    		}
    	});
    }
    
    private void displayPatients(List<Patient> patients) {
    	while (patientTable.getRowCount() > 1) {
    		patientTable.removeRow(1);
    	}
    	
    	for (int i = 0; i < patients.size(); i++) {
    		Patient patient = patients.get(i);
    		
    		int row = i + 1;
            patientTable.setText(row, 0, patient.getPatientNumber());
            patientTable.setText(row, 1, patient.getFirstName());
            patientTable.setText(row, 2, patient.getLastName());
            patientTable.setText(row, 3, formatGermanDate(patient.getDateOfBirth()));
            patientTable.setText(row, 4, patient.getGender());
            
    	}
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
    
    private String convertGermanToISO(String germanDate) {
        if (germanDate == null || germanDate.trim().isEmpty()) {
            return "";
        }
        
        try {
            germanDate = germanDate.trim();
            
            String[] parts = germanDate.split("\\.");
            
            if (parts.length != 3) {
                return null; 
            }
            
            String day = padZeroDate(parts[0]);     
            String month = padZeroDate(parts[1]);  
            String year = parts[2];                  
            
            if (year.length() != 4) {
                return null;
            }
            
            if (day.length() != 2 || month.length() != 2) {
                return null;
            }

            int dayNum = Integer.parseInt(day);
            int monthNum = Integer.parseInt(month);
            int yearNum = Integer.parseInt(year);
            

            if (dayNum < 1 || dayNum > 31) {
                return null;
            }
            if (monthNum < 1 || monthNum > 12) {
                return null;
            }
            if (yearNum < 1900 || yearNum > 2100) {
                return null;
            }
            

            return year + "-" + month + "-" + day;
            
        } catch (NumberFormatException e) {
            return null; 
        } catch (Exception e) {
            return null;
        }
    }
    
    private String padZeroDate(String number) {
        if (number == null) {
            return "00";
        }
        
        number = number.trim();
        
        if (number.length() == 1) {
            return "0" + number;
        }
        
        return number;
    }
    
    private String normalizeGermanDate(String germanDate) {
        if (germanDate == null || germanDate.trim().isEmpty()) {
            return "";
        }
        
        try {
            germanDate = germanDate.trim();
            String[] parts = germanDate.split("\\.");
            
            if (parts.length != 3) {
                return germanDate; // Gib Original zurück wenn ungültig
            }
            
            String day = padZeroDate(parts[0]);
            String month = padZeroDate(parts[1]);
            String year = parts[2];
            
            return day + "." + month + "." + year;
            
        } catch (Exception e) {
            return germanDate;
        }
    }

}
