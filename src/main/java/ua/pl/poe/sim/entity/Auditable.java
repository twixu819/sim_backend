package ua.pl.poe.sim.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Setter
@Getter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Auditable {

    @ColumnDefault("USER")
    @Column(name = "modified_by", nullable = false, length = Integer.MAX_VALUE)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @LastModifiedBy
    private String modifiedBy;

    @ColumnDefault("LOCALTIMESTAMP")
    @Column(name = "modified_date", nullable = false)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @LastModifiedDate
    private LocalDateTime modifiedDate;

}
