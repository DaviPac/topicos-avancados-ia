package br.ufrpe.vero.app.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

import br.ufrpe.vero.app.core.provedor.Predefinicoes;
import br.ufrpe.vero.app.core.provedor.Provedor;
import br.ufrpe.vero.app.servico.ClienteModelo;
import br.ufrpe.vero.app.servico.Provedores;

/**
 * Edita (ou cria) um provedor. Como no DeepSeek Harness, "buscar modelos" pergunta ao
 * endereço que o formulário mostra agora, antes de salvar, e abre uma lista para escolher.
 */
public final class ProvedorActivity extends Activity {

    public static final String EXTRA_ID = "id";
    public static final String EXTRA_MODELO = "modelo";

    private Provedores provedores;
    private String id;
    private Provedor.Protocolo protocolo;
    private EditText nome, endereco, chave, checagem, triagem, conversa;
    private Switch busca;
    private LinearLayout protocolos;
    private final List<String> encontrados = new ArrayList<>();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Componentes.janelaEscura(this);
        provedores = new Provedores(this);
        Provedor p = provedores.porId(String.valueOf(getIntent().getStringExtra(EXTRA_ID)));
        if (p == null) p = daPredefinicao(getIntent().getStringExtra(EXTRA_MODELO));
        id = p.id;
        protocolo = p.protocolo;
        LinearLayout t = Componentes.coluna(this);
        t.setPadding(dp(16), dp(16), dp(16), dp(24));
        t.addView(Componentes.titulo(this, p.nome.isEmpty() ? "Novo provedor" : p.nome, 26));
        nome = campo(t, "Nome", p.nome, InputType.TYPE_CLASS_TEXT);
        t.addView(Componentes.secao(this, "Protocolo"));
        protocolos = new LinearLayout(this);
        t.addView(protocolos);
        desenharProtocolos();
        endereco = campo(t, "Endereço (base URL)", p.endereco, InputType.TYPE_TEXT_VARIATION_URI);
        chave = campo(t, "Chave da API", p.chave,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        busca = new Switch(this);
        busca.setText("Buscar na internet ao checar (Gemini e Anthropic)");
        busca.setTextColor(Tema.TEXTO);
        busca.setChecked(p.buscaNaWeb || p.protocolo.temBusca);
        t.addView(busca, Componentes.margens(this, 4, 12, 4, 0));
        t.addView(Componentes.secao(this, "Modelos"));
        t.addView(Componentes.botao(this, "Buscar modelos no endereço", v -> buscarModelos()));
        checagem = campoComLista(t, "Checagem", p.modeloChecagem);
        triagem = campoComLista(t, "Triagem (pequeno e rápido; vazio = o da checagem)", p.modeloTriagem);
        conversa = campoComLista(t, "Conversa (vazio = o da checagem)", p.modeloConversa);
        t.addView(Componentes.botaoPrincipal(this, "Salvar e usar", v -> salvar(true)),
                Componentes.margens(this, 0, 24, 0, 0));
        t.addView(Componentes.botao(this, "Só salvar", v -> salvar(false)),
                Componentes.margens(this, 0, 10, 0, 0));
        if (!Predefinicoes.GEMINI.equals(id) && provedores.porId(id) != null) {
            t.addView(Componentes.botao(this, "Remover", v -> { provedores.remover(id); finish(); }),
                    Componentes.margens(this, 0, 10, 0, 0));
        }
        ScrollView s = new ScrollView(this);
        s.addView(t);
        setContentView(s);
        Componentes.encaixar(s);
    }

    private Provedor daPredefinicao(String modelo) {
        for (Provedor x : Predefinicoes.modelos()) {
            if (x.id.equals(modelo)) {
                String novoId = x.id;
                for (int n = 2; provedores.porId(novoId) != null; n++) novoId = x.id + "-" + n;
                return new Provedor(novoId, x.nome, x.protocolo, x.endereco, "", "", "", "", true);
            }
        }
        return new Provedor("outro-" + System.currentTimeMillis(), "", Provedor.Protocolo.OPENAI,
                "", "", "", "", "", false);
    }

    private void desenharProtocolos() {
        protocolos.removeAllViews();
        for (Provedor.Protocolo pr : Provedor.Protocolo.values()) {
            TextView pil = Componentes.pilula(this, pr.nome, v -> { protocolo = pr; desenharProtocolos(); });
            if (pr == protocolo) {
                pil.setBackground(Tema.fundo(Tema.ACENTO, dp(16)));
                pil.setTextColor(Tema.FUNDO);
            }
            protocolos.addView(pil);
        }
    }

    private Provedor formulario() {
        return new Provedor(id, nome.getText().toString().trim(), protocolo,
                endereco.getText().toString(), chave.getText().toString(),
                checagem.getText().toString(), triagem.getText().toString(),
                conversa.getText().toString(), busca.isChecked());
    }

    private void buscarModelos() {
        Provedor p = formulario();
        Toast.makeText(this, "Perguntando a " + p.endereco + "…", Toast.LENGTH_SHORT).show();
        Executors.newSingleThreadExecutor().execute(() -> {
            String erro = null;
            List<String> ids = new ArrayList<>();
            try {
                ids = ClienteModelo.listarModelos(p);
            } catch (Exception e) {
                erro = e.getMessage();
            }
            String fim = erro;
            List<String> lista = ids;
            runOnUiThread(() -> {
                encontrados.clear();
                encontrados.addAll(lista);
                Toast.makeText(this, fim != null ? "Não deu: " + fim
                        : lista.size() + " modelo(s). Toque em um campo para escolher.",
                        Toast.LENGTH_LONG).show();
            });
        });
    }

    private void salvar(boolean usar) {
        Provedor p = formulario();
        if (p.nome.isEmpty() || p.endereco.isEmpty() || p.modeloChecagem.isEmpty()) {
            Toast.makeText(this, "Falta nome, endereço ou modelo da checagem.", Toast.LENGTH_LONG).show();
            return;
        }
        provedores.salvar(p);
        if (usar) provedores.ativar(p.id);
        finish();
    }

    private EditText campo(LinearLayout t, String rotulo, String valor, int tipo) {
        t.addView(Componentes.secao(this, rotulo));
        EditText e = Componentes.campo(this, rotulo);
        e.setText(valor);
        e.setInputType(tipo);
        t.addView(e);
        return e;
    }

    private EditText campoComLista(LinearLayout t, String rotulo, String valor) {
        EditText e = campo(t, rotulo, valor, InputType.TYPE_CLASS_TEXT);
        e.setOnLongClickListener(v -> escolher(e));
        e.setOnFocusChangeListener((v, foco) -> { if (foco && !encontrados.isEmpty()) escolher(e); });
        return e;
    }

    private boolean escolher(EditText e) {
        if (encontrados.isEmpty()) return false;
        String[] itens = encontrados.toArray(new String[0]);
        new AlertDialog.Builder(this).setTitle("Escolha o modelo")
                .setItems(itens, (d, i) -> e.setText(itens[i])).show();
        return true;
    }

    private int dp(int v) {
        return Componentes.dp(this, v);
    }
}
