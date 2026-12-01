package dk.aau.sw3.p32operate.dataAccess.repositories;

import dk.aau.sw3.p32operate.dataAccess.entities.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false"
})
public class IUsersRepositoryTest {

    private final IUsersRepository userRepository;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Autowired
    public IUsersRepositoryTest(IUsersRepository userRepository) {
        this.userRepository = userRepository;
    }

    UserEntity entity1;
    UserEntity entity2;
    UserEntity entity3;

    @BeforeEach
    public void setup() {
        entity1 = new UserEntity();
        entity1.setUsername("User1");
        entity1.setPassword(passwordEncoder.encode("Password1"));
        entity1.setRole("ADMIN");
        entity1.setEmail("user1@example.com");
        entity1.setPhoneNumber("11223344");
        userRepository.save(entity1);

        entity2 = new UserEntity();
        entity2.setUsername("User2");
        entity2.setPassword(passwordEncoder.encode("Password2"));
        entity2.setRole("ADMIN");
        entity2.setEmail("user2@example.com");
        entity2.setPhoneNumber("44332211");
        userRepository.save(entity2);

        entity3 = new UserEntity();
        entity3.setUsername("User3");
        entity3.setPassword(passwordEncoder.encode("Password3"));
        entity3.setRole("ADMIN");
        entity3.setEmail("user3@example.com");
        entity3.setPhoneNumber("87654321");
        userRepository.save(entity3);
    }

    @Test
    void testThatInsertedUserCanBeFoundByUsername() {
        Optional<UserEntity> user = userRepository.findByUsername(entity1.getUsername());
        assertThat(user).isPresent();
        assertThat(user.get().equals(entity1));
    }

    @Test
    void testThatInsertedUserCanBeFoundByEmail() {
        Optional<UserEntity> user = userRepository.findByEmail(entity2.getEmail());
        assertThat(user).isPresent();
        assertThat(user.get().equals(entity2));
    }

    @Test
    void testThatInsertedUserCanBeFoundByPhoneNumber() {
        Optional<UserEntity> user = userRepository.findByPhoneNumber(entity3.getPhoneNumber());
        assertThat(user).isPresent();
        assertThat(user.get().equals(entity3));
    }

    @Test
    void testThatNonExistantUserReturnsEmpty() {
        Optional<UserEntity> user = userRepository.findByUsername("Non-existent user");
        assertThat(user).isEmpty();
    }

    @Test
    void testThatAllUsersCanBeFound() {
        List<UserEntity> users = userRepository.findAll();
        assertThat(users.contains(entity1));
        assertThat(users.contains(entity2));
        assertThat(users.contains(entity3));
        assertThat(users).hasSize(3);
    }


}
