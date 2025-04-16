package ua.pl.poe.sim.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import ua.pl.poe.sim.entity.dictionary.CostsGroup;
import ua.pl.poe.sim.entity.dictionary.Filial;

import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "card_emission", schema = "dbo")
public class CardEmission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ColumnDefault("nextval('dbo.card_emission_card_emission_id_seq')")
    @Column(name = "card_emission_id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "card_id", nullable = false)
    private Card card;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "filial_id", nullable = false)
    private Filial filial;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "costs_group_id", nullable = false)
    private CostsGroup costsGroup;

    @ColumnDefault("CURRENT_DATE")
    @Column(name = "release_date", nullable = false)
    private LocalDate releaseDate;

    @ColumnDefault("'infinity'")
    @Column(name = "return_date", nullable = false)
    private LocalDate returnDate;

    @Column(name = "card_holder", nullable = false, length = Integer.MAX_VALUE)
    private String cardHolder;

    @Column(name = "idoc_number", nullable = false, length = Integer.MAX_VALUE)
    private String idocNumber;

    @Column(name = "notes", length = Integer.MAX_VALUE)
    private String notes;

    @ColumnDefault("USER")
    @Column(name = "modified_by", nullable = false, length = Integer.MAX_VALUE)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String modifiedBy;

    @ColumnDefault("LOCALTIMESTAMP")
    @Column(name = "modified_date", nullable = false)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Instant modifiedDate;

}
