package ua.pl.poe.sim.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "card_history", schema = "dbo")
public class CardHistory extends Auditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "card_history_id", nullable = false)
    private Integer id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "card_id", nullable = false)
    private Card card;

    @NotNull
    @Column(name = "card_event_id", nullable = false)
    private Integer cardEventId;

    @NotNull
    @Column(name = "event_enum_name", nullable = false, length = Integer.MAX_VALUE)
    private String eventEnumName;

    @NotNull
    @Column(name = "card_status_id", nullable = false)
    private Integer cardStatusId;

    @NotNull
    @Column(name = "card_status_enum_name", nullable = false, length = Integer.MAX_VALUE)
    private String cardStatusEnumName;

    @Column(name = "old_value")
    private String oldValue;

    @Column(name = "new_value")
    private String newValue;

}
