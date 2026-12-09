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

    /** Textos com poucas palavras (menus, lixo) parecem demais entre si para reaproveitar. */
    static final int MINIMO_DE_PALAVRAS = 8;

    public synchronized Veredito procurar(String texto) {
        Set<String> p = DetectorDeMudanca.palavras(texto);
        if (p.size() < MINIMO_DE_PALAVRAS) return null;
        for (Map.Entry<Set<String>, Veredito> e : itens.entrySet()) {
            if (DetectorDeMudanca.semelhanca(e.getKey(), p) >= limiar) return e.getValue();
        }
        return null;
    }

    public synchronized void guardar(String texto, Veredito v) {
        if (v.rotulo == Veredito.Rotulo.ERRO) return;
        if (DetectorDeMudanca.palavras(texto).size() < MINIMO_DE_PALAVRAS) return;
        itens.put(DetectorDeMudanca.palavras(texto), v);
        while (itens.size() > capacidade) {
            itens.remove(itens.keySet().iterator().next());
        }
    }
}
