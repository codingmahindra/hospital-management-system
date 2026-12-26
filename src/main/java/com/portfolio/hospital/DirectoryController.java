package com.portfolio.hospital;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/appointments/directory")
@SecurityRequirement(name="bearerAuth")
public class DirectoryController {
    private final DirectoryService service;
    public DirectoryController(DirectoryService service){this.service=service;}
    public record PatientRegistration(@NotBlank @Pattern(regexp="[A-Z0-9-]{1,40}") String code,
            @NotBlank @Size(max=80) String displayName){}
    public record DoctorRegistration(@NotBlank @Pattern(regexp="[A-Z0-9-]{1,40}") String code,
            @NotBlank @Size(max=80) String displayName,@NotBlank @Size(max=80) String specialty){}
    public record PatientUpdate(@NotBlank @Size(max=80) String displayName){}
    public record DoctorUpdate(@NotBlank @Size(max=80) String displayName,@NotBlank @Size(max=80) String specialty){}
    @PostMapping("/patients")
    public ResponseEntity<PatientProfile> registerPatient(@Valid @RequestBody PatientRegistration r){
        return ResponseEntity.created(URI.create("/api/appointments/directory/patients/"+r.code()))
                .body(service.registerPatient(r.code(),r.displayName()));
    }
    @PostMapping("/doctors")
    public ResponseEntity<DoctorProfile> registerDoctor(@Valid @RequestBody DoctorRegistration r){
        return ResponseEntity.created(URI.create("/api/appointments/directory/doctors/"+r.code()))
                .body(service.registerDoctor(r.code(),r.displayName(),r.specialty()));
    }
    @GetMapping("/patients") public List<PatientProfile> patients(){return service.patients();}
    @GetMapping("/doctors") public List<DoctorProfile> doctors(){return service.doctors();}
    @GetMapping("/patients/{code}") public PatientProfile patient(@PathVariable String code){
        return service.patients().stream().filter(p->p.getCode().equals(code)).findFirst()
                .orElseThrow(()->new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND,"Patient code not found"));
    }
    @GetMapping("/doctors/{code}") public DoctorProfile doctor(@PathVariable String code){
        return service.doctors().stream().filter(d->d.getCode().equals(code)).findFirst()
                .orElseThrow(()->new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND,"Doctor code not found"));
    }
    @PatchMapping("/patients/{code}")
    public PatientProfile updatePatient(@PathVariable String code,@Valid @RequestBody PatientUpdate r){
        return service.renamePatient(code,r.displayName());
    }
    @PatchMapping("/doctors/{code}")
    public DoctorProfile updateDoctor(@PathVariable String code,@Valid @RequestBody DoctorUpdate r){
        return service.updateDoctor(code,r.displayName(),r.specialty());
    }
}
