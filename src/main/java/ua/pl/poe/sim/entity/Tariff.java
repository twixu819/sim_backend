package ua.pl.poe.sim.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import ua.pl.poe.sim.entity.dictionary.Operator;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "tariff", schema = "dbo")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Tariff extends Auditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ColumnDefault("nextval('dbo.tariff_tariff_id_seq')")
    @Column(name = "tariff_id", nullable = false)
    private Integer id;

    @Column(name = "tariff_name", nullable = false, length = Integer.MAX_VALUE)
    private String tariffName;

    @Column(name = "description", length = Integer.MAX_VALUE)
    private String description;

    @Column(name = "current_price", nullable = false)
    private BigDecimal currentPrice;

    @ColumnDefault("CURRENT_DATE")
    @Column(name = "tariff_date", nullable = false)
    @JsonFormat(pattern = "dd-MM-yyyy")
    private LocalDate tariffDate;

    @ManyToOne(fetch = FetchType.EAGER, optional = false, cascade = CascadeType.MERGE)
    @JoinColumn(name = "operator_id", nullable = false)
    private Operator operator;
}
