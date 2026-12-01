package com.cloudtech.monitoramento.controller;

import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Página inicial, status, versão e documentação da aplicação.
 */
@RestController
public class HomeController {

    private final Instant horaInicio = Instant.now();

    @Value("${app.versao:1.0.0}")
    private String versaoApp;

    /** GET / -> página inicial */
    @GetMapping("/")
    public Map<String, String> inicio() {
        Map<String, String> resposta = new LinkedHashMap<>();
        resposta.put("mensagem", "Bem-vindo ao sistema de monitoramento de máquinas da CloudTech Solutions");
        resposta.put("documentacao", "/documentacao");
        return resposta;
    }

    /** GET /status -> verifica se a aplicação está online */
    @GetMapping("/status")
    public Map<String, Object> status() {
        Map<String, Object> resposta = new LinkedHashMap<>();
        resposta.put("status", "online");
        resposta.put("mensagem", "Aplicação de monitoramento em execução");
        resposta.put("tempoAtivoSegundos", Duration.between(horaInicio, Instant.now()).toSeconds());
        return resposta;
    }

    /** GET /versao -> versão da aplicação */
    @GetMapping("/versao")
    public Map<String, String> versao() {
        Map<String, String> resposta = new LinkedHashMap<>();
        resposta.put("aplicacao", "monitoramento-maquinas");
        resposta.put("versao", versaoApp);
        return resposta;
    }

    /** GET /documentacao -> endpoints disponíveis */
    @GetMapping("/documentacao")
    public Map<String, Object> documentacao() {
        Map<String, Object> resposta = new LinkedHashMap<>();
        resposta.put("endpoints", List.of(
                "/", "/status", "/versao", "/maquinas", "/maquinas/cadastro",
                "/maquinas/{id}", "/producao", "/producao/{id}",
                "/producao/maquina/{maquinaId}", "/documentacao"));
        resposta.put("detalhes", List.of(
                rota("GET", "/", "Página inicial"),
                rota("GET", "/status", "Status da aplicação (online)"),
                rota("GET", "/versao", "Versão da aplicação"),
                rota("GET", "/maquinas", "Lista as máquinas cadastradas"),
                rota("POST", "/maquinas/cadastro", "Cadastra uma máquina (201)"),
                rota("GET", "/maquinas/{id}", "Consulta uma máquina (200 ou 404)"),
                rota("PUT", "/maquinas/{id}", "Altera uma máquina (200 ou 404)"),
                rota("DELETE", "/maquinas/{id}", "Remove uma máquina (204 ou 404)"),
                rota("GET", "/producao", "Lista os registros de produção"),
                rota("POST", "/producao", "Registra dados de produção (201, ou 404 se a máquina não existir)"),
                rota("GET", "/producao/{id}", "Consulta um registro de produção (200 ou 404)"),
                rota("PUT", "/producao/{id}", "Altera um registro de produção (200 ou 404)"),
                rota("DELETE", "/producao/{id}", "Remove um registro de produção (204 ou 404)"),
                rota("GET", "/producao/maquina/{maquinaId}", "Histórico e totais de produção e consumo de uma máquina"),
                rota("GET", "/actuator/health", "Health check usado no monitoramento da Railway")));
        return resposta;
    }

    private Map<String, String> rota(String metodo, String caminho, String descricao) {
        Map<String, String> r = new LinkedHashMap<>();
        r.put("metodo", metodo);
        r.put("rota", caminho);
        r.put("descricao", descricao);
        return r;
    }
}