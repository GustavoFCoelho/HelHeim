#!/usr/bin/env python3
"""Cria as fontes editaveis dos blocos no Blockbench, pela ponte, e salva os .bbmodel.

Para cada bloco: pinta no Blockbench os desenhos de desenhos.py (32 x 32, feitos a
mao), monta o cubo de 16 x 16 x 16 no formato de bloco Java, grava o .bbmodel em
assets/blockbench/blocos, tira a captura para assets/blockbench/previas e monta a
folha da familia (prancha ao lado do resultado) em assets/blockbench/previas.
Nada e exportado para o jogo.

Receita aprovada pelo responsavel em 6/12/2026: face lisa, 32 x 32, desenhos
pixel a pixel.

Regras da ponte: o cubo so e criado com textura ja existente; trocar de projeto
descarta o que nao foi salvo, sem aviso, por isso cada projeto e gravado antes do
proximo. As regras de pintura estao em pincel.py.

Uso, a partir da raiz do repositorio, com o Blockbench aberto:

    python tools/blockbench/criar_fontes.py                 todas as familias
    python tools/blockbench/criar_fontes.py b01             uma familia
    python tools/blockbench/criar_fontes.py b01-03          um bloco
    python tools/blockbench/criar_fontes.py --provas        so a prova da ponte (T4.2)
"""
from __future__ import annotations

import json
import sys
from dataclasses import dataclass
from pathlib import Path

from PIL import Image

RAIZ = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(Path(__file__).resolve().parent))

import desenhos  # noqa: E402
import pincel  # noqa: E402
from ponte import Ponte, PonteError  # noqa: E402

FONTES = RAIZ / "assets" / "blockbench" / "blocos"
PREVIAS = RAIZ / "assets" / "blockbench" / "previas"
PRANCHAS = RAIZ / "catalogo" / "artes" / "blocos"
CUBO = {"from": [-8, 0, -8], "to": [8, 16, 8], "origin": [0, 0, 0]}


@dataclass(frozen=True)
class Bloco:
    id: str
    slug: str
    nome: str
    texturas: dict[str, str]  # "lado" (obrigatoria), "topo", "base": nome do desenho

    @property
    def arquivo(self) -> str:
        return f"{self.id}-{self.slug}"


def _bloco(id: str, slug: str, nome: str, lado: str, topo: str | None = None) -> Bloco:
    texturas = {"lado": lado}
    if topo:
        texturas["topo"] = topo
    return Bloco(id, slug, nome, texturas)


B01 = [
    _bloco("b01-01", "pedra-do-limiar", "Pedra do Limiar", "pedra", "pedra_topo"),
    _bloco("b01-02", "pedregulho-do-limiar", "Pedregulho do Limiar", "pedregulho"),
    _bloco("b01-03", "tijolos-do-limiar", "Tijolos do Limiar", "tijolos"),
    _bloco("b01-04", "tijolos-trincados-do-limiar", "Tijolos do Limiar trincados", "tijolos_trincados"),
    _bloco("b01-05", "tijolos-talhados-do-limiar", "Tijolos do Limiar talhados", "talhados_cruz", "pedra_lisa"),
    _bloco("b01-06", "tijolos-com-patina-do-limiar", "Tijolos do Limiar com pátina", "com_patina"),
    _bloco("b01-07", "laje-do-caminho", "Laje do Caminho", "laje"),
    _bloco("b01-08", "laje-do-caminho-desgastada", "Laje do Caminho desgastada", "laje_gasta"),
]

FAMILIAS: dict[str, list[Bloco]] = {"b01": B01}


