package com.cinema.service;

import com.cinema.dto.ReportRows.DailyRevenue;
import com.cinema.dto.ReportRows.MethodRevenue;
import com.cinema.dto.ReportRows.MovieRevenue;
import com.cinema.dto.ReportRows.ShowtimeOccupancy;
import com.cinema.dto.ReportRows.Summary;
import com.cinema.dto.ReportRows.TopCustomer;
import com.cinema.repository.ReportRepository;
import java.util.List;
import org.springframework.stereotype.Service;

/** Nghiệp vụ báo cáo thống kê: lấy số liệu từ các câu SQL trong ReportRepository. */
@Service
public class ReportService {
    private final ReportRepository reportRepository;

    public ReportService(ReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    public Summary getSummary() { return reportRepository.getSummary(); }
    public List<MovieRevenue> revenueByMovie() { return reportRepository.revenueByMovie(); }
    public List<MethodRevenue> revenueByMethod() { return reportRepository.revenueByMethod(); }
    public List<DailyRevenue> revenueByDay() { return reportRepository.revenueByDay(); }
    public List<ShowtimeOccupancy> occupancy() { return reportRepository.occupancy(); }
    public List<TopCustomer> topCustomers() { return reportRepository.topCustomers(); }
}
