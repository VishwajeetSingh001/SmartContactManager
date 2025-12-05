package com.smart.dao;

import org.springframework.data.jpa.repository.JpaRepository;
// Make sure this is YOUR entity package, not Spring Security's
import com.smart.entities.User; 

public interface UserRepository extends JpaRepository<User, Integer> {
    
    User findByEmail(String email); 
    
}