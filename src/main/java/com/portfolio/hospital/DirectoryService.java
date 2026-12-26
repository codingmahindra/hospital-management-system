package com.portfolio.hospital;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DirectoryService {
    private final PatientDirectoryRepository patients;
    private final DoctorDirectoryRepository doctors;
    public DirectoryService(PatientDirectoryRepository patients,DoctorDirectoryRepository doctors){
        this.patients=patients;this.doctors=doctors;
    }
    @Transactional
    public PatientProfile registerPatient(String code,String name){
        if(patients.existsById(code))throw new ResponseStatusException(HttpStatus.CONFLICT,"Patient code already exists");
        return patients.saveAndFlush(new PatientProfile(code,name.trim()));
    }
    @Transactional
    public DoctorProfile registerDoctor(String code,String name,String specialty){
        if(doctors.existsById(code))throw new ResponseStatusException(HttpStatus.CONFLICT,"Doctor code already exists");
        return doctors.saveAndFlush(new DoctorProfile(code,name.trim(),specialty.trim()));
    }
    @Transactional(readOnly=true)
    public List<PatientProfile> patients(){return patients.findAll(Sort.by("code"));}
    @Transactional(readOnly=true)
    public List<DoctorProfile> doctors(){return doctors.findAll(Sort.by("code"));}
    @Transactional
    public PatientProfile renamePatient(String code,String name){
        PatientProfile p=patients.findById(code).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Patient code not found"));
        p.rename(name.trim());
        return patients.saveAndFlush(p);
    }
    @Transactional
    public DoctorProfile updateDoctor(String code,String name,String specialty){
        DoctorProfile d=doctors.findById(code).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Doctor code not found"));
        d.update(name.trim(),specialty.trim());
        return doctors.saveAndFlush(d);
    }
    @Transactional(readOnly=true)
    public void verifyAppointmentCodes(String visitor,String provider){
        if(!patients.existsById(visitor)||!doctors.existsById(provider))
            throw new IllegalArgumentException("Register the patient and doctor demo codes before booking.");
    }
}
