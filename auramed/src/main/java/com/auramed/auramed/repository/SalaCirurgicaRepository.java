package com.auramed.auramed.repository;

import com.auramed.auramed.model.SalaCirurgica;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SalaCirurgicaRepository extends JpaRepository<SalaCirurgica, Long> {
    boolean existsByCodigoIgnoreCase(String codigo);
    Optional<SalaCirurgica> findByCodigoIgnoreCase(String codigo);
}
