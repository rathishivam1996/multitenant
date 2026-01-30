package org.shivam.model.tenant.security;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.shivam.model.tenant.BaseEntity;
import org.shivam.model.tenant.EmployeeMaster;

import java.time.LocalDateTime;

@Getter
@Setter
@Accessors(chain = true)
@Entity
@Table(name = "users")
public class User extends BaseEntity {

    @Id
    @Column(name = "employee_master_id", nullable = false)
    private Integer id;

    @Column(name = "emp_code", length = 12, unique = true, nullable = false)
    private String employeeCode;

    @Column(name = "email", length = 50, unique = true, nullable = false)
    private String email;

    @Column(name = "first_name", length = 20, unique = true, nullable = false)
    private String firstName;

    @Column(name = "last_name", length = 20, unique = true, nullable = false)
    private String lastName;

    @Column(name = "username", length = 50, unique = true, nullable = false)
    private String username;

    @Column(name = "password", length = 50, nullable = false)
    private String password;

    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    @Column(name = "status", nullable = false)
    private boolean active = true;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "employee_master_id",
            referencedColumnName = "id",
            foreignKey = @ForeignKey(name = "fk_users_employee_master")
    )
    private EmployeeMaster employeeMaster;

}