def criar_bloco(ponte: Ponte, bloco: Bloco) -> dict:
    """Abre o projeto do bloco, pinta, monta o cubo, grava o .bbmodel e tira a captura."""
    FONTES.mkdir(parents=True, exist_ok=True)
    PREVIAS.mkdir(parents=True, exist_ok=True)
    pintados = {}
    ponte.text("create_project", name=bloco.arquivo, format="java_block")
    _, pintados[bloco.texturas["lado"]] = pincel.pintar(ponte, bloco.texturas["lado"], desenhos.DESENHOS[bloco.texturas["lado"]])
    if "topo" in bloco.texturas:
        _, pintados[bloco.texturas["topo"]] = pincel.pintar(ponte, bloco.texturas["topo"], desenhos.DESENHOS[bloco.texturas["topo"]])
        resposta = ponte.text("place_cube", elements=[{**CUBO, "name": bloco.nome}], texture=bloco.texturas["topo"], faces=["up"])
        ponte.text("apply_texture", id=pincel.id_do_cubo(resposta), texture=bloco.texturas["lado"], applyTo="blank")
    else:
        ponte.text("place_cube", elements=[{**CUBO, "name": bloco.nome}], texture=bloco.texturas["lado"], faces=True)
    destino = FONTES / f"{bloco.arquivo}.bbmodel"
    ponte.text("export_model", codec_id="project", path=str(destino), max_content_length=0)
    recorte = pincel.capturar(ponte, PREVIAS / f"{bloco.arquivo}.png")
    conferir(destino)
    return {"pixels_fora_do_desenho": sum(pintados.values()), "captura": recorte}


def conferir(caminho: Path) -> None:
    """Le o .bbmodel gravado e confere formato, cubo e texturas."""
    dados = json.loads(caminho.read_text(encoding="utf-8"))
    formato = dados.get("meta", {}).get("model_format")
    if formato != "java_block" or len(dados.get("elements", [])) != 1 or not dados.get("textures"):
        raise PonteError(f"{caminho.name}: formato {formato}, {len(dados.get('elements', []))} cubos, {len(dados.get('textures', []))} texturas")


def folha(familia: str, capturas: dict[str, Image.Image]) -> Path:
    """Monta a folha da familia: a prancha de cada bloco ao lado do que ficou pronto."""
    altura = 230
    celulas = []
    for bloco in FAMILIAS[familia]:
        prancha = Image.open(PRANCHAS / f"{bloco.arquivo}.png").convert("RGB").crop((40, 90, 730, 850))
        prancha = prancha.resize((round(prancha.width * altura / prancha.height), altura), Image.Resampling.LANCZOS)
        render = capturas[bloco.arquivo]
        render = render.resize((round(render.width * altura / render.height), altura), Image.Resampling.LANCZOS)
        celulas.append((bloco.arquivo, prancha, render))
    por_linha = 4
    largura_celula = max(p.width + r.width + 8 for _, p, r in celulas)
    linhas = (len(celulas) + por_linha - 1) // por_linha
    img = Image.new("RGB", (por_linha * (largura_celula + 16) + 16, linhas * (altura + 16) + 16), pincel.PAPEL)
    for i, (_, prancha, render) in enumerate(celulas):
        x = 16 + (i % por_linha) * (largura_celula + 16)
        y = 16 + (i // por_linha) * (altura + 16)
        img.paste(prancha, (x, y))
        img.paste(render, (x + prancha.width + 8, y))
    caminho = PREVIAS / f"folha-{familia}.png"
    img.save(caminho)
    return caminho


def principal(argv: list[str] | None = None) -> int:
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")
    args = argv if argv is not None else sys.argv[1:]
    if args == ["--provas"]:
        import provas

        return provas.principal()
    alvo = args[0] if args else None
    familias = [f for f in FAMILIAS if alvo is None or f == alvo or any(b.id == alvo for b in FAMILIAS[f])]
    if not familias:
        print(f"nenhum bloco corresponde a {alvo!r}", file=sys.stderr)
        return 2
    ponte = Ponte()
    falhas = 0
    for familia in familias:
        capturas = {}
        for bloco in FAMILIAS[familia]:
            if alvo and alvo != familia and bloco.id != alvo:
                continue
            try:
                resultado = criar_bloco(ponte, bloco)
                capturas[bloco.arquivo] = resultado.pop("captura")
                print(f"{bloco.arquivo}: {resultado}")
            except (PonteError, ValueError, KeyError, OSError) as erro:
                falhas += 1
                print(f"{bloco.arquivo}: FALHOU ({erro})", file=sys.stderr)
        if len(capturas) == len(FAMILIAS[familia]):
            print("folha da familia:", folha(familia, capturas))
    print(f"{falhas} falhas em {familias}")
    return 1 if falhas else 0


if __name__ == "__main__":
    sys.exit(principal())
