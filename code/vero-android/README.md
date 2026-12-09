# vero-android

O Vero para Android: um companheiro que mora no notch da câmera. Ele usa a tecnologia do tec
(`va2/tec.md`, `code/vero/exemplo.py`) em várias etapas:

1. passa o print da tela para tons de cinza;
2. lê o texto com o Tesseract;
3. manda o texto ao modelo do provedor escolhido, que devolve o veredito (confirmado,
   incoerente ou não tem certeza). No Gemini e no Anthropic, a checagem busca na internet.

## o Vero no notch

Inspirado no [Notchy](https://github.com/adamlyttleapps/notchy) e no
[Notchi](https://github.com/sk-ruban/notchi), dois companheiros de notch do macOS:

- **Fechado:** o Vero é uma pílula preta em volta do furo da câmera, achado pelo
  `DisplayCutout` do Android. Ela se camufla no preto da barra de status, com o rostinho de
  um lado e o estado do outro.
- **O rosto acompanha o que ele faz:**
  - dormindo: olhos fechados;
  - de olho: pisca e tem bochechas;
  - lendo a tela: os olhos varrem de um lado para o outro;
  - "vale checar?": olha para cima, pensando;
  - analisando: as pupilas giram e a boca mexe;
  - veredito: verde e sorrindo (confirmado), vermelho e bravo (incoerente), amarelo e
    torto (não tem certeza), ou "x x" (erro).
- **Tocar** abre a ilha: o rosto grande, o que ele está fazendo, o último veredito e os
  botões Checar, Conversar e Detalhes.
- **Toque longo** vai direto para a conversa.
- **Na conversa:** você pergunta e ele responde com o contexto carregado, ou seja, o texto
  da tela e o veredito, com as fontes. Dá para trocar o contexto pelo último veredito ou pela
  tela de antes, que a acessibilidade leu.

## modelos (provedores)

No espírito do [DeepSeek Harness](https://github.com/deepseek-ai/deepseek-harness), cada
provedor é uma rota com protocolo, endereço, chave e um modelo para cada papel (checagem,
triagem e conversa). A aba **Modelos** lista os provedores e permite trocar o que está em uso.

- **Já vem configurado:** o Gemini do tec. A checagem e a conversa usam o
  `gemini-4-hydrogen`, a triagem usa o `gemini-3.5-flash-lite`, e a busca na internet vem
  ligada. O botão "Restaurar o Gemini do tec" volta para esses modelos.
- **Para adicionar:** escolha DeepSeek, OpenAI, Anthropic, OpenRouter, Ollama na rede local
  ou outro compatível com OpenAI.
- **"Buscar modelos no endereço":** pergunta ao endpoint quais modelos ele tem, com o
  endereço e a chave que estão no formulário, antes de salvar. A lista volta para você
  escolher. Assim o app não precisa adivinhar nomes de modelo.
- **Protocolos:**
  - Gemini (`generateContent` + `google_search`);
  - Anthropic Messages (`/v1/messages` + `web_search`);
  - compatível com OpenAI (`/chat/completions`). Esse protocolo não tem uma busca padrão, então
    o modelo julga só com o que sabe e o veredito sai sem fontes.

## limpeza do texto e o Laya

O OCR costuma ler bem o texto principal do post, mas a barra de status, os ícones e os botões
saem tortos ("18:04 4 BG + DN BS al NI%D"). Antes de mandar o texto à checagem, o Vero limpa
**linha por linha**, e nunca reescreve uma palavra:

1. **Limpeza básica** (ligada por padrão): tira as linhas a que o próprio Tesseract deu
   confiança baixa e as linhas que não parecem texto. Uma linha parece texto quando tem uma
   palavra de 3 ou mais letras e quando metade dos pedaços tem cara de palavra.
2. **Limpeza pelo Laya** (opcional, aba **Modos**): o
   [Laya multilíngue](https://huggingface.co/litert-community/Laya-Multilingual-LiteRT)
   responde, para cada linha, "é texto de verdade, e não lixo de OCR ou botão?". Ele roda no
   celular, pelo LiteRT.

O Laya é um classificador, não um gerador: ele só decide quais linhas ficam e não tem como
inventar texto. O mesmo modelo faz a **triagem do automático** no celular, que é o passo 4b
do `va2/flx.md`; na aba **Modos**, a triagem pode ser Laya, modelo na nuvem ou só regras.

São ~680 MB baixados do Hugging Face quando você toca em **Baixar**, no cartão do Laya da
aba **Modelos**. Cada arquivo tem o tamanho e o SHA-256 conferidos, numa revisão fixa. O
código do Laya em `app/src/main/java/com/laya/` é o exemplo Android oficial (Apache-2.0),
copiado sem mudanças.

**Detalhes** de cada veredito mostram o print em cinza que o Vero leu, o texto enviado (já
limpo) e o texto bruto do OCR. Assim dá para ver quando a leitura saiu errada.

## modos

| modo | o que dispara a checagem | precisa de |
|:--|:--|:--|
| **Intervalo** | a cada N segundos (padrão 5), tira um print e checa | acessibilidade **ou** gravação de tela |
| **Intervalo, só se a tela mudou** | a cada N segundos, mas só checa se o texto da tela (lido pela acessibilidade) mudou desde a última checagem | acessibilidade |
| **Manual** | toque em "Checar" no Vero do notch | acessibilidade **ou** gravação de tela |
| **Automático** | cada tela nova lida pela acessibilidade passa por um modelo pequeno (`gemini-3.5-flash-lite`, ~1 s) que responde SIM/NAO; se SIM, tira o print e checa | acessibilidade |
| **Ao parar de rolar** (extra) | espera você parar de rolar o feed por 2,5 s e checa se a tela é nova | acessibilidade |
| **Compartilhar** (extra) | no menu "compartilhar" de qualquer app, escolha "Checar no Vero" (texto ou imagem) | nada |
| **Bloco rápido** (extra) | o bloco "Checar tela" nas configurações rápidas | o Vero ligado |

O Vero do notch funciona em todos os modos.

Para não gastar busca à toa:
- a mesma tela (ou quase a mesma) não é checada duas vezes, porque um cache reaproveita o
  veredito;
- só uma checagem roda por vez;
- horário e contadores, como curtidas, não contam como mudança de tela.

## instalar e usar

1. Instale o `app-debug.apk` no celular. É preciso permitir "instalar apps desconhecidos".
2. Abra o Vero e, em **Autorizações**, autorize:
   - **Aparecer sobre os outros apps**, para ele ficar no notch;
   - **Acessibilidade do Vero**. Na tela de acessibilidade do Android, entre em "Apps
     instalados" (ou "Serviços"), escolha "Vero: ler a tela" e ligue;
   - **Notificações**.
   - **Gravação de tela** é opcional. Só serve se você não quiser ligar a acessibilidade, e
     o Android pede a autorização de novo cada vez que o serviço começa.
3. Toque em **Acordar o Vero**. O modo se escolhe na aba **Modos**.

A chave do Gemini vem do `segredos.env` da raiz do workspace e entra no APK na hora de
compilar. **Não compartilhe o APK**, porque a chave vai junto. A chave e os modelos
se trocam na aba **Modelos**.

## compilar e testar

Precisa do JDK 17 e do Android SDK (plataforma 35, build-tools 35.0.1).

```bash
echo "sdk.dir=$HOME/Android/Sdk" > local.properties
```

```bash
JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 ./gradlew testDebugUnitTest assembleDebug
```

O APK sai em `app/build/outputs/apk/debug/app-debug.apk`. Os testes de
`ClienteModeloIntegracaoTest` chamam a API de verdade e só rodam com `GEMINI_API_KEY` no
ambiente (`set -a && . ../../segredos.env && set +a`). Sem a chave, eles são pulados.

## limites conhecidos

- **Não foi testado num celular.** O que foi verificado:
  - compila, e o lint não aponta erros;
  - os 28 testes de unidade passam: veredito, mudança de tela, triagem e os três adaptadores
    de protocolo;
  - os 5 testes contra a API real do Gemini passam: checagem, triagem, conversa com o
    contexto da tela, lista de modelos e chave inválida.

  Só no aparelho dá para conferir a posição do Vero no notch, o rosto animado, a captura, a
  acessibilidade e o serviço em primeiro plano. DeepSeek, OpenAI, Anthropic e OpenRouter
  também não foram testados de verdade (não há chave deles aqui); só o formato dos pedidos
  foi testado.
- **O modelo pequeno da triagem é na nuvem.** O pedido citava "um modelo pequeno (como
  laya)", e eu não encontrei um modelo com esse nome. Usei o `gemini-3.5-flash-lite`. Sem
  rede, ou se ele falhar, a triagem cai para regras locais (palavras como "urgente",
  "compartilhe", "governo", porcentagens e valores em R$). O modelo da triagem se troca na
  aba **Modelos**, e a aba **Modos** permite usar só as regras.
- **Cada checagem gasta crédito do provedor** (no Gemini, com busca na internet). Com o modo
  intervalo em 5 s, isso pode somar rápido. O cache e o "só se a tela mudou" existem para
  reduzir esse gasto.
- **O OCR lê "por"**, como no tec. A aba **Modos** tem a opção "por+eng" para posts em inglês, que
  foi o erro apontado no § 3 do tec.
- **Telas protegidas** (bancos, vídeos com DRM) saem pretas no print. O próprio Vero do
  notch também sai preto, de propósito (`FLAG_SECURE`), para não entrar no OCR.
- **O Laya não foi rodado aqui.** Não baixei os 680 MB nem tenho um celular conectado. O
  publicador validou o Laya só no Galaxy S26 e no Pixel 11 Pro, e não em português. As
  perguntas da limpeza e da triagem estão em português e não têm medição de acerto. Se o
  Laya falhar no aparelho, a limpeza fica só com as regras, e a triagem volta para o modelo
  na nuvem ou para as regras.
- **Só arm64.** O APK traz só as bibliotecas `arm64-v8a`, as únicas que o LiteRT do Laya
  tem. O S23 é arm64.
