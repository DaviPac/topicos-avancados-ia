package br.ufrpe.vero.app.core;

import java.util.HashSet;
import java.util.Set;

/**
 * Diz se o texto da tela mudou o bastante para valer uma nova checagem. Horários, contadores
 * e números pequenos mudam o tempo todo (relógio, curtidas) e são ignorados; o resto é
 * comparado pelas palavras em comum (Jaccard).
 */
public final class DetectorDeMudanca {

    private final double limiarDeSemelhanca;
    private Set<String> ultimo = null;

    /** @param limiarDeSemelhanca acima disso, as duas telas contam como a mesma (ex.: 0.85). */
    public DetectorDeMudanca(double limiarDeSemelhanca) {
        this.limiarDeSemelhanca = limiarDeSemelhanca;
    }

    /** Registra o texto e devolve true se ele é diferente do último registrado. */
    public synchronized boolean mudou(String texto) {
        Set<String> atual = palavras(texto);
        boolean mudou = ultimo == null || semelhanca(ultimo, atual) < limiarDeSemelhanca;
        if (mudou) ultimo = atual;
        return mudou;
    }

    public synchronized void esquecer() {
        ultimo = null;
    }

    static Set<String> palavras(String texto) {
        String t = LeitorDeVeredito.normalizar(texto)
                .replaceAll("\\b\\d{1,2}:\\d{2}\\b", " ")
                .replaceAll("[^a-z0-9 ]", " ");
        Set<String> s = new HashSet<>();
        for (String p : t.split(" ")) {
            if (p.length() >= 3 && !p.matches("\\d{1,4}")) s.add(p);
        }
        return s;
    }

    static double semelhanca(Set<String> a, Set<String> b) {
        if (a.isEmpty() && b.isEmpty()) return 1.0;
        Set<String> inter = new HashSet<>(a);
        inter.retainAll(b);
        Set<String> uniao = new HashSet<>(a);
        uniao.addAll(b);
        return (double) inter.size() / uniao.size();
    }
}
