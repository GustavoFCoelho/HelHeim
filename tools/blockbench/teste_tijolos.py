#!/usr/bin/env python3
"""Teste de abordagem: Tijolos do Limiar desenhados pixel a pixel, em duas versoes.

Versao lisa: um cubo com a textura de 32 x 32 pintada pixel a pixel pela ponte.
Versao com relevo: a mesma textura sobre uma base de argamassa do tamanho do
bloco, com cada tijolo como uma placa que sai um pouco para fora.

O desenho esta escrito em MAPA: 32 linhas de 32 caracteres, um por pixel. Cada
caractere e uma cor de PALETA, medida na prancha b01-03 (elevacao de parede).
Nada aqui e ruido: cada pixel foi escolhido.

Uso, com o Blockbench aberto:  python tools/blockbench/teste_tijolos.py
Grava em assets/blockbench/testes/.
"""
from __future__ import annotations

import base64
import io
import json
import re
import sys
from pathlib import Path

from PIL import Image, ImageChops

RAIZ = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(Path(__file__).resolve().parent))

from ponte import Ponte, PonteError, imagens  # noqa: E402

SAIDA = RAIZ / "assets" / "blockbench" / "testes"
PRANCHA = RAIZ / "catalogo" / "artes" / "blocos" / "b01-03-tijolos-do-limiar.png"
N = 32
PAPEL = (226, 216, 204)

# Cores medidas na elevacao da prancha, mais quatro tons de apoio para as
# manchas castanhas e azul-acinzentadas que ela mostra.
PALETA = {
    ".": "#B7A89E",  # argamassa clara
    ":": "#96867F",  # argamassa meia-sombra
    "a": "#353235",  # quase preto
    "b": "#444044",  # escuro
    "c": "#4D494F",  # base escura
    "d": "#5B565C",  # base media
    "e": "#696265",  # clara
    "f": "#7D7373",  # a mais clara
    "r": "#605250",  # castanho
    "s": "#6E5C50",  # castanho claro
    "t": "#5F737D",  # azul-acinzentado
    "u": "#8399A2",  # azul palido
    "v": "#A89A93",  # palha clara
}

# Quatro cursos de oito pixels: sete de tijolo e um de argamassa (linhas 7, 15,
# 23 e 31). As juntas verticais variam de curso para curso, como na prancha.
MAPA = [
    # curso de cima: tijolo que atravessa a borda (13 + 7) e um tijolo curto no meio, com azul palido.
    # As lascas nos cantos sao pixels de argamassa entrando no tijolo.
    "effeeeuuefeee" "." ":ddddddddd" ":" "eeeedee",  # 0
    "ddrrdddeeeddd" "." "cuuucccccc" ":" "deeeedd",  # 1
    "ddddddddeeedd" "." "ccuuccddcc" ":" "ededddr",  # 2
    "ddddddddddaaa" "." "ccdddffccc" "." "dddddrr",  # 3
    "deeeeedddddbb" ":" "ccddddcccb" "." "drrdddd",  # 4
    "ddeeecccccccc" ":" "cccbcccbbb" "." "dfeeeee",  # 5
    ".ccccccbccccc" ":" "bbbbbbbbbb" "." "ccccccc",  # 6
    "..::.....::......:::.....::.....",  # 7  argamassa
    # segundo curso: meio tijolo na borda (3 + 4), tijolo longo com castanho, tijolo claro
    "ddd" "." ":dddddddddddd" ":" "effffffff" ":" "dddd",  # 8
    "ddd" "." "crrcccccddccc" ":" "effffeeee" "." "dddd",  # 9
    "edd" "." "ccrrccccccccc" "." "eeeeefffe" "." "dedd",  # 10
    "ddd" "." "ccccc" "sss" "ddccc" ":" "f" "eere" "eeee" ":" "dddd",  # 11
    "ddd" "." "cccccccddbbbb" "." "eeeeeeeeb" "." "dddd",  # 12
    "ddd" ":" "c" "bb" "cccc" "ccc" "bb" "a" "." "eeea" "dd" "eee" "." "dddd",  # 13
    "ccc" ":" "bbbbbbbbbbbb:" "." "ddeeeeeee" ":" "cccc",  # 14
    "::.....::......:::.......::.....",  # 15  argamassa
    # terceiro curso: tijolo claro no meio; nas bordas, o tijolo com azul-acinzentado
    "cccccccc:" "." "fffffeeeeeee" ":" "ccccccccc",  # 16
    "cctcccttt" ":" "eerrs" "eeeeeee" "." "ccccctttt",  # 17
    "ctttucccc" "." "eerrreeefffe" ":" "ccctttuuu",  # 18
    "ccttucccc" ":" "eeeffeeeeffe" "." "ccttuuccc",  # 19
    "ccccccccb" "." "eeeeeeeeeeea" ":" "ccccccccc",  # 20
    "cccccccbb" ":" "eddfeeeedeee" "." "cccccccbb",  # 21
    "bbbbbbbbb" "." ":ddddddddddd" ":" "bbbbbbbbb",  # 22
    "..::......:::.......::.....:::..",  # 23  argamassa
    # curso de baixo: meio tijolo na borda (5 + 2), tijolo com castanho, tijolo com azul palido
    "eeeee" "." "dddddddddddd:" ":" "ccuuucccc" "." "ee",  # 24
    "evddd" ":" "ddrrrddddddbb" "." "ccuuuuccb" ":" "ee",  # 25
    "ddddd" "." "dddrrddddbbbb" ":" "ccdddcccb" "." "dd",  # 26
    "eeeed" ":" "ddeee" "ddd" "ccccc" "." "cccdddccc" ":" "dd",  # 27
    "ddeee" "." "dddddddddcccb" ":" "ccdddvvcc" "." "ee",  # 28
    "deeee" ":" "ccccccccccbba" "." "ccbbbcccb" ":" "ee",  # 29
    "ddddd" "." "bccccccccccc:" ":" "bbbbbbbbb" "." "dd",  # 30
    ":::....::......:::.....::.......",  # 31  argamassa
]

