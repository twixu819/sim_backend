package ua.pl.poe.sim.entity.dictionary;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

@Getter
@Setter
@EqualsAndHashCode
@Entity
@Table(name = "operator", schema = "dictionary")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Operator {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ColumnDefault("nextval('dictionary.operator_operator_id_seq')")
    @Column(name = "operator_id", nullable = false)
    private Integer id;

    @Column(name = "operator_name", nullable = false, length = Integer.MAX_VALUE)
    private String operatorName;

}
