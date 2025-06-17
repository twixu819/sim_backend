package ua.pl.poe.sim.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import ua.pl.poe.sim.entity.dictionary.CostsGroup;
import ua.pl.poe.sim.entity.dictionary.Filial;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "card_emission", schema = "dbo")
public class CardEmission extends Auditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ColumnDefault("nextval('dbo.card_emission_card_emission_id_seq')")
    @Column(name = "card_emission_id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false, cascade = CascadeType.REFRESH)
    @JoinColumn(name = "card_id", nullable = false)
    private Card card;

    @ManyToOne(fetch = FetchType.LAZY, optional = false, cascade = CascadeType.REFRESH)
    @JoinColumn(name = "filial_id", nullable = false)
    private Filial filial;

    @ManyToOne(fetch = FetchType.LAZY, optional = false, cascade = CascadeType.REFRESH)
    @JoinColumn(name = "costs_group_id", nullable = false)
    private CostsGroup costsGroup;

    @ColumnDefault("CURRENT_DATE")
    @Column(name = "release_date", nullable = false)
    @JsonFormat(pattern = "dd-MM-yyyy")
    private LocalDate releaseDate;

    @ColumnDefault("'infinity'")
    @Column(name = "return_date")
    @JsonFormat(pattern = "dd-MM-yyyy")
    private LocalDate returnDate;

    @Column(name = "card_holder", nullable = false, length = Integer.MAX_VALUE)
    private String cardHolder;

    @Column(name = "idoc_number", nullable = false, length = Integer.MAX_VALUE)
    private String idocNumber;

    @Column(name = "notes", length = Integer.MAX_VALUE)
    private String notes;

}
