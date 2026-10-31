
package com.lokvanta.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.lokvanta.model.User;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByEmployeeId(String employeeId);

    boolean existsByContractorId(String contractorId);
}
