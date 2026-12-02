# vero-android

O app do Vero para Android. Ele usa a mesma tecnologia demonstrada no tec (`va2/tec.md`,
`code/vero/exemplo.py`): o print da tela é passado para tons de cinza, o Tesseract lê o
texto e o Gemini, com busca na internet, devolve o veredito da lupa (confirmado, incoerente
ou não tem certeza) e as fontes da busca.

## modos

| modo | o que dispara a checagem | precisa de |
|:--|:--|:--|
| **Intervalo** | a cada N segundos (padrão 5), tira um print e checa | acessibilidade **ou** gravação de tela |
| **Intervalo, só se a tela mudou** | a cada N segundos, mas só checa se o texto da tela (lido pela acessibilidade) mudou desde a última checagem | acessibilidade |
| **Manual** | toque na lupa flutuante | acessibilidade **ou** gravação de tela |
| **Automático** | cada tela nova lida pela acessibilidade passa por um modelo pequeno (`gemini-3.5-flash-lite`, ~1 s) que responde SIM/NAO; se SIM, tira o print e checa | acessibilidade |
| **Ao parar de rolar** (extra) | espera você parar de rolar o feed por 2,5 s e checa se a tela é nova | acessibilidade |
| **Compartilhar** (extra) | no menu "compartilhar" de qualquer app, escolha "Checar no Vero" (texto ou imagem) | nada |
| **Bloco rápido** (extra) | o bloco "Checar tela" nas configurações rápidas | o Vero ligado |

A lupa aparece em todos os modos. Toque = checar agora. Toque longo = abrir o último
veredito. Arrastar = mover. A cor mostra o último rótulo: verde = confirmado, vermelho =
incoerente, amarelo = não tem certeza, cinza = erro.

Para não gastar busca à toa:
- a mesma tela (ou quase a mesma) não é checada duas vezes, porque um cache reaproveita o
  veredito;
- só uma checagem roda por vez;
- horário e contadores, como curtidas, não contam como mudança de tela.

## instalar e usar

1. Instale o `app-debug.apk` no celular. É preciso permitir "instalar apps desconhecidos".
2. Abra o Vero e, em **Autorizações**, autorize:
   - **Mostrar a lupa sobre outros apps**;
   - **Acessibilidade do Vero**. Na tela de acessibilidade do Android, entre em "Apps
     instalados" (ou "Serviços"), escolha "Vero: ler a tela" e ligue;
   - **Notificações**.
   - **Gravação de tela** é opcional. Só serve se você não quiser ligar a acessibilidade, e
     o Android pede a autorização de novo cada vez que o serviço começa.
3. Escolha o modo e toque em **Salvar e ligar**.

A chave do Gemini vem do `segredos.env` da raiz do workspace e entra no APK na hora de
compilar. **Não compartilhe o APK**, porque a chave vai junto. Na tela do app dá para
trocar a chave e os modelos.

## compilar e testar

Precisa do JDK 17 e do Android SDK (plataforma 35, build-tools 35.0.1).

```bash
echo "sdk.dir=$HOME/Android/Sdk" > local.properties
```

```bash
JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 ./gradlew testDebugUnitTest assembleDebug
```

O APK sai em `app/build/outputs/apk/debug/app-debug.apk`. Os testes de
`ClienteGeminiIntegracaoTest` chamam a API de verdade e só rodam com `GEMINI_API_KEY` no
ambiente (`set -a && . ../../segredos.env && set +a`). Sem a chave, eles são pulados.

## limites conhecidos

- **Não foi testado num celular.** O que foi verificado: compila, o lint não aponta erros,
  os 21 testes de unidade passam e os 3 testes contra a API real passam. Captura, lupa,
  acessibilidade e serviço em primeiro plano só se conferem no aparelho.
- **O modelo pequeno da triagem é na nuvem.** O pedido citava "um modelo pequeno (como
  laya)", e eu não encontrei um modelo com esse nome. Usei o `gemini-3.5-flash-lite`. Sem
  rede, ou se ele falhar, a triagem cai para regras locais (palavras como "urgente",
  "compartilhe", "governo", porcentagens e valores em R$). A tela permite trocar o modelo
  ou usar só as regras.
- **Cada checagem gasta crédito da Gemini API**, com busca na internet. Com o modo
  intervalo em 5 s, isso pode somar rápido. O cache e o "só se a tela mudou" existem para
  reduzir esse gasto.
- **O OCR lê "por"**, como no tec. A tela tem a opção "por+eng" para posts em inglês, que
  foi o erro apontado no § 3 do tec.
- **Telas protegidas** (bancos, vídeos com DRM) saem pretas no print.
