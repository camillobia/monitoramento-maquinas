package com.cloudtech.monitoramento.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

import com.cloudtech.monitoramento.models.Maquina;

/**
 * Regras de negócio e armazenamento em memória das máquinas.
 */
@Service
public class MaquinaService {

    private final Map<Long, Maquina> maquinas = new ConcurrentHashMap<>();
    private final AtomicLong sequencia = new AtomicLong();

    public MaquinaService() {
        // Máquinas iniciais para facilitar os testes e a demonstração
        cadastrar(new Maquina(null, "Máquina CNC 01", "CNC", "Usinagem", "em operação"));
        cadastrar(new Maquina(null, "Prensa Hidráulica 02", "Prensa", "Estamparia", "parada"));
    }

    public List<Maquina> listar() {
        return new ArrayList<>(new TreeMap<>(maquinas).values());
    }

    public Optional<Maquina> buscarPorId(Long id) {
        return Optional.ofNullable(maquinas.get(id));
    }

    public boolean existe(Long id) {
        return id != null && maquinas.containsKey(id);
    }

    public Maquina cadastrar(Maquina maquina) {
        maquina.setId(sequencia.incrementAndGet());
        maquinas.put(maquina.getId(), maquina);
        return maquina;
    }

    public Optional<Maquina> alterar(Long id, Maquina dados) {
        if (!maquinas.containsKey(id)) {
            return Optional.empty();
        }
        dados.setId(id);
        maquinas.put(id, dados);
        return Optional.of(dados);
    }

    public boolean deletar(Long id) {
        return maquinas.remove(id) != null;
    }
}
