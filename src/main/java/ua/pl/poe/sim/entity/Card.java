package ua.pl.poe.sim.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.ColumnDefault;
import ua.pl.poe.sim.entity.dictionary.CardStatus;
import ua.pl.poe.sim.entity.dictionary.Operator;

@NamedEntityGraph(
        name = "card-details-graph",
        attributeNodes = {
                @NamedAttributeNode("operator"),
                @NamedAttributeNode("status"),
                @NamedAttributeNode("tariff"),
        }
)

@Getter
@Setter
@ToString
@Entity
@Table(name = "card", schema = "dbo")
public class Card extends Auditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ColumnDefault("nextval('dbo.card_card_id_seq')")
    @Column(name = "card_id", nullable = false)
    private Integer id;

    @Column(name = "phone_number", nullable = false, length = Integer.MAX_VALUE)
    private String phoneNumber;

    @Column(name = "card_number", nullable = false, length = Integer.MAX_VALUE)
    private String cardNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false, cascade = CascadeType.MERGE)
    @JoinColumn(name = "operator_id", nullable = false)
    private Operator operator;

    @ManyToOne(fetch = FetchType.LAZY, optional = false, cascade = CascadeType.MERGE)
    @ColumnDefault("1")
    @JoinColumn(name = "status_id", nullable = false)
    private CardStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false, cascade = CascadeType.MERGE)
    @ColumnDefault("1")
    @JoinColumn(name = "tariff_id", nullable = false)
    private Tariff tariff;

    @ColumnDefault("false")
    @Column(name = "is_released", nullable = false)
    private Boolean isReleased = false;

    @ColumnDefault("false")
    @Column(name = "is_reserved", nullable = false)
    private Boolean isReserved = false;

    @Column(name = "contract_number")
    private Integer contractNumber;

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "apn_name", length = Integer.MAX_VALUE)
    private String apnName;

    @Column(name = "pin")
    private Integer pin;

    @Column(name = "puk")
    private Integer puk;

    @Column(name = "pin2")
    private Integer pin2;

    @Column(name = "puk2")
    private Integer puk2;

}
