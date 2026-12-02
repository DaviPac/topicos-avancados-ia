"""Mede, por checagem, os tokens e as buscas que o exemplo.py gasta (para o custo do flx).

Mesmo OCR, modelo, prompt e ferramenta de busca do exemplo.py; só acrescenta a medição.
Uso: .venv/bin/python medir_uso.py prints-cinza/*.jpg
"""
import sys
import time

from google import genai
from google.genai import types
from PIL import Image
import pytesseract

client = genai.Client()

print('print | s | entrada | saída | pensamento | total | buscas | veredito')
for imagem in sys.argv[1:]:
    texto = pytesseract.image_to_string(Image.open(imagem), lang='por')
    inicio = time.monotonic()
    response = client.models.generate_content(
        model='gemini-4-hydrogen',
        contents='Busque na internet e diga se o post abaixo é: confirmado, incoerente '
                 'ou não tem certeza. Responda em uma linha: "veredito: <rótulo>".\n\n' + texto,
        config=types.GenerateContentConfig(tools=[types.Tool(google_search=types.GoogleSearch())]),
    )
    segundos = time.monotonic() - inicio
    uso = response.usage_metadata
    busca = response.candidates[0].grounding_metadata
    consultas = (busca.web_search_queries or []) if busca else []
    ultima = (response.text or '').strip().splitlines()[-1:] or ['']
    print(f'{imagem} | {segundos:.1f} | {uso.prompt_token_count} | {uso.candidates_token_count} | '
          f'{uso.thoughts_token_count} | {uso.total_token_count} | {len(consultas)} | {ultima[0][:40]}')
