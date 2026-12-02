# code/vero-android

> O app Android do Vero: a técnica do tec (print em cinza → Tesseract → Gemini com busca)
> disparada por vários modos. Java, sem XML de layout; `minSdk 26`, `targetSdk 35`.

## pacotes (`app/src/main/java/br/ufrpe/vero/app/`)

- `core/`: lógica pura, testada na JVM (`app/src/test`).
  - `Veredito`: o resultado de uma checagem.
  - `LeitorDeVeredito`: lê o rótulo e as fontes da resposta da API.
  - `Prompts`: os prompts; o da checagem é igual ao do tec.
  - `DetectorDeMudanca`: diz se a tela mudou.
  - `CacheDeVereditos`.
  - `Triagem` e `TriagemLocal`: a triagem, com as regras locais.
  - `Modo`: os modos.
- `captura/`: como o app vê a tela.
  - `VeroAcessibilidade`: o serviço de acessibilidade. Lê o texto da tela e tira prints no
    Android 11+.
  - `TextoDaTela`: o barramento por onde o texto lido chega ao resto do app.
  - `CapturaPorAcessibilidade` e `CapturaPorProjecao`: as duas formas de tirar o print.
- `servico/`: o que roda em segundo plano.
  - `VeroServico`: o serviço em primeiro plano.
  - `Disparador`: a lógica de cada modo.
  - `Checador`: o caminho OCR → Gemini.
  - `ClienteGemini`: a REST v1 da Gemini API.
  - `TriagemPorModelo`, `Ocr`, `Config`, `Historico`, `Notificador`.
  - `LupaFlutuante`: a lupa sobre os outros apps.
- `ui/`: as telas.
  - `MainActivity`, `Permissoes`, `ListaDoHistorico`, `ResultadoActivity`.
  - `PermissaoProjecaoActivity`: pede a gravação de tela.
  - `CompartilharActivity`: o modo "compartilhar".
  - `BlocoRapido`: o bloco das configurações rápidas.

## regras

- A chave do Gemini nunca vai para o git: ela vem do `segredos.env` e entra no
  `BuildConfig`, ou é digitada na tela do app.
- Lógica nova que não dependa do Android vai em `core/`, com teste.
- As fontes vêm sempre dos metadados da busca, e não do texto do modelo: o tec mostrou que o
  link escrito pelo modelo pode ser inventado.
