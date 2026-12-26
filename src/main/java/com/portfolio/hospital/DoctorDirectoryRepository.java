package com.portfolio.hospital;
import org.springframework.data.jpa.repository.JpaRepository;
public interface DoctorDirectoryRepository extends JpaRepository<DoctorProfile,String> {}
