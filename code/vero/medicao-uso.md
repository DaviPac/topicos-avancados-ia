# medição de tokens e buscas por checagem

rodada de 02/12/2026, `medir_uso.py` nos seis prints (mesmo OCR, modelo, prompt e busca do `exemplo.py`), para o custo do § 2 do [flx](../../va2/flx.md). saída colada como veio:

```text
$ .venv/bin/python medir_uso.py prints-cinza/*.jpg
print | s | entrada | saída | pensamento | total | buscas | veredito
prints-cinza/bolsa-familia.jpg | 25.8 | 441 | 191 | 2894 | 3526 | 0 | veredito: incoerente
prints-cinza/enem-cristianismo.jpg | 23.7 | 389 | 158 | 2848 | 3395 | 0 | veredito: incoerente
prints-cinza/torre-eiffel.jpg | 7.7 | 365 | 44 | 919 | 1328 | 0 | veredito: incoerente
prints-cinza/verdadeira-dolar-brasil247.jpg | 20.0 | 400 | 140 | 1762 | 2302 | 0 | veredito: confirmado
prints-cinza/verdadeira-lula-diariodopoder.jpg | 17.9 | 397 | 95 | 2415 | 2907 | 2 | veredito: confirmado
prints-cinza/verdadeira-macron-riotimes.jpg | 29.5 | 404 | 247 | 2076 | 2727 | 0 | veredito: confirmado
```
