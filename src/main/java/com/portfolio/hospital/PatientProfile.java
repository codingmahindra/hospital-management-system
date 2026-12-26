package com.portfolio.hospital;

import jakarta.persistence.*;

@Entity
@Table(name="demo_patients")
public class PatientProfile {
    @Id @Column(length=40) private String code;
    @Column(nullable=false,length=80) private String displayName;
    protected PatientProfile() {}
    public PatientProfile(String code,String displayName) { this.code=code; this.displayName=displayName; }
    public String getCode(){return code;}
    public String getDisplayName(){return displayName;}
    public void rename(String name){displayName=name;}
}
