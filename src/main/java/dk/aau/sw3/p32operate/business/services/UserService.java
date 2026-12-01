package dk.aau.sw3.p32operate.business.services;

import dk.aau.sw3.p32operate.business.mappers.interfaces.IUserMapper;
import dk.aau.sw3.p32operate.business.models.User;
import dk.aau.sw3.p32operate.business.services.interfaces.IUserService;
import dk.aau.sw3.p32operate.dataAccess.entities.UserEntity;
import dk.aau.sw3.p32operate.dataAccess.repositories.IUsersRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService implements IUserService {

    private final PasswordEncoder passwordEncoder;
    private final IUsersRepository repository;
    private final IUserMapper mapper;

    public UserService(PasswordEncoder passwordEncoder, IUsersRepository repository, IUserMapper mapper) {
        this.passwordEncoder = passwordEncoder;
        this.repository = repository;
        this.mapper = mapper;
    }

    public boolean createUser(String username, String rawPassword, String email, String phoneNumber) {
        UserEntity userEntity = new UserEntity();
        userEntity.setUsername(username);
        userEntity.setPassword(passwordEncoder.encode(rawPassword));
        userEntity.setRole("ADMIN");
        userEntity.setEmail(email);
        userEntity.setPhoneNumber(phoneNumber);
        try {
            repository.save(userEntity);
            return true;
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return false;
        }

    }

    public boolean createUser(String username, String rawPassword, String email, String phoneNumber, String role) {
        UserEntity userEntity = new UserEntity();
        userEntity.setUsername(username);
        userEntity.setPassword(passwordEncoder.encode(rawPassword));
        userEntity.setRole(role);
        userEntity.setEmail(email);
        userEntity.setPhoneNumber(phoneNumber);
        try {
            repository.save(userEntity);
            return true;
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    public List<User> getAllUsers() {
        List<UserEntity> userEntities = repository.findAll();
        List<User> users = mapper.mapToUserList(userEntities);
        return users;
    }
}
