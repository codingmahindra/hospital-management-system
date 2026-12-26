package com.portfolio.hospital;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;

@io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {
    private final AppointmentService service;

    public AppointmentController(AppointmentService service) { this.service = service; }

    public record Booking(@NotBlank @Size(max=40) String visitorCode,
                          @NotBlank @Size(max=40) String providerCode,
                          @NotNull @Future LocalDateTime slot) {}
    public record Reschedule(@NotNull @Future LocalDateTime slot) {}
    public record AppointmentView(Long id, String visitorCode, String providerCode, LocalDateTime slot) {
        static AppointmentView from(Appointment a) {
            return new AppointmentView(a.getId(), a.getVisitorCode(), a.getProviderCode(), a.getSlot());
        }
    }
    @PostMapping
    public ResponseEntity<AppointmentView> create(@Valid @RequestBody Booking request) {
        Appointment a = service.book(request.visitorCode().trim(), request.providerCode().trim(), request.slot());
        return ResponseEntity.created(URI.create("/api/appointments/" + a.getId())).body(AppointmentView.from(a));
    }
    @GetMapping
    public List<AppointmentView> list() {
        return service.list().stream().map(AppointmentView::from).toList();
    }
    @GetMapping("/{id}")
    public AppointmentView get(@PathVariable long id) { return AppointmentView.from(service.get(id)); }
    @PatchMapping("/{id}")
    public AppointmentView reschedule(@PathVariable long id, @Valid @RequestBody Reschedule request) {
        return AppointmentView.from(service.reschedule(id, request.slot()));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancel(@PathVariable long id) {
        service.cancel(id);
        return ResponseEntity.noContent().build();
    }
}
