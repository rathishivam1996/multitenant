package org.shivam.model.tenant;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@Accessors(chain = true)
@MappedSuperclass
@EntityListeners(value = AuditingEntityListener.class)
public class BaseEntity implements Serializable {

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_on", nullable = false, updatable = false)
    @CreatedDate
    private LocalDateTime createdOn;

    @Column(name = "created_by", updatable = false)
    @CreatedBy
    private String createdBy = "SHIVAM RATHI";

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "modified_on", nullable = false, insertable = false)
    @LastModifiedDate
    private LocalDateTime modifiedOn;

    @Column(name = "modified_by", insertable = false)
    @LastModifiedBy
    private String modifiedBy;

}
