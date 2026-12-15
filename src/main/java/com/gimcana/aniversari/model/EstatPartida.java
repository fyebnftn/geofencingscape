package com.gimcana.aniversari.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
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
    private Instant ultimaActualitzacio;

    @Column(nullable = false)
    private Integer pistesDemanades;

    @Column(nullable = false, columnDefinition = "BOOLEAN NOT NULL DEFAULT FALSE")
    private Boolean pista1Demanada;

    @Column(nullable = false, columnDefinition = "BOOLEAN NOT NULL DEFAULT FALSE")
    private Boolean pista2Demanada;

    @Column(nullable = false, columnDefinition = "BOOLEAN NOT NULL DEFAULT FALSE")
    private Boolean pista3MapaDemanada;
}
