package com.zellepayment.repository;

import com.zellepayment.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsersRepository extends JpaRepository<Users, Integer> {

    Optional<Users> findByEmail(String email);

    Users findByPhoneNumber(String phoneNumber);

    Users findByFullName(String fullName);

    Users deleteByFullName(String fullName);

    Boolean existsByEmail(String email);

    Boolean existsByPhoneNumber(String phoneNumber);

    Optional<Users> findByEmailOrPhoneNumber(String email, String phoneNumber);
}
