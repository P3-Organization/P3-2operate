package dk.aau.sw3.p32operate.business.services;

import dk.aau.sw3.p32operate.business.services.interfaces.IUserService;
import dk.aau.sw3.p32operate.dataAccess.entities.UserEntity;
import dk.aau.sw3.p32operate.dataAccess.repositories.IUsersRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService implements IUserService {

    private final PasswordEncoder passwordEncoder;
    private final IUsersRepository repository;

    public UserService(PasswordEncoder passwordEncoder, IUsersRepository repository) {
        this.passwordEncoder = passwordEncoder;
        this.repository = repository;
    }

    public void createUser(String username, String rawPassword, String email, String phoneNumber) {
        UserEntity userEntity = new UserEntity();
        userEntity.setUsername(username);
        userEntity.setPassword(passwordEncoder.encode(rawPassword));
        userEntity.setRole("ADMIN");
        userEntity.setEmail(email);
        userEntity.setPhoneNumber(phoneNumber);
        repository.save(userEntity);
    }

    public void createUser(String username, String rawPassword, String email, String phoneNumber, String role) {
        UserEntity userEntity = new UserEntity();
        userEntity.setUsername(username);
        userEntity.setPassword(passwordEncoder.encode(rawPassword));
        userEntity.setRole(role);
        userEntity.setEmail(email);
        userEntity.setPhoneNumber(phoneNumber);
        repository.save(userEntity);
    }
}
