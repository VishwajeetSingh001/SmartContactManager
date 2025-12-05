package com.smart.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.smart.entities.Contact;
import com.smart.entities.User;

public interface ContactRepository extends JpaRepository<Contact, Integer> {

    // Fetch contacts by user (optional but useful)
    List<Contact> findByUser(User user);

    // Find duplicate phone number
    Contact findByPhone(String phone);

    // Search contacts by FIRST NAME only
    @Query("SELECT c FROM Contact c WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Contact> searchByFirstName(@Param("keyword") String keyword);

}
