package ua.pl.poe.sim.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "card_block", schema = "dbo")
public class CardBlock extends Auditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ColumnDefault("nextval('dbo.card_block_card_block_id_seq')")
    @Column(name = "card_block_id", nullable = false)
    private Integer id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false, cascade = CascadeType.MERGE)
    @JoinColumn(name = "card_id", nullable = false)
    private Card card;

    @NotNull
    @ColumnDefault("CURRENT_DATE")
    @Column(name = "block_date", nullable = false)
    @JsonFormat(pattern = "dd-MM-yyyy")
    private LocalDate blockDate;

    @ColumnDefault("'infinity'")
    @Column(name = "unblock_date")
    @JsonFormat(pattern = "dd-MM-yyyy")
    private LocalDate unblockDate;

    @Column(name = "block_reason", length = Integer.MAX_VALUE)
    private String blockReason;

    @Column(name = "blocked_by", length = Integer.MAX_VALUE)
    private String blockedBy;

    @Column(name = "unblocked_by", length = Integer.MAX_VALUE)
    private String unblockedBy;

    @Column(name = "notes", length = Integer.MAX_VALUE)
    private String notes;
}
