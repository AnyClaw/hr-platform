package ru.moskalenko.hr_platform.user;

import org.junit.jupiter.api.Disabled;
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
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.TestPropertySource;
import ru.moskalenko.hr_platform.auth.dto.request.LoginRequest;
import ru.moskalenko.hr_platform.auth.dto.response.LoginResponse;
import ru.moskalenko.hr_platform.auth.service.AuthService;
import ru.moskalenko.hr_platform.shared.enums.UserRole;
import ru.moskalenko.hr_platform.user.dto.UserProfileResponse;
import ru.moskalenko.hr_platform.user.dto.UserPublicResponse;
import ru.moskalenko.hr_platform.user.entity.User;
import ru.moskalenko.hr_platform.user.mapper.UserMapperImpl;
import ru.moskalenko.hr_platform.user.repository.UserRepository;
import ru.moskalenko.hr_platform.user.service.UserService;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@DataJpaTest
@Import({UserService.class, UserMapperImpl.class})
@TestPropertySource(locations = "classpath:test.properties")
@AutoConfigureTestDatabase(connection = EmbeddedDatabaseConnection.H2)
@ExtendWith(MockitoExtension.class)
public class UserServiceIntegrationTest {

    @Autowired
    UserService userService;

    @Autowired
    UserRepository userRepository;

    @Test
    void getPublicInfo_withExistingId() {
        int userId = 1;
        UserPublicResponse response = userService.getPublicInfo(userId);
        assertEquals(userId, response.id());
    }

    @Test
    @DisplayName("Что возращает функция, если пользовтеля не существует?")
    void getPublicInfo_withNonexistingId() {
        int userId = 1;
        UserPublicResponse response = userService.getPublicInfo(userId);
        assertEquals(userId, response.id());
    }

    @Test
    @DisplayName("Попробовать протестировать с ручным управлением транзакций")
    void getMe_returnsCorrectAnswer() {}

    @Test
    @DisplayName("Попробовать протестировать с ручным управлением транзакций")
    void getMe_returnsIncorrectAnswer() {}

    @Test
    void getCurrentUserProfile_withExistingId() {
        User principal = Mockito.mock(User.class);
        when(principal.getId()).thenReturn(1);
        Authentication authentication = new UsernamePasswordAuthenticationToken(principal, null);
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);

        UserProfileResponse response = userService.getCurrentUserProfile();

        assertThat(response.id()).isEqualTo(principal.getId());
    }
}
