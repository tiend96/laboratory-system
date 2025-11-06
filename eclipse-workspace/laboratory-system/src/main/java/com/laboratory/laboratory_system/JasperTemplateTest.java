package com.laboratory.laboratory_system;

import java.io.InputStream;
import net.sf.jasperreports.engine.*;

public class JasperTemplateTest {
    public static void main(String[] args) {
        try {
            System.out.println("🔍 Lade Template...");
            
            InputStream templateStream = JasperTemplateTest.class
                    .getResourceAsStream("/reports/minimal.jrxml");
            
            if (templateStream == null) {
                System.out.println("❌ Template nicht gefunden!");
                return;
            }
            
            System.out.println("✅ Template gefunden!");
            
            JasperReport jasperReport = JasperCompileManager.compileReport(templateStream);
            System.out.println("✅ Template kompiliert!");
            
            JasperPrint jasperPrint = JasperFillManager.fillReport(
                jasperReport, 
                null,
                new JREmptyDataSource()
            );
            System.out.println("✅ Report gefüllt!");
            
            String outputPath = "C:/temp/test_minimal.pdf";
            JasperExportManager.exportReportToPdfFile(jasperPrint, outputPath);
            System.out.println("✅ PDF erstellt: " + outputPath);
            
        } catch (Exception e) {
            System.out.println("❌ Fehler:");
            e.printStackTrace();
        }
    }
}