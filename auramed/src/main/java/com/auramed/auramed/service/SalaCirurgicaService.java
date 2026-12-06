package com.auramed.auramed.service;

import com.auramed.auramed.model.SalaCirurgica;
import com.auramed.auramed.repository.SalaCirurgicaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class SalaCirurgicaService {
    private final SalaCirurgicaRepository repository;

    public SalaCirurgicaService(SalaCirurgicaRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public SalaCirurgica cadastrar(SalaCirurgica dados) {
        if (dados == null) throw new IllegalArgumentException("Sala cirúrgica é obrigatória");
        String codigo = Validacao.obrigatorio(dados.getCodigo(), "Código da sala cirúrgica");
        if (codigo.length() > 30) throw new IllegalArgumentException("Código da sala deve ter no máximo 30 caracteres");
        if (dados.getAndar() == null) throw new IllegalArgumentException("Andar é obrigatório");
        if (repository.existsByCodigoIgnoreCase(codigo)) {
            throw new IllegalStateException("Código de sala cirúrgica já cadastrado");
        }
        dados.setCodigo(codigo);
        return repository.save(dados);
    }

    @Transactional
    public SalaCirurgica alterarAtiva(Long id, boolean ativa) {
        SalaCirurgica sala = buscar(id);
        sala.setAtiva(ativa);
        return sala;
    }

    @Transactional(readOnly = true)
    public SalaCirurgica buscar(Long id) {
        return repository.findById(Validacao.id(id, "Sala cirúrgica"))
            .orElseThrow(() -> new NoSuchElementException("Sala cirúrgica não encontrada"));
    }

    @Transactional(readOnly = true)
    public List<SalaCirurgica> listar() {
        return repository.findAll();
    }
}
