package com.generic.ecom.DAOs;

import com.generic.ecom.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepo extends JpaRepository<Users, String> {
    // Add custom query methods if needed
    Users getUserByUserName(String userName);
    Optional<Users> findByEmail(String email);
}