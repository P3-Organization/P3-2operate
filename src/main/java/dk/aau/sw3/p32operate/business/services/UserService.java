package dk.aau.sw3.p32operate.business.services;

import dk.aau.sw3.p32operate.business.exceptions.AuthenticationRequiredException;
import dk.aau.sw3.p32operate.business.mappers.interfaces.IUserMapper;
import dk.aau.sw3.p32operate.business.models.User;
import dk.aau.sw3.p32operate.business.services.interfaces.IUserService;
import dk.aau.sw3.p32operate.dataAccess.entities.UserEntity;
import dk.aau.sw3.p32operate.dataAccess.repositories.IUsersRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dk.aau.sw3.p32operate.business.exceptions.UserNotFoundException;


import java.security.Principal;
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
        return createUser(username, rawPassword, email, phoneNumber, null);
    }

    public boolean createUser(String username, String rawPassword, String email, String phoneNumber, String role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));
        if (role == null) user.setRole("ADMIN");
        else user.setRole(role);
        user.setEmail(email);
        user.setPhoneNumber(phoneNumber);
        UserEntity userEntity = mapper.mapToUserEntity(user);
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



    @Override
    @Transactional(readOnly = true)
    public Long getUserIdByUsername(String username) {

        UserEntity user = repository.findByUsername(username)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found")
                );

        return user.getId();
    }


    @Override
    @Transactional(readOnly = true)
    public Long getCurrentUserId(Principal principal) {

        if (principal == null) {
            throw new AuthenticationRequiredException(
                    "Authentication required"
            );
        }

        return getUserIdByUsername(principal.getName());
    }
}
