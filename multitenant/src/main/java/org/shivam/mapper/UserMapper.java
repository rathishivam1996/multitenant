package org.shivam.mapper;

import org.shivam.dto.UserDto;
import org.shivam.model.tenant.security.User;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserDto toDto(User user) {
        if (user == null) return null;

        UserDto resp = new UserDto();

        BeanUtils.copyProperties(user, resp, "employeeMaster");
        if (user.getEmployeeMaster() != null) resp.setEmployeeMasterId(user.getEmployeeMaster().getId());

        return resp;
    }
}
