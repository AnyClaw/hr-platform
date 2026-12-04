package ru.moskalenko.hr_platform.booking;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.EmbeddedDatabaseConnection;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import ru.moskalenko.hr_platform.booking.dto.BookingResponse;
import ru.moskalenko.hr_platform.booking.mapper.BookingMapperImpl;
import ru.moskalenko.hr_platform.booking.repository.ShiftBookingRepository;
import ru.moskalenko.hr_platform.booking.service.BookingService;
import ru.moskalenko.hr_platform.shared.exception.NotFoundException;
import ru.moskalenko.hr_platform.user.entity.User;
import ru.moskalenko.hr_platform.user.repository.UserRepository;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
@DataJpaTest
@Import({BookingService.class, BookingMapperImpl.class})
@TestPropertySource(locations = "classpath:test.properties")
@AutoConfigureTestDatabase(connection = EmbeddedDatabaseConnection.H2)
public class BookingServiceIntegrationTest {

    @Autowired
    BookingService bookingService;
    @Autowired
    UserRepository userRepository;
    @Autowired
    ShiftBookingRepository shiftBookingRepository;

    @Test
    void book_throwsNotFoundException() {
        int shiftBookingsId = 999;
        User user = Mockito.mock(User.class);

        assertThrows(NotFoundException.class, () -> bookingService.book(shiftBookingsId, user));
    }

    @Test
    void book_savesBookingWithCorrect() {
        int shiftId = 3;
        User user = userRepository.findByEmail("ivan.petrov@example.com").get();

        BookingResponse bookingResponse = bookingService.book(shiftId, user);

        assertThat(bookingResponse.shiftId()).isEqualTo(shiftId);
        assertThat(bookingResponse.userId()).isEqualTo(user.getId());
    }
}
