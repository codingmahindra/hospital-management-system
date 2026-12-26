package com.portfolio.hospital;

import jakarta.persistence.*;

@Entity
@Table(name="demo_doctors")
public class DoctorProfile {
    @Id @Column(length=40) private String code;
    @Column(nullable=false,length=80) private String displayName;
    @Column(nullable=false,length=80) private String specialty;
    protected DoctorProfile() {}
    public DoctorProfile(String code,String displayName,String specialty){this.code=code;this.displayName=displayName;this.specialty=specialty;}
    public String getCode(){return code;}
    public String getDisplayName(){return displayName;}
    public String getSpecialty(){return specialty;}
    public void update(String name,String specialty){displayName=name;this.specialty=specialty;}
}
