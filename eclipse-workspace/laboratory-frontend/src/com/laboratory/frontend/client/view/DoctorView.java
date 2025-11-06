package com.laboratory.frontend.client.view;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import com.google.gwt.event.dom.client.ClickEvent;
import com.google.gwt.event.dom.client.ClickHandler;
import com.google.gwt.event.dom.client.KeyUpEvent;
import com.google.gwt.user.client.ui.Button;
import com.google.gwt.user.client.ui.DialogBox;
import com.google.gwt.user.client.ui.FlexTable;
import com.google.gwt.user.client.ui.Grid;
import com.google.gwt.user.client.ui.HorizontalPanel;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.ListBox;
import com.google.gwt.user.client.ui.TextBox;
import com.google.gwt.user.client.ui.VerticalPanel;
import com.laboratory.frontend.client.service.DoctorService;
import com.laboratory.frontend.client.service.callback.DoctorCallback;
import com.laboratory.frontend.client.service.callback.PatientCallback;
import com.laboratory.frontend.client.model.Doctor;
import com.laboratory.frontend.client.model.Patient;
import com.google.gwt.event.dom.client.KeyUpHandler;

public class DoctorView extends VerticalPanel {
	
	private FlexTable doctorTable;
	private Label statusLabel;
	private TextBox searchBox;
	
	private DoctorService doctorService;
	private List<Doctor> allDoctors;
	
	public DoctorView() {
		doctorService = new DoctorService();
		buildUI();
		loadDoctors();
	}
	
	private void buildUI() {
	    	
	    	this.setSpacing(15);
	    	Label title = new Label("Patienten-Liste");
	    	this.add(title);
	    	
	    	HorizontalPanel topPanel = new HorizontalPanel();
	    	topPanel.setSpacing(10);
	    	
	    	searchBox = new TextBox();
	    	searchBox.setWidth("300px");
	    	searchBox.getElement().setAttribute("placeholder", "Suche nach Doktornamen oder Praxisnamen");	    	
	    	
	    	searchBox.addKeyUpHandler(new KeyUpHandler() {
	    		@Override
	    		public void onKeyUp(KeyUpEvent event) {
	    			String searchTerm = searchBox.getText().trim();
	    			performSearch(searchTerm);
	    		}
	    	});
	    	
	    	Button addDoctorButton = new Button("Neuer Doktor");
	    	addDoctorButton.addClickHandler(new ClickHandler(){
	    		@Override
	    		public void onClick(ClickEvent event) {
	    			showAddDoctorDialog();
	    		}
	    	});
	    	
	    	Button editDoctorButton = new Button("Doktor bearbeiten");
	    	editDoctorButton.addClickHandler(new ClickHandler(){
	    		@Override
	    		public void onClick(ClickEvent event) {
	    			showSelectDoctorDialog();
	    		}
	    	});
	    	
	    	Button deleteDoctorButton = new Button("Doktor entfernen");
	    	deleteDoctorButton.addClickHandler(new ClickHandler(){
	    		@Override
	    		public void onClick(ClickEvent event) {
	    			showDeleteDoctorDialog();
	    		}
	    	});
	    	
	    	topPanel.add(searchBox);
	    	topPanel.add(addDoctorButton);
	    	topPanel.add(editDoctorButton);
	    	topPanel.add(deleteDoctorButton);
	    	
	    	this.add(topPanel);
	    	
	    	doctorTable = new FlexTable();
	    	doctorTable.setBorderWidth(1);
	    	
	    	createTableHeader();
	    	
	    	this.add(doctorTable);
	    	
	    	statusLabel = new Label("");
	    	this.add(statusLabel);
	    }
	
	private void performSearch(String searchTerm) {
		
		if(searchTerm.isEmpty()) {
			loadDoctors();
			return;
		}
		
		doctorService.searchDoctors(searchTerm, new DoctorCallback() {
			
			@Override
			public void onSuccess(List<Doctor> doctors) {
				displayDoctors(doctors);
				
				if(doctors.isEmpty()) {
					statusLabel.setText("Keine Doktoren gefunden für: " + searchTerm);
				} else {
					statusLabel.setText(doctors.size() + " Doktoren gefunden.");
				}
			}
			
			@Override
			public void onError(String errorMessage) {
				statusLabel.setText("Fehleder bei der Suche: " + errorMessage);
			}
			
		});
	}
	
	private void createTableHeader() {
        doctorTable.setText(0, 0, "Vorname");
        doctorTable.setText(0, 1, "Nachname");
        doctorTable.setText(0, 2, "Praxisname");
        doctorTable.setText(0, 3, "Email");
        doctorTable.setText(0, 4, "Telefon Nr.");
    }
	
