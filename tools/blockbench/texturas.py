#!/usr/bin/env python3
"""Texturas em pixel art (16 x 16) dos blocos, geradas por codigo.

Cada funcao devolve uma imagem Pillow 16 x 16, sempre igual para a mesma semente.
As cores vem da paleta medida nas pranchas (catalogo/BLOCOS.md); as formas, das
pranchas de cada bloco. As texturas sao carregadas no Blockbench pela ponte,
em criar_fontes.py, e podem ser retocadas ali a mao.

Uso, a partir da raiz do repositorio:

    python tools/blockbench/texturas.py [pasta]

Grava um PNG por textura e uma folha de contato (folha.png) ampliada seis vezes.
"""
from __future__ import annotations

import math
import random
import sys
from pathlib import Path

from PIL import Image

L = 16

# Paleta medida nas pranchas do M1.
PEDRA = ["#555256", "#66636A", "#716E74", "#8C898D"]
CARVAO = "#2D2A2C"
JUNTA_ESCURA = "#3D3A3F"
JUNTA_CLARA = "#8F8A86"
PATINA = ["#47737E", "#55808F", "#6391A2", "#7FAABD"]
LICHEN = "#A5B5B0"
NEVE = "#E5EBE9"
CAL = ["#ACA4A4", "#BAB2B2", "#C4BCBC", "#CBC6C8"]


def hx(texto: str) -> tuple[int, int, int]:
    texto = texto.lstrip("#")
    return tuple(int(texto[i : i + 2], 16) for i in (0, 2, 4))


def mistura(a, b, t: float):
    return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(3))


def fator(cor, f: float):
    return tuple(max(0, min(255, int(round(c * f)))) for c in cor)


def rampa(tons: list[str], t: float):
    i = max(0, min(len(tons) - 1, int(t * len(tons))))
    return hx(tons[i])


def _h(ix: int, iy: int, semente: int, celulas: int) -> float:
    """Valor pseudoaleatorio de um no da malha, repetivel no periodo de 16 pixels."""
    n = ((ix % celulas) * 73856093) ^ ((iy % celulas) * 19349663) ^ (semente * 83492791)
    n = ((n ^ (n >> 13)) * 1274126177) & 0xFFFFFFFF
    n ^= n >> 16
    return n / 0xFFFFFFFF


def valor(x: int, y: int, semente: int, celula: int = 4) -> float:
    """Ruido de valor suave, que repete nas bordas do quadrado de 16."""
    celulas = L // celula
    fx, fy = x / celula, y / celula
    x0, y0 = int(fx), int(fy)
    tx, ty = fx - x0, fy - y0
    tx, ty = tx * tx * (3 - 2 * tx), ty * ty * (3 - 2 * ty)
    a, b = _h(x0, y0, semente, celulas), _h(x0 + 1, y0, semente, celulas)
    c, d = _h(x0, y0 + 1, semente, celulas), _h(x0 + 1, y0 + 1, semente, celulas)
    return (a * (1 - tx) + b * tx) * (1 - ty) + (c * (1 - tx) + d * tx) * ty


def acaso(x: int, y: int, semente: int) -> float:
    return _h(x, y, semente, L)


def _disto(a: float, b: float) -> float:
    d = abs(a - b)
    return min(d, L - d)


# ---------------------------------------------------------------- Pedra do Limiar


def pedra(semente: int = 11) -> Image.Image:
    """Pedra do Limiar: bloco bruto de griote, com marcas de cinzel."""
    img = Image.new("RGB", (L, L))
    px = img.load()
    for y in range(L):
        for x in range(L):
            n = 0.62 * valor(x, y, semente, 4) + 0.38 * valor(x, y, semente + 7, 2)
            cor = rampa(PEDRA, n)
            r = acaso(x, y, semente + 99)
            if r < 0.05:
                cor = mistura(cor, hx("#7A6A5E"), 0.6)  # floco quente
            elif r > 0.96:
                cor = mistura(cor, hx("#8C898D"), 0.6)
            px[x, y] = cor
    for cx, cy in ((3, 3), (11, 9)):  # marcas de cinzel: traço diagonal curto
        for i in range(3):
            x, y = (cx + i) % L, (cy + i) % L
            px[x, y] = fator(px[x, y], 1.16)
            px[x, (y + 1) % L] = fator(px[x, (y + 1) % L], 0.8)
    return img


def pedra_topo() -> Image.Image:
    """Face de cima da Pedra do Limiar: a mesma pedra com poeira de cinza clara."""
    img = pedra()
    px = img.load()
    for y in range(L):
        for x in range(L):
            if acaso(x, y, 311) < 0.24:
                px[x, y] = mistura(px[x, y], hx("#9A979B"), 0.7)
    return img


