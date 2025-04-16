package ua.pl.poe.sim.entity.dictionary;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

@Getter
@Setter
@Entity
@Table(name = "operator", schema = "dictionary")
public class Operator {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ColumnDefault("nextval('dictionary.operator_operator_id_seq')")
    @Column(name = "operator_id", nullable = false)
    private Integer id;

    @Column(name = "operator_name", nullable = false, length = Integer.MAX_VALUE)
    private String operatorName;

}
