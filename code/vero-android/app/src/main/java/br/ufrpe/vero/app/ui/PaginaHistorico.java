package br.ufrpe.vero.app.ui;

import android.app.Activity;
import android.content.Intent;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import br.ufrpe.vero.app.core.Veredito;
import br.ufrpe.vero.app.servico.Historico;

/** Histórico: um cartão por checagem, com a cor do rótulo. Tocar abre o detalhe. */
final class PaginaHistorico implements MainActivity.Pagina {

    private final MainActivity a;
    private LinearLayout lista;

    PaginaHistorico(MainActivity a) {
        this.a = a;
    }

    @Override
    public View criar() {
        LinearLayout tela = Componentes.coluna(a);
        tela.addView(Componentes.titulo(a, "O que o Vero já viu", 26));
        lista = Componentes.coluna(a);
        tela.addView(lista);
        return tela;
    }

    @Override
    public void atualizar() {
        lista.removeAllViews();
        Historico h = new Historico(a);
        List<Veredito> itens = h.todos();
        if (itens.isEmpty()) {
            lista.addView(Componentes.legenda(a, "Nada ainda. Toque no Vero do notch com um post "
                    + "na tela, ou compartilhe um post com ele."));
            return;
        }
        for (int i = 0; i < itens.size(); i++) {
            lista.addView(cartaoDoVeredito(a, itens.get(i), i), Componentes.margens(a, 0, 10, 0, 0));
        }
        lista.addView(Componentes.botao(a, "Limpar histórico", v -> {
            h.limpar();
            atualizar();
        }), Componentes.margens(a, 0, 20, 0, 0));
    }

    static View cartaoDoVeredito(Activity a, Veredito v, int indice) {
        LinearLayout c = Componentes.cartao(a);
        LinearLayout topo = new LinearLayout(a);
        topo.setGravity(Gravity.CENTER_VERTICAL);
        TextView rotulo = Componentes.titulo(a, v.rotulo.texto, 15);
        rotulo.setTextColor(Tema.FUNDO);
        rotulo.setPadding(Componentes.dp(a, 10), Componentes.dp(a, 3), Componentes.dp(a, 10),
                Componentes.dp(a, 3));
        rotulo.setBackground(Tema.fundo(Tema.corDoRotulo(v.rotulo), Componentes.dp(a, 10)));
        topo.addView(rotulo);
        TextView quando = Componentes.legenda(a, "  " + new SimpleDateFormat("dd/MM HH:mm",
                Locale.getDefault()).format(new Date(v.quando)) + " · " + v.origem);
        topo.addView(quando);
        c.addView(topo);
        String texto = v.textoLido == null ? "" : v.textoLido.replaceAll("\\s+", " ").trim();
        TextView corpo = Componentes.texto(a, texto.length() > 140 ? texto.substring(0, 140) + "…" : texto);
        corpo.setPadding(0, Componentes.dp(a, 8), 0, 0);
        c.addView(corpo);
        c.addView(Componentes.legenda(a, v.fontes.isEmpty() ? "sem fonte da busca"
                : v.fontes.size() + " fonte(s) · " + v.fontes.get(0).titulo));
        c.setOnClickListener(x -> a.startActivity(new Intent(a, ResultadoActivity.class)
                .putExtra(ResultadoActivity.EXTRA_INDICE, indice)));
        return c;
    }
}
