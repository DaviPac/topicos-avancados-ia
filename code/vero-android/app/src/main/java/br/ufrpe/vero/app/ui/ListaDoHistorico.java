package br.ufrpe.vero.app.ui;

import android.app.Activity;
import android.content.Intent;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import br.ufrpe.vero.app.core.Veredito;
import br.ufrpe.vero.app.servico.Historico;
import br.ufrpe.vero.app.servico.LupaFlutuante;

/** As últimas checagens na tela principal; tocar abre o detalhe. */
final class ListaDoHistorico {

    private ListaDoHistorico() {
    }

    static void montar(Activity a, LinearLayout painel) {
        painel.removeAllViews();
        Historico h = new Historico(a);
        List<Veredito> itens = h.todos();
        painel.addView(Componentes.titulo(a, "Últimas checagens (" + itens.size() + ")"));
        SimpleDateFormat f = new SimpleDateFormat("dd/MM HH:mm", Locale.getDefault());
        for (int i = 0; i < Math.min(20, itens.size()); i++) {
            Veredito v = itens.get(i);
            TextView t = Componentes.texto(a, f.format(new Date(v.quando)) + " · "
                    + v.rotulo.texto + " · " + v.origem + "\n" + resumo(v.textoLido));
            t.setTextIsSelectable(false);
            t.setTextColor(LupaFlutuante.corDe(v.rotulo));
            final int indice = i;
            t.setOnClickListener(x -> a.startActivity(new Intent(a, ResultadoActivity.class)
                    .putExtra(ResultadoActivity.EXTRA_INDICE, indice)));
            painel.addView(t);
        }
        if (!itens.isEmpty()) {
            painel.addView(Componentes.botao(a, "Limpar histórico", v -> {
                h.limpar();
                montar(a, painel);
            }));
        }
    }

    private static String resumo(String s) {
        String t = s == null ? "" : s.replaceAll("\\s+", " ").trim();
        return t.length() > 90 ? t.substring(0, 90) + "…" : t;
    }
}
