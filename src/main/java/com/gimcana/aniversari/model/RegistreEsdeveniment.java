package com.gimcana.aniversari.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "registre_esdeveniments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegistreEsdeveniment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer etapaOrdre;

    @Column(nullable = false)
    private String accio;

    @Column(nullable = false)
    private String detall;

    @Column(nullable = false)
    private LocalDateTime timestamp;
}
