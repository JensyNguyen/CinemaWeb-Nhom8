package com.cinema.controller;

import com.cinema.repository.ReportRepository;
import com.cinema.service.ReportService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Trang báo cáo doanh thu và thống kê (dữ liệu lấy bằng SQL). */
@Controller
public class ReportController {
    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/admin/reports")
    public String reports(Model model) {
        model.addAttribute("summary", reportService.getSummary());
        model.addAttribute("byMovie", reportService.revenueByMovie());
        model.addAttribute("byMethod", reportService.revenueByMethod());
        model.addAttribute("byDay", reportService.revenueByDay());
        model.addAttribute("occupancy", reportService.occupancy());
        model.addAttribute("topCustomers", reportService.topCustomers());
        // Hiển thị câu SQL đã dùng để người xem (giảng viên) thấy rõ
        model.addAttribute("sqlByMovie", ReportRepository.SQL_REVENUE_BY_MOVIE);
        model.addAttribute("sqlByMethod", ReportRepository.SQL_REVENUE_BY_METHOD);
        model.addAttribute("sqlByDay", ReportRepository.SQL_REVENUE_BY_DAY);
        model.addAttribute("sqlOccupancy", ReportRepository.SQL_OCCUPANCY);
        model.addAttribute("sqlTopCustomers", ReportRepository.SQL_TOP_CUSTOMERS);
        return "admin-reports";
    }
}
