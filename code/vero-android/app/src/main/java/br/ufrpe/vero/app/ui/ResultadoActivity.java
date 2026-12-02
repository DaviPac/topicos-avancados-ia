package br.ufrpe.vero.app.ui;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import br.ufrpe.vero.app.core.Veredito;
import br.ufrpe.vero.app.servico.Historico;
import br.ufrpe.vero.app.servico.LupaFlutuante;

/** O que a lupa mostra ao ser aberta: o rótulo, as fontes da busca e o texto lido. */
public final class ResultadoActivity extends Activity {

    public static final String EXTRA_INDICE = "indice";

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Veredito v = new Historico(this).item(getIntent().getIntExtra(EXTRA_INDICE, 0));
        LinearLayout tela = Componentes.coluna(this);
        if (v == null) {
            tela.addView(Componentes.titulo(this, "Nenhuma checagem ainda"));
        } else {
            TextView rotulo = Componentes.titulo(this, "Veredito: " + v.rotulo.texto);
            rotulo.setTextColor(LupaFlutuante.corDe(v.rotulo));
            tela.addView(rotulo);
            tela.addView(Componentes.texto(this, "origem: " + v.origem + " · "
                    + (v.duracaoMs / 1000) + " s"));
            tela.addView(Componentes.titulo(this, "Fontes da busca"));
            if (v.fontes.isEmpty()) {
                tela.addView(Componentes.texto(this, "O modelo não buscou na internet nesta "
                        + "checagem: o veredito não tem fonte."));
            }
            for (Veredito.Fonte f : v.fontes) {
                tela.addView(Componentes.botao(this, f.titulo, x -> startActivity(
                        new Intent(Intent.ACTION_VIEW, Uri.parse(f.link)))));
            }
            tela.addView(Componentes.titulo(this, "Resposta do modelo"));
            tela.addView(Componentes.texto(this, v.respostaDoModelo));
            tela.addView(Componentes.titulo(this, "Texto lido"));
            tela.addView(Componentes.texto(this, v.textoLido));
        }
        tela.addView(Componentes.botao(this, "Fechar", x -> finish()));
        ScrollView rolagem = new ScrollView(this);
        rolagem.addView(tela);
        setContentView(rolagem);
    }
}
