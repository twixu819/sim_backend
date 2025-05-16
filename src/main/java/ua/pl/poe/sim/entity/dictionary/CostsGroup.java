package ua.pl.poe.sim.entity.dictionary;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

@Getter
@Setter
@Entity
@Table(name = "costs_group", schema = "dictionary")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class CostsGroup {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ColumnDefault("nextval('dictionary.costs_group_costs_group_id_seq')")
    @Column(name = "costs_group_id", nullable = false)
    private Integer id;

    @Column(name = "costs_group_name", nullable = false, length = Integer.MAX_VALUE)
    private String costsGroupName;

}
