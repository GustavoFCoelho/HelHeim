#!/usr/bin/env python3
"""Desenhos pixel a pixel das texturas dos blocos: 32 linhas de 32 pixels, feitos a mao.

Cada textura e uma lista de 32 linhas. Uma linha escrita entre aspas simples e
lida em notacao de corridas: um simbolo seguido de um numero, como "d3 e f2",
significa tres pixels d, um pixel e e dois pixels f. Sem numero, vale um pixel.
A soma da linha tem de dar 32; se nao der, o erro aparece ao importar.

Os simbolos sao cores de PALETA. As da pedra e dos tijolos foram medidas na
elevacao da prancha b01-03 e nas pranchas da familia. Nada aqui e ruido: cada
linha foi escrita pixel a pixel.

Receita aprovada pelo responsavel em 6/12/2026: face lisa, 32 x 32, desenho como
esta (os Tijolos do Limiar foram a amostra aprovada).

Uma textura pode derivar de outra por uma lista explicita de trocas (coordenada
por coordenada), como a pedra com poeira de cinza ou os tijolos com a fenda.
"""
from __future__ import annotations

import re

N = 32

PALETA = {
    # argamassa
    ".": "#B7A89E",  # clara
    ":": "#96867F",  # meia-sombra
    # pedra e tijolo: cinza-azulado do escuro para o claro
    "a": "#353235",
    "b": "#444044",
    "c": "#4D494F",
    "d": "#5B565C",
    "e": "#696265",
    "f": "#7D7373",
    "g": "#8C898D",
    "h": "#9A979B",
    # laje: cinza palido
    "i": "#A7A3A8",
    "j": "#B3AEA8",
    "k": "#C4BCBC",
    # manchas
    "r": "#605250",  # castanho
    "s": "#6E5C50",  # castanho claro
    "t": "#5F737D",  # azul-acinzentado
    "u": "#8399A2",  # azul palido
    "v": "#A89A93",  # palha clara
    # patina e liquen
    "A": "#47737E",
    "B": "#55808F",
    "C": "#6391A2",
    "D": "#7FAABD",
    "w": "#A5B5B0",
    # neve
    "l": "#D1DBE0",
    "m": "#E5EBE9",
}

_CORRIDA = re.compile(r"([^\s\d])(\d*)")


def L(notação: str) -> str:
    """Le uma linha em notacao de corridas e devolve os 32 pixels."""
    linha = ""
    for simbolo, vezes in _CORRIDA.findall(notação):
        assert simbolo in PALETA, f"simbolo {simbolo!r} fora da paleta"
        linha += simbolo * int(vezes or 1)
    assert len(linha) == N, f"linha com {len(linha)} pixels em {notação!r}"
    return linha


def conferir(nome: str, linhas: list[str]) -> list[str]:
    assert len(linhas) == N, f"{nome}: {len(linhas)} linhas, esperado {N}"
    for y, linha in enumerate(linhas):
        assert len(linha) == N, f"{nome}: linha {y} com {len(linha)} pixels"
        assert set(linha) <= set(PALETA), f"{nome}: linha {y} com {set(linha) - set(PALETA)}"
    return linhas


def com_trocas(base: list[str], trocas: dict[tuple[int, int], str]) -> list[str]:
    """Copia a textura trocando so os pixels listados, um a um."""
    grade = [list(linha) for linha in base]
    for (x, y), simbolo in trocas.items():
        grade[y][x] = simbolo
    return ["".join(linha) for linha in grade]


# ------------------------------------------------------------------ Pedra do Limiar

# Pedra bruta: tres faixas horizontais (linhas 8, 14, 21 e 26 mais escuras),
# duas marcas de cinzel (traços diagonais curtos, a esquerda em cima e à direita
# embaixo) e flocos quentes e frios.
# A pedra da prancha é cinza média; com os tons medidos o primeiro desenho saiu
# escuro na prévia, então a pedra inteira sobe um tom da paleta.
_CLARA = str.maketrans({"a": "b", "b": "c", "c": "d", "d": "e", "e": "f", "f": "g", "g": "h"})


def _clara(linha: str) -> str:
    return linha.translate(_CLARA)


