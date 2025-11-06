package com.laboratory.laboratory_system.report;

public interface ReportService {
    byte[] generateTestResultPdf(Long resultId) throws Exception;
}
