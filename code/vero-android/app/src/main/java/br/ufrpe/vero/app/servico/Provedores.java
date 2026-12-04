package br.ufrpe.vero.app.servico;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;

import br.ufrpe.vero.app.BuildConfig;
import br.ufrpe.vero.app.core.provedor.Predefinicoes;
import br.ufrpe.vero.app.core.provedor.Provedor;

/**
 * Os provedores configurados no aparelho e qual deles está ativo. O Gemini do tec vem
 * pronto na primeira abertura (com a chave do segredos.env, se o APK foi compilado com ela).
 */
public final class Provedores {

    private final SharedPreferences p;

    public Provedores(Context c) {
        p = c.getSharedPreferences("vero_provedores", Context.MODE_PRIVATE);
        if (!p.contains("lista")) {
            salvarTodos(List.of(Predefinicoes.gemini(BuildConfig.GEMINI_KEY_PADRAO)));
            p.edit().putString("ativo", Predefinicoes.GEMINI).apply();
        }
    }

    public synchronized List<Provedor> todos() {
        List<Provedor> l = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(p.getString("lista", "[]"));
            for (int i = 0; i < a.length(); i++) l.add(Provedor.deJson(a.getJSONObject(i)));
        } catch (Exception ignorado) {
            // lista corrompida: devolve o que leu
        }
        if (l.isEmpty()) l.add(Predefinicoes.gemini(BuildConfig.GEMINI_KEY_PADRAO));
        return l;
    }

    public Provedor ativo() {
        String id = p.getString("ativo", Predefinicoes.GEMINI);
        List<Provedor> l = todos();
        for (Provedor x : l) {
            if (x.id.equals(id)) return x;
        }
        return l.get(0);
    }

    public Provedor porId(String id) {
        for (Provedor x : todos()) {
            if (x.id.equals(id)) return x;
        }
        return null;
    }

    public void ativar(String id) {
        p.edit().putString("ativo", id).apply();
    }

    /** Cria ou substitui (pelo id). */
    public synchronized void salvar(Provedor novo) {
        List<Provedor> l = todos();
        boolean trocou = false;
        for (int i = 0; i < l.size(); i++) {
            if (l.get(i).id.equals(novo.id)) {
                l.set(i, novo);
                trocou = true;
            }
        }
        if (!trocou) l.add(novo);
        salvarTodos(l);
    }

    public synchronized void remover(String id) {
        if (Predefinicoes.GEMINI.equals(id)) return;
        List<Provedor> l = todos();
        l.removeIf(x -> x.id.equals(id));
        salvarTodos(l);
        if (id.equals(p.getString("ativo", ""))) ativar(Predefinicoes.GEMINI);
    }

    /** Volta o Gemini para os modelos do tec, mantendo a chave. */
    public void restaurarGemini() {
        Provedor atual = porId(Predefinicoes.GEMINI);
        String chave = atual == null || atual.chave.isEmpty() ? BuildConfig.GEMINI_KEY_PADRAO
                : atual.chave;
        salvar(Predefinicoes.gemini(chave));
    }

    private void salvarTodos(List<Provedor> l) {
        JSONArray a = new JSONArray();
        try {
            for (Provedor x : l) a.put(x.paraJson());
        } catch (Exception ignorado) {
            return;
        }
        p.edit().putString("lista", a.toString()).apply();
    }
}