PEDRA = conferir("pedra", [_clara(L(l)) for l in [
    "f2 g4 f g6 e g5 f g7 e g4",  # 0  borda de cima, clara
    "e3 d2 e4 f d5 e2 d4 f e3 d4 e3",
    "d2 e3 d5 c d2 e d6 e2 d3 e d6",
    "d4 c2 d3 e2 d4 r d3 e2 d5 c d5",
    "d3 f d4 e d3 c2 d4 e d4 e2 d7",  # 4  cinzel
    "d3 a f d6 e d5 c d4 e d5 e4",  # 5  cinzel
    "d4 a f d7 e2 d4 c d6 e d5",  # 6  cinzel
    "d5 a f d5 e d6 c2 d4 e2 d5",  # 7  cinzel
    "d6 a d3 c d5 e d4 b c2 d5 e3",  # 8  faixa
    "c2 d3 e2 d4 c d3 t d4 e d3 c d7",
    "d3 e d4 e d3 c2 d5 e2 d3 c d7",
    "c3 d4 e2 d5 r d4 e d3 c2 d7",
    "d5 e2 d3 c d6 e d4 t d3 e2 d4",
    "e d4 c2 d5 e d3 r d5 e2 d4 e4",
    "d4 b d5 c2 d3 e d6 c d5 e4",  # 14  faixa
    "c d4 e d3 c3 d5 e2 d4 c d8",
    "d3 c2 d5 e d4 c d6 e d3 c d5",
    "d6 e2 d4 c d8 f d2 e2 d3 c3",  # 17  cinzel
    "d6 e d4 c2 d7 a f d2 e d7",  # 18  cinzel
    "d7 e d4 c d6 a f d3 e2 d6",  # 19  cinzel
    "d8 e d3 c2 d4 a f d4 e d7",  # 20  cinzel
    "d5 c2 d5 b d4 e d5 c d8",  # 21  faixa
    "c2 d5 e d3 c2 d6 e2 d4 c d6",
    "d4 c d6 e2 d3 c3 d5 e d3 c4",
    "d3 e2 d5 c d4 r d6 e d3 c d5",
    "c d6 e d4 c2 d5 t d3 e d4 c4",
    "d5 b d4 c2 d5 e d4 c d5 e d3",  # 26  faixa
    "c2 d4 e2 d3 c d6 e d4 c2 d7",
    "d3 c2 d5 e d4 c d5 e2 d3 c d5",
    "c d5 e d3 c2 d4 r d5 e d3 c d5",
    "d2 c3 d4 e d5 c2 d4 e d3 c d6",
    "c3 d2 c4 d3 c2 d5 c d3 c2 d3 c4",  # 31  borda de baixo, escura
]])

# Face de cima: a mesma pedra com poeira de cinza clara, pincelada a mao.
PEDRA_TOPO = com_trocas(PEDRA, {
    (1, 2): "i", (2, 2): "i", (9, 4): "i", (10, 4): "i", (15, 3): "i", (22, 2): "i", (23, 2): "i",
    (27, 5): "i", (5, 9): "i", (6, 9): "i", (18, 10): "i", (19, 10): "i", (25, 12): "i",
    (12, 15): "i", (13, 15): "i", (3, 19): "i", (16, 20): "i", (17, 20): "i", (24, 22): "i",
    (9, 24): "i", (10, 24): "i", (28, 25): "i", (14, 28): "i", (20, 29): "i", (6, 30): "i",
    (4, 3): "h", (13, 6): "h", (21, 7): "h", (8, 13): "h", (26, 17): "h", (11, 22): "h", (23, 27): "h",
})

# Pedra lisa: a mesma pedra sem cinzel e sem faixas marcadas, para fundo de relevo.
PEDRA_LISA = [linha.translate(str.maketrans({"a": "c", "b": "c", "f": "e", "g": "f", "r": "d", "t": "d"})) for linha in PEDRA]

# Pedregulho: oito seixos encaixados. Ultima linha e ultima coluna sao junta,
# para o desenho fechar quando os blocos se encostam.
# Os seixos sobem dois tons, como a pedra: a prévia sombreia as faces laterais.
# As juntas ficam cinza-escuras, não pretas.
_SEIXO = str.maketrans({"a": "c", "b": "c", "c": "d", "d": "e", "e": "f", "f": "g", "g": "h"})
_CASTANHO = {(x, y): "s" for x, y in [
    (2, 3), (3, 3), (2, 4), (14, 5), (15, 5), (20, 13), (21, 13), (27, 18), (4, 16), (5, 16), (24, 26), (9, 27),
]}


