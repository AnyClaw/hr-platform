package ru.moskalenko.hr_platform.shift;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.EmbeddedDatabaseConnection;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.TestPropertySource;
import ru.moskalenko.hr_platform.shared.enums.ShiftStatus;
import ru.moskalenko.hr_platform.shared.exception.BusinessException;
import ru.moskalenko.hr_platform.shared.exception.NotFoundException;
import ru.moskalenko.hr_platform.shift.dto.ShiftResponseDto;
import ru.moskalenko.hr_platform.shift.dto.request.CreateShiftRequest;
import ru.moskalenko.hr_platform.shift.dto.request.CreateTicketRequest;
import ru.moskalenko.hr_platform.shift.dto.response.ShiftCreateResponse;
import ru.moskalenko.hr_platform.shift.dto.response.ShiftDetailResponse;
import ru.moskalenko.hr_platform.shift.dto.response.TicketCreateResponse;
import ru.moskalenko.hr_platform.shift.dto.response.TicketDetailResponse;
import ru.moskalenko.hr_platform.shift.entity.Ticket;
import ru.moskalenko.hr_platform.shift.mapper.ShiftMapper;
import ru.moskalenko.hr_platform.shift.mapper.ShiftMapperImpl;
import ru.moskalenko.hr_platform.shift.service.ShiftService;
import ru.moskalenko.hr_platform.user.entity.User;
import ru.moskalenko.hr_platform.user.repository.UserRepository;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalUnit;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DataJpaTest
@Import({ShiftService.class, ShiftMapperImpl.class})
@TestPropertySource(locations = "classpath:test.properties")
@AutoConfigureTestDatabase(connection = EmbeddedDatabaseConnection.H2)
@ExtendWith(MockitoExtension.class)
public class ShiftServiceIntegrationTest {

    @Autowired
    UserRepository userRepository;
    @Autowired
    ShiftService shiftService;

    @Test
    @DisplayName("Тест проверяет сортировку вернувшихся смен")
    void getMyShifts_SortingIsCorrectWithUpcomingEqualsTrue() {
        User user = userRepository.findById(3).get();
        boolean upcoming = true;
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(user, null, Collections.emptyList());
        SecurityContextHolder.getContext().setAuthentication(auth);

        Page<ShiftResponseDto> response = shiftService.getMyShifts(
                "тестовая строка",
                ShiftStatus.AVAILABLE,
                Mockito.mock(Instant.class),
                Mockito.mock(Instant.class),
                upcoming,
                1,
                10
        );

        assertTrue(response.getPageable().getSort().isSorted());
        assertNotNull(response.getPageable().getSort().getOrderFor("startDatetime"));
        assertThat(response.getPageable().getSort().getOrderFor("startDatetime").getDirection()).isEqualTo(Sort.Direction.ASC);
    }

    @Test
    @DisplayName("Тест проверяет сортировку вернувшихся смен")
    void getMyShifts_SortingIsCorrectWithUpcomingEqualsFalse() {
        User user = userRepository.findById(3).get();
        boolean upcoming = false;
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(user, null, Collections.emptyList());
        SecurityContextHolder.getContext().setAuthentication(auth);

        Page<ShiftResponseDto> response = shiftService.getMyShifts(
                "тестовая строка",
                ShiftStatus.AVAILABLE,
                Mockito.mock(Instant.class),
                Mockito.mock(Instant.class),
                upcoming,
                1,
                10
        );

        assertTrue(response.getPageable().getSort().isSorted());
        assertNotNull(response.getPageable().getSort().getOrderFor("createdAt"));
        assertThat(response.getPageable().getSort().getOrderFor("createdAt").getDirection()).isEqualTo(Sort.Direction.DESC);
    }

    @Test
    void create_throwsBusinessException() {
        Instant end = Instant.now();
        Instant start = end.plus(2, ChronoUnit.HOURS);
        CreateShiftRequest request = new CreateShiftRequest(
                "Название",
                "Описание",
                start,
                end,
                1,
                new ArrayList<CreateTicketRequest>()
        );
        User creator = Mockito.mock(User.class);

        assertThrows(BusinessException.class, () -> shiftService.create(request, creator));
    }

