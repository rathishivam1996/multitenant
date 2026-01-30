package org.shivam.service.tenant;

import org.shivam.dto.UserDto;
import org.shivam.model.tenant.security.User;

public interface UserService {

    UserDto findUserDtoById(int userId);

    User findUserById(int userId);

    User findByUserName(String username);

}
