package dk.aau.sw3.p32operate.presentation.controllers;

import dk.aau.sw3.p32operate.business.services.interfaces.IUserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RegisterController.class)
public class RegisterControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IUserService userService;

    @Test
    void registerUserEmptyUsernameReturnsError() throws Exception {

        mockMvc.perform(post("/register")
                        .param("username", "")
                        .param("password", "password123")
                        .param("confirmPassword", "password123")
                        .param("phoneNumber", "12345678")
                        .param("email", "test@test.com")
                        .param("adminCode", "1234"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attribute("message", "Alle felter skal udfyldes"));
    }

    @Test
    void registerUserTooShortPasswordReturnsError() throws Exception {
        mockMvc.perform(post("/register")
                        .param("username", "Username")
                        .param("password", "1234")
                        .param("confirmPassword", "1234")
                        .param("phoneNumber", "12345678")
                        .param("email", "test@test.com")
                        .param("adminCode", "1234"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attribute("message", "Kodeord skal være mellem 8 og 32 karakterer"));
    }

    @Test
    void registerUserTooLongPasswordReturnsError()  throws Exception {
        mockMvc.perform(post("/register")
                        .param("username", "Username")
                        .param("password", "AWayTooLongPasswordForOurWebsiteToHandle")
                        .param("confirmPassword", "AWayTooLongPasswordForOurWebsiteToHandle")
                        .param("phoneNumber", "12345678")
                        .param("email", "test@test.com")
                        .param("adminCode", "1234"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attribute("message", "Kodeord skal være mellem 8 og 32 karakterer"));
    }

    @Test
    void registerUserPasswordsDoNotMatchReturnsError() throws Exception {
        mockMvc.perform(post("/register")
                        .param("username", "Username")
                        .param("password", "Password123")
                        .param("confirmPassword", "Password321")
                        .param("phoneNumber", "12345678")
                        .param("email", "test@test.com")
                        .param("adminCode", "1234"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attribute("message", "De to kodeord skal være ens"));
    }

    @Test
    void registerUserPhoneNumberIncorrectLengthReturnsError() throws Exception {
        mockMvc.perform(post("/register")
                        .param("username", "Username")
                        .param("password", "Password123")
                        .param("confirmPassword", "Password123")
                        .param("phoneNumber", "1234567")
                        .param("email", "test@test.com")
                        .param("adminCode", "1234"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attribute("message", "Telefon nummer skal bestå af 8 numre"));
    }

    @Test
    void registerUserEmailInvalidReturnsError() throws Exception {
        mockMvc.perform(post("/register")
                        .param("username", "Username")
                        .param("password", "Password123")
                        .param("confirmPassword", "Password123")
                        .param("phoneNumber", "12345678")
                        .param("email", "testtest.com")
                        .param("adminCode", "1234"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attribute("message", "Email skal indeholde et @"));
    }

    @Test
    void registerUserWrongAdminCodeReturnsError() throws Exception {
        mockMvc.perform(post("/register")
                        .param("username", "Username")
                        .param("password", "Password123")
                        .param("confirmPassword", "Password123")
                        .param("phoneNumber", "12345678")
                        .param("email", "test@test.com")
                        .param("adminCode", "12345"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attribute("message", "Admin kode er forkert. Kontakt 2operate for at få en admin kode"));
    }

    @Test
    void registerUserValidInputCreateUser() throws Exception {

        when(userService.createUser(
                "TestUser",
                "password123",
                "test@test.com",
                "12345678"
        )).thenReturn(true);

        mockMvc.perform(post("/register")
                        .param("username", "TestUser")
                        .param("password", "password123")
                        .param("confirmPassword", "password123")
                        .param("phoneNumber", "12345678")
                        .param("email", "test@test.com")
                        .param("adminCode", "1234"))

                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attribute("message", "Din bruger blev oprettet. Gå tilbage til login siden for at logge ind"));

        verify(userService, times(1))
                .createUser("TestUser", "password123", "test@test.com", "12345678");
    }
}
