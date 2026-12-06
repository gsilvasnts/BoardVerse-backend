package br.com.boardverse.boardverse_backend.service.chatbot.recomendador;

import java.util.*;

public final class RecomendadorTreinador {

    public record Dados(List<Integer> jogos, Map<Integer, Map<Integer, Double>> pesos,
            Map<Integer, Set<Integer>> negativos, Map<Integer, Integer> ultimo) {
    }

    public record Hiperparametros(int fatores, int epocas, double taxaAprendizado, double regularizacao,
            long semente) {
    }

    public record Resultado(ModeloRecomendacao modelo, Double hitRate, Double hitRatePopularidade) {
    }

    private RecomendadorTreinador() {
    }

    public static Resultado treinar(Dados dados, Hiperparametros hp) {
        Double[] metricas = validar(dados, hp);
        return new Resultado(ajustar(dados.jogos(), dados.pesos(), dados.negativos(), hp), metricas[0], metricas[1]);
    }

    private static Double[] validar(Dados dados, Hiperparametros hp) {
        Map<Integer, Map<Integer, Double>> treino = new HashMap<>();
        Map<Integer, Integer> retidos = new HashMap<>();
        dados.pesos().forEach((cliente, itens) -> {
            Map<Integer, Double> copia = new HashMap<>(itens);
            Integer ultimo = dados.ultimo().get(cliente);
            long positivos = itens.values().stream().filter(v -> v > 0).count();
            if (ultimo != null && positivos >= 2 && copia.getOrDefault(ultimo, 0.0) > 0) {
                copia.remove(ultimo);
                retidos.put(cliente, ultimo);
            }
            treino.put(cliente, copia);
        });
        if (retidos.isEmpty()) {
            return new Double[] { null, null };
        }
        ModeloRecomendacao m = ajustar(dados.jogos(), treino, dados.negativos(), hp);
        int acertos = 0;
        int acertosPop = 0;
        for (Map.Entry<Integer, Integer> e : retidos.entrySet()) {
            Set<Integer> vistos = positivos(treino.get(e.getKey()));
            List<Integer> candidatos = dados.jogos().stream().filter(j -> !vistos.contains(j)).toList();
            if (top5(candidatos, j -> m.score(e.getKey(), j)).contains(e.getValue())) {
                acertos++;
            }
            if (top5(candidatos, m::popularidade).contains(e.getValue())) {
                acertosPop++;
            }
        }
        return new Double[] { arred((double) acertos / retidos.size()), arred((double) acertosPop / retidos.size()) };
    }

    private record Interacao(Integer cliente, Integer jogo, double peso) {
    }

    private static ModeloRecomendacao ajustar(List<Integer> jogos, Map<Integer, Map<Integer, Double>> pesos,
            Map<Integer, Set<Integer>> negativos, Hiperparametros hp) {
        Random rnd = new Random(hp.semente());
        List<Integer> jogosOrdenados = jogos.stream().sorted().toList();
        List<Interacao> interacoes = new ArrayList<>();
        Map<Integer, Set<Integer>> positivosPorCliente = new HashMap<>();
        Map<Integer, Double> popularidade = new HashMap<>();
        new TreeMap<>(pesos).forEach((cliente, itens) -> new TreeMap<>(itens).forEach((jogo, peso) -> {
            if (peso > 0) {
                interacoes.add(new Interacao(cliente, jogo, Math.min(2.0, peso)));
                positivosPorCliente.computeIfAbsent(cliente, c -> new HashSet<>()).add(jogo);
                popularidade.merge(jogo, 1.0, Double::sum);
            }
        }));

        Map<Integer, double[]> p = new HashMap<>();
        Map<Integer, double[]> q = new HashMap<>();
        Map<Integer, Double> vies = new HashMap<>();
        new TreeSet<>(positivosPorCliente.keySet()).forEach(c -> p.put(c, aleatorio(rnd, hp.fatores())));
        jogosOrdenados.forEach(j -> {
            q.put(j, aleatorio(rnd, hp.fatores()));
            vies.put(j, 0.0);
        });

        for (int epoca = 0; epoca < hp.epocas() && jogosOrdenados.size() > 1; epoca++) {
            Collections.shuffle(interacoes, rnd);
            for (Interacao it : interacoes) {
                Integer neg = amostrarNegativo(rnd, jogosOrdenados, positivosPorCliente.get(it.cliente()),
                        negativos.getOrDefault(it.cliente(), Set.of()));
                if (neg == null || !q.containsKey(it.jogo())) {
                    continue;
                }
                double[] pu = p.get(it.cliente());
                double[] qi = q.get(it.jogo());
                double[] qj = q.get(neg);
                double x = vies.get(it.jogo()) - vies.get(neg);
                for (int f = 0; f < pu.length; f++) {
                    x += pu[f] * (qi[f] - qj[f]);
                }
                double g = 1.0 / (1.0 + Math.exp(x));
                double passo = hp.taxaAprendizado() * it.peso();
                double reg = hp.regularizacao();
                vies.put(it.jogo(), vies.get(it.jogo()) + passo * (g - reg * vies.get(it.jogo())));
                vies.put(neg, vies.get(neg) + passo * (-g - reg * vies.get(neg)));
                for (int f = 0; f < pu.length; f++) {
                    double puf = pu[f];
                    double qif = qi[f];
                    double qjf = qj[f];
                    pu[f] += passo * (g * (qif - qjf) - reg * puf);
                    qi[f] += passo * (g * puf - reg * qif);
                    qj[f] += passo * (-g * puf - reg * qjf);
                }
            }
        }
        return new ModeloRecomendacao(p, q, vies, popularidade);
    }

    private static Integer amostrarNegativo(Random rnd, List<Integer> jogos, Set<Integer> positivos,
            Set<Integer> rejeitados) {
        if (!rejeitados.isEmpty() && rnd.nextDouble() < 0.5) {
            List<Integer> candidatos = rejeitados.stream().filter(j -> !positivos.contains(j)).sorted().toList();
            if (!candidatos.isEmpty()) {
                return candidatos.get(rnd.nextInt(candidatos.size()));
            }
        }
        for (int tentativa = 0; tentativa < 50 && positivos.size() < jogos.size(); tentativa++) {
            Integer j = jogos.get(rnd.nextInt(jogos.size()));
            if (!positivos.contains(j)) {
                return j;
            }
        }
        return null;
    }

    private static List<Integer> top5(List<Integer> candidatos, java.util.function.Function<Integer, Double> score) {
        return candidatos.stream()
                .sorted(Comparator.comparingDouble((Integer j) -> {
                    Double s = score.apply(j);
                    return s == null ? Double.NEGATIVE_INFINITY : s;
                }).reversed().thenComparing(Comparator.naturalOrder()))
                .limit(5).toList();
    }

    private static double[] aleatorio(Random rnd, int n) {
        double[] v = new double[n];
        for (int i = 0; i < n; i++) {
            v[i] = rnd.nextGaussian() * 0.1;
        }
        return v;
    }

    private static Set<Integer> positivos(Map<Integer, Double> itens) {
        Set<Integer> s = new HashSet<>();
        itens.forEach((j, w) -> {
            if (w > 0) {
                s.add(j);
            }
        });
        return s;
    }

    private static double arred(double v) {
        return Math.round(v * 10000.0) / 10000.0;
    }
}
