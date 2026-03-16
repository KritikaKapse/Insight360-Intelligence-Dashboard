package com.example.crm.repository;

import com.example.crm.model.BehavioralData;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BehavioralRepository extends JpaRepository<BehavioralData, Long> {
    
    // Dashboard ke graph ke liye latest 10 activities fetch karne ke liye
    List<BehavioralData> findTop10ByOrderByTimestampDesc();
}