# Tijolos por curso, em pixels da textura: (linha inicial, coluna inicial, coluna final).
# Os que tocam as bordas 0 e 31 sao o mesmo tijolo, que atravessa a junta do bloco.
TIJOLOS = [
    (0, 14, 23), (0, 25, 31), (0, 0, 12),
    (8, 4, 16), (8, 18, 26), (8, 28, 31), (8, 0, 2),
    (16, 10, 21), (16, 23, 31), (16, 0, 8),
    (24, 6, 18), (24, 20, 28), (24, 30, 31), (24, 0, 4),
]
BAIXOS = {(0, 14, 23), (8, 18, 26), (16, 10, 21), (24, 20, 28)}  # tijolos que saem menos
SAIDA_ALTA, SAIDA_BAIXA = 0.5, 0.25  # quanto cada tijolo sai do bloco, em unidades (16 = lado do bloco)

FACES = ("north", "south", "west", "east", "up", "down")
EIXOS = {0: ("west", "east"), 1: ("down", "up"), 2: ("north", "south")}


def conferir_mapa() -> None:
    assert len(MAPA) == N, f"{len(MAPA)} linhas, esperado {N}"
    for y, linha in enumerate(MAPA):
        assert len(linha) == N, f"linha {y} tem {len(linha)} caracteres"
        assert set(linha) <= set(PALETA), f"linha {y}: {set(linha) - set(PALETA)}"


def esperada() -> Image.Image:
    img = Image.new("RGB", (N, N))
    img.putdata([tuple(int(PALETA[ch][i : i + 2], 16) for i in (1, 3, 5)) for linha in MAPA for ch in linha])
    return img


def pintar(ponte: Ponte, nome: str = "tijolos") -> tuple[Image.Image, int]:
    """Pinta a textura no Blockbench, pixel a pixel, com o pincel de 1 pixel.

    A ponte so cria textura em branco no tamanho do projeto (16 x 16), entao a tela de
    32 x 32 vai como imagem vazia; todos os pixels sao pintados pelo pincel depois."""
    tela = io.BytesIO()
    Image.new("RGBA", (N, N), (0, 0, 0, 255)).save(tela, format="PNG")
    ponte.text("create_texture", name=nome, width=N, height=N,
               data="data:image/png;base64," + base64.b64encode(tela.getvalue()).decode("ascii"))
    por_cor: dict[str, list] = {}
    for y, linha in enumerate(MAPA):
        for x, ch in enumerate(linha):
            por_cor.setdefault(PALETA[ch], []).append({"x": x, "y": y})
    for cor, pontos in por_cor.items():
        ponte.text(
            "paint_with_brush",
            texture_id=nome,
            coordinates=pontos,
            connect_strokes=False,
            brush_settings={"size": 1, "shape": "square", "color": cor, "opacity": 255, "softness": 0},
        )
    dados = imagens(ponte.call("get_texture", texture=nome))[0][1]
    obtida = Image.open(io.BytesIO(dados)).convert("RGB")
    if obtida.size != (N, N):
        raise PonteError(f"a textura veio com {obtida.size}, esperado {(N, N)}")
    diferentes = sum(a != b for a, b in zip(obtida.getdata(), esperada().getdata()))
    return obtida, diferentes


