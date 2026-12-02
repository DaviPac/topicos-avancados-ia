# Vero · arquitetura

> o caminho do Vero, do gesto de quem usa até o aviso que volta para essa pessoa. a tabela dos
> passos, com o porquê de cada IA, está no § 1 da folha [flx.md](flx.md).

formas: **pessoa** = cápsula azul, **regra** = retângulo cinza (losango quando a regra decide um
desvio), **IA** = hexágono amarelo.

```mermaid
flowchart TD
    P1([1 · a pessoa abre um app e rola o feed])

    P1 -->|manual| P2a([2a · toca na lupa])
    P1 -->|automático| R2b[2b · a acessibilidade lê o texto da tela nova]

    R2b --> R3b{3b · a tela mudou?}
    R3b -->|não| FIM1[para aqui]
    R3b -->|sim| I4b{{4b · triagem no celular: há afirmação que valha checar? Laya multilíngue}}
    I4b -->|não| FIM2[para aqui]
    I4b -->|sim| R5

    P2a --> R5[5 · print da tela em tons de cinza]
    R5 --> I6{{6 · Tesseract: texto do print}}
    I6 --> R7{7 · texto 85% parecido com uma checagem recente?}
    R7 -->|sim: reaproveita o veredito| R11
    R7 -->|não| I8{{8 · Gemini com busca: rótulo e tema}}
    I8 --> R9[9 · lê rótulo e tema; fontes dos metadados da busca]
    R9 --> R10[10 · envia veredito, tema e app de origem ao servidor do Vero]
    R9 --> R11[11 · a lupa muda de cor]
    R11 --> P12([12 · a pessoa toca na lupa e lê o aviso com as fontes])

    classDef pessoa fill:#dbeafe,stroke:#1d4ed8,color:#000
    classDef regra fill:#f3f4f6,stroke:#4b5563,color:#000
    classDef ia fill:#fde68a,stroke:#b45309,color:#000
    class P1,P2a,P12 pessoa
    class R2b,R3b,R5,R7,R9,R10,R11,FIM1,FIM2 regra
    class I4b,I6,I8 ia
```