def pedra_lisa() -> Image.Image:
    """Pedra polida para a face de cima dos blocos talhados."""
    img = Image.new("RGB", (L, L))
    px = img.load()
    for y in range(L):
        for x in range(L):
            px[x, y] = rampa(PEDRA[1:], 0.45 + 0.5 * valor(x, y, 23, 4))
    return img


def pedregulho(semente: int = 22) -> Image.Image:
    """Pedregulho do Limiar: seixo angulosos encaixados em junta escura."""
    rn = random.Random(semente)
    nucleos = [(rn.uniform(0, L), rn.uniform(0, L), rn.uniform(0, 1)) for _ in range(7)]
    img = Image.new("RGB", (L, L), hx(JUNTA_ESCURA))
    px = img.load()
    for y in range(L):
        for x in range(L):
            ordem = sorted(
                (math.hypot(_disto(x + 0.5, sx), _disto(y + 0.5, sy)), t, sx, sy)
                for sx, sy, t in nucleos
            )
            (d0, t, sx, sy), (d1, _, _, _) = ordem[0], ordem[1]
            if d1 - d0 < 0.8:
                continue  # junta
            cor = rampa(PEDRA, 0.2 + 0.72 * t)
            if d1 - d0 < 1.9 and y < sy:
                cor = fator(cor, 1.14)  # borda superior iluminada
            if d1 - d0 < 1.9 and (x > sx or y > sy):
                cor = fator(cor, 0.9)  # borda inferior em sombra
            if acaso(x, y, semente + 5) < 0.04:
                cor = mistura(cor, hx("#7A6A5E"), 0.6)
            px[x, y] = cor
    return img


def _tijolos(semente: int = 33) -> Image.Image:
    """Quatro cursos de tijolos com junta clara, sem dano."""
    img = Image.new("RGB", (L, L), hx(JUNTA_CLARA))
    px = img.load()
    rn = random.Random(semente)
    for curso in range(4):
        y0 = curso * 4
        desloc = 0 if curso % 2 == 0 else 4
        for b in range(3):
            x0 = desloc + (b - 1) * 8
            tom = rn.uniform(-0.07, 0.07)
            for dy in range(3):
                for dx in range(7):
                    x, y = (x0 + dx) % L, y0 + dy
                    n = 0.47 + tom + (valor(x, y, semente, 2) - 0.5) * 0.3
                    cor = rampa(PEDRA, n)
                    if dy == 0:
                        cor = fator(cor, 1.07)
                    if dy == 2:
                        cor = fator(cor, 0.9)
                    px[x, y] = cor
    for y in range(L):
        for x in range(L):
            if px[x, y] == hx(JUNTA_CLARA) and acaso(x, y, semente + 1) < 0.14:
                px[x, y] = hx("#6B6764")  # lascas na junta
    return img


def _fenda(px, pontos: list[tuple[int, int]], escuro=hx(CARVAO)) -> None:
    for x, y in pontos:
        x, y = x % L, y % L
        px[x, (y + 1) % L] = fator(px[x, (y + 1) % L], 1.18)  # lábio iluminado
        px[x, y] = escuro


def tijolos() -> Image.Image:
    return _tijolos()


def tijolos_trincados() -> Image.Image:
    img = _tijolos(33)
    px = img.load()
    _fenda(px, [(11, 0), (11, 1), (10, 2), (10, 3), (9, 4), (9, 5), (8, 6), (8, 7), (7, 8), (7, 9), (6, 10), (6, 11), (5, 12), (5, 13), (4, 14), (4, 15)])
    for y in range(13, 16):  # canto quebrado
        for x in range(0, 16 - y + 1):
            px[x, y] = hx(JUNTA_ESCURA) if x == 16 - y else fator(px[x, y], 0.86)
    return img


def _mascara_cruz() -> list[list[bool]]:
    m = [[False] * L for _ in range(L)]
    for x0, x1, y0, y1 in ((6, 9, 1, 14), (2, 13, 5, 8), (5, 10, 1, 2), (5, 10, 13, 14), (2, 3, 4, 9), (12, 13, 4, 9)):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                m[y][x] = True
    return m


def talhados_cruz() -> Image.Image:
    """Tijolos do Limiar talhados: cruz fúnebre em relevo, sulco em volta."""
    img = pedra_lisa()
    px = img.load()
    m = _mascara_cruz()
    for y in range(L):
        for x in range(L):
            dentro = m[y][x]
            cima, baixo = m[y - 1][x], m[(y + 1) % L][x]
            esquerda, direita = m[y][(x - 1) % L], m[y][(x + 1) % L]
            if dentro:
                if not cima or not esquerda:
                    px[x, y] = fator(px[x, y], 1.3)  # aresta superior iluminada
                elif not baixo or not direita:
                    px[x, y] = fator(px[x, y], 0.78)  # aresta inferior em sombra
                else:
                    px[x, y] = fator(px[x, y], 1.14)
            elif not (cima and baixo and direita and esquerda):
                px[x, y] = hx(JUNTA_ESCURA)  # sulco em volta da cruz
            else:
                px[x, y] = fator(px[x, y], 0.86)  # pedra de fundo, mais escura
    return img


