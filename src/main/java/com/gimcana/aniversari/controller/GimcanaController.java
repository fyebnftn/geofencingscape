package com.gimcana.aniversari.controller;

import com.gimcana.aniversari.dto.EstatPartidaResponseDTO;
import com.gimcana.aniversari.dto.MonitorAdminDTO;
import com.gimcana.aniversari.dto.RespostaRequestDTO;
import com.gimcana.aniversari.dto.UbicacioRequestDTO;
import com.gimcana.aniversari.service.GimcanaService;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/gimcana")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class GimcanaController {

    private final GimcanaService gimcanaService;

    @GetMapping("/estat")
    public EstatPartidaResponseDTO obtenirEstat() {
        return gimcanaService.obtenirEstat();
    }

    @PostMapping("/ubicacio")
    public ResponseEntity<EstatPartidaResponseDTO> processarUbicacio(@RequestBody UbicacioRequestDTO request) {
        Optional<EstatPartidaResponseDTO> canviEtapa = gimcanaService.processarUbicacio(request.getLat(), request.getLng());
        return canviEtapa
                .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.noContent().<EstatPartidaResponseDTO>build());
    }

    @PostMapping("/resposta")
    public Map<String, Object> validarResposta(@RequestBody RespostaRequestDTO request) {
        boolean correcta = gimcanaService.validarResposta(request.getResposta());
        return Map.of(
                "correcta", correcta,
                "estat", gimcanaService.obtenirEstat()
        );
    }

    @PostMapping("/pista/{nivell}")
    public EstatPartidaResponseDTO demanarPista(@PathVariable Integer nivell) {
        return gimcanaService.registrarPistaDemanada(nivell);
    }

    @GetMapping("/admin/monitor")
    public MonitorAdminDTO monitorAdmin() {
        return gimcanaService.obtenirMonitorAdmin();
    }

    @PostMapping("/admin/forcar/{ordre}")
    public EstatPartidaResponseDTO forcarEtapa(@PathVariable Integer ordre) {
        return gimcanaService.forcarEtapa(ordre);
    }

    @PostMapping("/admin/reiniciar")
    public EstatPartidaResponseDTO reiniciar() {
        return gimcanaService.reiniciarPartida();
    }
}
