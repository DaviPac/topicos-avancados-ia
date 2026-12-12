package br.ufrpe.vero.app.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Handler;
import android.os.Looper;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.util.Locale;

import br.ufrpe.vero.app.servico.BaixadorDoLaya;
import br.ufrpe.vero.app.servico.LayaLocal;

/**
 * O cartão do modelo local na aba Modelos: o que o Laya faz, se está baixado, e os botões de
 * baixar (com progresso) e remover. Baixa ~680 MB do Hugging Face, só quando o usuário pede.
 */
final class CartaoDoLaya {

    private static final Handler principal = new Handler(Looper.getMainLooper());

    private CartaoDoLaya() {
    }

    static LinearLayout criar(Activity a, Runnable aoMudar) {
        LinearLayout c = Componentes.cartao(a);
        c.addView(Componentes.titulo(a, "Laya · modelo local", 18));
        c.addView(Componentes.legenda(a, "Roda no celular, sem rede: faz a triagem do automático "
                + "e a limpeza do texto do OCR. Classificador multilíngue (convaiinnovations/laya, "
                + "Apache-2.0), pelo LiteRT."));
        TextView estado = Componentes.texto(a, "");
        estado.setPadding(0, Componentes.dp(a, 10), 0, Componentes.dp(a, 6));
        c.addView(estado);
        ProgressBar barra = new ProgressBar(a, null, android.R.attr.progressBarStyleHorizontal);
        barra.setMax(1000);
        c.addView(barra);
        LinearLayout botoes = new LinearLayout(a);
        c.addView(botoes, Componentes.margens(a, 0, 8, 0, 0));
        desenhar(a, estado, barra, botoes, aoMudar);
        return c;
    }

    private static void desenhar(Activity a, TextView estado, ProgressBar barra,
                                 LinearLayout botoes, Runnable aoMudar) {
        botoes.removeAllViews();
        boolean instalado = LayaLocal.instalado(a);
        barra.setVisibility(BaixadorDoLaya.baixando() ? android.view.View.VISIBLE : android.view.View.GONE);
        if (BaixadorDoLaya.baixando()) {
            estado.setText("baixando…");
        } else if (instalado) {
            estado.setText("✓ baixado · acelerador: " + LayaLocal.acelerador());
            estado.setTextColor(Tema.VERDE);
            botoes.addView(Componentes.pilula(a, "Remover", v -> {
                LayaLocal.remover(a);
                desenhar(a, estado, barra, botoes, aoMudar);
                aoMudar.run();
            }));
        } else {
            estado.setText(String.format(Locale.ROOT, "não baixado · %.0f MB",
                    BaixadorDoLaya.total() / 1e6));
            estado.setTextColor(Tema.TEXTO_FRACO);
            botoes.addView(Componentes.pilula(a, "Baixar", v -> confirmar(a, estado, barra, botoes, aoMudar)));
        }
    }

    private static void confirmar(Activity a, TextView estado, ProgressBar barra,
                                  LinearLayout botoes, Runnable aoMudar) {
        new AlertDialog.Builder(a)
                .setTitle("Baixar o Laya?")
                .setMessage(String.format(Locale.ROOT, "São %.0f MB do Hugging Face "
                        + "(litert-community/Laya-Multilingual-LiteRT). Prefira o Wi-Fi.",
                        BaixadorDoLaya.total() / 1e6))
                .setPositiveButton("Baixar", (d, i) -> baixar(a, estado, barra, botoes, aoMudar))
                .setNegativeButton("Agora não", null)
                .show();
    }

    private static void baixar(Activity a, TextView estado, ProgressBar barra,
                               LinearLayout botoes, Runnable aoMudar) {
        barra.setVisibility(android.view.View.VISIBLE);
        botoes.removeAllViews();
        new Thread(() -> {
            String erro = null;
            try {
                BaixadorDoLaya.baixar(a, (feito, total, arquivo) -> principal.post(() -> {
                    barra.setProgress((int) (1000 * feito / Math.max(1, total)));
                    estado.setText(String.format(Locale.ROOT, "baixando %s · %.0f de %.0f MB",
                            arquivo, feito / 1e6, total / 1e6));
                }));
            } catch (Exception e) {
                erro = e.getMessage();
            }
            String fim = erro;
            principal.post(() -> {
                desenhar(a, estado, barra, botoes, aoMudar);
                if (fim != null) {
                    estado.setText("não deu: " + fim);
                    estado.setTextColor(Tema.VERMELHO);
                }
                aoMudar.run();
            });
        }, "vero-baixa-laya").start();
    }
}
