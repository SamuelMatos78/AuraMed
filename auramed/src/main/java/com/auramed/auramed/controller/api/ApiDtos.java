package com.auramed.auramed.controller.api;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.auramed.auramed.model.Consulta;
import com.auramed.auramed.model.HistoricoMedico;
import com.auramed.auramed.model.Internacao;
import com.auramed.auramed.model.Paciente;
import com.auramed.auramed.model.Prioridade;
import com.auramed.auramed.model.Quarto;
import com.auramed.auramed.model.SituacaoQuarto;
import com.auramed.auramed.model.StatusConsulta;

public final class ApiDtos {
    private ApiDtos() {}

    public record PacienteRequest(
        String nome,
        String cpf,
        LocalDate dataNascimento,
        String telefone,
        String endereco,
        String email
    ) {
        Paciente toModel() {
            return new Paciente(nome, cpf, dataNascimento, telefone, endereco, email);
        }
    }

    public record PacienteResponse(
        Long id,
        String nome,
        String cpf,
        LocalDate dataNascimento,
        String telefone,
        String endereco,
        String email
    ) {
        static PacienteResponse from(Paciente paciente) {
            return new PacienteResponse(paciente.getId(), paciente.getNome(), paciente.getCpf(),
                paciente.getDataNascimento(), paciente.getTelefone(), paciente.getEndereco(), paciente.getEmail());
        }
    }

    public record ConsultaRequest(Long pacienteId, Long profissionalId, LocalDateTime dataHora, String motivo,
                                  Prioridade prioridade) {
        public ConsultaRequest(Long pacienteId, Long profissionalId, LocalDateTime dataHora, String motivo) {
            this(pacienteId, profissionalId, dataHora, motivo, null);
        }
    }

    public record ConsultaStatusRequest(StatusConsulta status, String observacoesMedicas) {}

    public record ConsultaResponse(
        Long id,
        Long pacienteId,
        String pacienteNome,
        Long profissionalId,
        String profissionalNome,
        LocalDateTime dataHora,
        String motivo,
        String observacoesMedicas,
        StatusConsulta status,
        Prioridade prioridade
    ) {
        static ConsultaResponse from(Consulta consulta) {
            return new ConsultaResponse(consulta.getId(), consulta.getPaciente().getId(), consulta.getPaciente().getNome(),
                consulta.getProfissional().getId(), consulta.getProfissional().getNome(), consulta.getDataHora(),
                consulta.getMotivo(), consulta.getObservacoesMedicas(), consulta.getStatus(), consulta.getPrioridade());
        }
    }

    public record QuartoResponse(Long id, String numero, Integer andar, Integer capacidadeMaxima, SituacaoQuarto situacao) {
        static QuartoResponse from(Quarto q) {
            return new QuartoResponse(q.getId(), q.getNumero(), q.getAndar(), q.getCapacidadeMaxima(), q.getSituacao());
        }
    }

    public record InternacaoResponse(
        Long id,
        Long profissionalId,
        String profissionalNome,
        Long quartoId,
        String quartoNumero,
        LocalDateTime dataEntrada,
        LocalDateTime dataPrevistaAlta,
        LocalDateTime dataAlta,
        String observacoes
    ) {
        static InternacaoResponse from(Internacao i) {
            return new InternacaoResponse(i.getId(), i.getProfissional().getId(), i.getProfissional().getNome(),
                i.getQuarto().getId(), i.getQuarto().getNumero(), i.getDataEntrada(), i.getDataPrevistaAlta(),
                i.getDataAlta(), i.getObservacoes());
        }
    }

    public record HistoricoResponse(PacienteResponse paciente, List<ConsultaResponse> consultas,
                                    List<InternacaoResponse> internacoes) {
        static HistoricoResponse from(HistoricoMedico h) {
            return new HistoricoResponse(PacienteResponse.from(h.paciente()),
                h.consultas().stream().map(ConsultaResponse::from).toList(),
                h.internacoes().stream().map(InternacaoResponse::from).toList());
        }
    }

    public record ApiError(String erro) {}
}
