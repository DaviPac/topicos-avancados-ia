package br.ufrpe.vero.app.servico;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.json.JSONObject;

import br.ufrpe.vero.app.core.LeitorDeVeredito;
import br.ufrpe.vero.app.core.Prompts;
import br.ufrpe.vero.app.core.Veredito;
import br.ufrpe.vero.app.core.provedor.Adaptador;
import br.ufrpe.vero.app.core.provedor.Mensagem;
import br.ufrpe.vero.app.core.provedor.Provedor;

/**
 * Fala com qualquer provedor configurado, pelo adaptador do protocolo dele. Bloqueia: chame
 * fora da thread da interface.
 */
public final class ClienteModelo {

    private ClienteModelo() {
    }

    public static Veredito checar(Provedor p, String texto, String origem) {
        long inicio = System.currentTimeMillis();
        try {
            boolean busca = p.buscaNaWeb;
            Veredito v = uma(p, busca ? Prompts.checagem(texto) : Prompts.checagemSemBusca(texto),
                    busca, texto, origem, inicio);
            if (Prompts.deveInsistir(v, busca)) {
                v = uma(p, Prompts.checagemInsistindo(texto), true, texto, origem, inicio);
                v.tentativas = 2;
            }
            v.buscaLigada = busca;
            return v;
        } catch (Exception e) {
            return Veredito.erro(String.valueOf(e.getMessage()), texto, origem);
        }
    }

    private static Veredito uma(Provedor p, String prompt, boolean busca, String texto,
                                String origem, long inicio) throws Exception {
        Adaptador.Resposta r = gerar(p, p.modeloChecagem, null,
                Collections.singletonList(Mensagem.usuario(prompt)), busca, 90_000);
        return new Veredito(LeitorDeVeredito.rotulo(r.texto), r.texto, r.fontes, texto,
                origem, inicio, System.currentTimeMillis() - inicio);
    }

    public static boolean triagem(Provedor p, String texto) throws Exception {
        Adaptador.Resposta r = gerar(p, p.triagemOuChecagem(), null,
                Collections.singletonList(Mensagem.usuario(Prompts.triagem(texto))), false, 15_000);
        return Prompts.triagemDisseSim(r.texto);
    }

    public static Adaptador.Resposta conversar(Provedor p, String sistema, List<Mensagem> conversa)
            throws Exception {
        return gerar(p, p.conversaOuChecagem(), sistema, conversa, p.buscaNaWeb, 90_000);
    }

    public static List<String> listarModelos(Provedor p) throws Exception {
        Adaptador a = Adaptador.para(p.protocolo);
        return a.lerModelos(executar(a.listarModelos(p), 15_000));
    }

    private static Adaptador.Resposta gerar(Provedor p, String modelo, String sistema,
                                            List<Mensagem> conversa, boolean busca, int timeout)
            throws Exception {
        if (modelo.isEmpty()) throw new IllegalStateException("escolha um modelo para " + p.nome);
        Adaptador a = Adaptador.para(p.protocolo);
        return a.ler(executar(a.gerar(p, modelo, sistema, conversa, busca), timeout));
    }

    static JSONObject executar(Adaptador.Pedido pedido, int timeoutMs) throws Exception {
        HttpURLConnection con = (HttpURLConnection) new URL(pedido.url).openConnection();
        con.setRequestMethod(pedido.metodo);
        con.setConnectTimeout(15_000);
        con.setReadTimeout(timeoutMs);
        for (Map.Entry<String, String> c : pedido.cabecalhos.entrySet()) {
            con.setRequestProperty(c.getKey(), c.getValue());
        }
        if (pedido.corpo != null) {
            con.setDoOutput(true);
            con.setRequestProperty("Content-Type", "application/json");
            try (OutputStream out = con.getOutputStream()) {
                out.write(pedido.corpo.toString().getBytes(StandardCharsets.UTF_8));
            }
        }
        int status = con.getResponseCode();
        String texto = ler(status < 400 ? con.getInputStream() : con.getErrorStream());
        if (status >= 400) throw new IllegalStateException("HTTP " + status + ": " + erro(texto));
        return new JSONObject(texto);
    }

    private static String erro(String corpo) {
        try {
            Object e = new JSONObject(corpo).opt("error");
            if (e instanceof JSONObject) return ((JSONObject) e).optString("message", corpo);
            return e != null ? e.toString() : corpo;
        } catch (Exception ignorado) {
            return corpo.length() > 200 ? corpo.substring(0, 200) : corpo;
        }
    }

    private static String ler(InputStream in) throws Exception {
        if (in == null) return "{}";
        try (InputStream i = in) {
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = i.read(buf)) > 0) b.write(buf, 0, n);
            return b.toString("UTF-8");
        }
    }
}
