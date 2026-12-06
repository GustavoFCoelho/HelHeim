#!/usr/bin/env python3
"""Cria as fontes editaveis dos blocos no Blockbench, pela ponte, e salva os .bbmodel.

Para cada bloco: gera as texturas (texturas.py), abre um projeto no formato de bloco
Java, carrega as texturas, monta o cubo de 16 x 16 x 16, grava o .bbmodel em
assets/blockbench/blocos e tira uma captura para assets/blockbench/previas. Nada e
exportado para o jogo.

Tres regras da ponte, aprendidas na prova (provas.py):
- o cubo so e criado se a textura ja existir;
- a textura recebida como caminho de arquivo leva o nome do arquivo; recebida como
  data URL, leva o nome pedido. Por isso os pixels sao enviados como data URL;
- trocar de projeto descarta o que nao foi salvo, sem aviso. Por isso cada projeto e
  gravado antes de o proximo ser aberto.

Uso, a partir da raiz do repositorio, com o Blockbench aberto:

    python tools/blockbench/criar_fontes.py                 todas as familias
    python tools/blockbench/criar_fontes.py b01             uma familia
    python tools/blockbench/criar_fontes.py b01-03          um bloco
    python tools/blockbench/criar_fontes.py --provas        so a prova da ponte (T4.2)
"""
from __future__ import annotations

import base64
import io
import json
import re
import sys
from dataclasses import dataclass
from pathlib import Path

RAIZ = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(Path(__file__).resolve().parent))

import texturas  # noqa: E402
from ponte import Ponte, PonteError, imagens  # noqa: E402

FONTES = RAIZ / "assets" / "blockbench" / "blocos"
PREVIAS = RAIZ / "assets" / "blockbench" / "previas"
CUBO = {"from": [-8, 0, -8], "to": [8, 16, 8], "origin": [0, 0, 0]}


@dataclass(frozen=True)
class Bloco:
    id: str
    slug: str
    nome: str
    lado: str
    topo: str | None = None  # None: a face de cima usa a mesma textura da lateral

    @property
    def arquivo(self) -> str:
        return f"{self.id}-{self.slug}"


B01 = [
    Bloco("b01-01", "pedra-do-limiar", "Pedra do Limiar", "pedra", "pedra_topo"),
    Bloco("b01-02", "pedregulho-do-limiar", "Pedregulho do Limiar", "pedregulho"),
    Bloco("b01-03", "tijolos-do-limiar", "Tijolos do Limiar", "tijolos"),
    Bloco("b01-04", "tijolos-trincados-do-limiar", "Tijolos do Limiar trincados", "tijolos_trincados"),
    Bloco("b01-05", "tijolos-talhados-do-limiar", "Tijolos do Limiar talhados", "talhados_cruz", "pedra_lisa"),
    Bloco("b01-06", "tijolos-com-patina-do-limiar", "Tijolos do Limiar com pátina", "com_patina"),
    Bloco("b01-07", "laje-do-caminho", "Laje do Caminho", "laje"),
    Bloco("b01-08", "laje-do-caminho-desgastada", "Laje do Caminho desgastada", "laje_gasta"),
]

FAMILIAS: dict[str, list[Bloco]] = {"b01": B01}


def _url(nome: str) -> str:
    """Gera a textura e devolve os pixels como data URL."""
    memoria = io.BytesIO()
    texturas.TEXTURAS[nome]().save(memoria, format="PNG")
    return "data:image/png;base64," + base64.b64encode(memoria.getvalue()).decode("ascii")


def _id_cubo(resposta: str) -> str:
    """Extrai o identificador do cubo da resposta de place_cube."""
    achado = re.search(r"ID ([0-9a-f-]{36})", resposta)
    if not achado:
        raise PonteError(f"resposta de place_cube sem identificador: {resposta[:120]}")
    return achado.group(1)


def criar_bloco(ponte: Ponte, bloco: Bloco) -> dict:
    """Abre o projeto do bloco, monta o cubo, grava o .bbmodel e tira a captura."""
    FONTES.mkdir(parents=True, exist_ok=True)
    PREVIAS.mkdir(parents=True, exist_ok=True)
    ponte.text("create_project", name=bloco.arquivo, format="java_block")
    ponte.text("create_texture", name=bloco.lado, width=16, height=16, data=_url(bloco.lado))
    if bloco.topo:
        ponte.text("create_texture", name=bloco.topo, width=16, height=16, data=_url(bloco.topo))
        resposta = ponte.text(
            "place_cube", elements=[{**CUBO, "name": bloco.nome}], texture=bloco.topo, faces=["up"]
        )
        ponte.text("apply_texture", id=_id_cubo(resposta), texture=bloco.lado, applyTo="blank")
    else:
        ponte.text("place_cube", elements=[{**CUBO, "name": bloco.nome}], texture=bloco.lado, faces=True)
    destino = FONTES / f"{bloco.arquivo}.bbmodel"
    ponte.text("export_model", codec_id="project", path=str(destino), max_content_length=0)
    for i, (ext, dados) in enumerate(imagens(ponte.call("capture_screenshot"))):
        (PREVIAS / f"{bloco.arquivo}{'' if i == 0 else f'-{i}'}.{ext}").write_bytes(dados)
    return conferir(destino)


def conferir(caminho: Path) -> dict:
    """Le o .bbmodel gravado e confere o essencial."""
    dados = json.loads(caminho.read_text(encoding="utf-8"))
    formato = dados.get("meta", {}).get("model_format")
    if formato != "java_block":
        raise PonteError(f"{caminho.name}: formato {formato or 'ausente'}, esperado java_block")
    return {
        "cubos": len(dados.get("elements", [])),
        "texturas": [t.get("name") for t in dados.get("textures", [])],
        "resolucao": [dados.get("resolution", {}).get("width"), dados.get("resolution", {}).get("height")],
    }


def principal(argv: list[str] | None = None) -> int:
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")
    args = argv if argv is not None else sys.argv[1:]
    if args == ["--provas"]:
        import provas

        return provas.principal()
    alvo = args[0] if args else None
    blocos = [
        b
        for familia, lista in FAMILIAS.items()
        for b in lista
        if alvo is None or b.id == alvo or familia == alvo
    ]
    if not blocos:
        print(f"nenhum bloco corresponde a {alvo!r}", file=sys.stderr)
        return 2
    ponte = Ponte()
    falhas = 0
    for bloco in blocos:
        try:
            print(f"{bloco.arquivo}: {criar_bloco(ponte, bloco)}")
        except (PonteError, ValueError, KeyError, OSError) as erro:
            falhas += 1
            print(f"{bloco.arquivo}: FALHOU ({erro})", file=sys.stderr)
    print(f"{len(blocos) - falhas} de {len(blocos)} fontes criadas em {FONTES}")
    return 1 if falhas else 0


if __name__ == "__main__":
    sys.exit(principal())
