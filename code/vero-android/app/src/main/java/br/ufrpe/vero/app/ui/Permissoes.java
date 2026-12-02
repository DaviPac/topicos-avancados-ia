package br.ufrpe.vero.app.ui;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.widget.LinearLayout;

import br.ufrpe.vero.app.captura.VeroAcessibilidade;
import br.ufrpe.vero.app.servico.LupaFlutuante;

/** O painel que mostra o que falta autorizar, com um botão para cada coisa. */
final class Permissoes {

    static final int PEDIDO_NOTIFICACAO = 10;

    private Permissoes() {
    }

    static void montar(Activity a, LinearLayout painel) {
        painel.removeAllViews();
        painel.addView(Componentes.titulo(a, "Autorizações"));
        boolean lupa = LupaFlutuante.permitido(a);
        painel.addView(Componentes.botao(a, marca(lupa) + "Mostrar a lupa sobre outros apps",
                v -> a.startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + a.getPackageName())))));
        boolean acess = VeroAcessibilidade.instancia() != null;
        painel.addView(Componentes.botao(a, marca(acess)
                        + "Acessibilidade do Vero (ler a tela e tirar prints)",
                v -> a.startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))));
        if (Build.VERSION.SDK_INT >= 33) {
            boolean notif = a.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED;
            painel.addView(Componentes.botao(a, marca(notif) + "Notificações dos vereditos",
                    v -> a.requestPermissions(new String[]{
                            Manifest.permission.POST_NOTIFICATIONS}, PEDIDO_NOTIFICACAO)));
        }
        painel.addView(Componentes.botao(a,
                "Autorizar gravação de tela (sem acessibilidade, para intervalo e manual)",
                v -> a.startActivity(new Intent(a, PermissaoProjecaoActivity.class))));
        painel.addView(Componentes.texto(a, "Com a acessibilidade ligada, o Vero tira os "
                + "prints por ela e não precisa da gravação de tela. A gravação de tela é "
                + "pedida pelo Android de novo a cada vez que o serviço começa."));
    }

    private static String marca(boolean ok) {
        return ok ? "✓ " : "✗ ";
    }
}
