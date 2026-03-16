package com.example.crm.repository;

import com.example.crm.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    // Basic CRUD operations (Save, Delete, FindAll) automatically handle ho jayenge
}