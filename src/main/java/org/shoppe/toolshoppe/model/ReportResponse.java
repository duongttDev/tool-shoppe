package org.shoppe.toolshoppe.model;


import java.time.LocalDate;
import java.util.List;

public class ReportResponse {

    private List<ProductReport> reports;
    private LocalDate fromDate;
    private LocalDate toDate;

    public ReportResponse(List<ProductReport> reports, LocalDate fromDate, LocalDate toDate) {
        this.reports = reports;
        this.fromDate = fromDate;
        this.toDate = toDate;
    }

    public List<ProductReport> getReports() {
        return reports;
    }

    public LocalDate getFromDate() {
        return fromDate;
    }

    public LocalDate getToDate() {
        return toDate;
    }
}