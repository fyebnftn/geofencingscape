package com.gimcana.aniversari.repository;

import com.gimcana.aniversari.model.RegistreEsdeveniment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistreEsdevenimentRepository extends JpaRepository<RegistreEsdeveniment, Long> {
    List<RegistreEsdeveniment> findTop200ByOrderByTimestampDesc();

    boolean existsByEtapaOrdreAndAccio(Integer etapaOrdre, String accio);
}
