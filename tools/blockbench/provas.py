#!/usr/bin/env python3
"""Prova da ponte com o Blockbench, operacao por operacao (item T4.2 da checklist).

Abre um projeto descartavel em formato Bedrock, executa cada operacao que a producao
de assets precisa e informa se funcionou. O resultado sai na tela como tabela. Os
arquivos de exportacao vao para test-work/, que nao e versionado.

A prova comprova so as operacoes que executa: criar arquivo, criar osso e pivo, criar
cubo, aplicar textura, criar animacao e exportar. Nao prova que o resultado e bonito
nem que carrega no jogo.

Regras da ponte aprendidas aqui:
- o cubo so e criado se a textura ja existir;
- a textura recebida como caminho de arquivo leva o nome do arquivo; como data URL,
  leva o nome pedido;
- no formato Bedrock a animacao recebe o prefixo "animation." no nome;
- manage_keyframes so aceita osso que ja tem quadro na animacao e, mesmo assim,
  acrescenta o quadro e devolve erro depois.

Uso: python tools/blockbench/criar_fontes.py --provas
"""
from __future__ import annotations

import base64
import io
import json
import sys
from pathlib import Path

RAIZ = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(Path(__file__).resolve().parent))

import texturas  # noqa: E402
from ponte import Ponte, PonteError, imagens  # noqa: E402

SAIDA = RAIZ / "test-work" / "blockbench" / "provas"
ANIMACAO = "animation.prova_andar"  # nome que o formato Bedrock da a animacao


def _info(ponte: Ponte) -> dict:
    return json.loads(ponte.text("get_project_info"))


def provas(ponte: Ponte) -> list[tuple[str, bool, str]]:
    linhas: list[tuple[str, bool, str]] = []

    def passo(nome: str, funcao) -> None:
        try:
            linhas.append((nome, True, funcao()))
        except (PonteError, ValueError, KeyError, OSError) as erro:
            linhas.append((nome, False, str(erro)[:260]))

    def criar_arquivo() -> str:
        ponte.text("create_project", name="prova-da-ponte", format="bedrock")
        return f"formato {_info(ponte)['format']['id']}"

    def criar_osso() -> str:
        ponte.text("bone_rigging", action="create", bone_data={"name": "corpo", "origin": [0, 8, 0], "rotation": [0, 0, 0]})
        ponte.text("bone_rigging", action="create", bone_data={"name": "cabeca", "parent": "corpo", "origin": [0, 10, -3], "rotation": [0, 0, 0]})
        raizes = [g["name"] for g in _info(ponte)["root_groups"]]
        return f"raizes {raizes}"

    def criar_cubo() -> str:
        SAIDA.mkdir(parents=True, exist_ok=True)
        ponte.text("create_texture", name="prova", width=16, height=16, fill_color=[107, 104, 108, 255], layer_name="base")
        ponte.text("place_cube", elements=[{"name": "tronco", "from": [-3, 5, -4], "to": [3, 11, 4], "origin": [0, 8, 0]}], group="corpo", texture="prova")
        ponte.text("place_cube", elements=[{"name": "cranio", "from": [-3, 10, -7], "to": [3, 14, -3], "origin": [0, 10, -3]}], group="cabeca", texture="prova")
        return f"{_info(ponte)['counts']['cubes']} cubos, cada um com a textura"

    def aplicar_textura() -> str:
        memoria = io.BytesIO()
        texturas.pedra().save(memoria, format="PNG")
        url = "data:image/png;base64," + base64.b64encode(memoria.getvalue()).decode("ascii")
        ponte.text("create_texture", name="mascara", width=16, height=16, data=url)
        ponte.text("apply_texture", id="cranio", texture="mascara", applyTo="all")
        imagem = imagens(ponte.call("get_texture", texture="mascara"))
        return f"pixels enviados como data URL viraram textura; {len(imagem)} imagem devolvida"

    def criar_animacao() -> str:
        ponte.text("create_animation", name="prova_andar", loop=True, animation_length=1.0,
                   bones={"cabeca": [{"time": 0, "rotation": [0, 0, 0]}, {"time": 0.5, "rotation": [0, 25, 0]}, {"time": 1, "rotation": [0, 0, 0]}]})
        nota = "tres quadros-chave de rotacao no osso cabeca"
        try:
            ponte.text("manage_keyframes", action="create", animation_id=ANIMACAO, bone_name="cabeca",
                       channel="rotation", keyframes=[{"time": 0.25, "values": [0, 12, 0]}])
            nota += "; manage_keyframes acrescentou o quarto sem erro"
        except PonteError as erro:
            nota += f"; manage_keyframes acrescentou o quarto, mas devolveu erro: {str(erro)[:90]}"
        return nota

    def exportar() -> str:
        fonte = SAIDA / "prova-da-ponte.bbmodel"
        ponte.text("export_model", codec_id="project", path=str(fonte), max_content_length=0)
        dados = json.loads(fonte.read_text(encoding="utf-8"))
        quadros = {
            anim.get("name"): {osso.get("name"): len(osso.get("keyframes") or []) for osso in (anim.get("animators") or {}).values()}
            for anim in dados.get("animations", [])
        }
        geometria = SAIDA / "prova-da-ponte.geo.json"
        ponte.text("export_model", codec_id="bedrock", path=str(geometria), max_content_length=0)
        lido = json.loads(geometria.read_text(encoding="utf-8"))
        ossos = [(osso.get("name"), osso.get("parent")) for osso in lido["minecraft:geometry"][0]["bones"]]
        return f"fonte no formato {dados['meta'].get('model_format')}, quadros {quadros}, ossos {ossos}"

    passo("Criar arquivo", criar_arquivo)
    passo("Criar osso e pivo", criar_osso)
    passo("Criar cubo", criar_cubo)
    passo("Aplicar textura", aplicar_textura)
    passo("Criar animacao", criar_animacao)
    passo("Exportar", exportar)
    return linhas


def principal() -> int:
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")
    print("| Operacao | Resultado | Observacao |")
    print("|---|---|---|")
    falhas = 0
    try:
        for nome, ok, nota in provas(Ponte()):
            falhas += not ok
            print(f"| {nome} | {'funcionou' if ok else 'FALHOU'} | {nota} |")
    except PonteError as erro:
        falhas += 1
        print(f"| Ponte | FALHOU | {erro} |")
    return 1 if falhas else 0


if __name__ == "__main__":
    sys.exit(principal())
