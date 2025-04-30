package ua.pl.poe.sim.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "tariff_history", schema = "dbo")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TariffHistory extends Auditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ColumnDefault("nextval('dbo.tariff_history_tariff_history_id_seq')")
    @Column(name = "tariff_history_id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false, cascade = CascadeType.MERGE)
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

}
