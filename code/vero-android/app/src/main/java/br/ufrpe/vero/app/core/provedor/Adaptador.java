package br.ufrpe.vero.app.core.provedor;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONObject;

import br.ufrpe.vero.app.core.Veredito;

/**
 * Traduz um pedido do app para o protocolo de um provedor e lê a resposta de volta. É lógica
 * pura (sem rede), para ser testada na JVM; quem faz o HTTP é o ClienteModelo.
 */
public interface Adaptador {

    /** Um pedido HTTP pronto: método, endereço, cabeçalhos e corpo (null em GET). */
    final class Pedido {
        public final String metodo;
        public final String url;
        public final Map<String, String> cabecalhos = new LinkedHashMap<>();
        public final JSONObject corpo;

        public Pedido(String metodo, String url, JSONObject corpo) {
            this.metodo = metodo;
            this.url = url;
            this.corpo = corpo;
        }

        public Pedido com(String nome, String valor) {
            cabecalhos.put(nome, valor);
            return this;
        }
    }

    /** O texto da resposta e as fontes da busca, quando houve busca. */
    final class Resposta {
        public final String texto;
        public final List<Veredito.Fonte> fontes;

        public Resposta(String texto, List<Veredito.Fonte> fontes) {
            this.texto = texto;
            this.fontes = fontes;
        }
    }

    Pedido gerar(Provedor p, String modelo, String sistema, List<Mensagem> conversa,
                 boolean comBusca) throws Exception;

    Resposta ler(JSONObject resposta);

    Pedido listarModelos(Provedor p);

    List<String> lerModelos(JSONObject resposta);

    static Adaptador para(Provedor.Protocolo protocolo) {
        switch (protocolo) {
            case GEMINI: return new AdaptadorGemini();
            case ANTHROPIC: return new AdaptadorAnthropic();
            default: return new AdaptadorOpenAi();
        }
    }
}
