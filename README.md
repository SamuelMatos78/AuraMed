# AuraMed

Sistema web para cuidar de **pacientes, consultas e internações** de um hospital.

Trabalho da disciplina de Programação Modular, na PUC Minas.

## O que ele faz

- Cadastra pacientes e profissionais da saúde.
- Marca consultas, sem deixar dois horários iguais para o mesmo profissional.
- Interna pacientes só se o quarto tiver vaga, e registra a alta.
- Mostra o histórico de cada paciente.

## Feito com

Java, Spring Boot, Thymeleaf, HTML, CSS e Maven.

## Como rodar

Na pasta `auramed`:

```bash
./mvnw spring-boot:run
```

Depois abra `http://localhost:8081`.

Só para conferir se o código compila (sem banco de dados):

```bash
cd auramed
./mvnw -DskipTests compile
```

## Banco de dados

Usamos SQL Server. A estrutura está em `auramed/sql/schema.sql`, mas ela **não roda sozinha**. Falta configurar a conexão antes de usar o banco.

## Como funciona, em desenhos

- [Diagrama de classes (UML)](docs/diagramas/classes.md): as classes e como se ligam.
- [Diagramas e fluxogramas](docs/diagramas/fluxogramas.md): arquitetura, marcar consulta, internar e dar alta.
- [Cartões CRC](docs/Cartoes_CRC_AuraMed.md): o que cada classe faz.

### Hierarquias principais (UML)

```mermaid
classDiagram
    class ProfissionalSaude {
        <<abstract>>
        +podeRealizar(Atendimento) boolean
    }
    class ClinicoGeral
    class Especialista
    class Cirurgiao {
        +String areaCirurgica
    }
    ProfissionalSaude <|-- ClinicoGeral
    ProfissionalSaude <|-- Especialista
    ProfissionalSaude <|-- Cirurgiao

    class Atendimento {
        <<abstract>>
        +LocalDateTime dataHora
        +LocalDateTime dataHoraFim
        +validar() void
    }
    class Consulta
    class ConsultaEspecializada {
        +String especialidadeSolicitada
    }
    class AtendimentoEmergencia {
        +PrioridadeEmergencia prioridade
    }
    class ProcedimentoCirurgico {
        +SalaCirurgica salaCirurgica
        +StatusProcedimento statusProcedimento
    }
    Atendimento <|-- Consulta
    Atendimento <|-- ConsultaEspecializada
    Atendimento <|-- AtendimentoEmergencia
    Atendimento <|-- ProcedimentoCirurgico

    style ProfissionalSaude fill:#1d6fb8,stroke:#0d3b66,color:#fff
    style Atendimento fill:#2e8b2e,stroke:#145214,color:#fff
```
