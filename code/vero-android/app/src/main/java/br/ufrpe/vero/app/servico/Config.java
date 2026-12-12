package br.ufrpe.vero.app.servico;

import android.content.Context;
import android.content.SharedPreferences;

import br.ufrpe.vero.app.core.Modo;

/** As escolhas do usuário, guardadas no aparelho. */
public final class Config {

    private final SharedPreferences p;

    public Config(Context c) {
        p = c.getSharedPreferences("vero", Context.MODE_PRIVATE);
    }

    /** Quem faz a triagem do modo automático. */
    public enum Triagem {
        LAYA("Laya no celular", "sem rede, ~50 ms; precisa baixar o modelo (680 MB)"),
        NUVEM("Modelo pequeno na nuvem", "o modelo de triagem do provedor ativo, ~1 s"),
        REGRAS("Só regras", "palavras como \"urgente\" e \"compartilhe\"; sem modelo");

        public final String titulo;
        public final String descricao;

        Triagem(String titulo, String descricao) {
            this.titulo = titulo;
            this.descricao = descricao;
        }
    }

    public Triagem triagem() {
        String padrao = p.getBoolean("triagemPorModelo", true) ? "NUVEM" : "REGRAS";
        try {
            return Triagem.valueOf(p.getString("triagem", padrao));
        } catch (IllegalArgumentException e) {
            return Triagem.NUVEM;
        }
    }

    public void setTriagem(Triagem t) {
        p.edit().putString("triagem", t.name()).apply();
    }

    /** Limpeza básica do OCR (confiança do Tesseract e regras), ligada por padrão. */
    public boolean limpezaBasica() {
        return p.getBoolean("limpezaBasica", true);
    }

    public void setLimpezaBasica(boolean b) {
        p.edit().putBoolean("limpezaBasica", b).apply();
    }

    /** Limpeza linha a linha pelo Laya, antes de mandar à API. Desligada por padrão. */
    public boolean limpezaPorLaya() {
        return p.getBoolean("limpezaPorLaya", false);
    }

    public void setLimpezaPorLaya(boolean b) {
        p.edit().putBoolean("limpezaPorLaya", b).apply();
    }

    public Modo modo() {
        return Modo.deNome(p.getString("modo", Modo.MANUAL.name()));
    }

    public void setModo(Modo m) {
        p.edit().putString("modo", m.name()).apply();
    }

    public int intervaloSegundos() {
        return Math.max(3, p.getInt("intervalo", 5));
    }

    public void setIntervaloSegundos(int s) {
        p.edit().putInt("intervalo", Math.max(3, s)).apply();
    }

    /** "por", como no tec, ou "por+eng", que lê melhor posts em inglês. */
    public String idiomasOcr() {
        return p.getString("idiomas", "por");
    }

    public void setIdiomasOcr(String s) {
        p.edit().putString("idiomas", s).apply();
    }
}
