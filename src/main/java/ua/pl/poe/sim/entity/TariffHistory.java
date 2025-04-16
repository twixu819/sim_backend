package ua.pl.poe.sim.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "tariff_history", schema = "dbo")
public class TariffHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ColumnDefault("nextval('dbo.tariff_history_tariff_history_id_seq')")
    @Column(name = "tariff_history_id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tariff_id", nullable = false)
    private Tariff tariff;

    @ColumnDefault("CURRENT_DATE")
    @Column(name = "date_from", nullable = false)
    private LocalDate dateFrom;

    @ColumnDefault("'infinity'")
    @Column(name = "date_to", nullable = false)
    private LocalDate dateTo;

    @Column(name = "price", nullable = false)
    private BigDecimal price;

    @Column(name = "note", length = Integer.MAX_VALUE)
    private String note;

    @ColumnDefault("USER")
    @Column(name = "modified_by", nullable = false, length = Integer.MAX_VALUE)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String modifiedBy;

    @ColumnDefault("LOCALTIMESTAMP")
    @Column(name = "modified_date", nullable = false)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Instant modifiedDate;

}
