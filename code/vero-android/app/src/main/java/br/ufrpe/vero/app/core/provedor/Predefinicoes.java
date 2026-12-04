package br.ufrpe.vero.app.core.provedor;

import java.util.ArrayList;
import java.util.List;

/**
 * Os provedores que o app já conhece. Só o Gemini vem com modelos escolhidos (os do tec);
 * nos outros o usuário toca em "buscar modelos" e escolhe da lista que o próprio endpoint
 * devolve, em vez de o app adivinhar nomes de modelo que mudam com o tempo.
 */
public final class Predefinicoes {

    public static final String GEMINI = "gemini";

    private Predefinicoes() {
    }

    public static Provedor gemini(String chave) {
        return new Provedor(GEMINI, "Gemini", Provedor.Protocolo.GEMINI,
                "https://generativelanguage.googleapis.com/v1", chave,
                "gemini-4-hydrogen", "gemini-3.5-flash-lite", "gemini-4-hydrogen", true);
    }

    /** Modelos de rota para "adicionar provedor": endereço e protocolo, sem chave nem modelo. */
    public static List<Provedor> modelos() {
        List<Provedor> l = new ArrayList<>();
        l.add(vazio("deepseek", "DeepSeek", Provedor.Protocolo.OPENAI, "https://api.deepseek.com"));
        l.add(vazio("openai", "OpenAI", Provedor.Protocolo.OPENAI, "https://api.openai.com/v1"));
        l.add(vazio("anthropic", "Anthropic (Claude)", Provedor.Protocolo.ANTHROPIC,
                "https://api.anthropic.com"));
        l.add(vazio("openrouter", "OpenRouter", Provedor.Protocolo.OPENAI,
                "https://openrouter.ai/api/v1"));
        l.add(vazio("ollama", "Ollama na rede local", Provedor.Protocolo.OPENAI,
                "http://192.168.0.10:11434/v1"));
        l.add(vazio("outro", "Outro (compatível com OpenAI)", Provedor.Protocolo.OPENAI, ""));
        return l;
    }

    private static Provedor vazio(String id, String nome, Provedor.Protocolo p, String url) {
        return new Provedor(id, nome, p, url, "", "", "", "", true);
    }
}