def com_patina() -> Image.Image:
    """Tijolos do Limiar com pátina: verdete e líquen nas juntas."""
    img = _tijolos(33)
    px = img.load()
    base = img.copy().load()
    junta = hx(JUNTA_CLARA)
    for y in range(L):
        for x in range(L):
            perto = any(
                base[(x + dx) % L, (y + dy) % L] == junta or base[(x + dx) % L, (y + dy) % L] == hx("#6B6764")
                for dx, dy in ((0, 0), (1, 0), (-1, 0), (0, 1), (0, -1))
            )
            r = acaso(x, y, 77)
            if base[x, y] == junta and r < 0.4 or perto and r < 0.18 or r > 0.965:
                px[x, y] = rampa(PATINA, acaso(x, y, 78))
            elif acaso(x, y, 79) < 0.05:
                px[x, y] = mistura(px[x, y], hx(LICHEN), 0.7)
    return img


def _laje(semente: int = 44) -> Image.Image:
    """Laje do Caminho: quatro lajes de pavimento com juntas escuras."""
    img = Image.new("RGB", (L, L), hx("#4B484D"))
    px = img.load()
    rn = random.Random(semente)
    for oy in (0, 8):
        for ox in (0, 8):
            tom = rn.uniform(-0.06, 0.06)
            for dy in range(7):
                for dx in range(7):
                    x, y = (ox + dx + 1) % L, (oy + dy + 1) % L
                    n = 0.5 + tom + (valor(x, y, semente, 4) - 0.5) * 0.4
                    cor = mistura(rampa(PEDRA[2:] + ["#9A979B"], n), hx("#9A908B"), 0.22)
                    if dx == 0 or dy == 0:
                        cor = fator(cor, 1.05)
                    if dx == 6 or dy == 6:
                        cor = fator(cor, 0.92)
                    px[x, y] = cor
    return img


def laje() -> Image.Image:
    return _laje()


def laje_gasta() -> Image.Image:
    """Laje do Caminho desgastada: laje rachada, cavidades e neve nas juntas."""
    img = _laje(44)
    px = img.load()
    _fenda(px, [(3, 1), (3, 2), (4, 3), (4, 4), (3, 5), (3, 6), (2, 7)], escuro=hx("#555256"))
    for cx, cy in ((12, 4), (4, 12), (12, 12)):  # cavidades gastas
        px[cx, cy] = fator(px[cx, cy], 0.87)
        px[(cx + 1) % L, cy] = fator(px[(cx + 1) % L, cy], 0.93)
    junta = hx("#4B484D")
    for y in range(L):
        for x in range(L):
            if px[x, y] == junta and acaso(x, y, 45) < 0.5:
                px[x, y] = hx("#D1DBE0")  # neve acumulada
            elif acaso(x, y, 46) < 0.035:
                px[x, y] = mistura(px[x, y], hx(NEVE), 0.6)
    return img


# ---------------------------------------------------------------- registro

TEXTURAS: dict[str, callable] = {
    "pedra": pedra,
    "pedra_topo": pedra_topo,
    "pedra_lisa": pedra_lisa,
    "pedregulho": pedregulho,
    "tijolos": tijolos,
    "tijolos_trincados": tijolos_trincados,
    "talhados_cruz": talhados_cruz,
    "com_patina": com_patina,
    "laje": laje,
    "laje_gasta": laje_gasta,
}


def principal(argv: list[str] | None = None) -> int:
    pasta = Path(argv[0]) if argv else Path("test-work/blockbench/texturas")
    pasta.mkdir(parents=True, exist_ok=True)
    nomes = list(TEXTURAS)
    for nome in nomes:
        TEXTURAS[nome]().save(pasta / f"{nome}.png")
    folha = Image.new("RGB", (len(nomes) * (L * 6 + 6) + 6, L * 6 + 12), (226, 216, 204))
    for i, nome in enumerate(nomes):
        folha.paste(TEXTURAS[nome]().resize((L * 6, L * 6), Image.Resampling.NEAREST), (6 + i * (L * 6 + 6), 6))
    folha.save(pasta / "folha.png")
    print(f"{len(nomes)} texturas em {pasta}")
    return 0


if __name__ == "__main__":
    sys.exit(principal(sys.argv[1:]))
