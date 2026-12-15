package com.gimcana.aniversari.dto;

import com.gimcana.aniversari.model.TipusPregunta;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EstatPartidaResponseDTO {

    private Integer etapaActualOrdre;
    private String titol;
    private String subtitol;
    private String introText;
    private String videoUrl;
    private String avisMoto;
    private Integer radiMetres;
    private Boolean teEnigmaIntermig;
    private TipusPregunta tipusPregunta;
    private String preguntaEnigma;
    private String opcionsJson;
    private String enigmaDestiSeguent;
    private String pista1;
    private String pista2;
    private Boolean pista1Demanada;
    private Boolean pista2Demanada;
    private Double pista3Latitud;
    private Double pista3Longitud;
    private Boolean enigmaIntermigResolt;
    private Integer pistesDemanades;
}
