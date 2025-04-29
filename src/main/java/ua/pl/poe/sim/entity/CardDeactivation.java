package ua.pl.poe.sim.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "card_deactivation", schema = "dbo")
public class CardDeactivation extends Auditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ColumnDefault("nextval('dbo.card_deactivation_card_deactivation_id_seq')")
    @Column(name = "card_deactivation_id", nullable = false)
    private Integer id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false, cascade = CascadeType.MERGE)
    @JoinColumn(name = "card_id", nullable = false)
    private Card card;

    @NotNull
    @ColumnDefault("CURRENT_DATE")
    @Column(name = "deactivation_date", nullable = false)
    private LocalDate deactivationDate;

    @NotNull
    @ColumnDefault("'infinity'")
    @Column(name = "reactivation_date", nullable = false)
    private LocalDate reactivationDate;

    @Column(name = "deactivation_reason", length = Integer.MAX_VALUE)
    private String deactivationReason;

    @Column(name = "deactivated_by", length = Integer.MAX_VALUE)
    private String deactivatedBy;

    @Column(name = "notes", length = Integer.MAX_VALUE)
    private String notes;

}