def _seixo(linha: str) -> str:
    return linha.translate(_SEIXO)


PEDREGULHO = conferir("pedregulho", [_seixo(L(l)) for l in [
    "e2 d4 e d3 a f e4 d3 e2 a e d3 c d4 a",  # 0
    "d3 e2 d5 e a e3 d4 f d2 a d c2 d3 c d a",
    "d2 e3 d4 e d a d3 e2 d4 a d2 c d3 r d2 a",
    "d4 e d4 r a e d4 e2 d3 e a c2 d3 c d2 a",
    "d3 r d3 e d2 a d2 e3 d2 e2 d a d c d3 r d3 a",  # 4
    "d2 e d5 c a d4 e2 d f d4 a d2 c2 d4 a",
    "d3 c d4 e a e d4 c d2 e d2 a d3 c d2 e d2 a",
    "d2 e d3 c d3 a d3 e d2 c d2 a e d2 r d3 c d2 a",
    "d4 e d3 c d a d2 c d3 e d3 a d c2 d5 c a",  # 8
    "c d3 c d3 c a c d2 c d3 e d3 a c d2 c2 d3 c a",
    "a32",  # 10  junta
    "e d3 c d2 a f e3 d2 f2 a f2 e3 d f d a f e2 d r a",  # 11
    "d2 c d4 e a e d3 r d2 e a e2 d4 e a e d r d2 a",
    "d c2 d3 t d a d2 e d3 c a d2 e d3 f e d a d r d2 a",  # 13
    "c d3 t d2 a d3 e2 d2 r a e d3 e d f d a d2 r d2 a",
    "d2 c d2 t d a d4 c d3 e a d e2 d3 e d a c d2 r a",  # 15
    "c d3 c d2 t a d2 e d3 c d a d3 e d f d a d c d r d a",
    "c d2 c d3 e a c d3 c d2 a d2 c d2 e d2 a c2 d r d a",
    "c d3 c d2 a d c2 d4 e a c d3 c d2 e d a b d c d a",  # 18
    "c2 d2 c d2 a c d3 c2 d3 a c d3 c d2 a c d2 c d a",
    "c d2 c2 d3 a c2 d2 c d2 a c d2 c d4 a c d c d2 a",
    "b c d3 c2 a b c2 d4 c a b c d2 c d3 c a b c d c a",  # 21
    "a32",  # 22  junta
    "f e4 d3 e2 d3 a e d3 c d3 e a f e2 d u d2 a",  # 23
    "e3 d2 e d3 f d2 a d3 e d3 c d2 a e d3 u d2 a",
    "e d3 f d2 e d5 a d2 c d2 e d2 a d3 u d2 e d a",
    "d2 e d3 f2 d5 a c2 d3 c d3 a d2 u2 d3 a",  # 26
    "d3 e d2 e d f d3 a c d2 c d4 e a d c d2 u d3 a",
    "d4 c d3 e d4 a c2 d c2 d3 e a c d2 u d3 a",
    "d2 c d3 c d5 a c d2 c d4 c2 a c2 d u d3 a",  # 29
    "c d2 c d3 c d4 c a b c2 d c d3 a b c d c d3 c a",
    "a32",  # 31  junta
]])
PEDREGULHO = com_trocas(PEDREGULHO, _CASTANHO)

