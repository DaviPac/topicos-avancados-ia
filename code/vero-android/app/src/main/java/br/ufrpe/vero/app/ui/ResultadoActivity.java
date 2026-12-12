package br.ufrpe.vero.app.ui;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import br.ufrpe.vero.app.core.Estado;
import br.ufrpe.vero.app.core.Veredito;
import br.ufrpe.vero.app.servico.Historico;

/** O veredito aberto: o rosto com a cara do rótulo, as fontes, a resposta e o texto lido. */
public final class ResultadoActivity extends Activity {

    public static final String EXTRA_INDICE = "indice";

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Componentes.janelaEscura(this);
        int indice = getIntent().getIntExtra(EXTRA_INDICE, 0);
        Veredito v = new Historico(this).item(indice);
        LinearLayout t = Componentes.coluna(this);
        t.setPadding(dp(16), dp(16), dp(16), dp(24));
        if (v == null) {
            t.addView(Componentes.titulo(this, "Nenhuma checagem ainda", 22));
        } else {
            LinearLayout heroi = Componentes.cartao(this);
            heroi.setGravity(Gravity.CENTER_HORIZONTAL);
            heroi.setBackground(Tema.fundo(android.graphics.Color.BLACK, dp(28)));
            RostoView rosto = new RostoView(this);
            rosto.setEstado(Estado.deVeredito(v));
            heroi.addView(rosto, new LinearLayout.LayoutParams(dp(150), dp(80)));
            TextView rotulo = Componentes.titulo(this, v.rotulo.texto, 26);
            rotulo.setTextColor(Tema.corDoRotulo(v.rotulo));
            heroi.addView(rotulo);
            heroi.addView(Componentes.legenda(this, v.origem + " · " + (v.duracaoMs / 1000) + " s"));
            t.addView(heroi);
            t.addView(Componentes.botaoPrincipal(this, "Conversar sobre isso", x -> startActivity(
                    new Intent(this, ChatActivity.class).putExtra(ChatActivity.EXTRA_INDICE, indice))),
                    Componentes.margens(this, 0, 12, 0, 0));
            t.addView(Componentes.secao(this, "Fontes da busca"));
            if (v.fontes.isEmpty()) {
                t.addView(Componentes.legenda(this, v.buscaLigada
                        ? "A busca estava ligada, mas o modelo não buscou"
                        + (v.tentativas > 1 ? " nem na segunda tentativa" : "")
                        + ": o veredito não tem fonte."
                        : "A busca na internet está DESLIGADA neste provedor (aba Modelos): o modelo "
                        + "julgou só com o que sabe, e um post recente tende a sair \"não tem certeza\"."));
            } else if (v.tentativas > 1) {
                t.addView(Componentes.legenda(this, "Na primeira tentativa o modelo não buscou; "
                        + "o Vero pediu de novo, e ele buscou."));
            }
            for (Veredito.Fonte f : v.fontes) {
                TextView fonte = Componentes.botao(this, "↗  " + f.titulo, x -> startActivity(
                        new Intent(Intent.ACTION_VIEW, Uri.parse(f.link))));
                fonte.setGravity(Gravity.START);
                t.addView(fonte, Componentes.margens(this, 0, 6, 0, 0));
            }
            t.addView(Componentes.secao(this, "Resposta do modelo"));
            t.addView(bloco(v.respostaDoModelo));
            t.addView(Componentes.secao(this, "Texto enviado à checagem (já limpo)"));
            t.addView(bloco(v.textoLido));
            if (v.imagem != null && !v.imagem.isEmpty() && new java.io.File(v.imagem).isFile()) {
                t.addView(Componentes.secao(this, "O print que o Vero leu"));
                android.widget.ImageView img = new android.widget.ImageView(this);
                img.setImageBitmap(android.graphics.BitmapFactory.decodeFile(v.imagem));
                img.setAdjustViewBounds(true);
                img.setBackground(Tema.fundo(Tema.CARTAO, dp(16)));
                img.setClipToOutline(true);
                t.addView(img, Componentes.margens(this, 0, 0, 0, 0));
            }
            if (v.textoBruto != null && !v.textoBruto.isEmpty() && !v.textoBruto.equals(v.textoLido)) {
                t.addView(Componentes.secao(this, "Texto bruto do OCR (antes da limpeza)"));
                TextView bruto = Componentes.legenda(this, v.textoBruto);
                bruto.setTextIsSelectable(true);
                LinearLayout c = Componentes.cartao(this);
                c.addView(bruto);
                t.addView(c);
            }
        }
        t.addView(Componentes.botao(this, "Fechar", x -> finish()), Componentes.margens(this, 0, 20, 0, 0));
        ScrollView s = new ScrollView(this);
        s.addView(t);
        setContentView(s);
        Componentes.encaixar(s);
    }

    private LinearLayout bloco(String texto) {
        LinearLayout c = Componentes.cartao(this);
        TextView tv = Componentes.texto(this, texto);
        tv.setTextIsSelectable(true);
        c.addView(tv);
        return c;
    }

    private int dp(int v) {
        return Componentes.dp(this, v);
    }
}
