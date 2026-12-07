package com.gimcana.aniversari.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "estat_partida")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EstatPartida {

    @Id
    private Long id;

    @Column(nullable = false)
    private Integer etapaActualOrdre;

    @Column(nullable = false)
    private Boolean enigmaIntermigResolt;

    private Double ultimaLatitud;

    private Double ultimaLongitud;

    @Column(nullable = false)
    private LocalDateTime ultimaActualitzacio;

    @Column(nullable = false)
    private Integer pistesDemanades;
}
