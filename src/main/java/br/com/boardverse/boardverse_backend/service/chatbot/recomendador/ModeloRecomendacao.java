package br.com.boardverse.boardverse_backend.service.chatbot.recomendador;

import java.util.HashMap;
import java.util.Map;

import tools.jackson.databind.json.JsonMapper;

public class ModeloRecomendacao {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private final Map<Integer, double[]> fatoresClientes;
    private final Map<Integer, double[]> fatoresJogos;
    private final Map<Integer, Double> viesJogos;
    private final Map<Integer, Double> popularidade;

    public ModeloRecomendacao(Map<Integer, double[]> fatoresClientes, Map<Integer, double[]> fatoresJogos,
            Map<Integer, Double> viesJogos, Map<Integer, Double> popularidade) {
        this.fatoresClientes = fatoresClientes;
        this.fatoresJogos = fatoresJogos;
        this.viesJogos = viesJogos;
        this.popularidade = popularidade;
    }

    public static ModeloRecomendacao vazio() {
        return new ModeloRecomendacao(new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>());
    }

    public Double score(Integer clienteId, Integer jogoId) {
        double[] p = fatoresClientes.get(clienteId);
        double[] q = fatoresJogos.get(jogoId);
        if (p == null || q == null) {
            return null;
        }
        double s = viesJogos.getOrDefault(jogoId, 0.0);
        for (int f = 0; f < p.length; f++) {
            s += p[f] * q[f];
        }
        return s;
    }

    public Double popularidade(Integer jogoId) {
        return popularidade.getOrDefault(jogoId, 0.0);
    }

    public String paraJson() {
        return JSON.writeValueAsString(new Artefato(fatoresClientes, fatoresJogos, viesJogos, popularidade));
    }

    public static ModeloRecomendacao deJson(String json) {
        Artefato a = JSON.readValue(json, Artefato.class);
        return new ModeloRecomendacao(new HashMap<>(a.fatoresClientes()), new HashMap<>(a.fatoresJogos()),
                new HashMap<>(a.viesJogos()), new HashMap<>(a.popularidade()));
    }

    public record Artefato(Map<Integer, double[]> fatoresClientes, Map<Integer, double[]> fatoresJogos,
            Map<Integer, Double> viesJogos, Map<Integer, Double> popularidade) {
    }
}
