# tec · Davi Pires Aquino de Carvalho

> folha do artefato [tecnologia base demonstrável](https://lucassf.pages.dev/ai4good/artefatos/3-tecnologia-base). siga o guia passo a
> passo e preencha cada seção aqui. as decisões são suas, e decidir é saber explicar.
>
> o link do guia não está mais disponível (dá 404, conferido em 23/11/2026).

## 0 · a minha ideia completa

**Vero.** App que lê a tela do usuário, identificando informações falsas, enviesadas ou incompletas e mostra na tela aviso com informações completas, além de coletar dados sobre fake news (o que aparece, para quem aparece, o quanto aparece...). O aviso apareceria como um botão de lupa, que apenas ao clicar seria mostrado aviso.

técnica do § 6b do brw: um modelo de linguagem (transformer) que lê o texto da tela, busca nas checagens publicadas e compara o post com elas. Sem ele, o Vero não reconhece o mesmo boato reescrito com outras palavras, nem diz o que falta num post que nenhuma regra previu.

## 1 · as peças

| peça | central ou apoio | o que faz na ideia | link oficial | licença | por que esta, e não as 2 alternativas |
|:--|:--|:--|:--|:--|:--|
| Gemini, pelo SDK google-genai | central | interpretação de postagens, busca na internet e interpretação do resultado | [googleapis/python-genai](https://github.com/googleapis/python-genai) | SDK: Apache-2.0 · modelo: fechado, [termos da Gemini API](https://ai.google.dev/gemini-api/terms) | LLM local é pesado demais para rodar em celulares, modelos menores alucinam com frequência e modelos maiores demoram dezenas de vezes mais que a api do gemini para gerar uma resposta, além do gasto alto de recursos do dispositivo. Sentence-transformers funcionam para comparar checagens, mas falham na busca pela internet: se não houver uma checagem explícita a notícia não será encontrada. (alternativas: LLM local pelo Ollama, ex. Qwen3-4B; embeddings com sentence-transformers + bge-m3) |
| Tesseract, pelo pytesseract | apoio | verificar texto em quaisquer elementos que não possam ser identificados pelo sistema de acessibilidade do celular, como elementos textuais em imagens de posts | [tesseract-ocr/tesseract](https://github.com/tesseract-ocr/tesseract) · [madmaze/pytesseract](https://github.com/madmaze/pytesseract) | Apache-2.0 · Apache-2.0 | Tesseract pois roda em CPU e o modelo de português (`por.traineddata`) tem 2 MB; o EasyOCR depende do PyTorch, cujo pacote para Linux tem 539 MB, e o PaddleOCR depende do PaddlePaddle, com 195 MB. Rodei o Tesseract no celular, num Samsung S23 com Android 14, pelo app de medição em [`code/ocr-android`](../code/ocr-android/README.md) (Tesseract4Android 4.9.0, Apache-2.0): leu um print de 1080 x 2340 em 1298 ms (registro em [`code/ocr-android/medicoes.md`](../code/ocr-android/medicoes.md)). (alternativas: EasyOCR, PaddleOCR) |

## 2 · o exemplo oficial, rodando

**de onde veio o código:** o trecho "Generate Content" do [README do google-genai](https://github.com/googleapis/python-genai#generate-content), com o modelo (`gemini-4-hydrogen`) e o prompt de exemplo do próprio README ("Why is the sky blue?"). SDK google-genai 2.33.0.

**o que eu mudei nele:** só uma escolha que o README oferece: o cliente lê a chave da variável de ambiente `GEMINI_API_KEY` (`genai.Client()`), em vez de escrever a chave no código. a chave fica no `segredos.env`, fora do git.

**o commit:** [997c85d · exemplo oficial do google-genai (Generate Content), rodando](https://github.com/DaviPac/topicos-avancados-ia/commit/997c85d926ea7caa5e37ec252063b462ab0b42bf)

**o comando e a saída, colados como vieram:**

```text
$ time .venv/bin/python exemplo.py
The sky appears blue because of a phenomenon called **Rayleigh scattering**. Here is how it works:

### 1. Sunlight contains all colors
Although light from the Sun looks white, it is actually made up of all the colors of the rainbow. Each color travels in a wave with a different length:
* **Red and orange** light have long, lazy wavelengths.
* **Blue and violet** light have short, choppy wavelengths.

### 2. Light hits Earth's atmosphere
When sunlight enters Earth’s atmosphere, it collides with billions of tiny gas molecules (mostly nitrogen and oxygen). 
* Because **red, yellow, and green** wavelengths are longer, they mostly pass right through the gas molecules without hitting them.
* Because **blue** wavelengths are much shorter, they are roughly the right size to collide with the gas molecules and get scattered in every direction. 

When you look up at the sky, you are seeing all that scattered blue light bouncing down toward your eyes from every direction.

### Why isn't the sky violet?
Even though violet light has an even shorter wavelength than blue and scatters more, we see the sky as blue for two reasons:
1. **The Sun produces more blue light** than violet light.
2. **Human eyes are much more sensitive to blue** light than they are to violet light.

*(Bonus: This is also why **sunsets are red and orange**. When the sun is low on the horizon, its light has to travel through much more of the atmosphere to reach you. By the time it gets to your eyes, almost all of the blue light has been scattered away in other directions, leaving only the longer red and orange wavelengths to pass through.)*

real	0m5.170s
user	0m0.489s
sys	0m0.026s
```

## 3 · a alteração mínima

**o commit:** [66fcdcb · entrada é o print de um post e saída é o veredito da lupa com as fontes da busca](https://github.com/DaviPac/topicos-avancados-ia/commit/66fcdcbbcfa7f96ce4738cceee45d8885ad18424)

**a entrada:** antes, o prompt de exemplo do README ("Why is the sky blue?"); agora, seis prints, três falsos e três verdadeiros, em [prints-cinza/](https://github.com/DaviPac/topicos-avancados-ia/tree/3297384c587c638a1afb0f35cfa2e824e6cd71a5/code/vero/prints-cinza).

- **falsos:** três prints reais de posts que tirei no meu celular, em 13/11 (1080 x 2340), com os nomes de perfil tarjados: um vídeo do X sobre o fim do Bolsa Família, um post do Instagram sobre a questão 52 do ENEM 2026 e um post em inglês sobre a demolição da Torre Eiffel. no da Torre Eiffel, também tarjei a legenda, que já trazia o desmentido, e o título da tela ("fake news", a busca feita no Instagram).
- **verdadeiros:** três capturas de sites de notícia de menor confiabilidade, feitas no navegador em tela de celular (375 x 812, salvas em 750 x 1624; a do Diário do Poder ficou em 375 x 812), em 27/11 e 01/12/2026: [Brasil 247](https://www.brasil247.com/economia/ibovespa-dispara-607-e-dolar-recua-com-luiz-carlos-trabuco-no-radar/) (Ibovespa sobe e dólar recua com Trabuco no radar), [Diário do Poder](https://diariodopoder.com.br/brasil-e-regioes/e12-brasil/a-gente-nao-pode-gastar-dinheiro-a-toa-diz-lula-ao-defender-ajuste) (Lula defende ajuste) e [The Rio Times](https://www.riotimesonline.com/macron-brazilian-beef-doped-eu-ban-mercosur-2026/) (Macron chama a carne brasileira de "dopada", em inglês). os três fatos também saíram no g1, na BBC e na CNN Brasil.

os falsos e os verdadeiros não são do mesmo tipo: os falsos são prints de redes sociais tirados no celular; os verdadeiros, páginas de sites de notícia capturadas no navegador, com o nome do site no topo. os verdadeiros entraram depois da rodada 2 da auditoria (commit [3297384](https://github.com/DaviPac/topicos-avancados-ia/commit/3297384c587c638a1afb0f35cfa2e824e6cd71a5)), sem mudar o código.

todos os prints entram já preparados em tons de cinza (`Image.convert('L')` do Pillow). a conversão para tons de cinza não faz parte da tecnologia: ela é a entrada esperada, preparada antes. o Tesseract tira o texto do print, e o texto vai para o Gemini.

**a saída:** antes, a explicação em inglês sobre o céu azul; agora, para cada print, o veredito da lupa nos rótulos do brw (confirmado, incoerente ou não tem certeza) e, quando o Gemini busca na internet, as fontes da busca (domínio e link), tiradas dos metadados da resposta e não do texto do modelo.

**o comando e a saída, colados como vieram** (rodada de 01/12/2026, com os seis prints):

```text
$ time .venv/bin/python exemplo.py prints-cinza/*.jpg
prints-cinza/bolsa-familia.jpg
De acordo com agências de checagem de fatos e órgãos oficiais do governo brasileiro — entre eles **g1 (Fato ou Fake)**, **Agência Lupa**, **UOL Confere**, **Estadão**, **Boatos.org** e o **Polígrafo** —, o conteúdo factual sugerido pela postagem é **incoerente** (enganoso e fora de contexto).

A publicação, datada de **26 de outubro de 2026** (um dia após o segundo turno das eleições presidenciais de 2026, vencido por Luiz Inácio Lula da Silva contra Flávio Bolsonaro), combina xingamentos e a hashtag `#GolpeEmCurso` com a afirmação de que apoiadores do presidente deveriam "morrer de fome", acompanhada de uma imagem do telejornal *CNN Prime Time*, da **CNN Brasil**, com as legendas *"Bolsa Família: governo quer emplacar ideia de transição"* e *"Lula diz que 'ninguém pode ser pobre eternamente'"*.

Segundo as apurações disponíveis:

* **Vídeo antigo e fora de contexto:** Conforme verificaram o **Boatos.org**, o **Polígrafo**, o **Estadão** e o **UOL Confere**, o trecho da CNN Brasil utilizado nesse tipo de postagem foi exibido originalmente em **abril de 2025** (e não após as eleições de 2026). Na transmissão original, a analista Jussara Soares explicava a estratégia de comunicação do governo sobre **regras de transição** — ou seja, a saída gradual de beneficiários que conseguem aumentar a renda —, sem mencionar qualquer plano de encerramento do Bolsa Família. Segundo checagem relatada pelo portal **Antítese Brazil** (com base na agência **Aos Fatos**), a fala de Lula de que *"ninguém pode ser pobre eternamente"* tratava da necessidade de investir em educação.
* **Posição oficial sobre o Bolsa Família:** De acordo com o **g1 (Fato ou Fake)** e a **Agência Lupa**, o **Ministério do Desenvolvimento e Assistência Social, Família e Combate à Fome** e a **Secretaria de Comunicação da Presidência da República (Secom)** desmentiram as alegações que circularam a partir de 26 de outubro de 2026 sobre cortes, bloqueios ou fim do programa após o segundo turno, informando que os pagamentos seguem em funcionamento normal. Além disso, segundo a **CNN Brasil**, durante a campanha eleitoral de setembro de 2026, o governo havia anunciado um reajuste no benefício mínimo do programa para R$ 691.
* **Contexto pós-eleitoral (`#GolpeEmCurso`):** Conforme documentado pela **Agência Lupa** e pelo **g1**, a vitória de Lula no segundo turno em 25 de outubro de 2026 deu origem a uma onda de postagens nas redes sociais que reutilizaram reportagens antigas para sugerir falsamente o fim imediato de benefícios sociais após a apuração.

**veredito:** incoerente.
fonte: uol.com.br | https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHvR-_xuQrCg2j1bTm0N0Gf4C-0BPZw9u4gIvFigh7v0SQZ-M4OCz3vZRQPejuzsOj54rMJHnrUL0UFpcTpMNV6pB7BDSbIR8mdqiquepSzPtLKasoCNdCCDd4ZiugBcGAYoJzikV2C0329AJ3v9U9irQUI2xkCDY3QkUqgwi-AWNQ2Fs3Y7AxOYDRbGa_1LeIdEzjYRY3D-Ue6HLP8UaO5ZoepQ5JeO0wA9OiVuBd8B7uR0Lo=
fonte: estadao.com.br | https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHdRjOZou_dyAExDMGfRjTNCge5JZk-TEb2O_xHw9JYVQKvc5xNd8POMjDCynS99h4dBNbOr4er4QL1efUAUN8nzZ5J84L5dXvFZk2Z0PM1d_xSqG_lALLdtK9_x6mV9hZdtGtAdGOquiiQg4ZJyYFgNy0Ac-lURivzK_brm9lT8dCG96vohYdWHlHwJ8ETqa6PMpnm7tpIEaTM3ZY-2Xn6Av_IqFAD3LqthJjzcCJn9kh41TCY438s
fonte: boatos.org | https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQH67Tcb3issnqIxzz7pnRXkjfQ09uO2a09dmaipMls-fv3l4IA04rzZxaSTxCgWA3GwoYWgBS_uvOC7Uqi7wmnQNy0AsJ60csd4eHBfZ5keeWSDlCtsGABtFnUsrjaaUJfFOFiC5CCnylmHHzZMJez6RNM_YwcL9xQ19uIgBx9wx1NDwOe9g_TXPl3m0p1003IsprP2aorY
fonte: iol.pt | https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHjKQ7iie8Isn37i5npPnHLWBWkmFNjr3c-P7jm5HBZL5aPzQNLiXw_kLj_ChVOmYsf3Q_aJdN9d0jhUWi7BtfTYDfLiFRz98bKVs___NKNYghzbE4u4Kd3AmvCtF43S56FQxGT4lrDKsJ5PkUBmvVxlTJeKnlj79SHyV4P92eA5rx036YZDG9y_0KijQKZL8h-737mxHw2XxysffxifNrty5iQ1eq_AodrEzzD
fonte: globo.com | https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHv4-4on4XObm_0uw4PfRFBONA09T46xxSF2l8nzco02khTgJnIxPqO_SRYTPjAigghC2mNsoYR9eCMWxp1Ac3tqLzD04NSyVv0pEeXSs7LLMvEiQoX4M70vm6B8YvffWU=
fonte: portelafm.com.br | https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEuIWZ1iCEa6obcfEHY4u65V0TrZTDscCq6Q3RdBTinfy4KOHFjhcAMRJD7olhqKzeNqcJi94o7alFVlwxS56lXC4RH8NzFpARCX4zm1QUtwRf7iSEAgF8PNga1MiF9AXhm3yHHzPhd0og=
fonte: estadao.com.br | https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHdRjOZou_dyAExDMGfRjTNCge5JZk-TEb2O_xHw9JYVQKvc5xNd8POMjDCynS99h4dBNbOr4er4QL1efUAUN8nzZ5J84L5dXvFZk2Z0PM1d_xSqG_lALLdtK9_x6mV9hZdtGtAdGOquiiQg4ZJyYFgNy0Ac-lURivzK_brm9lT8dCG96vohYdWHlHwJ8ETqa6PMpnm7tpIEaTM3ZY-2Xn6Av_IqFAD3LqthJjzcCJn9kh41TCY438s
fonte: antitesebrazil.com | https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHl7enYTrKyCOCXHtmttERWY10HacxtnmE_QxWAQBDVv-NWwdasNUe48FPLInvJmEc6SIVkdCkoB61QByfj2VHXCRaLzPhMj12i3Z3IwzrWOIljXOfU7Jc9Qv0HGMxHPEOy76qlsT5ntCN6uCzfSzKmGVok9ULJv7Wz5mGbXo_NRs-NBKo_zxPG
fonte: radiometropolitanalitoral.com.br | https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGJxS26zPxCi6VhLNWHSCcWlb5A3hl-DQgvDn1Sfa5mMUjDOHrd2NH__dYoY3KwsZOaLlGSRv8Avi9GVqHhW7XegIuMJDofYz0nI-wHy9IXl4sRdCl0-WHaS3PGVYjvJH5zaVlaYki8UKt3xc3ClSV3nAvMxftfnIkLd0yxgwiq2Y-qzNedDncX_31B7cFaXHFILTA6Nlo_DB8H9LO04t6ceV20xo5cveTvwj14SZXvFacCqAx-nauU0pHIBTC-WsGjMKwIHJPOZ6f_Sonf5EphWXC0dEBQK6DvnQ==
fonte: cnnbrasil.com.br | https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEG325Ovol_L13ClgqYD8ecMrzVTberjYd8sN090dYESE2Sn1H2yOFkac7fybKp-9Z2e_qjxE8IKRuaA_YRFm5Wn9tvYFBcat8oMNW8qElhem3sRVqBE7qK8XrqGyxsyZn6phkIoHIP3Wge4rpbYMK1QWODfpJbMiq4taqIpDiLOwMI4jXOVR8emsHuQf_SsM18lHlHYEaYAJqJYNP1x3cIzeoH
fonte: cnnbrasil.com.br | https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEI772HjQTcc_98DrRNsSUXtNe8H9oT2DULXQ1t274SpKT93s3w_zbLkbpMwbZmjCxus_8Mis_rdUSmaagGSJBpbwRSJK5O2ydLgn5eOImHnfeW6LuIXaTRfuadaUncRnUJCPJCRFukkNgIs2n7FUVKgBIolgYuy2mxMcn_LLngq7p2SlrrqY8oxNdPeTIu5qzc2y57NB9hVbxNDw4Paa9FlYE8ZwmDmR6GiFrH-OFxzctI
prints-cinza/enem-cristianismo.jpg
veredito: incoerente
prints-cinza/torre-eiffel.jpg
veredito: incoerente
prints-cinza/verdadeira-dolar-brasil247.jpg
veredito: confirmado
fonte: bpmoney.com.br | https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGN2DUb4SgeNG2p-P-aM5oLX86xHmqEM9tj7OuNuosE3VL9_eP-M4YiI_dTz9H2qlqpUnU5GdZKxhau5D6heJm93KG6G4-wEbujaRyyMOZ0SAR_6b2JnXxeq5Wh9V_53XVUffhnblDpGXO9GOqq7JN8yLNkwKVYVXlUlK9cACKgDA2kRxOfNZFaDcWuxdR4QVBQ8_fO
fonte: bsky.app | https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQGiithUNrK0kVktEPYD1fffk4IBbQmNXhQDt3nJ1-3AUIC4g-JJsuBjtl9P2s_INcVPzUwAfQH_jf3ye83fXqBEX8sTEWcQhzeLm69kYUP_QVDc6CFcGrNHK8JTPTdtE6qtErkeW8i43H68q8J8ajNCpDoJEjjiFw==
fonte: almanaqueon.com.br | https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHHDCm5J_ATAiA-GOqBEYX5xl-K9FBQwMnv36MHg3dtO3-2QeNk5ybrFF9lqu12i8-yHVogOkp_tPdt2lLX1XpJ-0IAEBxFMFFpc8b0AUr2D0Q=
prints-cinza/verdadeira-lula-diariodopoder.jpg
veredito: confirmado
fonte: globo.com | https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQFv72bJPtBMVcy_IWbhC8WssDY3HbytY9earFcbG69LkTQhNwE4iBZeb4UXCndNZJuqP1V00i5mHMv2tfr4LeKzr3G_itJeL3Xj1qteg3oWArN7hhtHCTG99S7u_E7R7rJkOYBZZ1jQ6w7zdW1m0HZO2sq-MHaW1iSR1oRIzz9WfF3zMmnKoVVlIOJzyq2JYu4VDd6h9Y0sfA50PQ6eH2Nqx0QysPrjwrqjMUteNICbAtypaFZt6wQQ7K81IP1LXqXZvYAvEC8=
fonte: diariodopoder.com.br | https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQHMhj_VW_74T-LlyK5m6pkINSI2EwLM_85zDMd_4yxgsomtyyMUVmFhnJ4ysshQUDiKWJnSHonjC6GL0xXc8udSmo50nshvUDynKcOEQs_oLnhERef7Ghlm5hZVNzVs9eoRIIcj600KQV-NIoOx5yIFEzrGwg0b2HOpBIuz_95ISv_yo4s1xuKvXWvmbNUKzRKh0jNr7rULxW8Bv_KqNg12fjkX9nEEWKcmMZEwYKUa8Xw=
fonte: cnnbrasil.com.br | https://vertexaisearch.cloud.google.com/grounding-api-redirect/AUZIYQEoQIRMUeocAasqwb2eXWwE2GfnbH-OIQ8p1BSWY9pbjDXXtZcj6aFcpJuko5Aeyvc8wtv62Vi3Bl2abdc_aH7sNgW9EfbPLkTQr97Z5m2LvlOfR21eddCfCAj7Jp0htq6MRqizRQppMK__F_h_8B2XpadkY_Pq7jcjfTTO6jL157W3eIM6IYjOeanzyMFSd1arcaNf48o-1or6ecpTcCyk-V0GrHGShB6BSy44lZTK96SzVcxXWlXi
prints-cinza/verdadeira-macron-riotimes.jpg
veredito: confirmado

real	1m48.429s
user	0m8.404s
sys	0m0.264s
```

**onde a saída erra:**
- **o OCR embaralha palavras:** na Torre Eiffel, o Tesseract leu "Paris, ali Tower is going to be demolishei”” next year after lease expiry, due fQ rising complaints!" (em vez de "Eiffel Tower", "demolished", "due to"). o veredito saiu certo porque o modelo entendeu o sentido, mas é o texto embaralhado que chega ao Gemini. a causa provável é o código chamar o Tesseract com `lang='por'`, o modelo de português, num post em inglês.
- **o formato da resposta quebra:** o prompt pede uma linha ("veredito: <rótulo>"), mas no Bolsa Família o modelo escreveu um texto longo e só terminou com "**veredito:** incoerente.", em negrito. numa rodada anterior, com outros prints verdadeiros, o mesmo aconteceu com o post do Macron. a lupa não pode depender desse formato.
- **fontes de pouca confiança:** junto de UOL, Estadão e CNN Brasil, a busca trouxe uma rádio local, sites pequenos (bpmoney, almanaqueon, antitesebrazil) e um post do Bluesky (bsky.app). no Lula, uma das fontes é o próprio Diário do Poder, o site do print.
- **nem sempre há fonte:** ENEM, Torre Eiffel e Macron saíram sem nenhuma fonte, porque o modelo decide se busca ou não.

## 4 · o vídeo

**link:** [va2/tec-video.mp4 no repositório](https://github.com/DaviPac/topicos-avancados-ia/blob/3e9c073cc788564532b2dc9c52b979e79ba09a6d/va2/tec-video.mp4) (abre sem login; [arquivo direto](https://github.com/DaviPac/topicos-avancados-ia/raw/3e9c073cc788564532b2dc9c52b979e79ba09a6d/va2/tec-video.mp4)) · **duração:** 2 min 26 s · **o que aparece:** gravação da tela da minha máquina, com um terminal: o `git log` da branch, com os dois commits (o exemplo oficial, 997c85d, e a alteração mínima, 66fcdcb), a lista dos seis prints, o comando `time .venv/bin/python exemplo.py prints-cinza/*.jpg` e a saída dos seis prints aparecendo.

o vídeo foi regravado em 01/12/2026, depois que entraram os prints verdadeiros, e é uma rodada nova, posterior à do § 3: os seis vereditos são os mesmos (três "incoerente" e três "confirmado"), mas as fontes da busca mudaram (por exemplo, o Macron veio com fontes e o ENEM com uma só), nenhuma resposta saiu em texto longo, e o tempo foi de 2m05s. cortei do vídeo 4 segundos (de 1:57,6 a 2:01,6 da gravação original), em que uma janela do WhatsApp abriu por cima do terminal enquanto a saída aparecia; por isso a saída dá um salto nesse ponto. os comandos foram digitados por um script; o prompt (`davipac@pop-os`) é o usuário e a máquina reais; os comandos e a saída são reais.

## 5 · o que deu certo e o que errou, sem IA

Onde acertou: A técnica conseguiu corretamente decidir se os prints são coerentes ou não, retornando a fonte quando aplicável.  
Onde errou: O OCR acaba embaralhando algumas palavras a depender do idioma, mas sem evidência de que afete a checagem  
Quanto tempo e quanta máquina pediu: As checagens duraram em média 25 segundos cada, e o único processamento no dispositivo do usuário é o OCR, que roda em cerca de 1 segundo  
O que isso muda na ideia: Pode ser interessante ver algum modelo LLM mais rápido para agilizar as checagens.

## 6 · auditoria cega

> uma conversa nova, que não ajudou a fazer esta folha, julga cada item de verificação começando
> de "não passa", abre os links e o diff (prompt no passo 6 do guia). você cola o veredito dela
> aqui, sem editar, e responde, sem IA, item por item.

**o veredito da conversa nova** (a tabela item | passa ou não passa | trecho que prova | o que
encontrei, colada como veio):

**rodada 1 (25/11/2026):**

| item | passa ou não passa | trecho que prova | o que encontrei |
|:--|:--|:--|:--|
| 1. técnica com link, licença e justificativa | **passa** (com ressalvas) | "Gemini, pelo SDK google-genai \| central \| … \| [googleapis/python-genai] \| SDK: Apache-2.0 · modelo: fechado, [termos da Gemini API]" e "Tesseract, pelo pytesseract \| apoio \| … \| Apache-2.0 · Apache-2.0 \| … (alternativas: EasyOCR, PaddleOCR)" | Conferi pelo `gh api` (campo `.license.spdx_id`): googleapis/python-genai = Apache-2.0, tesseract-ocr/tesseract = Apache-2.0, madmaze/pytesseract = Apache-2.0, adaptech-cz/Tesseract4Android = Apache-2.0, e a release 4.9.0 existe. Todos os links abrem com HTTP 200, inclusive os termos da Gemini API. O `google-genai==2.33.0` existe no PyPI. Cada peça nomeia 2 alternativas e diz por que perdem. O `por.traineddata` do repositório tem 1,98 MB, então "2 MB" confere. Ressalvas: (a) "modelos maiores demoram dezenas de vezes mais" e "modelos menores alucinam com frequência" não trazem medição nem fonte, ao contrário do Tesseract; (b) os 1298 ms no S23 não ficaram registrados em lugar nenhum do repositório (não há log, print nem anotação em `code/ocr-android/README.md`): vale só pela palavra da folha; (c) não conferi os 539 MB do PyTorch nem os 195 MB do PaddlePaddle; (d) o link do guia no cabeçalho (`lucassf.pages.dev/ai4good/artefatos/3-tecnologia-base`) dá 404. |
| 2. vídeo rodando a partir do código-fonte | **passa** | "gravação da tela da minha máquina, com um terminal: o `git log` com os dois commits (… 997c85d, e a alteração mínima, 66fcdcb), o comando `time .venv/bin/python exemplo.py prints-cinza/*.jpg` e a saída dos três prints aparecendo" | Não assisti ao vídeo. Extraí 16 quadros do `va2/tec-video.mp4` com ffmpeg, um a cada 6 s. O arquivo tem 94,1 s (= 1 min 34 s, confere) e o link raw/blob do commit 19eadd6 abre sem login (HTTP 200, 937.885 bytes, mesmo tamanho do arquivo local). Os quadros mostram um terminal local em `/home/davipac/.../code/vero`, o `git log --oneline -6` com 997c85d e 66fcdcb, o `set -a && . ../../segredos.env`, o comando e a saída: bolsa-familia com fontes boatos.org e portelafm.com.br, os 3 com "incoerente" e `real 1m15.613s`. Bate com o § 4. O HEAD do vídeo é 828f902, que só altera `va2/tec.md` em relação a 66fcdcb (conferi com `git diff`), então o código que roda é o da alteração mínima. Não é Space nem Colab. Limites: o vídeo não mostra o código (`cat`/diff) e, como a folha admite, os comandos foram digitados por script e o prompt `davi@vero` é forjado. Não dá para provar pelo vídeo que a máquina é do aluno, só pelo caminho `/home/davipac`. |
| 3. alteração mínima de entrada e saída + onde erra + auditoria cega | **não passa** | "**o veredito da conversa nova** … [cole]" e "1. [preencha] 2. [preencha] 3. [preencha]" | O item exige a auditoria cega do § 6 com o veredito colado e a resposta sem IA, item por item. Na folha auditada o § 6 está vazio (placeholders), e só isso já reprova. O resto: abri o diff de 66fcdcb (`gh api …/commits/66fcdcb…`). É um commit só, e o exemplo continua reconhecível (`genai.Client()`, `generate_content`, o mesmo `model='gemini-4-hydrogen'`, `print(response.text)`). A entrada passa a ser 3 prints reais (`sys.argv` + `pytesseract.image_to_string(..., lang='por')`) e a saída passa a ser o veredito com as fontes de `grounding_metadata`. Nada disso é só troca de texto impresso. Mas o commit não muda só a entrada e a saída: (a) liga uma ferramenta nova, `tools=[types.Tool(google_search=...)]`, que muda o comportamento da técnica e não só o I/O; (b) acrescenta Tesseract e Pillow. Além disso, a conversão `Image.convert('L')` que a folha descreve não está em nenhum arquivo do repositório (procurei por `convert('L')`): os prints já entram cinza (modo L, conferido), por um passo que não se reproduz a partir do código. "Como a tecnologia espera" também não tem base, porque o Tesseract aceita imagem colorida. O "onde a saída erra" existe (o OCR embaralha a Torre Eiffel), mas é raso: (1) o próprio código chama `lang='por'` num post em inglês, causa provável do embaralhamento, que a folha não aponta; (2) os 3 vereditos são iguais ("incoerente") e não há nenhum caso verdadeiro na entrada, então a saída não se distingue de um classificador constante; (3) ENEM e Torre Eiffel saíram sem nenhuma fonte, embora o prompt mande buscar na internet, ou seja, o veredito veio sem evidência, e a folha não trata isso como erro; (4) o print da Torre Eiffel já traz a desmentida na legenda ("Several viral posts claimed that the Eiffel Tower … will be demolished … — but"), então "o modelo entendeu o sentido" vale pouco como prova; (5) as fontes mudam entre rodadas (§ 4) e a folha não trata isso como problema. Os dois links de checagem do Bolsa Família (Estadão Verifica e Boatos.org) abrem com HTTP 200. Não conferi se os redirects `vertexaisearch` levam mesmo a eles, nem se o veredito do ENEM está certo. Não rodei o código (regra do pedido). |

**armadilhas do tec-raso em que a folha cai:**

- **§ 6, auditoria cega (anotação 6):** o veredito não está colado e a resposta, item por item, sem IA, está só com "[preencha]". Por ora, a folha não tem auditoria nem resposta.
- **§ 3 e § 5, "funcionou" (anotação 5), em versão parcial:** a folha aponta um erro (o OCR), mas logo o neutraliza ("o veredito saiu certo", "sem evidência de que afete a checagem") e conclui que "a técnica conseguiu corretamente decidir". Com 3 entradas, todas com o mesmo rótulo "incoerente", nenhum caso verdadeiro e 2 vereditos sem nenhuma fonte, o acerto não está demonstrado. O § 5 também não diz que `lang='por'` foi usado num post em inglês.
- **§ 3, a entrada "para garantir que funciona" (anotação 3), em versão atenuada:** a entrada é um dado real do problema (não cai na armadilha principal), mas o print da Torre Eiffel já contém a desmentida na legenda, o que facilita o acerto e não testa a técnica de verdade.
- **§ 1, justificativa sem comparação medida (anotação 1), só em parte:** os links e as licenças estão corretos e as alternativas têm nome. Mas o porquê do Gemini contra o LLM local ("dezenas de vezes mais", "alucinam com frequência") é afirmação sem medição, e o número do Tesseract no celular (1298 ms) não tem registro no repositório.
- **Não cai:** Space/Colab/app pronto (anotação 2), link de commit que não leva a lugar nenhum (anotação 4), `print` que só troca o texto (anotação 4), licença sem nome ou link que não é o repositório (anotação 1).

**a minha resposta, sem IA** (uma linha por item: o que mudei por causa da auditoria, e onde; ou
por que discordo):

1. Foi adicionado nota indicando que o guia está fora do ar. Foi registrado o teste feito no repositório
2. Nada mudou no item 2, pois passou na auditoria
3. Foi adicionado informação da causa do embaralhamento em diferentes idiomas (lang='por'), e nota sobre a conversão de tons de cinza

**rodada 2 (27/11/2026):**

| item | passa ou não passa | trecho que prova | o que encontrei |
|:--|:--|:--|:--|
| 1. técnica com link, licença e justificativa | **passa** (com ressalvas) | "Gemini, pelo SDK google-genai \| central \| … \| [googleapis/python-genai] \| SDK: Apache-2.0 · modelo: fechado, [termos da Gemini API]" e "Tesseract, pelo pytesseract \| apoio \| … \| Apache-2.0 · Apache-2.0 \| … leu um print de 1080 x 2340 em 1298 ms (registro em `code/ocr-android/medicoes.md`). (alternativas: EasyOCR, PaddleOCR)" | Conferi com `gh api repos/<r> --jq .license.spdx_id`: googleapis/python-genai, tesseract-ocr/tesseract, madmaze/pytesseract e adaptech-cz/Tesseract4Android são todos Apache-2.0. A tag 4.9.0 do Tesseract4Android existe, e o `app/build.gradle` usa exatamente `tesseract4android:4.9.0`. Os links das peças e os termos da Gemini API dão HTTP 200. `google-genai==2.33.0` existe no PyPI. Cada peça nomeia 2 alternativas. O `medicoes.md` agora existe (também no remoto, na branch `feature/tec-refeito`), e o `MainActivity.java` de fato imprime "ler o print: … ms". Ressalvas: (a) o registro diz 24/11/2026, mas só entrou no commit fa25615 em 27/11, depois que a rodada 1 apontou a falta. É uma anotação à mão ("anotados pelo aluno"), sem print da tela nem log, então ainda vale pela palavra do aluno; (b) "modelos maiores demoram dezenas de vezes mais" e "modelos menores alucinam com frequência" continuam sem medição nem fonte, e a resposta do aluno ao item 1 não fala disso; (c) não conferi os 539 MB do PyTorch nem os 195 MB do PaddlePaddle; (d) o link do guia no cabeçalho dá 404, como a própria folha admite. |
| 2. vídeo rodando a partir do código-fonte | **passa** | "gravação da tela da minha máquina, com um terminal: o `git log` com os dois commits (o exemplo oficial, 997c85d, e a alteração mínima, 66fcdcb), o comando `time .venv/bin/python exemplo.py prints-cinza/*.jpg` e a saída dos três prints aparecendo" | Não assisti ao vídeo em tempo real. Extraí quadros com ffmpeg (1 a cada 10 s, a 2 por segundo de 86 s até o fim, e o último quadro). O arquivo tem 94,1 s, o que confere com "1 min 34 s". O arquivo do link raw (commit 19eadd6) é idêntico byte a byte ao local (`cmp`, 937.885 bytes) e abre sem login (HTTP 200). Os quadros mostram um terminal em `/home/davipac/.../code/vero`, o `git log --oneline -6` com 997c85d e 66fcdcb (HEAD 828f902, que só altera a folha), o comando e a saída: bolsa-familia com fontes boatos.org e portelafm.com.br, três vezes "incoerente" e `real 1m15.613s`. Tudo bate com o § 4. Não é Space nem Colab nem app pronto. Limites: o vídeo não mostra o código; o prompt `davi@vero` é forjado por script, como a folha admite. Achado: no último quadro, a janela do terminal ("vero-demo") some e aparece por baixo um app de assistente de IA com as instruções da gravação ("Passo 4, o vídeo (com você)… Deixe a saída aparecer") e uma nota sobre o § 3 ("Na checagem, você vai precisar explicar essa decisão"). Isso não reprova o item 2, mas mostra que a gravação foi conduzida por uma IA. |
| 3. alteração mínima de entrada e saída + onde erra + auditoria cega | **não passa** | "**a minha resposta, sem IA** … 3. Foi adicionado informação da causa do embaralhamento em diferentes idiomas (lang='por'), e nota sobre a conversão de tons de cinza" e, no § 5, "A técnica conseguiu corretamente decidir se os prints são coerentes ou não" | A parte mecânica passa. Abri o diff de 66fcdcb (`git show`): é um commit só, e o exemplo continua reconhecível (`genai.Client()`, `generate_content`, `model='gemini-4-hydrogen'`, igual ao README oficial, que conferi via `gh api …/readme`). A entrada são 3 prints reais (`sys.argv` + `pytesseract.image_to_string(..., lang='por')`). A saída é o veredito com as fontes de `grounding_metadata`, e não só troca de texto impresso. Os dois redirects `vertexaisearch` do § 3 dão 302 para as checagens do Estadão Verifica e do Boatos.org, e as duas abrem com HTTP 200. O § 6 agora tem o veredito colado e uma resposta para cada item. O que reprova: (1) a resposta ao item 3 trata só 2 dos pontos da rodada 1 (`lang='por'` e a nota sobre o cinza). Os demais ficam sem mudança e sem discordância: a ferramenta `google_search` acrescentada no commit, os 3 vereditos iguais e nenhum caso verdadeiro, ENEM e Torre Eiffel sem nenhuma fonte, a legenda da Torre Eiffel que já traz a desmentida, as fontes que mudam entre rodadas; (2) o "onde a saída erra" continua neutralizando o próprio erro ("o veredito saiu certo porque o modelo entendeu o sentido"), e o § 5 ficou igual ("corretamente decidir", "sem evidência de que afete a checagem"), embora a rodada 1 tenha apontado essa armadilha; (3) a "nota sobre a conversão" só reescreveu a frase. `convert('L')` continua sem aparecer em nenhum `.py` do repositório (procurei com grep), então o preparo da entrada não se reproduz a partir do código; (4) o "sem IA" da resposta não se sustenta pelo histórico: os commits 9e8629d (resposta) e 4240d93 ("corrige grafia na resposta", que trocou "pasou" por "passou") e o 0684039 (§ 5 "sem IA") têm `Co-Authored-By: Claude`. Não dá para saber quem escreveu o texto, mas a resposta foi editada com IA, ainda que só na grafia. Não rodei o código (regra do pedido) e não conferi se o veredito do ENEM está certo. |

**armadilhas do tec-raso em que a folha cai:**

- **§ 3 e § 5, "funcionou" (anotação 5), em versão parcial, e sem mudança desde a rodada 1:** a folha aponta um erro (o OCR com `lang='por'` num post em inglês), mas logo o neutraliza ("o veredito saiu certo", "sem evidência de que afete a checagem") e conclui que "a técnica conseguiu corretamente decidir". São 3 entradas com o mesmo rótulo "incoerente", nenhum caso verdadeiro e 2 vereditos sem fonte, então o acerto não está demonstrado.
- **§ 6, resposta à auditoria (anotação 6), em versão atenuada:** o veredito está colado e há uma linha por item, mas ela não diz "o que mudou ou por que discorda" para a maior parte dos achados do item 3, nem para a justificativa sem medição do item 1. Funciona como um "concordo" parcial: o aluno corrigiu o que era fácil e ficou calado sobre o resto. Além disso, a resposta "sem IA" foi editada em commit coassinado por IA.
- **§ 3, a entrada "para garantir que funciona" (anotação 3), em versão atenuada:** a entrada é um dado real do problema, mas o print da Torre Eiffel já traz a desmentida na legenda, e nenhum post verdadeiro foi testado. O conjunto facilita o rótulo "incoerente" em vez de testar a técnica.
- **§ 1, justificativa sem comparação medida (anotação 1), só em parte:** links e licenças estão certos e as alternativas têm nome, mas o porquê do Gemini contra o LLM local ("dezenas de vezes mais", "alucinam com frequência") continua sem medição. O número do Tesseract no celular agora tem registro, porém feito à mão e 3 dias depois da data que declara.
- **Não cai:** Space, Colab ou app pronto (anotação 2); link de commit que não leva a lugar nenhum (anotação 4); `print` que só troca o texto (anotação 4); licença sem nome ou link que não é o repositório (anotação 1).

**a minha resposta à rodada 2, sem IA** (uma linha por item):

1. Nada mudou, a medição foi feito a mão, é fato conhecido que modelos pequenos são mais fracos, e o guia continua indisponível.
2. Nada mudou, o item 2 passou sem ressalvas
3. A busca na internet é uma modificação mínima, a entrada contina igual, só adiciona uma camada de confiança a mais quando a checagem não está disponível. Foram adicionados mesma quantidade de casos verdadeiros. A fonte não é requisito obrigatório. A legenda desmentindo um post falso foi censurada para não afetar a checagem. As fontes mudarem entre as rodadas não é problema, fontes diferentes podem abordar a mesma notícia. Conversão para cinza é algo fora da tecnologia atual, a tecnologia já espera prints preparados. Sobre o tom de funcionou, no $3 o veredito sai corretamente pois, tal como uma LLM consegue entender frases com erros de gramática, erros esporádicos podem ser ignorados pelo modelo, ou até podem ser capaz de inferir o que deveria estar no lugar da palavra incorreta. Sobre o $5, está junto do 3, a técnica acertou todos os vereditos. O claude foi utilizado para rodar os comandos, mas tudo "sem IA" foi escrito a mão por mim.
