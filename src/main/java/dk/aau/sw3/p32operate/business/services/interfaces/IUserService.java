package dk.aau.sw3.p32operate.business.services.interfaces;

public interface IUserService {
    void createUser(String username, String rawPassword, String email, String phoneNumber);
    void createUser(String username, String rawPassword, String email, String phoneNumber, String role);
}

