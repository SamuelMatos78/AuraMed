# AuraMed

Sistema web para cuidar de **pacientes, consultas e internações** de um hospital.

Trabalho da disciplina de Programação Modular, na PUC Minas.

## Integrantes

- Christiano Gonçalves
- Guilherme Starling
- Larissa Fineli
- Nicolas Kiffer
- Samuel

## O que ele faz

- Cadastra pacientes e profissionais da saúde.
- Marca consultas, sem deixar dois horários iguais para o mesmo profissional.
- Interna pacientes só se o quarto tiver vaga, e registra a alta.
- Mostra o histórico de cada paciente.

## Telas do sistema

![Fluxo do AuraMed](docs/telas/fluxo.gif)

<details>
<summary>Ver prints individuais das 6 telas</summary>

| Dashboard (Indicadores) | Atendimentos (4 modalidades) |
|---|---|
| ![Dashboard](docs/telas/dashboard.png) | ![Atendimentos](docs/telas/atendimentos.png) |

| Internações e Leitos | Profissionais (Clínico, Especialista, Cirurgião) |
|---|---|
| ![Internações](docs/telas/internacoes.png) | ![Profissionais](docs/telas/profissionais.png) |

| Quartos e Vagas | Pacientes |
|---|---|
| ![Quartos](docs/telas/quartos.png) | ![Pacientes](docs/telas/pacientes.png) |

</details>

## Feito com

Java, Spring Boot, Thymeleaf, HTML, CSS, JavaScript, Maven, H2 e PostgreSQL.

## Como rodar

Na pasta `auramed`:

```bash
./mvnw spring-boot:run
```

Depois abra `http://localhost:8081`.

Isso usa o banco H2 local, sem instalar nada. Para usar PostgreSQL, veja [Banco de dados](#banco-de-dados).

Só para conferir se o código compila (sem banco de dados):

```bash
cd auramed
./mvnw -DskipTests compile
```

## Banco de dados

O sistema funciona com dois bancos, escolhidos por **profile** do Spring:

| Situação | Banco | Como ativar |
|---|---|---|
| Desenvolvimento no dia a dia (padrão) | H2 em arquivo (`auramed/data/auramed`) | Nada: é só rodar `./mvnw spring-boot:run` |
| Banco externo, como num ambiente real | PostgreSQL 17 (Docker) | Profile `postgres` |

### Usando o PostgreSQL

Precisa ter o Docker instalado. Na pasta `auramed`:

```bash
docker compose up -d                                  # sobe o PostgreSQL na porta 5432
./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
```

As tabelas são criadas na primeira execução (`ddl-auto=update`). Para parar o banco, use `docker compose down`. Para apagar também os dados, use `docker compose down -v`.

Os dados de conexão padrão (banco, usuário e senha `auramed`) são os mesmos do `docker-compose.yml`. Para usar outro servidor PostgreSQL, defina as variáveis `AURAMED_DB_URL`, `AURAMED_DB_USER` e `AURAMED_DB_PASSWORD`.

### Por que essa configuração

- **H2 continua como padrão** porque qualquer pessoa do grupo (e o professor) consegue clonar e rodar o projeto sem instalar banco nenhum. Os testes também ficam rápidos, usando H2 em memória.
- **PostgreSQL como banco externo** porque é gratuito, de código aberto e roda igual em Windows, Linux e macOS via Docker. Ele mostra que o sistema funciona com um banco de verdade, separado da aplicação.
- **Docker Compose** garante que todos usem a mesma versão e a mesma configuração do banco com um único comando, sem instalação manual.
- **Profiles do Spring** permitem trocar de banco sem mudar código, porque as entidades e consultas usam JPA/JPQL, que funcionam nos dois bancos.

O `auramed/sql/schema.sql` (SQL Server) é da modelagem inicial e não é executado. Hoje quem cria as tabelas é o Hibernate, a partir das entidades.

> Depois de um `git pull` que mude as entidades, apague a pasta `auramed/data/` para o H2 recriar o banco com as colunas novas.

## Como funciona, em desenhos

- [Diagrama de classes (UML)](docs/modelagem/classes.md): as classes e como se ligam.
- [Diagramas e fluxogramas](docs/modelagem/fluxogramas.md): arquitetura, marcar consulta, internar e dar alta.
- [Cartões CRC](docs/modelagem/crc.md): o que cada classe faz.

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
