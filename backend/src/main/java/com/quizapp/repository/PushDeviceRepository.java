package com.quizapp.repository;

import com.quizapp.model.PushDevice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface PushDeviceRepository extends JpaRepository<PushDevice, Long> {
    Optional<PushDevice> findByToken(String token);

    List<PushDevice> findByUserIdAndQuizGradedTrue(Long userId);

    List<PushDevice> findByDailyReminderTrue();

    @Transactional
    void deleteByToken(String token);

    @Transactional
    void deleteByUserId(Long userId);
}
