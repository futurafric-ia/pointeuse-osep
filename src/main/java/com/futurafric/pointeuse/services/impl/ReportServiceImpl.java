package com.futurafric.pointeuse.services.impl;

import com.futurafric.pointeuse.entity.EmployeEntity;
import com.futurafric.pointeuse.entity.PunchEntity;
import com.futurafric.pointeuse.entity.WorkScheduleEntity;
import com.futurafric.pointeuse.repositories.EmployeRepository;
import com.futurafric.pointeuse.repositories.PunchRepository;
import com.futurafric.pointeuse.repositories.WorkScheduleRepository;
import com.futurafric.pointeuse.services.ReportService;
import com.futurafric.pointeuse.services.dto.DailyAttendanceDto;
import com.futurafric.pointeuse.services.dto.MonthlyAttendanceDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ReportServiceImpl implements ReportService {

    private static final LocalTime FALLBACK_START = LocalTime.of(8, 0);
    private static final int FALLBACK_GRACE_MINUTES = 15;

    private final EmployeRepository employeRepository;
    private final PunchRepository punchRepository;
    private final WorkScheduleRepository scheduleRepository;
    private final ZoneId zoneId;

    public ReportServiceImpl(
            EmployeRepository employeRepository,
            PunchRepository punchRepository,
            WorkScheduleRepository scheduleRepository,
            @Value("${app.default-timezone:GMT}") String defaultTimezone) {
        this.employeRepository = employeRepository;
        this.punchRepository = punchRepository;
        this.scheduleRepository = scheduleRepository;
        this.zoneId = ZoneId.of(defaultTimezone);
    }

    @Override
    public List<DailyAttendanceDto> getDailyReport(LocalDate date, Long departmentId) {
        Instant from = date.atStartOfDay(zoneId).toInstant();
        Instant to = date.plusDays(1).atStartOfDay(zoneId).toInstant().minusNanos(1);

        List<EmployeEntity> employees = filterEmployees(departmentId);
        List<PunchEntity> dayPunches = punchRepository.findByPunchedAtBetweenOrderByPunchedAtAsc(from, to);
        Map<Long, List<PunchEntity>> punchesByEmp = groupPunchesByEmployee(dayPunches);
        WorkScheduleEntity defaultSchedule = scheduleRepository.findByIsDefaultTrue().orElse(null);

        return employees.stream()
                .map(emp -> buildDailyDto(date, emp, punchesByEmp.getOrDefault(emp.getId(), List.of()), defaultSchedule))
                .toList();
    }

    @Override
    public List<MonthlyAttendanceDto> getMonthlyReport(int year, int month, Long departmentId) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDate today = LocalDate.now(zoneId);
        LocalDate start = ym.atDay(1);
        LocalDate monthEnd = ym.atEndOfMonth();
        LocalDate effectiveEnd = monthEnd.isAfter(today) ? today : monthEnd;

        Instant from = start.atStartOfDay(zoneId).toInstant();
        Instant to = monthEnd.plusDays(1).atStartOfDay(zoneId).toInstant().minusNanos(1);

        List<EmployeEntity> employees = filterEmployees(departmentId);
        List<PunchEntity> monthPunches = punchRepository.findByPunchedAtBetweenOrderByPunchedAtAsc(from, to);
        Map<Long, List<PunchEntity>> punchesByEmp = groupPunchesByEmployee(monthPunches);
        WorkScheduleEntity defaultSchedule = scheduleRepository.findByIsDefaultTrue().orElse(null);

        List<LocalDate> workDays = start.isAfter(effectiveEnd)
                ? List.of()
                : start.datesUntil(effectiveEnd.plusDays(1))
                        .filter(d -> d.getDayOfWeek() != DayOfWeek.SATURDAY && d.getDayOfWeek() != DayOfWeek.SUNDAY)
                        .toList();

        List<MonthlyAttendanceDto> result = new ArrayList<>();
        for (EmployeEntity emp : employees) {
            Map<LocalDate, List<PunchEntity>> empByDay = punchesByEmp.getOrDefault(emp.getId(), List.of())
                    .stream()
                    .collect(Collectors.groupingBy(p -> p.getPunchedAt().atZone(zoneId).toLocalDate()));

            MonthlyAttendanceDto monthly = new MonthlyAttendanceDto();
            monthly.setYear(year);
            monthly.setMonth(month);
            monthly.setEmployeeId(emp.getId());
            monthly.setMatricule(emp.getMatricule());
            monthly.setFullName((emp.getFirstName() + " " + emp.getLastName()).trim());
            monthly.setDepartmentName(emp.getDepartment() != null ? emp.getDepartment().getName() : null);

            int present = 0;
            int late = 0;
            int absent = 0;
            long workedMins = 0;
            long lateMins = 0;

            for (LocalDate day : workDays) {
                DailyAttendanceDto daily = buildDailyDto(day, emp, empByDay.getOrDefault(day, List.of()), defaultSchedule);
                if ("ABSENT".equals(daily.getStatus())) {
                    absent++;
                } else {
                    present++;
                    if ("LATE".equals(daily.getStatus())) {
                        late++;
                    }
                    workedMins += daily.getWorkedMinutes();
                    lateMins += daily.getLateMinutes();
                }
            }

            monthly.setDaysPresent(present);
            monthly.setDaysLate(late);
            monthly.setDaysAbsent(absent);
            monthly.setTotalWorkedMinutes(workedMins);
            monthly.setTotalLateMinutes(lateMins);
            result.add(monthly);
        }
        return result;
    }

    @Override
    public String exportCsv(LocalDate from, LocalDate to, Long departmentId) {
        if (to.isBefore(from)) {
            throw new IllegalArgumentException("La date de fin doit être postérieure ou égale à la date de début.");
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Date;Matricule;Nom complet;Service;Premiere entree;Derniere sortie;Minutes travaillees;Minutes retard;Statut;Nb pointages\n");

        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            for (DailyAttendanceDto row : getDailyReport(d, departmentId)) {
                sb.append(csvCell(row.getDate().toString())).append(';')
                        .append(csvCell(row.getMatricule())).append(';')
                        .append(csvCell(row.getFullName())).append(';')
                        .append(csvCell(row.getDepartmentName())).append(';')
                        .append(csvCell(formatInstant(row.getFirstCheckIn()))).append(';')
                        .append(csvCell(formatInstant(row.getLastCheckOut()))).append(';')
                        .append(row.getWorkedMinutes()).append(';')
                        .append(row.getLateMinutes()).append(';')
                        .append(csvCell(row.getStatus())).append(';')
                        .append(row.getPunchCount()).append('\n');
            }
        }
        return sb.toString();
    }

    private List<EmployeEntity> filterEmployees(Long departmentId) {
        return employeRepository.findByIsActiveTrue().stream()
                .filter(e -> departmentId == null
                        || (e.getDepartment() != null && departmentId.equals(e.getDepartment().getId())))
                .toList();
    }

    private Map<Long, List<PunchEntity>> groupPunchesByEmployee(List<PunchEntity> punches) {
        return punches.stream()
                .filter(p -> p.getEmployee() != null)
                .collect(Collectors.groupingBy(p -> p.getEmployee().getId()));
    }

    private DailyAttendanceDto buildDailyDto(
            LocalDate date,
            EmployeEntity emp,
            List<PunchEntity> punches,
            WorkScheduleEntity defaultSchedule) {
        DailyAttendanceDto dto = new DailyAttendanceDto();
        dto.setDate(date);
        dto.setEmployeeId(emp.getId());
        dto.setMatricule(emp.getMatricule());
        dto.setFullName((emp.getFirstName() + " " + emp.getLastName()).trim());
        dto.setDepartmentName(emp.getDepartment() != null ? emp.getDepartment().getName() : null);
        dto.setPunchCount(punches.size());

        if (punches.isEmpty()) {
            dto.setWorkedMinutes(0);
            dto.setLateMinutes(0);
            dto.setStatus("ABSENT");
            return dto;
        }

        Instant first = punches.get(0).getPunchedAt();
        Instant last = punches.size() > 1 ? punches.get(punches.size() - 1).getPunchedAt() : null;
        dto.setFirstCheckIn(first);
        dto.setLastCheckOut(last);

        long workedMinutes = last != null ? Math.max(0, Duration.between(first, last).toMinutes()) : 0;
        dto.setWorkedMinutes(workedMinutes);

        WorkScheduleEntity schedule = emp.getSchedule() != null ? emp.getSchedule() : defaultSchedule;
        LocalTime expectedStart = schedule != null ? schedule.getStartTime() : FALLBACK_START;
        int graceMinutes = schedule != null ? schedule.getGraceMinutes() : FALLBACK_GRACE_MINUTES;

        LocalTime actualStart = first.atZone(zoneId).toLocalTime();
        LocalTime threshold = expectedStart.plusMinutes(graceMinutes);
        long lateMinutes = actualStart.isAfter(threshold)
                ? Duration.between(expectedStart, actualStart).toMinutes()
                : 0;
        dto.setLateMinutes(lateMinutes);

        if (last == null) {
            dto.setStatus("INCOMPLETE");
        } else if (lateMinutes > 0) {
            dto.setStatus("LATE");
        } else {
            dto.setStatus("PRESENT");
        }
        return dto;
    }

    private String formatInstant(Instant instant) {
        return instant == null ? "" : instant.atZone(zoneId).toLocalTime().toString();
    }

    private String csvCell(String value) {
        if (value == null) {
            return "";
        }
        String escaped = value.replace("\"", "\"\"");
        if (escaped.contains(";") || escaped.contains("\"") || escaped.contains("\n")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }
}

