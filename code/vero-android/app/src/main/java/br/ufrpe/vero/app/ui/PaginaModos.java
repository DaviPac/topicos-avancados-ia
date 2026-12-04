package br.ufrpe.vero.app.ui;

import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import br.ufrpe.vero.app.core.Modo;
import br.ufrpe.vero.app.servico.Config;
import br.ufrpe.vero.app.servico.VeroServico;

/** Modos: um cartão por modo (toque para escolher) e os ajustes de cada um. */
final class PaginaModos implements MainActivity.Pagina {

    private final MainActivity a;
    private final Config config;
    private LinearLayout lista;
    private TextView intervalo;

    PaginaModos(MainActivity a) {
        this.a = a;
        this.config = new Config(a);
    }

    @Override
    public View criar() {
        LinearLayout tela = Componentes.coluna(a);
        tela.addView(Componentes.titulo(a, "Quando o Vero olha", 26));
        tela.addView(Componentes.legenda(a, "O toque no Vero do notch checa a tela em todos os "
                + "modos. O modo escolhe quando ele olha sozinho."));
        lista = Componentes.coluna(a);
        tela.addView(lista);
        tela.addView(Componentes.secao(a, "Ajustes"));
        LinearLayout ajustes = Componentes.cartao(a);
        LinearLayout linha = new LinearLayout(a);
        linha.setGravity(Gravity.CENTER_VERTICAL);
        linha.addView(Componentes.texto(a, "Intervalo"), new LinearLayout.LayoutParams(0, -2, 1));
        linha.addView(Componentes.pilula(a, "−", v -> mudarIntervalo(-1)));
        intervalo = Componentes.titulo(a, "", 16);
        intervalo.setPadding(a.dp(8), 0, a.dp(8), 0);
        linha.addView(intervalo);
        linha.addView(Componentes.pilula(a, "+", v -> mudarIntervalo(1)));
        ajustes.addView(linha);
        ajustes.addView(chave("Triagem por modelo pequeno", "no automático; desligado usa regras "
                + "locais, sem rede", config.triagemPorModelo(), config::setTriagemPorModelo));
        ajustes.addView(chave("OCR também em inglês", "por+eng: lê melhor posts em inglês",
                config.idiomasOcr().contains("eng"),
                b -> config.setIdiomasOcr(b ? "por+eng" : "por")));
        tela.addView(ajustes);
        return tela;
    }

    @Override
    public void atualizar() {
        intervalo.setText(config.intervaloSegundos() + " s");
        lista.removeAllViews();
        for (Modo m : Modo.values()) lista.addView(cartao(m), Componentes.margens(a, 0, 10, 0, 0));
    }

    private View cartao(Modo m) {
        boolean escolhido = config.modo() == m;
        LinearLayout c = Componentes.cartao(a);
        c.setBackground(escolhido
                ? Tema.contorno(Tema.CARTAO_ALTO, Tema.ACENTO, a.dp(22), a.dp(2))
                : Tema.fundo(Tema.CARTAO, a.dp(22)));
        TextView t = Componentes.titulo(a, (escolhido ? "● " : "○ ") + m.titulo, 17);
        if (escolhido) t.setTextColor(Tema.ACENTO);
        c.addView(t);
        c.addView(Componentes.legenda(a, m.descricao
                + (m.precisaDeAcessibilidade() ? "\nPrecisa da acessibilidade." : "")));
        c.setOnClickListener(v -> {
            config.setModo(m);
            if (VeroServico.rodando()) VeroServico.enviar(a, VeroServico.ACAO_INICIAR);
            atualizar();
        });
        return c;
    }

    private void mudarIntervalo(int passo) {
        config.setIntervaloSegundos(config.intervaloSegundos() + passo);
        atualizar();
    }

    interface AoMudar {
        void mudou(boolean b);
    }

    private View chave(String titulo, String sub, boolean ligada, AoMudar acao) {
        LinearLayout l = new LinearLayout(a);
        l.setGravity(Gravity.CENTER_VERTICAL);
        l.setPadding(0, a.dp(12), 0, 0);
        LinearLayout textos = Componentes.coluna(a);
        textos.addView(Componentes.texto(a, titulo));
        textos.addView(Componentes.legenda(a, sub));
        l.addView(textos, new LinearLayout.LayoutParams(0, -2, 1));
        Switch s = new Switch(a);
        s.setChecked(ligada);
        s.setOnCheckedChangeListener((b, v) -> acao.mudou(v));
        l.addView(s);
        return l;
    }
}