# Tijolos: a amostra aprovada. Quatro cursos de oito pixels (sete de tijolo e um
# de argamassa nas linhas 7, 15, 23 e 31), juntas verticais em posicoes diferentes
# em cada curso, lascas de argamassa nos cantos.
TIJOLOS = conferir("tijolos", [
    "effeeeuuefeee.:ddddddddd:eeeedee",  # 0
    "ddrrdddeeeddd.cuuucccccc:deeeedd",  # 1
    "ddddddddeeedd.ccuuccddcc:ededddr",  # 2
    "ddddddddddaaa.ccdddffccc.dddddrr",  # 3
    "deeeeedddddbb:ccddddcccb.drrdddd",  # 4
    "ddeeecccccccc:cccbcccbbb.dfeeeee",  # 5
    ".ccccccbccccc:bbbbbbbbbb.ccccccc",  # 6
    "..::.....::......:::.....::.....",  # 7
    "ddd.:dddddddddddd:effffffff:dddd",  # 8
    "ddd.crrcccccddccc:effffeeee.dddd",  # 9
    "edd.ccrrccccccccc.eeeeefffe.dedd",  # 10
    "ddd.cccccsssddccc:feereeeee:dddd",  # 11
    "ddd.cccccccddbbbb.eeeeeeeeb.dddd",  # 12
    "ddd:cbbcccccccbba.eeeaddeee.dddd",  # 13
    "ccc:bbbbbbbbbbbb:.ddeeeeeee:cccc",  # 14
    "::.....::......:::.......::.....",  # 15
    "cccccccc:.fffffeeeeeee:ccccccccc",  # 16
    "cctcccttt:eerrseeeeeee.ccccctttt",  # 17
    "ctttucccc.eerrreeefffe:ccctttuuu",  # 18
    "ccttucccc:eeeffeeeeffe.ccttuuccc",  # 19
    "ccccccccb.eeeeeeeeeeea:ccccccccc",  # 20
    "cccccccbb:eddfeeeedeee.cccccccbb",  # 21
    "bbbbbbbbb.:ddddddddddd:bbbbbbbbb",  # 22
    "..::......:::.......::.....:::..",  # 23
    "eeeee.dddddddddddd::ccuuucccc.ee",  # 24
    "evddd:ddrrrddddddbb.ccuuuuccb:ee",  # 25
    "ddddd.dddrrddddbbbb:ccdddcccb.dd",  # 26
    "eeeed:ddeeedddccccc.cccdddccc:dd",  # 27
    "ddeee.dddddddddcccb:ccdddvvcc.ee",  # 28
    "deeee:ccccccccccbba.ccbbbcccb:ee",  # 29
    "ddddd.bccccccccccc::bbbbbbbbb.dd",  # 30
    ":::....::......:::.....::.......",  # 31,
])

# Tijolos trincados: a mesma parede com uma fenda diagonal que atravessa tres
# cursos, com lábio claro, e dois buracos nos cantos dos tijolos.
_FENDA = [(20, 0), (20, 1), (19, 2), (19, 3), (18, 4), (18, 5), (17, 6), (16, 8), (16, 9), (15, 10),
          (15, 11), (14, 12), (13, 13), (13, 14), (12, 16), (12, 17), (11, 18), (11, 19), (10, 20),
          (10, 21), (9, 22), (9, 24), (8, 25), (8, 26), (7, 27), (7, 28), (6, 29), (6, 30)]
TIJOLOS_TRINCADOS = com_trocas(TIJOLOS, {
    **{(x, y): "a" for x, y in _FENDA},
    **{(x + 1, y): "g" for x, y in _FENDA if y % 2 == 0},  # lábio iluminado à direita da fenda
    (2, 13): "a", (3, 13): "a", (2, 14): "a", (4, 13): "g", (2, 12): "g",  # buraco no canto
    (27, 27): "a", (28, 27): "a", (27, 28): "a", (29, 27): "g", (27, 26): "g",
})

# Tijolos com pátina: verdete nas juntas e em manchas, liquen claro em tufos.
_MANCHAS = [  # (x, y, largura, altura, tom)
    (16, 1, 5, 2, "A"), (24, 5, 4, 2, "B"), (3, 9, 4, 2, "A"), (12, 10, 3, 2, "B"), (1, 12, 2, 2, "C"),
    (29, 13, 3, 2, "A"), (20, 18, 3, 2, "A"), (7, 20, 2, 2, "C"), (10, 25, 4, 2, "B"), (14, 27, 5, 2, "A"),
    (25, 29, 3, 2, "A"), (18, 4, 2, 2, "C"), (6, 17, 3, 2, "B"), (22, 21, 3, 2, "C"),
]
_trocas = {}
for x, y, lg, al, tom in _MANCHAS:
    for dx in range(lg):
        for dy in range(al):
            if (x + dx + y + dy) % 3 != 1:  # tufo salpicado, nao um retangulo cheio
                _trocas[(x + dx, y + dy)] = tom
for x in (2, 3, 4, 14, 15, 26, 27):
    _trocas[(x, 7)] = "A"
for x in (8, 9, 20, 21):
    _trocas[(x, 15)] = "B"
for x in (1, 2, 12, 13, 29, 30):
    _trocas[(x, 23)] = "A"
for x in (6, 7, 17, 18):
    _trocas[(x, 31)] = "B"
