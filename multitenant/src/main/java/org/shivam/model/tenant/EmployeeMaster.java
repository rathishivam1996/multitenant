package org.shivam.model.tenant;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDate;

@Getter
@Setter
@Accessors(chain = true)
@Entity
@Table(name = "employee_master")
public class EmployeeMaster extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "emp_code", length = 12, unique = true, nullable = false)
    private String employeeCode;

    @Column(name = "email", length = 50, unique = true, nullable = false)
    private String email;

    @Column(name = "first_name", length = 20, unique = true, nullable = false)
    private String firstName;

    @Column(name = "last_name", length = 20, nullable = false)
    private String lastName;

    @Column(name = "date_of_joining", nullable = false)
    private LocalDate dateOfJoining;

    @Column(name = "date_of_separation")
    private LocalDate dateOfSeparation;

    @Column(name = "status", nullable = false)
    private boolean active = true;

    // optional
    //        @OneToOne(fetch = FetchType.LAZY, mappedBy = "user")
    //        private User user;
}
