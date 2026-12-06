package com.auramed.auramed.repository;

import com.auramed.auramed.model.Atendimento;
import com.auramed.auramed.model.StatusConsulta;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface AtendimentoRepository extends JpaRepository<Atendimento, Long> {
    @Override
    @EntityGraph(attributePaths = {"paciente", "profissional"})
    List<Atendimento> findAll();

    @Query("""
        select count(a) > 0 from Atendimento a
        where a.profissional.id = :profissionalId
          and a.status in :statuses
          and a.dataHora < :fim
          and a.dataHoraFim > :inicio
        """)
    boolean existeConflitoProfissional(@Param("profissionalId") Long profissionalId,
                                       @Param("inicio") LocalDateTime inicio,
                                       @Param("fim") LocalDateTime fim,
                                       @Param("statuses") Collection<StatusConsulta> statuses);

    @Query("""
        select count(a) > 0 from Atendimento a
        where a.paciente.id = :pacienteId
          and a.status in :statuses
          and a.dataHora < :fim
          and a.dataHoraFim > :inicio
        """)
    boolean existeConflitoPaciente(@Param("pacienteId") Long pacienteId,
                                   @Param("inicio") LocalDateTime inicio,
                                   @Param("fim") LocalDateTime fim,
                                   @Param("statuses") Collection<StatusConsulta> statuses);

    @Query("""
        select count(p) > 0 from ProcedimentoCirurgico p
        where p.salaCirurgica.id = :salaId
          and p.status in :statuses
          and p.statusProcedimento <> com.auramed.auramed.model.StatusProcedimento.CANCELADO
          and p.dataHora < :fim
          and p.dataHoraFim > :inicio
        """)
    boolean existeConflitoSalaCirurgica(@Param("salaId") Long salaId,
                                        @Param("inicio") LocalDateTime inicio,
                                        @Param("fim") LocalDateTime fim,
                                        @Param("statuses") Collection<StatusConsulta> statuses);
}
