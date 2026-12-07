package com.auramed.auramed;

import com.auramed.auramed.model.*;
import com.auramed.auramed.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.PropertiesLoaderUtils;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Properties;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:auramed-bloco4;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class FrontEndEBancoTest {
    @Autowired private MockMvc mvc;
    @Autowired private PacienteService pacientes;
    @Autowired private ProfissionalSaudeService profissionais;
    @Autowired private QuartoService quartos;
    @Autowired private InternacaoService internacoes;
    @Autowired private SalaCirurgicaService salas;
    @Autowired private AtendimentoService atendimentos;

    private Paciente ana() {
        return pacientes.cadastrar(new Paciente("Ana Souza", "12345678901", LocalDate.of(1990, 5, 10),
            "31999990000", "Rua A, 1", "ana@exemplo.com"));
    }

    private ProfissionalSaude especialista() {
        return profissionais.cadastrar(new Especialista("Dra. Carla Reis", "CRM-200", "Cardiologia",
            "3133330002", "carla@exemplo.com"));
    }

    @Test
    void paginaDePacientesTemFormularioEBotaoDeEdicao() throws Exception {
        Paciente ana = ana();

        mvc.perform(get("/pacientes").accept(MediaType.TEXT_HTML))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("id=\"form-paciente\"")))
            .andExpect(content().string(containsString("btn-editar")))
            .andExpect(content().string(containsString("data-id=\"" + ana.getId() + "\"")));
    }

    @Test
    void paginaDeProfissionaisMostraDadosDoBancoComTipoECirurgiao() throws Exception {
        profissionais.cadastrar(new Cirurgiao("Dr. Marcos", "CRM-300", "Cirurgia Geral", "3133330003", "marcos@exemplo.com", "Cardíaca"));
        especialista();

        mvc.perform(get("/profissionais").accept(MediaType.TEXT_HTML))
            .andExpect(status().isOk())
            .andExpect(model().attribute("totalCirurgioes", 1L))
            .andExpect(model().attribute("totalEspecialidades", 2L))
            .andExpect(content().string(containsString("Cirurgião · Cirurgia Geral · CRM-300")))
            .andExpect(content().string(containsString("<dd>Cardíaca</dd>")))
            .andExpect(content().string(containsString("Especialista · Cardiologia · CRM-200")))
            .andExpect(content().string(containsString("id=\"form-profissional\"")))
            .andExpect(content().string(not(containsString("Dra. Ana Helena"))));
    }

    @Test
    void paginaDeQuartosMostraTipoEVagas() throws Exception {
        Paciente ana = ana();
        ProfissionalSaude medica = especialista();
        Quarto uti = quartos.cadastrar(new Quarto("301", 3, 2, TipoQuarto.UTI));
        LocalDateTime entrada = LocalDateTime.now().minusDays(1);
        internacoes.internar(ana.getId(), medica.getId(), uti.getId(), entrada, entrada.plusDays(3), null);

        mvc.perform(get("/quartos").accept(MediaType.TEXT_HTML))
            .andExpect(status().isOk())
            .andExpect(model().attribute("leitosLivres", 1L))
            .andExpect(content().string(containsString("<span>UTI</span>")))
            .andExpect(content().string(containsString("Capacidade: 2 leitos · 1 vaga livre")))
            .andExpect(content().string(containsString("id=\"form-quarto\"")))
            .andExpect(content().string(not(containsString("Integração pendente"))));
    }

    @Test
    void paginaDeConsultasListaNovasModalidadesESalas() throws Exception {
        Paciente ana = ana();
        ProfissionalSaude clinico = profissionais.cadastrar(new ClinicoGeral("Dr. João", "CRM-100", "Clínica médica", "3133330001", "joao@exemplo.com"));
        profissionais.cadastrar(new Cirurgiao("Dr. Marcos", "CRM-300", "Cirurgia Geral", "3133330003", "marcos@exemplo.com", "Geral"));
        salas.cadastrar(new SalaCirurgica("SC-01", 2));
        LocalDateTime inicio = LocalDateTime.now().plusDays(2).withHour(10).withMinute(0).withSecond(0).withNano(0);
        atendimentos.agendarEmergencia(ana.getId(), clinico.getId(), inicio, inicio.plusMinutes(30),
            "Falta de ar", PrioridadeEmergencia.CRITICA);

        mvc.perform(get("/consultas").accept(MediaType.TEXT_HTML))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Emergência · Dr. João")))
            .andExpect(content().string(containsString("<dd>Crítica</dd>")))
            .andExpect(content().string(containsString("Sala SC-01 · 2º andar")))
            .andExpect(content().string(containsString("data-tipo=\"CIRURGIAO\"")))
            .andExpect(content().string(containsString("value=\"PROCEDIMENTO_CIRURGICO\"")));
    }

    @Test
    void internacoesJsEServidoEReferenciadoPelaPagina() throws Exception {
        mvc.perform(get("/js/internacoes.js"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("/internacoes/")));
        mvc.perform(get("/internacoes").accept(MediaType.TEXT_HTML))
            .andExpect(content().string(containsString("src=\"/js/internacoes.js\"")));
    }

    @Test
    void editarCirurgiaoAtualizaAreaCirurgica() throws Exception {
        ProfissionalSaude cirurgiao = profissionais.cadastrar(new Cirurgiao("Dr. Marcos", "CRM-300", "Cirurgia Geral",
            "3133330003", "marcos@exemplo.com", "Geral"));

        mvc.perform(put("/profissionais/" + cirurgiao.getId())
                .contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON)
                .content("""
                    {"nome":"Dr. Marcos Silva","registroProfissional":"CRM-300","especialidade":"Cirurgia Geral",
                     "telefone":"3133330003","email":"marcos@exemplo.com","tipoProfissional":"CIRURGIAO","areaCirurgica":" Cardíaca "}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nome").value("Dr. Marcos Silva"))
            .andExpect(jsonPath("$.areaCirurgica").value("Cardíaca"));

        assertEquals("Cardíaca", ((Cirurgiao) profissionais.buscar(cirurgiao.getId())).getAreaCirurgica());
    }

    @Test
    void editarQuartoAlteraTipo() throws Exception {
        Quarto quarto = quartos.cadastrar(new Quarto("101", 1, 2, TipoQuarto.ENFERMARIA));

        mvc.perform(put("/quartos/" + quarto.getId())
                .contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON)
                .content("{\"numero\":\"101\",\"andar\":1,\"capacidadeMaxima\":1,\"tipo\":\"APARTAMENTO\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.tipo").value("APARTAMENTO"));
    }

    @Test
    void darAltaComDataDoInputDatetimeLocal() throws Exception {
        Paciente ana = ana();
        ProfissionalSaude medica = especialista();
        Quarto quarto = quartos.cadastrar(new Quarto("101", 1, 1, TipoQuarto.ENFERMARIA));
        LocalDateTime entrada = LocalDateTime.of(2026, 12, 1, 8, 0);
        Internacao internacao = internacoes.internar(ana.getId(), medica.getId(), quarto.getId(), entrada, entrada.plusDays(2), "Observação");

        mvc.perform(patch("/internacoes/" + internacao.getId() + "/alta")
                .contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON)
                .content("{\"dataAlta\":\"2026-12-02T10:30\",\"observacoes\":\"Observação\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.dataAlta", startsWith("2026-12-02T10:30")));
        assertEquals(SituacaoQuarto.DISPONIVEL, quartos.buscar(quarto.getId()).getSituacao());
    }
 ----------

    @Test
    void cadastrarPacienteComCpfInvalidoRetorna400() throws Exception {
        mvc.perform(post("/pacientes")
                .contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON)
                .content("""
                    {"nome":"Ana","cpf":"123","dataNascimento":"1990-05-10","telefone":"31",
                     "endereco":"Rua A","email":"ana@exemplo.com"}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.erro").value("CPF deve conter 11 dígitos"));
    }

    @Test
    void internarEmQuartoCheioRetorna409ComQuartoSemVagas() throws Exception {
        Paciente ana = ana();
        Paciente bruno = pacientes.cadastrar(new Paciente("Bruno Lima", "98765432100", LocalDate.of(1985, 3, 2),
            "31988880000", "Rua B, 2", "bruno@exemplo.com"));
        ProfissionalSaude medica = especialista();
        Quarto quarto = quartos.cadastrar(new Quarto("101", 1, 1, TipoQuarto.ENFERMARIA));
        LocalDateTime entrada = LocalDateTime.of(2026, 12, 1, 8, 0);
        internacoes.internar(ana.getId(), medica.getId(), quarto.getId(), entrada, entrada.plusDays(2), null);

        mvc.perform(post("/internacoes")
                .contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON)
                .content("{\"pacienteId\":" + bruno.getId() + ",\"profissionalId\":" + medica.getId()
                    + ",\"quartoId\":" + quarto.getId()
                    + ",\"dataEntrada\":\"2026-12-01T09:00\",\"dataPrevistaAlta\":\"2026-12-02T09:00\"}"))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.erro").value("Quarto sem vagas disponíveis"));
    }

    @Test
    void agendarCirurgiaComNaoCirurgiaoRetornaProfissionalIncompativel() throws Exception {
        Paciente ana = ana();
        ProfissionalSaude medica = especialista();
        SalaCirurgica sala = salas.cadastrar(new SalaCirurgica("SC-01", 2));

        mvc.perform(post("/atendimentos")
                .contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON)
                .content("{\"modalidade\":\"PROCEDIMENTO_CIRURGICO\",\"pacienteId\":" + ana.getId()
                    + ",\"profissionalId\":" + medica.getId() + ",\"salaCirurgicaId\":" + sala.getId()
                    + ",\"dataHora\":\"2026-12-20T08:00\",\"dataHoraFim\":\"2026-12-20T10:00\","
                    + "\"motivo\":\"Apendicite\",\"tipoCirurgia\":\"Apendicectomia\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.erro", containsString("não é compatível")));
    }

    @Test
    void h2ContinuaPadraoEPostgresFicaNoProfile() throws Exception {
        Properties padrao = PropertiesLoaderUtils.loadProperties(new ClassPathResource("application.properties"));
        Properties postgres = PropertiesLoaderUtils.loadProperties(new ClassPathResource("application-postgres.properties"));

        assertTrue(padrao.getProperty("spring.datasource.url").startsWith("jdbc:h2:"));
        assertTrue(postgres.getProperty("spring.datasource.url").contains("jdbc:postgresql://"));
        assertEquals("org.postgresql.Driver", postgres.getProperty("spring.datasource.driver-class-name"));
        assertDoesNotThrow(() -> Class.forName("org.postgresql.Driver"));
    }
}
