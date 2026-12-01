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

import com.cloudtech.monitoramento.models.Producao;
import com.cloudtech.monitoramento.service.ProducaoService;

import jakarta.validation.Valid;

/**
 * Endpoints de registro e consulta dos dados de produção e consumo.
 */
@RestController
@RequestMapping("/producao")
public class ProducaoController {

    private final ProducaoService service;

    public ProducaoController(ProducaoService service) {
        this.service = service;
    }

    /** GET /producao -> lista todos os registros de produção */
    @GetMapping
    public List<Producao> listar() {
        return service.listar();
    }

    /** GET /producao/{id} -> consulta um registro; 404 se não existir */
    @GetMapping("/{id}")
    public ResponseEntity<Object> buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id)
                .<ResponseEntity<Object>>map(ResponseEntity::ok)
                .orElseGet(() -> naoEncontrado("Registro de produção com id " + id + " não encontrado"));
    }

    /** GET /producao/maquina/{maquinaId} -> histórico e totais de uma máquina */
    @GetMapping("/maquina/{maquinaId}")
    public ResponseEntity<Object> historico(@PathVariable Long maquinaId) {
        return service.historico(maquinaId)
                .<ResponseEntity<Object>>map(ResponseEntity::ok)
                .orElseGet(() -> naoEncontrado("Máquina com id " + maquinaId + " não encontrada"));
    }

    /** POST /producao -> registra dados de produção; 201, ou 404 se a máquina não existir */
    @PostMapping
    public ResponseEntity<Object> registrar(@Valid @RequestBody Producao producao) {
        if (!service.maquinaExiste(producao.getMaquinaId())) {
            return naoEncontrado("Máquina com id " + producao.getMaquinaId() + " não encontrada");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrar(producao));
    }

    /** PUT /producao/{id} -> altera um registro de produção; 200 ou 404 */
    @PutMapping("/{id}")
    public ResponseEntity<Object> alterar(@PathVariable Long id, @Valid @RequestBody Producao producao) {
        if (!service.maquinaExiste(producao.getMaquinaId())) {
            return naoEncontrado("Máquina com id " + producao.getMaquinaId() + " não encontrada");
        }
        return service.alterar(id, producao)
                .<ResponseEntity<Object>>map(ResponseEntity::ok)
                .orElseGet(() -> naoEncontrado("Registro de produção com id " + id + " não encontrado"));
    }

    /** DELETE /producao/{id} -> remove um registro; 204 ou 404 */
    @DeleteMapping("/{id}")
    public ResponseEntity<Object> deletar(@PathVariable Long id) {
        return service.deletar(id)
                ? ResponseEntity.noContent().build()
                : naoEncontrado("Registro de produção com id " + id + " não encontrado");
    }

    private ResponseEntity<Object> naoEncontrado(String mensagem) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", mensagem));
    }
}