package br.ufrpe.vero.app.core;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Guarda os últimos vereditos pelas palavras do texto lido: se a mesma tela (ou quase a
 * mesma) volta, o veredito é reaproveitado em vez de gastar outra busca.
 */
public final class CacheDeVereditos {

    private final int capacidade;
    private final double limiar;
    private final LinkedHashMap<Set<String>, Veredito> itens = new LinkedHashMap<>();

    public CacheDeVereditos(int capacidade, double limiar) {
        this.capacidade = capacidade;
        this.limiar = limiar;
    }

    public synchronized Veredito procurar(String texto) {
        Set<String> p = DetectorDeMudanca.palavras(texto);
        for (Map.Entry<Set<String>, Veredito> e : itens.entrySet()) {
            if (DetectorDeMudanca.semelhanca(e.getKey(), p) >= limiar) return e.getValue();
        }
        return null;
    }

    public synchronized void guardar(String texto, Veredito v) {
        if (v.rotulo == Veredito.Rotulo.ERRO) return;
        itens.put(DetectorDeMudanca.palavras(texto), v);
        while (itens.size() > capacidade) {
            itens.remove(itens.keySet().iterator().next());
        }
    }
}
