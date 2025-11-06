package com.laboratory.laboratory_system.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.laboratory.laboratory_system.report.ReportService;



@RestController
@RequestMapping("/api/results")
public class ReportController {
	
	@Autowired
    private ReportService reportService;
	
	@GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> generateTestPdf(
            @PathVariable Long id) {
        
        try {
            byte[] pdfBytes = reportService.generateTestResultPdf(id);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "befund.pdf");
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);
                    
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
}
