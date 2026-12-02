package br.ufrpe.vero.app.servico;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;

import br.ufrpe.vero.app.core.Veredito;

/** As últimas checagens, guardadas no aparelho (mais recente primeiro). */
public final class Historico {

    private static final int MAXIMO = 50;
    private final SharedPreferences p;

    public Historico(Context c) {
        p = c.getSharedPreferences("vero_historico", Context.MODE_PRIVATE);
    }

    public synchronized void adicionar(Veredito v) {
        try {
            JSONArray antigo = new JSONArray(p.getString("itens", "[]"));
            JSONArray novo = new JSONArray().put(v.paraJson());
            for (int i = 0; i < antigo.length() && novo.length() < MAXIMO; i++) {
                novo.put(antigo.get(i));
            }
            p.edit().putString("itens", novo.toString()).apply();
        } catch (Exception ignorado) {
            // histórico corrompido não pode derrubar a checagem
        }
    }

    public synchronized List<Veredito> todos() {
        List<Veredito> lista = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(p.getString("itens", "[]"));
            for (int i = 0; i < a.length(); i++) lista.add(Veredito.deJson(a.getJSONObject(i)));
        } catch (Exception ignorado) {
            // devolve o que conseguiu ler
        }
        return lista;
    }

    public Veredito item(int indice) {
        List<Veredito> l = todos();
        return indice >= 0 && indice < l.size() ? l.get(indice) : null;
    }

    public synchronized void limpar() {
        p.edit().remove("itens").apply();
    }
}
