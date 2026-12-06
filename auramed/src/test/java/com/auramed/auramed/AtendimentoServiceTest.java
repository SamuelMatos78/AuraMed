package com.auramed.auramed;

import com.auramed.auramed.exception.AtendimentoIndisponivelException;
import com.auramed.auramed.exception.ProfissionalIncompativelException;
import com.auramed.auramed.model.*;
import com.auramed.auramed.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:auramed-atendimentos;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class AtendimentoServiceTest {

    @Autowired private PacienteService pacientes;
    @Autowired private ProfissionalSaudeService profissionais;
    @Autowired private SalaCirurgicaService salas;
    @Autowired private AtendimentoService atendimentos;

    private Paciente ana;
    private Paciente bruno;
    private ClinicoGeral clinico;
    private Especialista cardiologista;
    private Cirurgiao cirurgiao;
    private SalaCirurgica sala1;
    private LocalDateTime base;

    @BeforeEach
    void preparar() {
        ana = pacientes.cadastrar(new Paciente("Ana Souza", "12345678901", LocalDate.of(1990, 5, 10), "31999990001", "Rua A", "ana@exemplo.com"));
        bruno = pacientes.cadastrar(new Paciente("Bruno Lima", "98765432100", LocalDate.of(1985, 3, 2), "31999990002", "Rua B", "bruno@exemplo.com"));
        clinico = (ClinicoGeral) profissionais.cadastrar(new ClinicoGeral("Dr. João", "CRM-100", "3133330001", "joao@exemplo.com"));
        cardiologista = (Especialista) profissionais.cadastrar(new Especialista("Dra. Carla", "CRM-200", "Cardiologia", "3133330002", "carla@exemplo.com"));
        cirurgiao = (Cirurgiao) profissionais.cadastrar(new Cirurgiao("Dr. Marcos", "CRM-300", "Cirurgia Geral", "3133330003", "marcos@exemplo.com", "Geral"));
        sala1 = salas.cadastrar(new SalaCirurgica("SC-01", 2));
        base = LocalDateTime.of(2026, 12, 10, 14, 0);
    }

    @Test
    void agendaTodasModalidadesComSucesso() {
        Consulta rotina = atendimentos.agendarRotina(ana.getId(), clinico.getId(), base, base.plusMinutes(30), "Check-up");
        assertNotNull(rotina.getId());

        ConsultaEspecializada esp = atendimentos.agendarEspecializada(
            ana.getId(), cardiologista.getId(), base.plusHours(1), base.plusHours(1).plusMinutes(30), "Dor no peito", "Cardiologia");
        assertEquals("Cardiologia", esp.getEspecialidadeSolicitada());

        AtendimentoEmergencia emg = atendimentos.agendarEmergencia(
            bruno.getId(), clinico.getId(), base.plusHours(2), base.plusHours(2).plusMinutes(30), "Falta de ar", PrioridadeEmergencia.CRITICA);
        assertEquals(PrioridadeEmergencia.CRITICA, emg.getPrioridade());

        ProcedimentoCirurgico cir = atendimentos.agendarProcedimentoCirurgico(
            bruno.getId(), cirurgiao.getId(), sala1.getId(), base.plusHours(3), base.plusHours(4), "Apendicectomia", "Cirurgia abdominal", "Jejum 8h");
        assertEquals(StatusProcedimento.AGENDADO, cir.getStatusProcedimento());
    }

    @Test
    void impedeConflitoDePeriodoParaProfissional() {
        atendimentos.agendarRotina(ana.getId(), clinico.getId(), base, base.plusHours(1), "Avaliação");
        assertThrows(AtendimentoIndisponivelException.class, () ->
            atendimentos.agendarRotina(bruno.getId(), clinico.getId(), base.plusMinutes(30), base.plusMinutes(90), "Retorno"));
    }

    @Test
    void impedeAtendimentosSimultaneosParaOMesmoPaciente() {
        atendimentos.agendarRotina(ana.getId(), clinico.getId(), base, base.plusHours(1), "Avaliação");
        assertThrows(AtendimentoIndisponivelException.class, () ->
            atendimentos.agendarEspecializada(ana.getId(), cardiologista.getId(), base.plusMinutes(30), base.plusMinutes(90), "Cardio", "Cardiologia"));
    }

    @Test
    void impedeEspecialidadeIncompativelECirurgiaSemCirurgiao() {
        assertThrows(ProfissionalIncompativelException.class, () ->
            atendimentos.agendarEspecializada(ana.getId(), cardiologista.getId(), base, base.plusMinutes(30), "Cefaleia", "Neurologia"));

        assertThrows(ProfissionalIncompativelException.class, () ->
            atendimentos.agendarProcedimentoCirurgico(ana.getId(), cardiologista.getId(), sala1.getId(), base, base.plusHours(1), "Cardíaca", "Cirurgia", null));
    }

    @Test
    void impedeSalaOcupadaNoMesmoPeriodoELiberaAposCancelamento() {
        Cirurgiao outroCirurgiao = (Cirurgiao) profissionais.cadastrar(
            new Cirurgiao("Dra. Paula", "CRM-400", "Cirurgia Geral", "3133330004", "paula@exemplo.com", "Ortopédica"));

        ProcedimentoCirurgico primeira = atendimentos.agendarProcedimentoCirurgico(
            ana.getId(), cirurgiao.getId(), sala1.getId(), base, base.plusHours(1), "Apendicectomia", "Cirurgia 1", null);

        assertThrows(AtendimentoIndisponivelException.class, () ->
            atendimentos.agendarProcedimentoCirurgico(
                bruno.getId(), outroCirurgiao.getId(), sala1.getId(), base.plusMinutes(30), base.plusMinutes(90), "Ortopédica", "Cirurgia 2", null));

        atendimentos.cancelarProcedimento(primeira.getId());

        ProcedimentoCirurgico segunda = atendimentos.agendarProcedimentoCirurgico(
            bruno.getId(), outroCirurgiao.getId(), sala1.getId(), base.plusMinutes(30), base.plusMinutes(90), "Ortopédica", "Cirurgia 2", null);
        assertNotNull(segunda.getId());
    }

    @Test
    void controlaTransicoesDeProcedimentoCirurgico() {
        ProcedimentoCirurgico cir = atendimentos.agendarProcedimentoCirurgico(
            ana.getId(), cirurgiao.getId(), sala1.getId(), base, base.plusHours(1), "Apendicectomia", "Cirurgia", null);

        assertThrows(IllegalStateException.class, () ->
            atendimentos.concluirProcedimento(cir.getId(), base.plusHours(1), "Sem iniciar"));

        atendimentos.iniciarProcedimento(cir.getId(), base.plusMinutes(5));
        ProcedimentoCirurgico concluido = atendimentos.concluirProcedimento(cir.getId(), base.plusHours(1), "Sucesso");
        assertEquals(StatusProcedimento.CONCLUIDO, concluido.getStatusProcedimento());
        assertEquals(StatusConsulta.CONCLUIDA, concluido.getStatus());
    }
}