    @Test
    @DisplayName("Shift сохраняется без тикетов, ответ строится из сохранённой сущности. Транзакции не проверяются")
    void create_withoutTickets_returnsCorrectResponse() {
        Instant start = Instant.now();
        Instant end = start.plus(2, ChronoUnit.HOURS);
        CreateShiftRequest request = new CreateShiftRequest(
                "Название",
                "Описание",
                start,
                end,
                1,
                null);
        User creator = userRepository.findById(1).get();

        ShiftCreateResponse response = shiftService.create(request, creator);

        assertNotNull(response);
        assertThat(response.createdBy().id()).isEqualTo(1);
        assertThat(response.startDatetime()).isEqualTo(start);
        assertThat(response.endDatetime()).isEqualTo(end);
        assertThat(response.title()).isEqualTo(request.title());
        assertThat(response.description()).isEqualTo(request.description());
        assertThat(response.requiredPeople()).isEqualTo(request.requiredPeople());
        assertThat(response.tickets().size()).isEqualTo(0);
    }

    @Test
    @DisplayName("В этом тесте првоеряется только контракт взаимодействия. Транзакции не проверяются")
    void create_withTickets_returnsCorrectResponse() {
        Instant start = Instant.now();
        Instant end = start.plus(2, ChronoUnit.HOURS);
        CreateShiftRequest request = new CreateShiftRequest(
                "Название",
                "Описание",
                start,
                end,
                1,
                new ArrayList<CreateTicketRequest>());
        User creator = userRepository.findById(1).get();

        ShiftCreateResponse response = shiftService.create(request, creator);

        assertNotNull(response);
        assertThat(response.createdBy().id()).isEqualTo(1);
        assertThat(response.startDatetime()).isEqualTo(start);
        assertThat(response.endDatetime()).isEqualTo(end);
        assertThat(response.title()).isEqualTo(request.title());
        assertThat(response.description()).isEqualTo(request.description());
        assertThat(response.requiredPeople()).isEqualTo(request.requiredPeople());
        assertThat(response.tickets().size()).isEqualTo(0);
    }

    @Test
    void addTicket_throwsNotFoundException() {
        int shiftId = 999;
        CreateTicketRequest createTicketRequest = Mockito.mock(CreateTicketRequest.class);

        assertThrows(NotFoundException.class, () -> {
            shiftService.addTicket(shiftId, createTicketRequest);
        });
    }

    @Test
    void addTicket_addsTicket() {
        int shiftId = 1;
        CreateTicketRequest createTicketRequest = new CreateTicketRequest("Тестовое задание №1", "Описание задания");

        TicketCreateResponse response = shiftService.addTicket(shiftId, createTicketRequest);

        assertEquals(1, response.shiftId());
    }

    @Test
    @DisplayName("""
            Проверка на корректность работы функции со сменой id=3 и пользователем id=1
            Передается смнена, у которой есть задания, но ни один человек не записался на неё.
            """)
    void getDetails_worksCorrectly() {
        int shiftId = 3;
        User currUser = userRepository.findByEmail("ivan.petrov@example.com").get();
        int shiftIdResponse = 3;
        List<Integer> ticketsIdResponse = List.of(5, 6);
        int bookedCountResponse = 0;
        int availableSlots = 3;
        boolean canBookResponse = true;
        Map<Integer, Long> assignedCountsResponse = new HashMap<>();
        assignedCountsResponse.put(5, 0L);
        assignedCountsResponse.put(6, 0L);

        ShiftDetailResponse response = shiftService.getDetails(shiftId, currUser);

        assertEquals(shiftIdResponse, response.id());
        assertTrue(ticketsIdResponse.containsAll(
                response.tickets().stream().map(TicketDetailResponse::id).toList()
        ));
        assertEquals(bookedCountResponse, response.bookedCount());
        assertEquals(availableSlots, response.availableSlots());
        assertEquals(canBookResponse, response.canBook());
    }

    @Test
    void getDetails_throwsNotFoundException() {
        User currUser = userRepository.findByEmail("ivan.petrov@example.com").get();
        int shiftId = 9999;

        assertThrows(NotFoundException.class, () -> shiftService.getDetails(shiftId, currUser), "");
    }
}
