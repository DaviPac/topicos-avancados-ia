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
    private LinearLayout triagens;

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
        ajustes.addView(chave("OCR também em inglês", "por+eng: lê melhor posts em inglês",
                config.idiomasOcr().contains("eng"),
                b -> config.setIdiomasOcr(b ? "por+eng" : "por")));
        tela.addView(ajustes);

        tela.addView(Componentes.secao(a, "Limpeza do texto lido"));
        LinearLayout limpeza = Componentes.cartao(a);
        limpeza.addView(Componentes.legenda(a, "Antes de mandar à checagem, o Vero tira do OCR as "
                + "linhas tortas (barra de status, ícones, botões). Só tira linhas; nunca reescreve "
                + "o que o post diz."));
        limpeza.addView(chave("Limpeza básica", "a confiança do Tesseract em cada linha e regras "
                + "simples; rápida, sem modelo", config.limpezaBasica(), config::setLimpezaBasica));
        boolean temLaya = br.ufrpe.vero.app.servico.LayaLocal.instalado(a);
        limpeza.addView(chave("Limpeza pelo Laya, no celular", temLaya
                        ? "o modelo local olha cada linha e tira o que não é texto de verdade"
                        : "baixe o Laya na aba Modelos para ligar",
                config.limpezaPorLaya(), config::setLimpezaPorLaya));
        tela.addView(limpeza);

        tela.addView(Componentes.secao(a, "Triagem do automático"));
        LinearLayout triagem = Componentes.cartao(a);
        triagem.addView(Componentes.legenda(a, "Quem decide se a tela nova vale uma checagem."));
        triagens = Componentes.coluna(a);
        triagem.addView(triagens);
        tela.addView(triagem);
        return tela;
    }

    @Override
    public void atualizar() {
        intervalo.setText(config.intervaloSegundos() + " s");
        triagens.removeAllViews();
        for (Config.Triagem t : Config.Triagem.values()) {
            boolean escolhida = config.triagem() == t;
            TextView op = Componentes.texto(a, (escolhida ? "● " : "○ ") + t.titulo);
            if (escolhida) op.setTextColor(Tema.ACENTO);
            op.setPadding(0, a.dp(10), 0, 0);
            triagens.addView(op);
            TextView d = Componentes.legenda(a, t.descricao);
            d.setPadding(a.dp(22), 0, 0, 0);
            triagens.addView(d);
            View.OnClickListener escolher = v -> {
                config.setTriagem(t);
                if (VeroServico.rodando()) VeroServico.enviar(a, VeroServico.ACAO_INICIAR);
                atualizar();
            };
            op.setOnClickListener(escolher);
            d.setOnClickListener(escolher);
        }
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
