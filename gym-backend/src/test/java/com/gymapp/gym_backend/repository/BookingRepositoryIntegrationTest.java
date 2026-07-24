package com.gymapp.gym_backend.repository;

import com.gymapp.gym_backend.entity.Booking;
import com.gymapp.gym_backend.entity.GymSession;
import com.gymapp.gym_backend.entity.User;
import com.gymapp.gym_backend.entity.enums.BookingStatus;
import com.gymapp.gym_backend.entity.enums.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
@ActiveProfiles("testcontainers")
public class BookingRepositoryIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private GymSessionRepository gymSessionRepository;

    @Test
    void countByGymSessionIdInAndStatus_returnsCorrectCountsPerSession() {
        // Arrange — two real sessions, three real users, real bookings against real Postgres
        GymSession session1 = gymSessionRepository.save(
                new GymSession(LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusHours(1), 6));
        GymSession session2 = gymSessionRepository.save(
                new GymSession(LocalDateTime.now().plusDays(2), LocalDateTime.now().plusDays(2).plusHours(1), 6));

        User user1 = userRepository.save(new User("A","A", "a@example.com", null, "pw", Role.MEMBER));
        User user2 = userRepository.save(new User("B","B", "b@example.com", null, "pw", Role.MEMBER));
        User user3 = userRepository.save(new User("C","C", "c@example.com", null, "pw", Role.MEMBER));

        bookingRepository.save(new Booking(user1, session1));
        bookingRepository.save(new Booking(user2, session1));
        bookingRepository.save(new Booking(user3, session2));

        // Act
        List<BookingStatusCount> counts = bookingRepository.countByGymSessionIdInAndStatus(
                List.of(session1.getId(), session2.getId()), BookingStatus.ACTIVE);

        // Assert
        assertThat(counts).hasSize(2);
        assertThat(counts)
                .filteredOn(c -> c.getGymSessionId().equals(session1.getId()))
                .extracting(BookingStatusCount::getCount)
                .containsExactly(2L);
        assertThat(counts)
                .filteredOn(c -> c.getGymSessionId().equals(session2.getId()))
                .extracting(BookingStatusCount::getCount)
                .containsExactly(1L);
    }
}
