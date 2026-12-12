# code/vero-android

> O Vero para Android: um companheiro no notch da câmera que usa a técnica do tec (print em
> cinza → Tesseract → modelo do provedor ativo) e conversa sobre o que leu. Java, sem XML de
> layout; `minSdk 26`, `targetSdk 35`.

## pacotes (`app/src/main/java/br/ufrpe/vero/app/`)

- `core/`: lógica pura, testada na JVM (`app/src/test`).
  - `Veredito`, `LeitorDeVeredito`, `Prompts` (checagem, triagem, conversa).
  - `DetectorDeMudanca`, `CacheDeVereditos`, `Triagem` e `TriagemLocal`, `Modo`.
  - `Estado`: o que o Vero está fazendo; é o que o rosto mostra.
- `core/provedor/`: as rotas de modelo, no espírito do DeepSeek Harness.
  - `Provedor` e `Predefinicoes`.
  - `Adaptador`: monta o pedido e lê a resposta por protocolo, com `AdaptadorGemini`,
    `AdaptadorOpenAi` e `AdaptadorAnthropic`. Não faz rede.
  - `Mensagem`.
- `captura/`: como o app vê a tela.
  - `VeroAcessibilidade` e `TextoDaTela`.
  - `CapturaPorAcessibilidade` e `CapturaPorProjecao`.
- `servico/`: o que roda em segundo plano.
  - `VeroServico`: o serviço em primeiro plano.
  - `Disparador`: a lógica de cada modo.
  - `Checador`.
  - `ClienteModelo`: faz o HTTP para qualquer adaptador.
  - `Provedores`: os provedores guardados e o ativo.
  - `Conversa`: as falas e o contexto (tela e veredito).
  - `Humor`: o barramento do `Estado`.
  - `Notch`: a janela no recorte da câmera.
  - `Ocr`, `Config`, `Historico`, `Notificador`, `TriagemPorModelo`.
- `ui/`: as telas.
  - `Tema`, `Componentes`.
  - `RostoView`: o rostinho desenhado.
  - `Ilha`: o conteúdo do notch, fechado e aberto.
  - `MainActivity` e as abas `PaginaInicio`, `PaginaModos`, `PaginaModelos`,
    `PaginaHistorico`.
  - `ProvedorActivity`, `ChatActivity`, `ResultadoActivity`.
  - `Permissoes`, `PermissaoProjecaoActivity`, `CompartilharActivity`, `BlocoRapido`.

- `com/laya/`: o exemplo Android oficial do Laya (Kotlin, Apache-2.0, com `LICENSE` e
  `NOTICE`), copiado sem mudanças. É código de terceiros: fica fora da regra das ~200 linhas
  e não se edita.
- `core/LimpezaDeTexto`: a limpeza linha a linha do OCR (regras + modelo opcional).
- `servico/LayaLocal` e `servico/BaixadorDoLaya`: o Laya no app e o download dele.
- `servico/Prints`: os prints em cinza das últimas checagens, para o "Detalhes".

## regras

- Nenhuma chave vai para o git. A do Gemini vem do `segredos.env` e entra no `BuildConfig`;
  as outras são digitadas no app.
- Lógica nova que não dependa do Android vai em `core/`, com teste.
- Um protocolo novo é um `Adaptador` novo em `core/provedor`, com teste do pedido e da
  resposta. O `ClienteModelo` não muda.
- As fontes vêm sempre dos metadados da busca, e não do texto do modelo: o tec mostrou que o
  link escrito pelo modelo pode ser inventado.
- Quem trabalha publica o `Estado` no `Humor`, e a interface só escuta.
- O Vero nunca checa as telas dele mesmo: a janela do notch é `FLAG_SECURE`, e o serviço
  confere o app em primeiro plano antes do print.
