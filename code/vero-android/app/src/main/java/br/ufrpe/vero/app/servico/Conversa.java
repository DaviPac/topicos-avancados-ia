package br.ufrpe.vero.app.servico;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import br.ufrpe.vero.app.core.Prompts;
import br.ufrpe.vero.app.core.Veredito;
import br.ufrpe.vero.app.core.provedor.Adaptador;
import br.ufrpe.vero.app.core.provedor.Mensagem;

/**
 * A conversa com o Vero, com o contexto carregado: o texto da tela e o veredito. Guarda as
 * falas no aparelho para a conversa continuar depois. Fale() bloqueia: chame fora da UI.
 */
public final class Conversa {

    private static final int MAXIMO_DE_FALAS = 40;
    private final SharedPreferences p;
    private final Provedores provedores;

    public Conversa(Context c) {
        p = c.getSharedPreferences("vero_conversa", Context.MODE_PRIVATE);
        provedores = new Provedores(c);
    }

    public synchronized List<Mensagem> falas() {
        List<Mensagem> l = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(p.getString("falas", "[]"));
            for (int i = 0; i < a.length(); i++) l.add(Mensagem.deJson(a.getJSONObject(i)));
        } catch (Exception ignorado) {
            // começa do zero
        }
        return l;
    }

    public String textoDaTela() {
        return p.getString("tela", "");
    }

    public Veredito veredito() {
        try {
            String v = p.getString("veredito", "");
            return v.isEmpty() ? null : Veredito.deJson(new JSONObject(v));
        } catch (Exception e) {
            return null;
        }
    }

    /** Troca o contexto (e limpa as falas, que eram sobre outra tela). */
    public synchronized void carregar(String tela, Veredito v) {
        String json = "";
        try {
            if (v != null) json = v.paraJson().toString();
        } catch (Exception ignorado) {
            json = "";
        }
        p.edit().putString("tela", tela == null ? "" : tela).putString("veredito", json)
                .remove("falas").apply();
    }

    public synchronized void limpar() {
        p.edit().remove("falas").apply();
    }

    /** Envia a pergunta com o contexto e devolve a resposta (já guardada nas falas). */
    public Adaptador.Resposta falar(String pergunta) throws Exception {
        List<Mensagem> falas = falas();
        falas.add(Mensagem.usuario(pergunta));
        String sistema = Prompts.sistemaDaConversa(textoDaTela(), veredito());
        Adaptador.Resposta r = ClienteModelo.conversar(provedores.ativo(), sistema, falas);
        String texto = r.texto.isEmpty() ? "(o modelo não respondeu nada)" : r.texto;
        falas.add(Mensagem.vero(texto));
        guardar(falas);
        return r;
    }

    private synchronized void guardar(List<Mensagem> falas) {
        List<Mensagem> ultimas = falas.size() > MAXIMO_DE_FALAS
                ? falas.subList(falas.size() - MAXIMO_DE_FALAS, falas.size()) : falas;
        JSONArray a = new JSONArray();
        try {
            for (Mensagem m : ultimas) a.put(m.paraJson());
        } catch (Exception ignorado) {
            return;
        }
        p.edit().putString("falas", a.toString()).apply();
    }

    public static List<String> sugestoes(Veredito v) {
        if (v == null) return Collections.singletonList("O que você consegue checar?");
        List<String> s = new ArrayList<>();
        s.add("Por que " + v.rotulo.texto + "?");
        s.add("O que o post erra ou omite?");
        s.add("Como eu respondo isso no grupo da família?");
        if (!v.fontes.isEmpty()) s.add("Resume o que as fontes dizem");
        return s;
    }
}