_trocas.update({(x, y): "w" for x, y in [
    (6, 3), (7, 3), (6, 4), (22, 11), (23, 11), (22, 12), (11, 19), (12, 19), (28, 22), (29, 22),
    (3, 28), (4, 28), (17, 21), (9, 6),
]})
COM_PATINA = com_trocas(TIJOLOS, _trocas)

# Tijolos talhados: cruz fúnebre de pontas alargadas em relevo sobre pedra lisa.
# A máscara é desenhada linha a linha; o bisel segue uma regra: aresta de cima e
# da esquerda clara, de baixo e da direita escura, e sombra no sulco embaixo.
_CRUZ = {  # linha: (coluna inicial, coluna final)
    2: (10, 21), 3: (10, 21), 4: (10, 21), 5: (12, 19), 6: (12, 19), 7: (12, 19), 8: (12, 19), 9: (12, 19),
    10: (6, 25), 11: (4, 27), 12: (4, 27), 13: (4, 27), 14: (4, 27), 15: (4, 27), 16: (4, 27), 17: (6, 25),
    18: (12, 19), 19: (12, 19), 20: (12, 19), 21: (12, 19), 22: (12, 19),
    23: (10, 21), 24: (10, 21), 25: (10, 21), 26: (10, 21), 27: (10, 21), 28: (10, 21), 29: (10, 21),
}


def _dentro(x: int, y: int) -> bool:
    faixa = _CRUZ.get(y)
    return bool(faixa) and faixa[0] <= x <= faixa[1]


_t = {}
for y in range(N):
    for x in range(N):
        if _dentro(x, y):
            if not _dentro(x, y - 1) or not _dentro(x - 1, y):
                _t[(x, y)] = "g"  # aresta iluminada
            elif not _dentro(x, y + 1) or not _dentro(x + 1, y):
                _t[(x, y)] = "c"  # aresta em sombra
            else:
                _t[(x, y)] = "f"
        elif _dentro(x, y - 1) or _dentro(x - 1, y):
            _t[(x, y)] = "a"  # sulco
TALHADOS_CRUZ = com_trocas(PEDRA_LISA, _t)

# Laje do Caminho: quatro placas por face (juntas na linha 0, na linha 16, na
# coluna 0 e na coluna 16). Cada placa tem o seu tom: duas pálidas, uma quente,
# uma com tom quente. Borda de cima e da esquerda clara; a junta fica escura sozinha.
_CLARA_LAJE = str.maketrans({"e": "f", "f": "g", "g": "h", "h": "i", "j": "i"})


def _clara_laje(linha: str) -> str:
    return linha.translate(_CLARA_LAJE)


_QUENTE = {(x, y): "v" for x, y in [(5, 4), (6, 4), (12, 9), (13, 9), (4, 20), (5, 20), (10, 25), (11, 25)]}

