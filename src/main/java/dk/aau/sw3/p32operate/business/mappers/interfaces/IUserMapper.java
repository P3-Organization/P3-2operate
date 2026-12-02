package dk.aau.sw3.p32operate.business.mappers.interfaces;

import dk.aau.sw3.p32operate.business.models.User;
import dk.aau.sw3.p32operate.dataAccess.entities.UserEntity;

import java.util.List;

public interface IUserMapper {
    User mapToUser(UserEntity userEntity);
    List<User> mapToUserList(List<UserEntity> userEntities);
    UserEntity mapToUserEntity(User user);
    List<UserEntity> mapToUserEntityList(List<User> users);

}
