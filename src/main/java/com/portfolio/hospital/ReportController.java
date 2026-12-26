package com.portfolio.hospital;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/appointments/reports")
@SecurityRequirement(name="bearerAuth")
public class ReportController {
    private final AppointmentService service;
    public ReportController(AppointmentService service){this.service=service;}
    public record ScheduleRow(Long id,String visitorCode,String providerCode,LocalDateTime slot,String timing){}
    public record Summary(long total,long upcoming,long past,Map<String,Long> byDoctor,List<ScheduleRow> appointments){}
    @GetMapping
    public Summary report(@RequestParam(required=false) String providerCode,
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required=false) String timing) {
        if(timing!=null&&!Set.of("upcoming","past").contains(timing))
            throw new IllegalArgumentException("Timing must be upcoming or past.");
        LocalDateTime now=LocalDateTime.now();
        List<ScheduleRow> rows=service.list().stream()
            .filter(a->providerCode==null||providerCode.isBlank()||a.getProviderCode().equals(providerCode))
            .filter(a->date==null||a.getSlot().toLocalDate().equals(date))
            .map(a->new ScheduleRow(a.getId(),a.getVisitorCode(),a.getProviderCode(),a.getSlot(),a.getSlot().isAfter(now)?"upcoming":"past"))
            .filter(a->timing==null||timing.equals(a.timing()))
            .toList();
        long upcoming=rows.stream().filter(a->a.timing().equals("upcoming")).count();
        return new Summary(rows.size(),upcoming,rows.size()-upcoming,
                rows.stream().collect(Collectors.groupingBy(ScheduleRow::providerCode,TreeMap::new,Collectors.counting())),rows);
    }
}
