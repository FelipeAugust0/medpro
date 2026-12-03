package com.medpro.medpro.controller;

import com.medpro.medpro.model.dto.DadosAgendamentoConsulta;
import com.medpro.medpro.model.dto.DadosCancelamentoConsulta;
import com.medpro.medpro.model.dto.DadosConsulta;
import com.medpro.medpro.repository.ConsultaRepository;
import com.medpro.medpro.service.ConsultaService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/consultas")
public class ConsultaController {
    private final ConsultaService service;
    private final ConsultaRepository repository;

    public ConsultaController(ConsultaService service, ConsultaRepository repository) {
        this.service = service;
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<DadosConsulta> agendar(@RequestBody @Valid DadosAgendamentoConsulta dados) {
        var consulta = service.agendar(dados);
        var uri = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(consulta.id()).toUri();
        return ResponseEntity.created(uri).body(consulta);
    }

    @GetMapping
    public Page<DadosConsulta> listar(@PageableDefault(size = 10, sort = "data") Pageable paginacao) {
        return repository.findAll(paginacao).map(DadosConsulta::new);
    }

    @GetMapping("/{id}")
    public DadosConsulta detalhar(@PathVariable Long id) {
        return new DadosConsulta(repository.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Consulta não encontrada.")));
    }

    @DeleteMapping
    public ResponseEntity<Void> cancelar(@RequestBody @Valid DadosCancelamentoConsulta dados) {
        service.cancelar(dados);
        return ResponseEntity.noContent().build();
    }
}
