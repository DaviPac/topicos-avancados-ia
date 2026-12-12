package br.ufrpe.vero.app.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

import br.ufrpe.vero.app.core.provedor.Predefinicoes;
import br.ufrpe.vero.app.core.provedor.Provedor;
import br.ufrpe.vero.app.servico.Provedores;

/**
 * Modelos: os provedores configurados (o ativo em destaque). Como no DeepSeek Harness, cada
 * um é uma rota com protocolo, endereço, chave e modelos, e dá para declarar novas.
 */
final class PaginaModelos implements MainActivity.Pagina {

    private final MainActivity a;
    private LinearLayout lista;

    PaginaModelos(MainActivity a) {
        this.a = a;
    }

    @Override
    public View criar() {
        LinearLayout tela = Componentes.coluna(a);
        tela.addView(Componentes.titulo(a, "Quem pensa pelo Vero", 26));
        tela.addView(Componentes.legenda(a, "O Gemini do tec já vem configurado. Adicione outro "
                + "provedor e toque em \"usar\" para trocar."));
        lista = Componentes.coluna(a);
        tela.addView(lista);
        tela.addView(Componentes.botaoPrincipal(a, "+ Adicionar provedor", v -> escolherModelo()),
                Componentes.margens(a, 0, 16, 0, 0));
        tela.addView(Componentes.botao(a, "Restaurar o Gemini do tec", v -> {
            new Provedores(a).restaurarGemini();
            atualizar();
        }), Componentes.margens(a, 0, 10, 0, 0));
        tela.addView(Componentes.secao(a, "No celular"));
        tela.addView(CartaoDoLaya.criar(a, () -> { }));
        return tela;
    }

    @Override
    public void atualizar() {
        lista.removeAllViews();
        Provedores ps = new Provedores(a);
        String ativo = ps.ativo().id;
        for (Provedor p : ps.todos()) {
            lista.addView(cartao(p, p.id.equals(ativo)), Componentes.margens(a, 0, 12, 0, 0));
        }
    }

    private View cartao(Provedor p, boolean ativo) {
        LinearLayout c = Componentes.cartao(a);
        if (ativo) c.setBackground(Tema.contorno(Tema.CARTAO_ALTO, Tema.ACENTO, a.dp(22), a.dp(2)));
        LinearLayout topo = new LinearLayout(a);
        topo.setGravity(Gravity.CENTER_VERTICAL);
        TextView nome = Componentes.titulo(a, p.nome, 18);
        topo.addView(nome, new LinearLayout.LayoutParams(0, -2, 1));
        if (ativo) {
            TextView em = Componentes.legenda(a, "em uso");
            em.setTextColor(Tema.ACENTO);
            topo.addView(em);
        } else {
            topo.addView(Componentes.pilula(a, "usar", v -> {
                new Provedores(a).ativar(p.id);
                atualizar();
            }));
        }
        c.addView(topo);
        c.addView(Componentes.legenda(a, p.protocolo.nome + (p.buscaNaWeb ? " · com busca na web"
                : " · sem busca na web")));
        c.addView(linha("checagem", p.modeloChecagem));
        c.addView(linha("triagem", p.triagemOuChecagem()));
        c.addView(linha("conversa", p.conversaOuChecagem()));
        if (!p.pronto()) {
            TextView aviso = Componentes.legenda(a, "Falta a chave ou o modelo: toque para configurar.");
            aviso.setTextColor(Tema.AMARELO);
            c.addView(aviso);
        }
        c.setOnClickListener(v -> abrir(p.id, null));
        return c;
    }

    private View linha(String papel, String modelo) {
        TextView t = Componentes.texto(a, papel + "  ·  " + (modelo.isEmpty() ? "—" : modelo));
        t.setTextSize(14);
        t.setPadding(0, a.dp(4), 0, 0);
        return t;
    }

    private void escolherModelo() {
        List<Provedor> modelos = Predefinicoes.modelos();
        String[] nomes = new String[modelos.size()];
        for (int i = 0; i < nomes.length; i++) nomes[i] = modelos.get(i).nome;
        new AlertDialog.Builder(a).setTitle("Adicionar provedor").setItems(nomes,
                (d, i) -> abrir(null, modelos.get(i).id)).show();
    }

    private void abrir(String id, String predefinicao) {
        Intent i = new Intent(a, ProvedorActivity.class);
        if (id != null) i.putExtra(ProvedorActivity.EXTRA_ID, id);
        if (predefinicao != null) i.putExtra(ProvedorActivity.EXTRA_MODELO, predefinicao);
        a.startActivity(i);
    }
}
