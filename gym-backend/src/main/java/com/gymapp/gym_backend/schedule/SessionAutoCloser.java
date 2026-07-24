package com.gymapp.gym_backend.schedule;

import com.gymapp.gym_backend.entity.GymSession;
import com.gymapp.gym_backend.entity.enums.GymSessionStatus;
import com.gymapp.gym_backend.repository.GymSessionRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class SessionAutoCloser {
    private final GymSessionRepository sessionRepository;
    private final Clock clock;

    public SessionAutoCloser(GymSessionRepository sessionRepository, Clock clock) {
        this.sessionRepository = sessionRepository;
        this.clock = clock;
    }

    @Transactional
    public void closeExpiredSessions() {

        List<GymSession> expiredSessions =
                sessionRepository.findByStatusAndStartTimeBefore(
                        GymSessionStatus.OPEN,
                        LocalDateTime.now(clock)
                );

        for (GymSession session : expiredSessions) {
            session.setStatus(GymSessionStatus.COMPLETED);
            sessionRepository.save(session);
        }
    }

    @Scheduled(fixedRate = 60_000) // every minute
    public void autoCloseSessions() {
        closeExpiredSessions();
    }
}
