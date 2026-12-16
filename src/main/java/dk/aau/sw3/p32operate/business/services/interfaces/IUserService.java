package dk.aau.sw3.p32operate.business.services.interfaces;

import dk.aau.sw3.p32operate.business.models.User;

import java.security.Principal;
import java.util.List;

public interface IUserService {
    boolean createUser(String username, String rawPassword, String email, String phoneNumber);
    boolean createUser(String username, String rawPassword, String email, String phoneNumber, String role);
    List<User> getAllUsers();

    Long getUserIdByUsername(String username);

    Long getCurrentUserId(Principal principal);
}



