package org.shivam.model.tenant;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
@Entity
@Table(name = "group_master", schema = "public")
public class GroupMaster extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "code", unique = true, nullable = false, length = 12)
    private String code;

    @Column(name = "name", unique = true, nullable = false, length = 50)
    private String desc;

    @Column(name = "status", nullable = false)
    private boolean active = true;

    @Column(name = "remarks", length = 255)
    private String remarks;

}
