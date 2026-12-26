package com.portfolio.hospital;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AppointmentService {
    private final AppointmentRepository repository;

    public AppointmentService(AppointmentRepository repository) {
        this.repository = repository;
    }
    @Transactional
    public Appointment book(String visitor, String provider, LocalDateTime slot) {
        verifySlot(slot);
        return repository.saveAndFlush(new Appointment(visitor, provider, slot));
    }
    @Transactional(readOnly = true)
    public List<Appointment> list() { return repository.findAllByOrderBySlotAsc(); }
    @Transactional(readOnly = true)
    public Appointment get(long id) {
        return repository.findById(id).orElseThrow(() -> new AppointmentNotFound(id));
    }
    @Transactional
    public Appointment reschedule(long id, LocalDateTime slot) {
        verifySlot(slot);
        Appointment appointment = get(id);
        appointment.reschedule(slot);
        return repository.saveAndFlush(appointment);
    }
    @Transactional
    public void cancel(long id) { repository.delete(get(id)); }
    private void verifySlot(LocalDateTime slot) {
        if (slot == null || !slot.isAfter(LocalDateTime.now())
            || slot.getMinute() % 30 != 0 || slot.getSecond() != 0 || slot.getNano() != 0) {
            throw new IllegalArgumentException("Choose a future slot on the hour or half-hour.");
        }
    }
}

class AppointmentNotFound extends RuntimeException {
    AppointmentNotFound(long id) { super("Appointment " + id + " was not found."); }
}
