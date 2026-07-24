package com.gymapp.gym_backend.schedule;

import com.gymapp.gym_backend.entity.GymSession;
import com.gymapp.gym_backend.entity.enums.GymSessionStatus;
import com.gymapp.gym_backend.repository.GymSessionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SessionAutoCloserTest {

    @Mock
    private GymSessionRepository sessionRepository;

    @Mock
    private Clock clock;

    @InjectMocks
    private SessionAutoCloser autoCloser;

    @Test
    void closeExpiredSessions_doesNothing_whenNoExpiredSessions() {
        Instant fixedInstant = LocalDateTime.of(2026, 7, 22, 10, 0)
                .atZone(ZoneId.systemDefault())
                .toInstant();
        when(clock.instant()).thenReturn(fixedInstant);
        when(clock.getZone()).thenReturn(ZoneId.systemDefault());

        when(sessionRepository.findByStatusAndStartTimeBefore(eq(GymSessionStatus.OPEN), any(LocalDateTime.class)))
                .thenReturn(List.of());

        autoCloser.closeExpiredSessions();

        verify(sessionRepository, never()).save(any());
    }

    @Test
    void closeExpiredSessions_marksAllExpiredSessionsAsCompleted() {
        Instant fixedInstant = LocalDateTime.of(2026, 7, 22, 10, 0)
                .atZone(ZoneId.systemDefault())
                .toInstant();
        when(clock.instant()).thenReturn(fixedInstant);
        when(clock.getZone()).thenReturn(ZoneId.systemDefault());

        GymSession expiredSession1 = new GymSession();
        expiredSession1.setStatus(GymSessionStatus.OPEN);
        GymSession expiredSession2 = new GymSession();
        expiredSession2.setStatus(GymSessionStatus.OPEN);

        when(sessionRepository.findByStatusAndStartTimeBefore(eq(GymSessionStatus.OPEN), any(LocalDateTime.class)))
                .thenReturn(List.of(expiredSession1, expiredSession2));

        autoCloser.closeExpiredSessions();

        assertThat(expiredSession1.getStatus()).isEqualTo(GymSessionStatus.COMPLETED);
        assertThat(expiredSession2.getStatus()).isEqualTo(GymSessionStatus.COMPLETED);
        verify(sessionRepository, times(1)).save(expiredSession1);
        verify(sessionRepository, times(1)).save(expiredSession2);
    }
}
