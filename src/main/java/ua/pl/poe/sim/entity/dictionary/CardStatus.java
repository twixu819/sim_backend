package ua.pl.poe.sim.entity.dictionary;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

@Getter
@Setter
@Entity
@Table(name = "card_status", schema = "dictionary")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class CardStatus {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ColumnDefault("nextval('dictionary.card_status_status_id_seq')")
    @Column(name = "status_id", nullable = false)
    private Integer id;

    @Column(name = "status_name", nullable = false, length = Integer.MAX_VALUE)
    private String statusName;

}
