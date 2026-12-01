package com.cloudtech.monitoramento.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

import com.cloudtech.monitoramento.models.Maquina;
import com.cloudtech.monitoramento.models.Producao;

/**
 * Regras de negócio e armazenamento em memória dos registros de produção.
 */
@Service
public class ProducaoService {

    private final Map<Long, Producao> registros = new ConcurrentHashMap<>();
    private final AtomicLong sequencia = new AtomicLong();
    private final MaquinaService maquinaService;

    public ProducaoService(MaquinaService maquinaService) {
        this.maquinaService = maquinaService;
        // Registros iniciais (exemplo do enunciado)
        registrar(new Producao(null, 1L, 12.5, "08:30", 150));
        registrar(new Producao(null, 1L, 10.0, "13:00", 120));
    }

    public List<Producao> listar() {
        return new ArrayList<>(new TreeMap<>(registros).values());
    }

    public Optional<Producao> buscarPorId(Long id) {
        return Optional.ofNullable(registros.get(id));
    }

    public boolean maquinaExiste(Long maquinaId) {
        return maquinaService.existe(maquinaId);
    }

    public Producao registrar(Producao producao) {
        producao.setId(sequencia.incrementAndGet());
        registros.put(producao.getId(), producao);
        return producao;
    }

    public Optional<Producao> alterar(Long id, Producao dados) {
        if (!registros.containsKey(id)) {
            return Optional.empty();
        }
        dados.setId(id);
        registros.put(id, dados);
        return Optional.of(dados);
    }

    public boolean deletar(Long id) {
        return registros.remove(id) != null;
    }

    /**
     * Histórico básico de produção e consumo de uma máquina, com os totais.
     */
    public Optional<Map<String, Object>> historico(Long maquinaId) {
        Optional<Maquina> maquina = maquinaService.buscarPorId(maquinaId);
        if (maquina.isEmpty()) {
            return Optional.empty();
        }

        List<Producao> daMaquina = listar().stream()
                .filter(p -> maquinaId.equals(p.getMaquinaId()))
                .toList();

        double totalConsumo = daMaquina.stream().mapToDouble(Producao::getConsumoKw).sum();
        int totalPecas = daMaquina.stream().mapToInt(Producao::getPecasProduzidas).sum();

        Map<String, Object> resposta = new LinkedHashMap<>();
        resposta.put("maquina", maquina.get());
        resposta.put("quantidadeRegistros", daMaquina.size());
        resposta.put("totalConsumoKw", totalConsumo);
        resposta.put("totalPecasProduzidas", totalPecas);
        resposta.put("registros", daMaquina);
        return Optional.of(resposta);
    }
}