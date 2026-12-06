#!/usr/bin/env python3
"""Pincel do Blockbench, acionado pela ponte.

Pinta no Blockbench os desenhos de desenhos.py e recorta as capturas do editor.
Cada pixel e dado por um toque de pincel de 1 pixel; uma chamada carrega todos os
pixels de uma mesma cor.

Tres regras da ponte, aprendidas na pratica:
- a textura criada em branco so sai no tamanho do projeto (16 x 16), entao a tela
  de 32 x 32 vai como imagem vazia por data URL e e pintada depois;
- o pincel de tamanho 1 pinta exatamente o pixel pedido;
- cada pixel de uma textura de 32 vale meia unidade nas coordenadas de textura.
"""
from __future__ import annotations

import base64
import io
import re
from pathlib import Path

from PIL import Image, ImageChops

import desenhos
from ponte import Ponte, PonteError, imagens

PAPEL = (226, 216, 204)  # o papel cinza-quente das pranchas


def imagem_do_desenho(linhas: list[str]) -> Image.Image:
    """A imagem que o desenho deve produzir, para conferir o que foi pintado."""
    img = Image.new("RGB", (desenhos.N, desenhos.N))
    img.putdata([
        tuple(int(desenhos.PALETA[s][i:i + 2], 16) for i in (1, 3, 5))
        for linha in linhas for s in linha
    ])
    return img


def pintar(ponte: Ponte, nome: str, linhas: list[str]) -> tuple[Image.Image, int]:
    """Pinta o desenho numa textura nova e devolve o que o Blockbench gravou,
    junto com a quantidade de pixels diferentes do desenho (zero e o esperado)."""
    desenhos.conferir(nome, linhas)
    tela = io.BytesIO()
    Image.new("RGBA", (desenhos.N, desenhos.N), (0, 0, 0, 255)).save(tela, format="PNG")
    ponte.text(
        "create_texture", name=nome, width=desenhos.N, height=desenhos.N,
        data="data:image/png;base64," + base64.b64encode(tela.getvalue()).decode("ascii"),
    )
    por_cor: dict[str, list] = {}
    for y, linha in enumerate(linhas):
        for x, simbolo in enumerate(linha):
            por_cor.setdefault(desenhos.PALETA[simbolo], []).append({"x": x, "y": y})
    for cor, pontos in por_cor.items():
        ponte.text(
            "paint_with_brush", texture_id=nome, coordinates=pontos, connect_strokes=False,
            brush_settings={"size": 1, "shape": "square", "color": cor, "opacity": 255, "softness": 0},
        )
    dados = imagens(ponte.call("get_texture", texture=nome))[0][1]
    obtida = Image.open(io.BytesIO(dados)).convert("RGB")
    if obtida.size != (desenhos.N, desenhos.N):
        raise PonteError(f"a textura {nome} veio com {obtida.size}, esperado {(desenhos.N, desenhos.N)}")
    diferentes = sum(a != b for a, b in zip(obtida.getdata(), imagem_do_desenho(linhas).getdata()))
    return obtida, diferentes


def id_do_cubo(resposta: str) -> str:
    """Extrai o identificador do cubo da resposta de place_cube."""
    achado = re.search(r"ID ([0-9a-f-]{36})", resposta)
    if not achado:
        raise PonteError(f"resposta de place_cube sem identificador: {resposta[:120]}")
    return achado.group(1)


def capturar(ponte: Ponte, caminho: Path) -> Image.Image:
    """Grava a captura do editor e devolve o bloco recortado sobre o papel das pranchas."""
    for _, dados in imagens(ponte.call("capture_screenshot")):
        caminho.write_bytes(dados)
    img = Image.open(caminho).convert("RGB")
    fundo = img.getpixel((2, 2))
    mascara = ImageChops.difference(img, Image.new("RGB", img.size, fundo)).convert("L").point(lambda v: 255 if v > 16 else 0)
    caixa = mascara.getbbox()
    if not caixa or (caixa[0] <= 1 and caixa[1] <= 1 and caixa[2] >= img.width - 2):
        caixa = (img.width // 4, img.height // 5, 3 * img.width // 4, 4 * img.height // 5)
    m = 14
    corte = img.crop((max(0, caixa[0] - m), max(0, caixa[1] - m),
                      min(img.width, caixa[2] + m), min(img.height, caixa[3] + m)))
    recorte = Image.new("RGB", corte.size, PAPEL)
    recorte.paste(corte, (0, 0), ImageChops.difference(corte, Image.new("RGB", corte.size, fundo)).convert("L").point(lambda v: 255 if v > 12 else 0))
    return recorte