	private void showAddDoctorDialog() {
    	final DialogBox dialogBox = new DialogBox();
    	dialogBox.setText("Neuen Doktor anlegen");
    	dialogBox.setAnimationEnabled(true);
    	dialogBox.setGlassEnabled(true);
    	
    	VerticalPanel dialogPanel = new VerticalPanel();
    	dialogPanel.setSpacing(10);
    	
    	Grid formGrid = new Grid(5, 2);
    	formGrid.setWidget(0, 0, new Label("Vorname:"));
    	final TextBox firstNameBox = new TextBox();
    	formGrid.setWidget(0, 1, firstNameBox);
    	
    	formGrid.setWidget(1, 0, new Label("Nachname:"));
        final TextBox lastNameBox = new TextBox();
        formGrid.setWidget(1, 1, lastNameBox);
        
        formGrid.setWidget(2, 0, new Label("Praxisname:"));
        final TextBox practiceNameBox = new TextBox();
        formGrid.setWidget(2, 1, practiceNameBox);
        
        formGrid.setWidget(3, 0, new Label("Email:"));
        final TextBox emailBox = new TextBox();
        formGrid.setWidget(3, 1, emailBox);
        
        formGrid.setWidget(4, 0, new Label("Telefon Nr.:"));
        final TextBox phoneBox = new TextBox();
        formGrid.setWidget(4, 1, phoneBox);
        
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
                String practiceName = practiceNameBox.getText().trim();
                String email = emailBox.getText().trim();
                String phone = phoneBox.getText().trim();

                
                if (firstName.isEmpty() || lastName.isEmpty() || practiceName.isEmpty() 
                        || email.isEmpty() || phone.isEmpty()) {
                        statusLabel.setText("Fehler: Alle Felder müssen ausgefüllt werden!");
                        return;
                    }

                Doctor newDoctor= new Doctor(null, firstName, lastName,
                		practiceName, email, phone);
                
                doctorService.createDoctor(newDoctor, new DoctorCallback() {
                	@Override
                	public void onSuccess(List<Doctor> doctors) {
                		dialogBox.hide();
                		statusLabel.setText("Doktor erfolgreich angelegt.");
                		loadDoctors();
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
	
	private void showSelectDoctorDialog() {
        if (allDoctors == null || allDoctors.isEmpty()) {
            statusLabel.setText("Keine Doktoren zum Bearbeiten vorhanden.");
            return;
        }
        
        final DialogBox dialogBox = new DialogBox();
        dialogBox.setText("Doktor zum Bearbeiten auswählen");
        dialogBox.setAnimationEnabled(true);
        dialogBox.setGlassEnabled(true);
        
        VerticalPanel dialogPanel = new VerticalPanel();
        dialogPanel.setSpacing(10);
        
        Label infoLabel = new Label("Bitte wählen Sie einen Doktor aus:");
        dialogPanel.add(infoLabel);
        
        final ListBox doctorListBox = new ListBox();
        doctorListBox.setWidth("400px");
        doctorListBox.addItem("-- Bitte wählen --", "");
        
        List<Doctor> sortedDoctors = new ArrayList<>(allDoctors);
        Collections.sort(sortedDoctors, new Comparator<Doctor>() {
            @Override
            public int compare(Doctor d1, Doctor d2) {
                int lastNameCompare = d1.getLastName().compareToIgnoreCase(d2.getLastName());
                if (lastNameCompare != 0) {
                    return lastNameCompare;
                }
                return d1.getFirstName().compareToIgnoreCase(d2.getFirstName());
            }
        });
        
        for (Doctor doctor : sortedDoctors) {
            String displayText = doctor.getLastName() + ", " + doctor.getFirstName();
            doctorListBox.addItem(displayText, String.valueOf(doctor.getId()));
        }
        
        dialogPanel.add(doctorListBox);
        
        HorizontalPanel buttonPanel = new HorizontalPanel();
        buttonPanel.setSpacing(10);
        
        Button selectButton = new Button("Bearbeiten");
        Button cancelButton = new Button("Abbrechen");
        
        selectButton.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                int selectedIndex = doctorListBox.getSelectedIndex();
                
                if (selectedIndex <= 0) {
                    statusLabel.setText("Bitte wählen Sie einen Patienten aus.");
                    return;
                }
                
                String selectedIdStr = doctorListBox.getValue(selectedIndex);
                Long selectedId = Long.parseLong(selectedIdStr);
                
                Doctor selectedDoctor = null;
                for (Doctor d : allDoctors) {
                    if (d.getId().equals(selectedId)) {
                        selectedDoctor = d;
                        break;
                    }
                }
                
                if (selectedDoctor != null) {
                    dialogBox.hide();
                    showEditDoctorDialog(selectedDoctor);
                } else {
                    statusLabel.setText("Fehler: Doktor nicht gefunden.");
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
	
	private void showEditDoctorDialog(final Doctor doctor) {
        final DialogBox dialogBox = new DialogBox();
        dialogBox.setText("Doctor bearbeiten");
        dialogBox.setAnimationEnabled(true);
        dialogBox.setGlassEnabled(true);
        
        VerticalPanel dialogPanel = new VerticalPanel();
        dialogPanel.setSpacing(10);
        
        Grid formGrid = new Grid(6, 2);
        formGrid.setWidget(0, 0, new Label("Vorname:"));
        final TextBox firstNameBox = new TextBox();
        firstNameBox.setText(doctor.getFirstName());
        formGrid.setWidget(0, 1, firstNameBox);
        
        formGrid.setWidget(1, 0, new Label("Nachname:"));
        final TextBox lastNameBox = new TextBox();
        lastNameBox.setText(doctor.getLastName());
        formGrid.setWidget(1, 1, lastNameBox);
        
        formGrid.setWidget(3, 0, new Label("Praxis Name:"));
        final TextBox practiceNameBox = new TextBox();
        practiceNameBox.setText(doctor.getPracticeName());
        formGrid.setWidget(3, 1, practiceNameBox);
        
        formGrid.setWidget(4, 0, new Label("Email:"));
        final TextBox emailBox = new TextBox();
        emailBox.setText(doctor.getEmail());
        formGrid.setWidget(4, 1, emailBox);
        
        formGrid.setWidget(5, 0, new Label("Telefon Nr.:"));
        final TextBox phoneBox = new TextBox();
        phoneBox.setText(doctor.getPhone());
        formGrid.setWidget(5, 1, phoneBox);
        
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
                String practiceName = practiceNameBox.getText().trim();
                String email = emailBox.getText().trim();
                String phone = phoneBox.getText().trim();
                
               
                
                if (firstName.isEmpty() || lastName.isEmpty() || practiceName.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                    statusLabel.setText("Fehler: Alle Felder müssen ausgefüllt sein!");
                    return;
                }

                Doctor updatedDoctor = new Doctor(doctor.getId(), firstName, lastName,
                        practiceName, email, phone);
                
                doctorService.updateDoctor(doctor.getId(), updatedDoctor, new DoctorCallback() {
                    @Override
                    public void onSuccess(List<Doctor> doctors) {
                        dialogBox.hide();
                        statusLabel.setText("Doktoren erfolgreich aktualisiert.");
                        loadDoctors();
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
	
	private void showDeleteDoctorDialog() {
    	if (allDoctors == null || allDoctors.isEmpty()) {
    		statusLabel.setText("Keine Doktoren zum Löschen vorhanden.");
    		return;
    	}
    	
    	final DialogBox dialogBox = new DialogBox();
    	dialogBox.setText("Doktor zum Löschen auswählen");
    	dialogBox.setAnimationEnabled(true);
    	dialogBox.setGlassEnabled(true);
    	
    	VerticalPanel dialogPanel = new VerticalPanel();
    	dialogPanel.setSpacing(10);
    	
    	Label infoLabel = new Label("Bitte wählen Sie einen Doktor zum Löschen aus:");
    	dialogPanel.add(infoLabel);
    	
    	final ListBox doctorListBox = new ListBox();
    	doctorListBox.setWidth("400px");
    	doctorListBox.addItem("-- Bitte wählen --", "");
    	
    	List<Doctor> sortedDoctors = new ArrayList<>(allDoctors);
    	Collections.sort(sortedDoctors, new Comparator<Doctor>() {
    		@Override
    		public int compare(Doctor d1, Doctor d2) {
    			int lastNameCompare = d1.getLastName().compareToIgnoreCase(d2.getLastName());
    			if (lastNameCompare != 0) {
    				return lastNameCompare;
    			}
    			return d1.getFirstName().compareToIgnoreCase(d2.getFirstName());
    			}
    	});
    	
    	for (Doctor doctor : sortedDoctors) {
    		String displayText = doctor.getLastName() + ", " + doctor.getFirstName()+ ")";
    		doctorListBox.addItem(displayText, String.valueOf(doctor.getId()));
    	}
    	
    	dialogPanel.add(doctorListBox);
    	
    	HorizontalPanel buttonPanel = new HorizontalPanel();
    	buttonPanel.setSpacing(10);
    	
    	Button deleteButton = new Button("Löschen");
    	Button cancelButton = new Button("Abbrechen");
    	
    	deleteButton.addClickHandler(new ClickHandler() {
    		@Override
    		public void onClick(ClickEvent event) {
    			int selectedIndex = doctorListBox.getSelectedIndex();
    			
    			if (selectedIndex <= 0) {
    				statusLabel.setText("Bitte wählen Sie einen Patienten aus.");
    				return;
    			}
    			
    			String selectedIdStr = doctorListBox.getValue(selectedIndex);
    			Long selectedId = Long.parseLong(selectedIdStr);
    			
    			Doctor selectedDoctor = null;
    			for (Doctor d : allDoctors) {
    				if( d.getId().equals(selectedId)) {
    					selectedDoctor = d;
    					break;
    				}
    			}
    			
    			if (selectedDoctor != null) {
    				dialogBox.hide();
    				showConfirmDeleteDialog(selectedDoctor);
    			} else {
    				statusLabel.setText("Fehler: Doktor nicht gefunden.");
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
	
	private void showConfirmDeleteDialog(final Doctor doctor) {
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
    	
    	Label confirmLabel = new Label("Möchten Sie folgenden Doktor wirklich löschen?");
    	dialogPanel.add(confirmLabel);
    	
    	Grid doctorInfoGrid = new Grid(5,2);
    	doctorInfoGrid.setWidget(0, 0, new Label("Vorname:"));
    	doctorInfoGrid.setWidget(0, 1, new Label(doctor.getFirstName()));
    	doctorInfoGrid.setWidget(1, 0, new Label("Nachname:"));
    	doctorInfoGrid.setWidget(1, 1, new Label(doctor.getLastName()));
    	doctorInfoGrid.setWidget(2, 0, new Label("Praxis Name:"));
    	doctorInfoGrid.setWidget(2, 1, new Label(doctor.getPracticeName()));
    	doctorInfoGrid.setWidget(3, 0, new Label("Email:"));
    	doctorInfoGrid.setWidget(3, 1, new Label(doctor.getEmail()));
    	doctorInfoGrid.setWidget(4, 0, new Label("Telefon Nr.:"));
    	doctorInfoGrid.setWidget(4, 1, new Label(doctor.getPhone()));
        
        dialogPanel.add(doctorInfoGrid);
        
        HorizontalPanel buttonPanel = new HorizontalPanel();
        buttonPanel.setSpacing(10);
        
        Button confirmButton = new Button("Ja, löschen");
        confirmButton.getElement().getStyle().setBackgroundColor("#d9534f");
        confirmButton.getElement().getStyle().setColor("red");
        
        Button cancelButton = new Button("Abbrechen");
        
        confirmButton.addClickHandler(new ClickHandler() {
        	@Override
        	public void onClick(ClickEvent event) {
        		doctorService.deleteDoctor(doctor.getId(), new DoctorCallback() {
        			@Override
        			public void onSuccess(List<Doctor> doctors) {
        				confirmDialog.hide();
        				statusLabel.setText("Doctor \"" + doctor.getFirstName() + " " + 
                                doctor.getLastName() + "\" wurde erfolgreich gelöscht.");
        				loadDoctors();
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
	
	private void loadDoctors() {
	    	
	    	doctorService.getAllDoctors(new DoctorCallback() {
	    		 
	    		@Override
	    		public void onSuccess(List<Doctor> doctors) {
	    			allDoctors = doctors;
	    			displayDoctors(doctors);
	    			statusLabel.setText(doctors.size() + " Doktoren geladen.");
	    		}
	    		
	    		@Override
	    		public void onError(String errorMessage) {
	    			statusLabel.setText("Fehler: " + errorMessage);
	    		}
	    	});
	    }
	
	private void displayDoctors(List<Doctor> doctors) {
    	while (doctorTable.getRowCount() > 1) {
    		doctorTable.removeRow(1);
    	}
    	
    	for (int i = 0; i < doctors.size(); i++) {
    		Doctor doctor = doctors.get(i);
    		
    		int row = i + 1;
            doctorTable.setText(row, 0, doctor.getFirstName());
            doctorTable.setText(row, 1, doctor.getLastName());
            doctorTable.setText(row, 2, doctor.getPracticeName());
            doctorTable.setText(row, 3, doctor.getEmail());
            doctorTable.setText(row, 4, doctor.getPhone());
    	}
    }

}