_LAJE_BASE = conferir("laje-base", [_clara_laje(L(l)) for l in [
    "b32",  # 0  junta
    "b j14 f b j15",
    "b j h3 g2 h i g2 h3 g2 b j i2 h2 v3 i2 h3 v h",
    "b h2 g3 h2 i h g2 h2 g2 b i h2 v h3 i h v2 h3 i",
    "b h i2 h2 g h3 i g h2 g2 b i2 h g i2 h2 v i h3 v h",  # 4
    "b g2 h i h2 g h3 i2 h2 g b h i3 h v2 i2 h g2 i2 h",
    "b h2 g h i3 g2 h i g2 h2 b i h2 v h i3 h2 i v2 h2",
    "b h g2 h i g h3 i h g3 h b h2 i h v i2 h3 i h3 i",
    "b g h2 i h g2 h i2 h g2 h2 b i h i2 h2 v h2 i h v2 h2",  # 8
    "b h i g h3 i g h i g3 h2 b h i2 h g i h v2 i2 h3 i",
    "b g2 h i2 h g2 h i h3 g h b i h v h2 i3 h i v h3 i",
    "b h g h2 i g h i3 g h2 g2 b h2 i h v i h3 i2 h v2 h",  # 11
    "b g h i g2 h i h2 g h3 i g b i h2 v i h i2 h v2 i3 h",
    "b h i2 g h g2 i h g2 h2 i g b h i h2 v i h3 i2 h2 i v",
    "b g h i h g3 h2 g h3 g2 b i g h i2 h v h2 i h3 v h",  # 14
    "b h3 i h i2 j h j i h3 i b i h i2 j i h i h2 j h3 j",
    "b32",  # 16  junta
    "b j14 f b j15",  # 17
    "b j g2 f g h g2 f h3 g2 h b j i2 v h2 i v2 h i3 v h",
    "b h g2 f h g h2 f2 g h3 g b i v h2 v i2 h v h3 i2 v",
    "b g h f2 g h2 f g h g3 f h b h i2 v i h v2 i2 h3 v i",  # 20
    "b h2 f g h g2 f2 h g2 f g h b i h v2 i h2 v i3 h v2 h",
    "b g h g2 f h g f2 g h3 f g b h v i2 h v i h2 v i3 h v",
    "b h g f h2 g f g h2 f g4 b i2 h v h2 i v h i2 v h2 v",  # 23
    "b g2 f h g f2 h g2 f h2 g f b h i v2 h i2 v h i v i3 v",
    "b h f g h f g2 h f h3 g2 f b i v h i2 v h2 i v h2 i2 v",
    "b g h2 f g f h g2 f h g3 f b h v i h v2 i h v i2 h v2 i",  # 26
    "b h g f2 h g f h2 g f g3 h b i h v i2 h v i h2 v i v2 h",
    "b g f h g2 f h g f2 g h2 f g b h v i h2 v i2 h v i2 h2 v",
    "b h f g h f g h f h g2 f g3 b i v h i v2 h i v h i2 v h v",  # 29
    "b g2 h g h2 g2 h2 g3 h e b h v i2 v h i v i2 h v i2 h",
    "b i2 h j h2 i h2 j h i h j h b j h i j h i2 j h i2 j h i j",
]])
LAJE = conferir("laje", com_trocas(_LAJE_BASE, _QUENTE))
# Laje desgastada: tres fendas, cavidades gastas com borda clara e neve nas juntas.
_GASTAS: dict[tuple[int, int], str] = {}
for x, y in [(5, 3), (5, 4), (6, 5), (6, 6), (7, 7), (7, 8), (8, 9), (8, 10), (9, 11), (9, 12), (10, 13),
             (26, 20), (25, 21), (25, 22), (24, 23), (24, 24), (23, 25), (23, 26), (22, 27), (22, 28),
             (4, 26), (4, 27), (5, 28)]:
    _GASTAS[(x, y)] = "b"
for x, y in [(6, 3), (7, 5), (8, 7), (9, 9), (10, 11), (26, 21), (26, 22), (25, 23), (24, 25), (5, 26)]:
    _GASTAS[(x, y)] = "j"
for cx, cy in ((9, 7), (23, 10), (6, 21), (26, 29)):
    for dx, dy in ((0, 0), (1, 0), (0, 1), (1, 1)):
        _GASTAS[(cx + dx, cy + dy)] = "f"
    for x, y in ((cx - 1, cy - 1), (cx + 2, cy - 1), (cx - 1, cy + 2), (cx + 2, cy + 2)):
        _GASTAS[(x, y)] = "j"
for x in (3, 4, 5, 12, 13, 20, 21, 27, 28):
    _GASTAS[(x, 0)] = "m"
for x in (2, 3, 9, 10, 18, 19, 25, 26):
    _GASTAS[(x, 16)] = "m"
for y in (5, 6, 13, 14, 22, 23):
    _GASTAS[(0, y)] = "m"
for y in (4, 5, 11, 12, 20, 21, 28, 29):
    _GASTAS[(16, y)] = "m"
for x, y in [(7, 2), (14, 5), (21, 3), (30, 8), (5, 20), (12, 29), (27, 30), (2, 19)]:
    _GASTAS[(x, y)] = "l"
LAJE_GASTA = com_trocas(LAJE, _GASTAS)

DESENHOS: dict[str, list[str]] = {
    "pedra": PEDRA,
    "pedra_topo": PEDRA_TOPO,
    "pedra_lisa": PEDRA_LISA,
    "pedregulho": PEDREGULHO,
    "tijolos": TIJOLOS,
    "tijolos_trincados": TIJOLOS_TRINCADOS,
    "talhados_cruz": TALHADOS_CRUZ,
    "com_patina": COM_PATINA,
    "laje": LAJE,
    "laje_gasta": LAJE_GASTA,
}

if __name__ == "__main__":
    for nome, linhas in DESENHOS.items():
        conferir(nome, linhas)
        print(nome)
        for linha in linhas:
            print("   ", linha)
