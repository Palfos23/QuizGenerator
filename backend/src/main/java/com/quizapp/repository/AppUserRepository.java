package com.quizapp.repository;

import com.quizapp.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByEmail(String email);
    Optional<AppUser> findByGoogleSubject(String googleSubject);

    Optional<AppUser> findByAppleSubject(String appleSubject);
    Optional<AppUser> findByResetTokenHash(String resetTokenHash);
    Optional<AppUser> findByVerificationTokenHash(String verificationTokenHash);
    // Display names are unique ignoring case (see DisplayNameService).
    boolean existsByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
