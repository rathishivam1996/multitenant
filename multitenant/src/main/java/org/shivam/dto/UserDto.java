package org.shivam.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@Accessors(chain = true)
public class UserDto implements Serializable {

    private Integer id;

    private String employeeCode;

    private String email;

    private String firstName;

    private String lastName;

    private String username;

    private String password;

    private LocalDateTime lastLogin;

    private boolean active = true;

    private int employeeMasterId;
}
