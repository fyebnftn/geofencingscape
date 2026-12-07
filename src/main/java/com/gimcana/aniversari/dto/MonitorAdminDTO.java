package com.gimcana.aniversari.dto;

import com.gimcana.aniversari.model.Etapa;
import com.gimcana.aniversari.model.RegistreEsdeveniment;
import java.time.LocalDateTime;
import java.util.List;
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
public class MonitorAdminDTO {

    private Long id;
    private Integer etapaActualOrdre;
    private Boolean enigmaIntermigResolt;
    private Double ultimaLatitud;
    private Double ultimaLongitud;
    private LocalDateTime ultimaActualitzacio;
    private Integer pistesDemanades;
    private Double distanciaRestantMetres;
    private Etapa etapaActual;
    private List<RegistreEsdeveniment> logs;
}
