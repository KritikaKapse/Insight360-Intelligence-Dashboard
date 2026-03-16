package com.example.crm.repository;

import com.example.crm.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // This allows us to find a user by their login name for the login form
    User findByLoginName(String loginName);
}