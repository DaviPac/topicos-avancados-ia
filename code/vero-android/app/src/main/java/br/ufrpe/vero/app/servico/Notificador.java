package br.ufrpe.vero.app.servico;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import br.ufrpe.vero.app.core.Veredito;
import br.ufrpe.vero.app.ui.ResultadoActivity;
import br.ufrpe.vero.app.ui.MainActivity;

/** As notificações: a fixa do serviço e a de cada veredito. */
public final class Notificador {

    public static final int ID_SERVICO = 1;
    private static final int ID_VEREDITO = 2;
    private static final String CANAL_SERVICO = "servico";
    private static final String CANAL_VEREDITO = "veredito";

    private final Context c;
    private final NotificationManager nm;

    public Notificador(Context c) {
        this.c = c;
        this.nm = c.getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel(CANAL_SERVICO, "Vero ligado",
                NotificationManager.IMPORTANCE_LOW));
        nm.createNotificationChannel(new NotificationChannel(CANAL_VEREDITO, "Vereditos",
                NotificationManager.IMPORTANCE_DEFAULT));
    }

    public Notification doServico(String modo) {
        PendingIntent abrir = PendingIntent.getActivity(c, 0,
                new Intent(c, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
        PendingIntent checar = PendingIntent.getService(c, 1,
                new Intent(c, VeroServico.class).setAction(VeroServico.ACAO_CHECAR),
                PendingIntent.FLAG_IMMUTABLE);
        PendingIntent parar = PendingIntent.getService(c, 2,
                new Intent(c, VeroServico.class).setAction(VeroServico.ACAO_PARAR),
                PendingIntent.FLAG_IMMUTABLE);
        return new Notification.Builder(c, CANAL_SERVICO)
                .setSmallIcon(android.R.drawable.ic_menu_search)
                .setContentTitle("Vero ligado")
                .setContentText("modo: " + modo)
                .setContentIntent(abrir)
                .setOngoing(true)
                .addAction(new Notification.Action.Builder(null, "Checar agora", checar).build())
                .addAction(new Notification.Action.Builder(null, "Parar", parar).build())
                .build();
    }

    public void doVeredito(Veredito v) {
        PendingIntent abrir = PendingIntent.getActivity(c, 3,
                new Intent(c, ResultadoActivity.class).putExtra(ResultadoActivity.EXTRA_INDICE, 0),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        String resumo = v.rotulo == Veredito.Rotulo.ERRO ? v.respostaDoModelo
                : v.fontes.isEmpty() ? "sem fonte da busca"
                : v.fontes.size() + " fonte(s): " + v.fontes.get(0).titulo;
        nm.notify(ID_VEREDITO, new Notification.Builder(c, CANAL_VEREDITO)
                .setSmallIcon(android.R.drawable.ic_menu_search)
                .setContentTitle("Lupa: " + v.rotulo.texto)
                .setContentText(resumo)
                .setContentIntent(abrir)
                .setAutoCancel(true)
                .build());
    }
}
