package com.portfolio.hospital;
import org.springframework.data.jpa.repository.JpaRepository;
public interface PatientDirectoryRepository extends JpaRepository<PatientProfile,String> {}