def capturar(ponte: Ponte, caminho: Path) -> Image.Image:
    """Grava a captura e devolve o bloco recortado, sobre o papel cinza-quente."""
    for _, dados in imagens(ponte.call("capture_screenshot")):
        caminho.write_bytes(dados)
    img = Image.open(caminho).convert("RGB")
    fundo = img.getpixel((2, 2))
    mascara = ImageChops.difference(img, Image.new("RGB", img.size, fundo)).convert("L").point(lambda v: 255 if v > 16 else 0)
    caixa = mascara.getbbox()
    if not caixa or (caixa[0] <= 1 and caixa[1] <= 1 and caixa[2] >= img.width - 2):
        caixa = (img.width // 4, img.height // 5, 3 * img.width // 4, 4 * img.height // 5)
    m = 14
    corte = img.crop((max(0, caixa[0] - m), max(0, caixa[1] - m), min(img.width, caixa[2] + m), min(img.height, caixa[3] + m)))
    recorte = Image.new("RGB", corte.size, PAPEL)
    recorte.paste(corte, (0, 0), ImageChops.difference(corte, Image.new("RGB", corte.size, fundo)).convert("L").point(lambda v: 255 if v > 12 else 0))
    return recorte


def _ponto(face: str, a: float, b: float, d: float) -> list[float]:
    """Ponto 3D de uma coordenada de textura (a, b) na face, a uma distancia d da
    superficie do bloco: positivo para dentro, negativo para fora."""
    if face == "north":
        return [8 - a, 16 - b, -8 + d]
    if face == "south":
        return [-8 + a, 16 - b, 8 - d]
    if face == "west":
        return [-8 + d, 16 - b, -8 + a]
    if face == "east":
        return [8 - d, 16 - b, 8 - a]
    if face == "up":
        return [-8 + a, 16 - d, -8 + b]
    return [-8 + a, d, 8 - b]  # down


def _uv(valores, e: float) -> list[float]:
    return [round(v * e, 3) for v in valores]


def elementos_da_face(face: str, e: float) -> list[dict]:
    """Uma placa por tijolo: a face frontal e as quatro laterais que ficam a vista.
    O fundo da placa encosta na base, por isso nao existe."""
    lista = []
    for v0, u0, u1 in TIJOLOS:
        v1 = v0 + 6
        saida = SAIDA_BAIXA if (v0, u0, u1) in BAIXOS else SAIDA_ALTA
        a0, a1, b0, b1 = u0 * e, (u1 + 1) * e, v0 * e, (v1 + 1) * e
        p1, p2 = _ponto(face, a0, b0, -saida), _ponto(face, a1, b1, 0.0)
        de, ate = [min(a, b) for a, b in zip(p1, p2)], [max(a, b) for a, b in zip(p1, p2)]
        faces = [{"face": face, "uv": _uv([u0, v0, u1 + 1, v1 + 1], e)}]
        eixo_a = next(i for i in range(3) if _ponto(face, a0, b0, 0)[i] != _ponto(face, a1, b0, 0)[i])
        eixo_b = next(i for i in range(3) if _ponto(face, a0, b0, 0)[i] != _ponto(face, a0, b1, 0)[i])
        for eixo, (menor, maior) in EIXOS.items():
            if eixo not in (eixo_a, eixo_b):
                continue  # eixo perpendicular a face: so a frontal e o fundo, que nao existe
            if eixo == eixo_a:
                lado0 = menor if _ponto(face, a0, b0, 0)[eixo] < _ponto(face, a1, b0, 0)[eixo] else maior
                pares = [(lado0, [u0, v0, u0 + 2, v1 + 1]), (maior if lado0 == menor else menor, [u1 - 1, v0, u1 + 1, v1 + 1])]
            else:
                lado0 = menor if _ponto(face, a0, b0, 0)[eixo] < _ponto(face, a0, b1, 0)[eixo] else maior
                pares = [(lado0, [u0, v0, u1 + 1, v0 + 2]), (maior if lado0 == menor else menor, [u0, v1 - 1, u1 + 1, v1 + 1])]
            for nome, uv in pares:
                faces.append({"face": nome, "uv": _uv(uv, e)})
        lista.append({"name": f"{face}_l{v0:02d}_c{u0:02d}", "from": de, "to": ate, "origin": [0, 0, 0], "faces": faces})
    return lista


def _id_cubo(resposta: str) -> str:
    achado = re.search(r"ID ([0-9a-f-]{36})", resposta)
    if not achado:
        raise PonteError(f"resposta de place_cube sem identificador: {resposta[:120]}")
    return achado.group(1)


def _placa(ponte: Ponte, elemento: dict, faces: list[dict]) -> None:
    """Cria um cubo com coordenadas de textura por face e associa a textura a todas.

    A ponte grava as coordenadas, mas nao associa a textura quando as recebe uma a
    uma; por isso a segunda chamada."""
    resposta = ponte.text("place_cube", elements=[elemento], texture="tijolos", faces=faces)
    ponte.text("apply_texture", id=_id_cubo(resposta), texture="tijolos", applyTo="all")


def liso(ponte: Ponte) -> dict:
    ponte.text("create_project", name="teste-tijolos-liso", format="java_block")
    textura, diferentes = pintar(ponte)
    ponte.text("place_cube", elements=[{"name": "bloco", "from": [-8, 0, -8], "to": [8, 16, 8], "origin": [0, 0, 0]}],
                texture="tijolos", faces=True)
    return {"textura": textura, "pixels_diferentes": diferentes}


def relevo(ponte: Ponte) -> dict:
    ponte.text("create_project", name="teste-tijolos-relevo", format="java_block")
    textura, diferentes = pintar(ponte)
    e = 16 / N  # cada pixel de textura vale meia unidade: a textura cobre os 16 x 16 do bloco
    cheio = _uv([0, 0, N, N], e)
    base = {"name": "argamassa", "from": [-8, 0, -8], "to": [8, 16, 8], "origin": [0, 0, 0]}
    _placa(ponte, base, [{"face": f, "uv": cheio} for f in FACES])
    criados, visiveis = 0, 6
    for face in FACES:
        for elemento in elementos_da_face(face, e):
            faces = elemento.pop("faces")
            _placa(ponte, elemento, faces)
            criados += 1
            visiveis += len(faces)
    return {"textura": textura, "pixels_diferentes": diferentes, "tijolos": criados, "faces_visiveis": visiveis, "escala": e}


def gravar(ponte: Ponte, nome: str, vistas: dict) -> dict:
    SAIDA.mkdir(parents=True, exist_ok=True)
    ponte.text("export_model", codec_id="project", path=str(SAIDA / f"{nome}.bbmodel"), max_content_length=0)
    dados = json.loads((SAIDA / f"{nome}.bbmodel").read_text(encoding="utf-8"))
    recortes = {}
    for rotulo, camera in vistas.items():
        if camera:
            ponte.text("set_camera_angle", **camera)
        recortes[rotulo] = capturar(ponte, SAIDA / f"{nome}-{rotulo}.png")
    return {"cubos_gravados": len(dados.get("elements", [])), "recortes": recortes}


VISTAS_RELEVO = {
    "iso": None,
    "rasante": {"position": [34, 9, -15], "target": [0, 8, 0], "projection": "perspective"},
    "frontal": {"position": [0, 8, -34], "target": [0, 8, 0], "projection": "perspective"},
}


def folha(textura: Image.Image, liso_r: dict, rel_r: dict) -> Path:
    """Monta a folha de comparacao: prancha ao lado das duas versoes."""
    altura = 460
    prancha = Image.open(PRANCHA).convert("RGB").crop((40, 90, 730, 850))
    pecas = [prancha, liso_r["recortes"]["iso"], rel_r["recortes"]["iso"], rel_r["recortes"]["rasante"]]
    pecas = [p.resize((round(p.width * altura / p.height), altura), Image.Resampling.LANCZOS) for p in pecas]
    frente = rel_r["recortes"]["frontal"]
    frente = frente.resize((round(frente.width * 256 / frente.height), 256), Image.Resampling.LANCZOS)
    largura = max(sum(p.width for p in pecas) + 12 * (len(pecas) - 1) + 48, 256 + 256 + frente.width + 48)
    img = Image.new("RGB", (largura, altura + 256 + 72), PAPEL)
    x = 24
    for peca in pecas:
        img.paste(peca, (x, 24))
        x += peca.width + 12
    x = 24
    for peca in (textura.resize((256, 256), Image.Resampling.NEAREST),
                 textura.resize((16, 16), Image.Resampling.BOX).resize((256, 256), Image.Resampling.NEAREST), frente):
        img.paste(peca, (x, altura + 48))
        x += peca.width + 12
    caminho = SAIDA / "comparacao-tijolos.png"
    img.save(caminho)
    return caminho


def principal() -> int:
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")
    conferir_mapa()
    SAIDA.mkdir(parents=True, exist_ok=True)
    ponte = Ponte()
    liso_r = liso(ponte)
    liso_r.update(gravar(ponte, "teste-tijolos-liso", {"iso": None}))
    rel_r = relevo(ponte)
    rel_r.update(gravar(ponte, "teste-tijolos-relevo", VISTAS_RELEVO))
    rel_r["textura"].save(SAIDA / "teste-tijolos-textura-32.png")
    caminho = folha(rel_r["textura"], liso_r, rel_r)
    for nome, r in (("liso", liso_r), ("relevo", rel_r)):
        print(nome + ":", {k: v for k, v in r.items() if k not in ("recortes", "textura")})
    print("folha de comparacao:", caminho)
    return 0


if __name__ == "__main__":
    sys.exit(principal())
