package br.ufrpe.vero.app.ui;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import br.ufrpe.vero.app.captura.VeroAcessibilidade;
import br.ufrpe.vero.app.servico.Notch;

/** O cartão "falta autorizar", que some quando está tudo certo. */
final class Permissoes {

    static final int PEDIDO_NOTIFICACAO = 10;

    private Permissoes() {
    }

    static void montar(Activity a, LinearLayout painel) {
        painel.removeAllViews();
        boolean notch = Notch.permitido(a);
        boolean acess = VeroAcessibilidade.instancia() != null;
        boolean notif = Build.VERSION.SDK_INT < 33 || a.checkSelfPermission(
                Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
        if (notch && acess && notif) return;
        painel.addView(Componentes.secao(a, "Para o Vero morar no notch"));
        LinearLayout c = Componentes.cartao(a);
        c.addView(item(a, notch, "Aparecer sobre os outros apps", "para ficar no notch",
                v -> a.startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + a.getPackageName())))));
        c.addView(item(a, acess, "Acessibilidade do Vero",
                "ler a tela e tirar prints · Apps instalados → Vero: ler a tela",
                v -> a.startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))));
        c.addView(item(a, notif, "Notificações", "avisar o veredito",
                v -> a.requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        PEDIDO_NOTIFICACAO)));
        if (!acess) {
            TextView alt = Componentes.legenda(a, "Sem acessibilidade? Toque aqui para autorizar a "
                    + "gravação de tela (o Android pede de novo a cada vez que o Vero acorda).");
            alt.setPadding(0, Componentes.dp(a, 8), 0, 0);
            alt.setOnClickListener(v -> a.startActivity(new Intent(a, PermissaoProjecaoActivity.class)));
            c.addView(alt);
        }
        painel.addView(c);
    }

    private static View item(Activity a, boolean ok, String titulo, String sub,
                             View.OnClickListener acao) {
        LinearLayout l = new LinearLayout(a);
        l.setGravity(Gravity.CENTER_VERTICAL);
        l.setPadding(0, Componentes.dp(a, 8), 0, Componentes.dp(a, 8));
        TextView marca = Componentes.titulo(a, ok ? "✓" : "○", 18);
        marca.setTextColor(ok ? Tema.VERDE : Tema.TEXTO_FRACO);
        l.addView(marca, new LinearLayout.LayoutParams(Componentes.dp(a, 32), -2));
        LinearLayout textos = Componentes.coluna(a);
        textos.addView(Componentes.texto(a, titulo));
        textos.addView(Componentes.legenda(a, sub));
        l.addView(textos, new LinearLayout.LayoutParams(0, -2, 1));
        if (!ok) {
            l.addView(Componentes.pilula(a, "Autorizar", acao));
            l.setOnClickListener(acao);
        }
        return l;
    }
}
