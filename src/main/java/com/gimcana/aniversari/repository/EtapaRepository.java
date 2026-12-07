package com.gimcana.aniversari.repository;

import com.gimcana.aniversari.model.Etapa;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EtapaRepository extends JpaRepository<Etapa, Long> {
    Optional<Etapa> findByOrdre(Integer ordre);

    Optional<Etapa> findFirstByOrdreGreaterThanOrderByOrdreAsc(Integer ordre);

    boolean existsByOrdre(Integer ordre);
}
