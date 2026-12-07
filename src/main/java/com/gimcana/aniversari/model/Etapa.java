package com.gimcana.aniversari.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "etapes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Etapa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Integer ordre;

    @Column(nullable = false)
    private String titol;

    private String subtitol;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String introText;

    private String videoUrl;

    private String avisMoto;

    @Column(nullable = false)
    private Double latitud;

    @Column(nullable = false)
    private Double longitud;

    @Column(nullable = false)
    private Integer radiMetres;

    @Column(nullable = false)
    private Boolean teEnigmaIntermig;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipusPregunta tipusPregunta;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String preguntaEnigma;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String opcionsJson;

    private String respostaCorrecta;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String enigmaDestiSeguent;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String pista1;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String pista2;
}
