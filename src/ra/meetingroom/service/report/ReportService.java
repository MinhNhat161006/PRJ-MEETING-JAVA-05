package ra.meetingroom.service.report;

import ra.meetingroom.dao.report.ReportDAO;

public class ReportService {
    private ReportDAO reportDAO = new ReportDAO();

    public void displayDepartmentCostReport() {
        reportDAO.getDepartmentCostReport();
    }
}