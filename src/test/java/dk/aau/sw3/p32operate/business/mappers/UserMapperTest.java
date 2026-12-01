package dk.aau.sw3.p32operate.business.mappers;

import dk.aau.sw3.p32operate.business.mappers.interfaces.IUserMapper;
import dk.aau.sw3.p32operate.business.models.User;
import dk.aau.sw3.p32operate.dataAccess.entities.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class UserMapperTest {
    @Autowired
    IUserMapper userMapper;
    PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    UserEntity entity1;
    UserEntity entity2;
    UserEntity entity3;
    List<UserEntity> userEntities = new ArrayList<UserEntity>();

    @BeforeEach
    public void setup() {
        entity1 = new UserEntity();
        entity1.setUsername("User1");
        entity1.setPassword(passwordEncoder.encode("Password1"));
        entity1.setRole("ADMIN");
        entity1.setEmail("user1@example.com");
        entity1.setPhoneNumber("11223344");
        userEntities.add(entity1);

        entity2 = new UserEntity();
        entity2.setUsername("User2");
        entity2.setPassword(passwordEncoder.encode("Password2"));
        entity2.setRole("ADMIN");
        entity2.setEmail("user2@example.com");
        entity2.setPhoneNumber("44332211");
        userEntities.add(entity2);

        entity3 = new UserEntity();
        entity3.setUsername("User3");
        entity3.setPassword(passwordEncoder.encode("Password3"));
        entity3.setRole("ADMIN");
        entity3.setEmail("user3@example.com");
        entity3.setPhoneNumber("87654321");
        userEntities.add(entity3);
    }

    @Test
    void testThatUserEntityIsMappedToUserCorrectly() {
        List<User> users = userMapper.mapToUserList(userEntities);
        assertThat(users).hasSize(3);

        // entity 1
        assertThat(users.getFirst().getId()).isEqualTo(entity1.getId());
        assertThat(users.getFirst().getUsername()).isEqualTo(entity1.getUsername());
        assertThat(users.getFirst().getPassword()).isEqualTo(entity1.getPassword());
        assertThat(users.getFirst().getEmail()).isEqualTo(entity1.getEmail());
        assertThat(users.getFirst().getPhoneNumber()).isEqualTo(entity1.getPhoneNumber());
        assertThat(users.getFirst().getRole()).isEqualTo(entity1.getRole());

        // entity 2
        assertThat(users.get(1).getId()).isEqualTo(entity2.getId());
        assertThat(users.get(1).getUsername()).isEqualTo(entity2.getUsername());
        assertThat(users.get(1).getPassword()).isEqualTo(entity2.getPassword());
        assertThat(users.get(1).getEmail()).isEqualTo(entity2.getEmail());
        assertThat(users.get(1).getPhoneNumber()).isEqualTo(entity2.getPhoneNumber());
        assertThat(users.get(1).getRole()).isEqualTo(entity2.getRole());

        // entity 3
        assertThat(users.get(2).getId()).isEqualTo(entity3.getId());
        assertThat(users.get(2).getUsername()).isEqualTo(entity3.getUsername());
        assertThat(users.get(2).getPassword()).isEqualTo(entity3.getPassword());
        assertThat(users.get(2).getEmail()).isEqualTo(entity3.getEmail());
        assertThat(users.get(2).getPhoneNumber()).isEqualTo(entity3.getPhoneNumber());
        assertThat(users.get(2).getRole()).isEqualTo(entity3.getRole());

    }
}
