package com.auramed.auramed.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.auramed.auramed.model.Atendimento;
import com.auramed.auramed.model.Cirurgiao;
import com.auramed.auramed.model.InternacaoResumo;
import com.auramed.auramed.model.ProfissionalSaude;
import com.auramed.auramed.model.Quarto;
import com.auramed.auramed.model.QuartoVagas;
import com.auramed.auramed.model.SalaCirurgica;
import com.auramed.auramed.service.AtendimentoService;
import com.auramed.auramed.service.IndicadoresService;
import com.auramed.auramed.service.InternacaoService;
import com.auramed.auramed.service.PacienteService;
import com.auramed.auramed.service.ProfissionalSaudeService;
import com.auramed.auramed.service.QuartoService;
import com.auramed.auramed.service.SalaCirurgicaService;

@Controller
public class AuraMedControl {

    private final InternacaoService internacoes;
    private final ProfissionalSaudeService profissionais;
    private final QuartoService quartos;
    private final PacienteService pacientes;
    private final AtendimentoService atendimentos;
    private final SalaCirurgicaService salas;
    private final IndicadoresService indicadores;

    private static final Map<String, String> NOMES_MODALIDADE = Map.of(
        "CONSULTA_ROTINA", "Consulta de rotina",
        "CONSULTA_ESPECIALIZADA", "Consulta especializada",
        "ATENDIMENTO_EMERGENCIA", "Atendimento de emergência",
        "PROCEDIMENTO_CIRURGICO", "Procedimento cirúrgico");

    public AuraMedControl(InternacaoService internacoes, ProfissionalSaudeService profissionais, QuartoService quartos,
                          PacienteService pacientes, AtendimentoService atendimentos, SalaCirurgicaService salas,
                          IndicadoresService indicadores) {
        this.atendimentos = atendimentos;
        this.salas = salas;
        this.indicadores = indicadores;
        this.internacoes = internacoes;
        this.profissionais = profissionais;
        this.quartos = quartos;
        this.pacientes = pacientes;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/home")
    public String homePage(Model model) {
        LocalDate hoje = LocalDate.now();
        model.addAttribute("totalPacientes", pacientes.listar().size());
        model.addAttribute("internacoesAtivas", internacoes.listarResumos().stream().filter(InternacaoResumo::isAtiva).count());
        model.addAttribute("consultasRealizadasMes", indicadores.consultasRealizadas(hoje.withDayOfMonth(1), hoje));
        model.addAttribute("quartosPorSituacao", indicadores.quartosPorSituacao());
        model.addAttribute("atendimentosPorModalidade", indicadores.atendimentosPorModalidade());
        model.addAttribute("atendimentosPorProfissional", indicadores.atendimentosPorProfissional());
        model.addAttribute("nomesModalidade", NOMES_MODALIDADE);
        return "home";
    }

    @GetMapping(value = "/internacoes", produces = MediaType.TEXT_HTML_VALUE)
    public String internacoesPage(Model model) {
        LocalDateTime agora = LocalDateTime.now();
        List<InternacaoResumo> lista = internacoes.listarResumos();
        List<QuartoVagas> quartosComVaga = quartos.listarComVaga();
        model.addAttribute("agora", agora);
        model.addAttribute("internacoes", lista);
        model.addAttribute("altasAtrasadas", lista.stream()
            .filter(i -> i.isAtiva() && i.dataPrevistaAlta().isBefore(agora)).count());
        model.addAttribute("quartosComVaga", quartosComVaga);
        model.addAttribute("leitosLivres", quartosComVaga.stream().mapToLong(QuartoVagas::vagasDisponiveis).sum());
        model.addAttribute("pacientesDisponiveis", internacoes.pacientesDisponiveis());
        model.addAttribute("profissionais", profissionais.listar());
        return "internacoes";
    }

    @GetMapping(value = "/quartos", produces = MediaType.TEXT_HTML_VALUE)
    public String quartosPage(Model model) {
        List<Quarto> lista = quartos.listar().stream()
            .sorted(Comparator.comparing(Quarto::getAndar).thenComparing(Quarto::getNumero)).toList();
        Map<Long, Long> vagas = new LinkedHashMap<>();
        long leitosLivres = 0;
        for (Quarto quarto : lista) {
            long livres = quartos.vagasDisponiveis(quarto.getId());
            vagas.put(quarto.getId(), livres);
            leitosLivres += livres;
        }
        model.addAttribute("quartos", lista);
        model.addAttribute("vagas", vagas);
        model.addAttribute("leitosLivres", leitosLivres);
        return "quartos";
    }

    @GetMapping(value = "/profissionais", produces = MediaType.TEXT_HTML_VALUE)
    public String profissionaisPage(Model model) {
        List<ProfissionalSaude> lista = profissionais.listar().stream()
            .sorted(Comparator.comparing(ProfissionalSaude::getNome, String.CASE_INSENSITIVE_ORDER)).toList();
        long totalCirurgioes = lista.stream().filter(p -> p instanceof Cirurgiao).count();
        long totalEspecialidades = lista.stream()
            .map(p -> p.getEspecialidade().trim().toLowerCase())
            .distinct().count();
        model.addAttribute("profissionais", lista);
        model.addAttribute("totalCirurgioes", totalCirurgioes);
        model.addAttribute("totalEspecialidades", totalEspecialidades);
        return "profissionais";
    }

    @GetMapping(value = "/consultas", produces = MediaType.TEXT_HTML_VALUE)
    public String consultasPage(Model model) {
        List<Atendimento> lista = atendimentos.listar().stream()
            .sorted(Comparator.comparing(Atendimento::getDataHora).reversed()).toList();
        List<SalaCirurgica> salasAtivas = salas.listar().stream()
            .filter(SalaCirurgica::isAtiva)
            .sorted(Comparator.comparing(SalaCirurgica::getCodigo, String.CASE_INSENSITIVE_ORDER)).toList();
        model.addAttribute("consultas", lista);
        model.addAttribute("pacientes", pacientes.listar());
        model.addAttribute("profissionais", profissionais.listar());
        model.addAttribute("salasCirurgicas", salasAtivas);
        return "consultas";
    }

    @GetMapping(value = "/pacientes", produces = MediaType.TEXT_HTML_VALUE)
    public String pacientesPage(Model model) {
        model.addAttribute("pacientes", pacientes.listar());
        return "pacientes";
    }
}
