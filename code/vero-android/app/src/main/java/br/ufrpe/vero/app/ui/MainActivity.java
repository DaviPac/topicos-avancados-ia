package br.ufrpe.vero.app.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Toast;

import br.ufrpe.vero.app.core.Modo;
import br.ufrpe.vero.app.servico.Config;
import br.ufrpe.vero.app.servico.VeroServico;

/** Tela principal: autorizações, modo, ajustes, ligar/desligar e o histórico. */
public final class MainActivity extends Activity {

    private Config config;
    private LinearLayout painelPermissoes;
    private LinearLayout painelHistorico;
    private RadioGroup modos;
    private EditText intervalo, chave, modelo, modeloTriagem;
    private CheckBox triagemPorModelo, ingles;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        config = new Config(this);
        LinearLayout tela = Componentes.coluna(this);
        tela.addView(Componentes.titulo(this, "Vero"));
        tela.addView(Componentes.texto(this, "Lê a tela, checa o post com o Gemini e mostra "
                + "o veredito na lupa: verde = confirmado, vermelho = incoerente, amarelo = "
                + "não tem certeza. Toque na lupa para checar; toque longo para ver o último."));
        painelPermissoes = new LinearLayout(this);
        painelPermissoes.setOrientation(LinearLayout.VERTICAL);
        tela.addView(painelPermissoes);
        montarModos(tela);
        montarAjustes(tela);
        tela.addView(Componentes.titulo(this, "Serviço"));
        tela.addView(Componentes.botao(this, "Salvar e ligar", v -> ligar()));
        tela.addView(Componentes.botao(this, "Checar a tela agora", v -> {
            salvar();
            VeroServico.enviar(this, VeroServico.ACAO_CHECAR);
        }));
        tela.addView(Componentes.botao(this, "Desligar", v -> {
            startService(new Intent(this, VeroServico.class).setAction(VeroServico.ACAO_PARAR));
        }));
        painelHistorico = new LinearLayout(this);
        painelHistorico.setOrientation(LinearLayout.VERTICAL);
        tela.addView(painelHistorico);
        ScrollView rolagem = new ScrollView(this);
        rolagem.addView(tela);
        setContentView(rolagem);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Permissoes.montar(this, painelPermissoes);
        ListaDoHistorico.montar(this, painelHistorico);
    }

    private void montarModos(LinearLayout tela) {
        tela.addView(Componentes.titulo(this, "Modo"));
        modos = new RadioGroup(this);
        for (Modo m : Modo.values()) {
            RadioButton r = new RadioButton(this);
            r.setId(android.view.View.generateViewId());
            r.setTag(m);
            r.setText(m.titulo + (m.precisaDeAcessibilidade() ? " (acessibilidade)" : "")
                    + "\n" + m.descricao);
            r.setPadding(0, Componentes.dp(this, 6), 0, Componentes.dp(this, 6));
            modos.addView(r);
        }
        for (int i = 0; i < modos.getChildCount(); i++) {
            if (modos.getChildAt(i).getTag() == config.modo()) {
                modos.check(modos.getChildAt(i).getId());
            }
        }
        tela.addView(modos);
    }

    private void montarAjustes(LinearLayout tela) {
        tela.addView(Componentes.titulo(this, "Ajustes"));
        intervalo = campo(tela, "Intervalo (segundos, mínimo 3)",
                String.valueOf(config.intervaloSegundos()), InputType.TYPE_CLASS_NUMBER);
        triagemPorModelo = new CheckBox(this);
        triagemPorModelo.setText("Triagem do automático por modelo pequeno (senão, regras locais)");
        triagemPorModelo.setChecked(config.triagemPorModelo());
        tela.addView(triagemPorModelo);
        ingles = new CheckBox(this);
        ingles.setText("OCR também em inglês (por+eng)");
        ingles.setChecked(config.idiomasOcr().contains("eng"));
        tela.addView(ingles);
        modelo = campo(tela, "Modelo da checagem", config.modelo(), InputType.TYPE_CLASS_TEXT);
        modeloTriagem = campo(tela, "Modelo pequeno da triagem", config.modeloTriagem(),
                InputType.TYPE_CLASS_TEXT);
        chave = campo(tela, "Chave do Gemini (vazio = a do segredos.env)", "",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
    }

    private EditText campo(LinearLayout tela, String rotulo, String valor, int tipo) {
        tela.addView(Componentes.texto(this, rotulo));
        EditText e = new EditText(this);
        e.setText(valor);
        e.setInputType(tipo);
        tela.addView(e);
        return e;
    }

    private void salvar() {
        android.view.View marcado = modos.findViewById(modos.getCheckedRadioButtonId());
        if (marcado != null) config.setModo((Modo) marcado.getTag());
        try {
            config.setIntervaloSegundos(Integer.parseInt(intervalo.getText().toString()));
        } catch (NumberFormatException ignorado) {
            // mantém o intervalo anterior
        }
        config.setTriagemPorModelo(triagemPorModelo.isChecked());
        config.setIdiomasOcr(ingles.isChecked() ? "por+eng" : "por");
        if (!modelo.getText().toString().trim().isEmpty()) config.setModelo(modelo.getText().toString());
        if (!modeloTriagem.getText().toString().trim().isEmpty()) {
            config.setModeloTriagem(modeloTriagem.getText().toString());
        }
        if (!chave.getText().toString().trim().isEmpty()) config.setChave(chave.getText().toString());
    }

    private void ligar() {
        salvar();
        if (config.chave().isEmpty()) {
            Toast.makeText(this, "Falta a chave do Gemini.", Toast.LENGTH_LONG).show();
            return;
        }
        if (config.modo().precisaDeAcessibilidade()
                && br.ufrpe.vero.app.captura.VeroAcessibilidade.instancia() == null) {
            Toast.makeText(this, "Este modo precisa da acessibilidade do Vero ligada.",
                    Toast.LENGTH_LONG).show();
        }
        VeroServico.enviar(this, VeroServico.ACAO_INICIAR);
        Toast.makeText(this, "Vero ligado: " + config.modo().titulo, Toast.LENGTH_SHORT).show();
    }
}
