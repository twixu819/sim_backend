package ua.pl.poe.sim.entity.dictionary;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "card_event", schema = "dictionary")
public class CardEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "event_id", nullable = false)
    private Integer id;

    @NotNull
    @Column(name = "event_enum_name", nullable = false, length = Integer.MAX_VALUE)
    private String eventEnumName;

    @NotNull
    @Column(name = "event_name", nullable = false, length = Integer.MAX_VALUE)
    private String eventName;

}
