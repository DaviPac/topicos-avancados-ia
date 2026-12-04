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
