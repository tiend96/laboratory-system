package com.laboratory.laboratory_system.report;

import java.io.InputStream;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.laboratory.laboratory_system.entity.ResultEntry;
import com.laboratory.laboratory_system.entity.TestResult;
import com.laboratory.laboratory_system.repository.TestResultRepository;

import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

@Service
public class ReportServiceImpl implements ReportService {
	
	@Autowired
    private TestResultRepository testResultRepository;

    @Override
    public byte[] generateTestResultPdf(Long resultId) throws Exception {
    	
    	TestResult testResult = testResultRepository.findById(resultId)
    			.orElseThrow( () -> new RuntimeException("No TestResult found by id: " + resultId));
        
    	
    	
        InputStream templateStream = getClass()
                .getResourceAsStream("/reports/minimal_report.jrxml");
        
        if (templateStream == null) {
            throw new RuntimeException("Template not found!");
        }
        
        JasperReport jasperReport = JasperCompileManager.compileReport(templateStream);
        
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("patientFirstName", testResult.getTestOrder().getPatient().getFirstName());
        parameters.put("patientLastName", testResult.getTestOrder().getPatient().getLastName());
        parameters.put("patientNumber", testResult.getTestOrder().getPatient().getPatientNumber());
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        parameters.put("patientDateOfBirth", testResult.getTestOrder().getPatient().getDateOfBirth().format(dateFormatter));
        parameters.put("patientGender", testResult.getTestOrder().getPatient().getGender());
        
        parameters.put("doctorFirstName", testResult.getTestOrder().getDoctor().getFirstName());
        parameters.put("doctorLastName", testResult.getTestOrder().getDoctor().getLastName());
        parameters.put("practiceName", testResult.getTestOrder().getDoctor().getPracticeName());
        parameters.put("doctorPhone", testResult.getTestOrder().getDoctor().getPhone());
        parameters.put("doctorEmail",testResult.getTestOrder().getDoctor().getEmail());
        
        parameters.put("orderNumber", testResult.getTestOrder().getOrderNumber());
        parameters.put("orderDate", testResult.getTestOrder().getOrderDate().format(dateFormatter));
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        parameters.put("completionDate", testResult.getCompletionDate().format(formatter));
        parameters.put("sampleType", testResult.getTestOrder().getSampleType());
        parameters.put("priority", testResult.getTestOrder().getPriority());
        
        parameters.put("comments", testResult.getComments());
        
        List<ResultEntry> resultEntries = testResult.getResultEntries();
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(resultEntries);
        
        
        JasperPrint jasperPrint = JasperFillManager.fillReport(
                jasperReport, 
                parameters, 
                dataSource
        );
        
        byte[] pdfBytes = JasperExportManager.exportReportToPdf(jasperPrint);
        
        return pdfBytes;
    }
}