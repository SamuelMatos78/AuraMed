package com.auramed.auramed.controller.api;

import com.auramed.auramed.model.SalaCirurgica;
import com.auramed.auramed.service.SalaCirurgicaService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/salas-cirurgicas")
public class SalaCirurgicaApiController {
    private final SalaCirurgicaService salas;

    public SalaCirurgicaApiController(SalaCirurgicaService salas) {
        this.salas = salas;
    }

    public record SalaRequest(String codigo, Integer andar) {}
    public record SalaAtivaRequest(Boolean ativa) {}
    public record SalaResponse(Long id, String codigo, Integer andar, boolean ativa) {
        static SalaResponse from(SalaCirurgica sala) {
            return new SalaResponse(sala.getId(), sala.getCodigo(), sala.getAndar(), sala.isAtiva());
        }
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<SalaResponse> listar() {
        return salas.listar().stream().map(SalaResponse::from).toList();
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public SalaResponse buscar(@PathVariable Long id) {
        return SalaResponse.from(salas.buscar(id));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SalaResponse> cadastrar(@RequestBody SalaRequest dados) {
        if (dados == null) throw new IllegalArgumentException("Dados da sala cirúrgica são obrigatórios");
        SalaCirurgica salva = salas.cadastrar(new SalaCirurgica(dados.codigo(), dados.andar()));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
            .buildAndExpand(salva.getId()).toUri();
        return ResponseEntity.created(location).body(SalaResponse.from(salva));
    }

    @PatchMapping(value = "/{id}/ativa", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public SalaResponse alterarAtiva(@PathVariable Long id, @RequestBody SalaAtivaRequest dados) {
        if (dados == null || dados.ativa() == null) {
            throw new IllegalArgumentException("Informe se a sala está ativa");
        }
        return SalaResponse.from(salas.alterarAtiva(id, dados.ativa()));
    }
}
