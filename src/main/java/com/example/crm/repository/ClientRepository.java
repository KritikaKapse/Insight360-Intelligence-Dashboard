package com.example.crm.repository;

import com.example.crm.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {

    // 1. Aaj ke reminders nikalne ke liye (Today's Calls)
    List<Client> findByNextFollowUpDate(LocalDate date);

    // 2. Agle 1-2 din ke reminders nikalne ke liye (Upcoming Calls)
    // Yeh query un sabhi ko nikalegi jinhe aaj se lekar 'date' tak call karna hai
    List<Client> findByNextFollowUpDateBetween(LocalDate start, LocalDate end);

    // 3. Pending calls check karne ke liye
    List<Client> findByStatusAndNextFollowUpDateBefore(String status, LocalDate date);
}