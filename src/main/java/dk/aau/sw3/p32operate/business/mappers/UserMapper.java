package dk.aau.sw3.p32operate.business.mappers;

import dk.aau.sw3.p32operate.business.mappers.interfaces.IUserMapper;
import dk.aau.sw3.p32operate.business.models.User;
import dk.aau.sw3.p32operate.dataAccess.entities.UserEntity;
import lombok.extern.apachecommons.CommonsLog;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class UserMapper implements IUserMapper {
    @Override
    public User mapToUser(UserEntity userEntity) {
        return new User(
                userEntity.getId(),
                userEntity.getUsername(),
                userEntity.getPassword(),
                userEntity.getRole(),
                userEntity.getEmail(),
                userEntity.getPhoneNumber()
        );
    }

    @Override
    public List<User> mapToUserList(List<UserEntity> userEntities) {
        List<User> users = new ArrayList<User>();
        for (var userEntity : userEntities) {
            users.add(mapToUser(userEntity));
        }
        return users;
    }

    public UserEntity mapToUserEntity(User user) {
        UserEntity userEntity = new UserEntity();
        userEntity.setUsername(user.getUsername());
        userEntity.setPassword(user.getPassword());
        userEntity.setRole(user.getRole());
        userEntity.setEmail(user.getEmail());
        userEntity.setPhoneNumber(user.getPhoneNumber());
        return userEntity;
    }
    public List<UserEntity> mapToUserEntityList(List<User> users) {
        List<UserEntity> userEntities = new ArrayList<>();
        for (var user : users) {
            userEntities.add(mapToUserEntity(user));
        }
        return userEntities;
    }
}
