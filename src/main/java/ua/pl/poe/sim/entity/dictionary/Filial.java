package ua.pl.poe.sim.entity.dictionary;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "filial", schema = "dictionary")
public class Filial {
    @Id
    @Column(name = "filial_id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_filial_id")
    private Filial parentFilial;

    @Column(name = "short_name", nullable = false, length = Integer.MAX_VALUE)
    private String shortName;

    @Column(name = "full_name", nullable = false, length = Integer.MAX_VALUE)
    private String fullName;

}
