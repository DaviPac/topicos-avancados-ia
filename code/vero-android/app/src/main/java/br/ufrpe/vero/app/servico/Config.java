package br.ufrpe.vero.app.servico;

import android.content.Context;
import android.content.SharedPreferences;

import br.ufrpe.vero.app.BuildConfig;
import br.ufrpe.vero.app.core.Modo;

/** As escolhas do usuário, guardadas no aparelho. */
public final class Config implements ClienteGemini.Ajustes {

    private final SharedPreferences p;

    public Config(Context c) {
        p = c.getSharedPreferences("vero", Context.MODE_PRIVATE);
    }

    @Override
    public String chave() {
        String k = p.getString("chave", "");
        return k.isEmpty() ? BuildConfig.GEMINI_KEY_PADRAO : k;
    }

    public void setChave(String k) {
        p.edit().putString("chave", k.trim()).apply();
    }

    /** Modelo da checagem: o mesmo do tec. */
    @Override
    public String modelo() {
        return p.getString("modelo", "gemini-4-hydrogen");
    }

    public void setModelo(String m) {
        p.edit().putString("modelo", m.trim()).apply();
    }

    /** Modelo pequeno da triagem do modo automático. */
    @Override
    public String modeloTriagem() {
        return p.getString("modeloTriagem", "gemini-3.5-flash-lite");
    }

    public void setModeloTriagem(String m) {
        p.edit().putString("modeloTriagem", m.trim()).apply();
    }

    public boolean triagemPorModelo() {
        return p.getBoolean("triagemPorModelo", true);
    }

    public void setTriagemPorModelo(boolean b) {
        p.edit().putBoolean("triagemPorModelo", b).apply();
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
