package com.futurafric.pointeuse.services;

import com.futurafric.pointeuse.services.dto.DailyAttendanceDto;
import com.futurafric.pointeuse.services.dto.MonthlyAttendanceDto;

import java.time.LocalDate;
import java.util.List;

public interface ReportService {

    List<DailyAttendanceDto> getDailyReport(LocalDate date, Long departmentId);

    List<MonthlyAttendanceDto> getMonthlyReport(int year, int month, Long departmentId);

    String exportCsv(LocalDate from, LocalDate to, Long departmentId);
}

