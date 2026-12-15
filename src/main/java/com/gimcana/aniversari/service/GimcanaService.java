package com.gimcana.aniversari.service;

import com.gimcana.aniversari.dto.EstatPartidaResponseDTO;
import com.gimcana.aniversari.dto.MonitorAdminDTO;
import com.gimcana.aniversari.model.EstatPartida;
import com.gimcana.aniversari.model.Etapa;
import com.gimcana.aniversari.model.RegistreEsdeveniment;
import com.gimcana.aniversari.repository.EstatPartidaRepository;
import com.gimcana.aniversari.repository.EtapaRepository;
import com.gimcana.aniversari.repository.RegistreEsdevenimentRepository;
import java.text.Normalizer;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional
public class GimcanaService {

    private static final Long ESTAT_ID = 1L;

    private final EtapaRepository etapaRepository;
    private final EstatPartidaRepository estatPartidaRepository;
    private final RegistreEsdevenimentRepository registreEsdevenimentRepository;

    public EstatPartida inicialitzarEstatPartida() {
        return estatPartidaRepository.findById(ESTAT_ID).orElseGet(() -> {
            if (!etapaRepository.existsByOrdre(1)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "No existeix etapa ordre 1. Cal carregar dades d'etapes abans d'inicialitzar la partida."
                );
            }

            EstatPartida estat = EstatPartida.builder()
                    .id(ESTAT_ID)
                    .etapaActualOrdre(1)
                    .enigmaIntermigResolt(false)
                    .ultimaActualitzacio(Instant.now())
                    .pistesDemanades(0)
                    .pista1Demanada(false)
                    .pista2Demanada(false)
                    .pista3MapaDemanada(false)
                    .build();

            registrarEsdeveniment(1, "INIT", "Inicialitzacio de la partida");
            return estatPartidaRepository.save(estat);
        });
    }

    @Transactional(readOnly = true)
    public EstatPartidaResponseDTO obtenirEstat() {
        EstatPartida estat = inicialitzarEstatPartida();
        Etapa etapa = obtenirEtapaActual(estat);
        return construirResposta(estat, etapa);
    }

    public Optional<EstatPartidaResponseDTO> processarUbicacio(Double lat, Double lng) {
        if (lat == null || lng == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "lat i lng son obligatoris");
        }

        EstatPartida estat = inicialitzarEstatPartida();
        Etapa etapaActual = obtenirEtapaActual(estat);
        Integer ordreEtapaAbans = estat.getEtapaActualOrdre();

        estat.setUltimaLatitud(lat);
        estat.setUltimaLongitud(lng);
        estat.setUltimaActualitzacio(Instant.now());

        double distancia = calcularDistanciaHaversine(
                lat,
                lng,
                etapaActual.getLatitud(),
                etapaActual.getLongitud()
        );

        if (distancia <= etapaActual.getRadiMetres()) {
            if (Boolean.FALSE.equals(etapaActual.getTeEnigmaIntermig()) || Boolean.TRUE.equals(estat.getEnigmaIntermigResolt())) {
                avancarEtapa(estat, etapaActual);
            }
        }

        estatPartidaRepository.save(estat);
        if (!Objects.equals(ordreEtapaAbans, estat.getEtapaActualOrdre())) {
            return Optional.of(construirResposta(estat, obtenirEtapaActual(estat)));
        }
        return Optional.empty();
    }

    public boolean validarResposta(String resposta) {
        if (resposta == null || resposta.isBlank()) {
            return false;
        }

        EstatPartida estat = inicialitzarEstatPartida();
        Etapa etapaActual = obtenirEtapaActual(estat);

        if (etapaActual.getRespostaCorrecta() == null || etapaActual.getRespostaCorrecta().isBlank()) {
            return false;
        }

        boolean correcta = normalitzarText(resposta).equals(normalitzarText(etapaActual.getRespostaCorrecta()));

        if (correcta) {
            estat.setEnigmaIntermigResolt(true);
            estat.setUltimaActualitzacio(Instant.now());
            estatPartidaRepository.save(estat);
            registrarEsdeveniment(etapaActual.getOrdre(), "RESPOSTA_OK", "Enigma intermig resolt correctament");
        } else {
            registrarEsdeveniment(etapaActual.getOrdre(), "RESPOSTA_KO", "Resposta incorrecta");
        }

        return correcta;
    }

    public EstatPartidaResponseDTO forcarEtapa(Integer ordre) {
        if (ordre == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ordre obligatori");
        }

        Etapa etapa = etapaRepository.findByOrdre(ordre)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "No existeix l'etapa indicada"));

        EstatPartida estat = inicialitzarEstatPartida();
        estat.setEtapaActualOrdre(etapa.getOrdre());
        estat.setEnigmaIntermigResolt(false);
        estat.setPistesDemanades(0);
        estat.setPista1Demanada(false);
        estat.setPista2Demanada(false);
        estat.setPista3MapaDemanada(false);
        estat.setUltimaActualitzacio(Instant.now());
        estatPartidaRepository.save(estat);

        registrarEsdeveniment(etapa.getOrdre(), "ADMIN_FORCAR_ETAPA", "Canvi forcat d'etapa a ordre " + ordre);

        return construirResposta(estat, etapa);
    }

    public EstatPartidaResponseDTO reiniciarPartida() {
        Etapa primera = etapaRepository.findByOrdre(1)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "No existeix etapa ordre 1"));

        EstatPartida estat = inicialitzarEstatPartida();
        estat.setEtapaActualOrdre(1);
        estat.setEnigmaIntermigResolt(false);
        estat.setUltimaLatitud(null);
        estat.setUltimaLongitud(null);
        estat.setUltimaActualitzacio(Instant.now());
        estat.setPistesDemanades(0);
        estat.setPista1Demanada(false);
        estat.setPista2Demanada(false);
        estat.setPista3MapaDemanada(false);
        estatPartidaRepository.save(estat);

        registrarEsdeveniment(1, "ADMIN_REINICI", "Partida reiniciada");

        return construirResposta(estat, primera);
    }

    public EstatPartidaResponseDTO registrarPistaDemanada(Integer nivell) {
        if (nivell == null || (nivell != 1 && nivell != 2 && nivell != 3)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "nivell de pista invalid. Valors admesos: 1, 2 o 3");
        }

        EstatPartida estat = inicialitzarEstatPartida();
        Etapa etapa = obtenirEtapaActual(estat);

        if ((nivell == 2 && !Boolean.TRUE.equals(estat.getPista1Demanada()))
                || (nivell == 3 && !Boolean.TRUE.equals(estat.getPista2Demanada()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Consulta primero la pista anterior");
        }

        if (nivell == 3
                && Boolean.TRUE.equals(etapa.getTeEnigmaIntermig())
                && !Boolean.TRUE.equals(estat.getEnigmaIntermigResolt())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cal resoldre l'enigma abans de demanar el mapa");
        }

        estat.setPistesDemanades((estat.getPistesDemanades() == null ? 0 : estat.getPistesDemanades()) + 1);
        if (nivell == 1) {
            estat.setPista1Demanada(true);
        } else if (nivell == 2) {
            estat.setPista2Demanada(true);
        } else {
            estat.setPista3MapaDemanada(true);
        }
        estat.setUltimaActualitzacio(Instant.now());
        estatPartidaRepository.save(estat);

        registrarEsdeveniment(etapa.getOrdre(), "PISTA_" + nivell, "S'ha demanat pista nivell " + nivell);
        return construirResposta(estat, etapa);
    }

    @Transactional(readOnly = true)
    public MonitorAdminDTO obtenirMonitorAdmin() {
        EstatPartida estat = inicialitzarEstatPartida();
        Etapa etapa = obtenirEtapaActual(estat);
        List<RegistreEsdeveniment> logs = registreEsdevenimentRepository.findTop200ByOrderByTimestampDesc();

        Double distanciaRestant = null;
        if (estat.getUltimaLatitud() != null && estat.getUltimaLongitud() != null) {
            double distancia = calcularDistanciaHaversine(
                    estat.getUltimaLatitud(),
                    estat.getUltimaLongitud(),
                    etapa.getLatitud(),
                    etapa.getLongitud()
            );
            distanciaRestant = Math.max(0.0d, distancia - etapa.getRadiMetres());
        }

        return MonitorAdminDTO.builder()
                .id(estat.getId())
                .etapaActualOrdre(estat.getEtapaActualOrdre())
                .enigmaIntermigResolt(estat.getEnigmaIntermigResolt())
                .ultimaLatitud(estat.getUltimaLatitud())
                .ultimaLongitud(estat.getUltimaLongitud())
                .ultimaActualitzacio(estat.getUltimaActualitzacio())
                .pistesDemanades(estat.getPistesDemanades())
                .distanciaRestantMetres(distanciaRestant)
                .etapaActual(etapa)
                .logs(logs)
                .build();
    }

    private EstatPartidaResponseDTO construirResposta(EstatPartida estat, Etapa etapa) {
        boolean potVeureDesti = Boolean.FALSE.equals(etapa.getTeEnigmaIntermig()) || Boolean.TRUE.equals(estat.getEnigmaIntermigResolt());

        return EstatPartidaResponseDTO.builder()
                .etapaActualOrdre(etapa.getOrdre())
                .titol(etapa.getTitol())
                .subtitol(etapa.getSubtitol())
                .introText(etapa.getIntroText())
                .videoUrl(etapa.getVideoUrl())
                .avisMoto(etapa.getAvisMoto())
                .radiMetres(etapa.getRadiMetres())
                .teEnigmaIntermig(etapa.getTeEnigmaIntermig())
                .tipusPregunta(etapa.getTipusPregunta())
                .preguntaEnigma(etapa.getPreguntaEnigma())
                .opcionsJson(etapa.getOpcionsJson())
                .enigmaDestiSeguent(potVeureDesti ? etapa.getEnigmaDestiSeguent() : null)
                .pista1(etapa.getPista1())
                .pista2(etapa.getPista2())
                .pista1Demanada(Boolean.TRUE.equals(estat.getPista1Demanada()))
                .pista2Demanada(Boolean.TRUE.equals(estat.getPista2Demanada()))
                .pista3Latitud(potVeureDesti && Boolean.TRUE.equals(estat.getPista3MapaDemanada()) ? etapa.getLatitud() : null)
                .pista3Longitud(potVeureDesti && Boolean.TRUE.equals(estat.getPista3MapaDemanada()) ? etapa.getLongitud() : null)
                .enigmaIntermigResolt(estat.getEnigmaIntermigResolt())
                .pistesDemanades(estat.getPistesDemanades())
                .build();
    }

    private Etapa obtenirEtapaActual(EstatPartida estat) {
        return etapaRepository.findByOrdre(estat.getEtapaActualOrdre())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "No existeix etapa per ordre " + estat.getEtapaActualOrdre()));
    }

    private void avancarEtapa(EstatPartida estat, Etapa etapaActual) {
        Optional<Etapa> seguent = etapaRepository.findFirstByOrdreGreaterThanOrderByOrdreAsc(etapaActual.getOrdre());
        if (seguent.isEmpty()) {
            if (registreEsdevenimentRepository.existsByEtapaOrdreAndAccio(etapaActual.getOrdre(), "FINAL_GIMCANA")) {
                return;
            }
            registrarEsdeveniment(etapaActual.getOrdre(), "FINAL_GIMCANA", "No hi ha mes etapes disponibles");
            return;
        }

        Etapa seg = seguent.get();
        registrarEsdeveniment(etapaActual.getOrdre(), "ARRIBADA", "L'usuari es dins el radi de l'etapa actual");
        estat.setEtapaActualOrdre(seg.getOrdre());
        estat.setEnigmaIntermigResolt(false);
        estat.setPistesDemanades(0);
        estat.setPista1Demanada(false);
        estat.setPista2Demanada(false);
        estat.setPista3MapaDemanada(false);
        estat.setUltimaActualitzacio(Instant.now());
        registrarEsdeveniment(seg.getOrdre(), "AVANCAR_ETAPA", "Avanc automatic a etapa ordre " + seg.getOrdre());
    }

    private void registrarEsdeveniment(Integer etapaOrdre, String accio, String detall) {
        RegistreEsdeveniment registre = RegistreEsdeveniment.builder()
                .etapaOrdre(etapaOrdre)
                .accio(accio)
                .detall(detall)
                .timestamp(Instant.now())
                .build();
        registreEsdevenimentRepository.save(registre);
    }

    private String normalitzarText(String input) {
        String normalitzat = Normalizer.normalize(input, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);

        return normalitzat.replaceAll("\\s+", "").trim();
    }

    private double calcularDistanciaHaversine(double lat1, double lon1, double lat2, double lon2) {
        final double radiTerraMetres = 6371000.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2)
                * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return radiTerraMetres * c;
    }
}
