package com.cloudtech.monitoramento.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cloudtech.monitoramento.models.Maquina;
import com.cloudtech.monitoramento.service.MaquinaService;

import jakarta.validation.Valid;

/**
 * Endpoints de gerenciamento das máquinas industriais.
 */
@RestController
@RequestMapping("/maquinas")
public class MaquinaController {

    private final MaquinaService service;

    public MaquinaController(MaquinaService service) {
        this.service = service;
    }

    /** GET /maquinas -> lista as máquinas cadastradas */
    @GetMapping
    public List<Maquina> listar() {
        return service.listar();
    }

    /** GET /maquinas/{id} -> consulta uma máquina; 404 se não existir */
    @GetMapping("/{id}")
    public ResponseEntity<Object> buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id)
                .<ResponseEntity<Object>>map(ResponseEntity::ok)
                .orElseGet(() -> naoEncontrada(id));
    }

    /** POST /maquinas/cadastro -> cadastra uma máquina; retorna 201 */
    @PostMapping("/cadastro")
    public ResponseEntity<Maquina> cadastrar(@Valid @RequestBody Maquina maquina) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.cadastrar(maquina));
    }

    /** PUT /maquinas/{id} -> altera uma máquina (ex.: mudar o status); 200 ou 404 */
    @PutMapping("/{id}")
    public ResponseEntity<Object> alterar(@PathVariable Long id, @Valid @RequestBody Maquina maquina) {
        return service.alterar(id, maquina)
                .<ResponseEntity<Object>>map(ResponseEntity::ok)
                .orElseGet(() -> naoEncontrada(id));
    }

    /** DELETE /maquinas/{id} -> remove uma máquina; 204 ou 404 */
    @DeleteMapping("/{id}")
    public ResponseEntity<Object> deletar(@PathVariable Long id) {
        return service.deletar(id)
                ? ResponseEntity.noContent().build()
                : naoEncontrada(id);
    }

    private ResponseEntity<Object> naoEncontrada(Long id) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("erro", "Máquina com id " + id + " não encontrada"));
    }
}