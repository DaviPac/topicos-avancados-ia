package br.ufrpe.vero.app.core.provedor;

import org.json.JSONException;
import org.json.JSONObject;

/** Uma fala da conversa: do usuário ou do Vero. */
public final class Mensagem {

    public enum Papel { USUARIO, VERO }

    public final Papel papel;
    public final String texto;

    public Mensagem(Papel papel, String texto) {
        this.papel = papel;
        this.texto = texto;
    }

    public static Mensagem usuario(String t) {
        return new Mensagem(Papel.USUARIO, t);
    }

    public static Mensagem vero(String t) {
        return new Mensagem(Papel.VERO, t);
    }

    public JSONObject paraJson() throws JSONException {
        return new JSONObject().put("papel", papel.name()).put("texto", texto);
    }

    public static Mensagem deJson(JSONObject o) {
        return new Mensagem(Papel.valueOf(o.optString("papel", "USUARIO")), o.optString("texto"));
    }
}
