#!/usr/bin/env python3
"""Cliente minimo para a ponte do Blockbench (MCP sobre HTTP).

A ponte e o plugin que roda dentro do Blockbench e responde em
http://127.0.0.1:3000/bb-mcp. Ela so existe com o Blockbench aberto.

Uso (a partir da raiz do repositorio):

    python tools/blockbench/ponte.py tools
        lista as ferramentas que a ponte oferece

    python tools/blockbench/ponte.py schema NOME [NOME ...]
        mostra o esquema de entrada de cada ferramenta

    python tools/blockbench/ponte.py call NOME '{"arg": valor}' [--img prefixo]
        chama uma ferramenta; com --img grava as imagens devolvidas

Como modulo:

    from ponte import Ponte
    p = Ponte()
    print(p.text("get_project_info"))

So usa a biblioteca padrao do Python. Recusa as quatro ferramentas
desabilitadas na configuracao do responsavel (risky_eval, trigger_action,
emulate_clicks, fill_dialog), mesmo que a ponte passe a oferece-las.
"""
from __future__ import annotations

import argparse
import base64
import json
import sys
import urllib.error
import urllib.request

URL_PADRAO = "http://127.0.0.1:3000/bb-mcp"
PROIBIDAS = ("risky_eval", "trigger_action", "emulate_clicks", "fill_dialog")
PROTOCOLO = "2025-03-26"


class PonteError(RuntimeError):
    """A ponte recusou a chamada ou nao respondeu."""


def texto(result: dict) -> str:
    """Junta os itens de texto de uma resposta de tools/call."""
    return "\n".join(
        item.get("text", "") for item in result.get("content", []) if item.get("type") == "text"
    )


def imagens(result: dict) -> list[tuple[str, bytes]]:
    """Devolve (extensao, bytes) de cada imagem da resposta."""
    saida = []
    for item in result.get("content", []):
        if item.get("type") == "image" and item.get("data"):
            mime = item.get("mimeType", "image/png")
            ext = mime.rsplit("/", 1)[-1].replace("jpeg", "jpg")
            saida.append((ext, base64.b64decode(item["data"])))
    return saida


class Ponte:
    def __init__(self, url: str = URL_PADRAO, timeout: float = 60.0):
        self.url = url
        self.timeout = timeout
        self.session: str | None = None
        self._id = 0

    def _next(self) -> int:
        self._id += 1
        return self._id

    def _post(self, payload: dict) -> dict | None:
        headers = {
            "Content-Type": "application/json",
            "Accept": "application/json, text/event-stream",
        }
        if self.session:
            headers["Mcp-Session-Id"] = self.session
        pedido = urllib.request.Request(
            self.url, data=json.dumps(payload).encode("utf-8"), headers=headers, method="POST"
        )
        try:
            with urllib.request.urlopen(pedido, timeout=self.timeout) as resposta:
                corpo = resposta.read().decode("utf-8")
                sessao = resposta.headers.get("Mcp-Session-Id")
                if sessao:
                    self.session = sessao
        except urllib.error.HTTPError as erro:
            detalhe = erro.read().decode("utf-8", "replace")[:400]
            raise PonteError(f"HTTP {erro.code} ao falar com a ponte: {detalhe}") from None
        except urllib.error.URLError as erro:
            raise PonteError(
                f"sem conexao com a ponte em {self.url} ({erro.reason}). "
                "O Blockbench precisa estar aberto."
            ) from None
        if not corpo.strip():
            return None  # notificacao aceita
        return self._ler(corpo)

    @staticmethod
    def _ler(corpo: str) -> dict:
        corpo = corpo.strip()
        if corpo.startswith("{"):
            return json.loads(corpo)
        for linha in corpo.splitlines():  # resposta em texto/event-stream
            if linha.startswith("data:"):
                return json.loads(linha[5:].strip())
        raise PonteError(f"resposta ilegivel da ponte: {corpo[:200]}")

    def initialize(self, cliente: str = "helheim-ponte") -> dict | None:
        """Abre a sessao com a ponte. Nao faz nada se a sessao ja existe."""
        if self.session:
            return None
        return self._post(
            {
                "jsonrpc": "2.0",
                "id": self._next(),
                "method": "initialize",
                "params": {
                    "protocolVersion": PROTOCOLO,
                    "capabilities": {},
                    "clientInfo": {"name": cliente, "version": "0.1"},
                },
            }
        )

    def tools(self) -> list[dict]:
        self.initialize()
        resposta = self._post({"jsonrpc": "2.0", "id": self._next(), "method": "tools/list"})
        return (resposta or {}).get("result", {}).get("tools", [])

    def call(self, nome: str, **argumentos) -> dict:
        """Chama uma ferramenta e devolve o resultado (content, isError, ...)."""
        if nome in PROIBIDAS:
            raise PonteError(f'"{nome}" esta desabilitada na configuracao do responsavel.')
        self.initialize()
        self._post({"jsonrpc": "2.0", "method": "notifications/initialized"})
        resposta = self._post(
            {
                "jsonrpc": "2.0",
                "id": self._next(),
                "method": "tools/call",
                "params": {"name": nome, "arguments": argumentos},
            }
        ) or {}
        if "error" in resposta:
            raise PonteError(f"{nome}: {resposta['error'].get('message')}")
        resultado = resposta.get("result", {})
        if resultado.get("isError"):
            raise PonteError(f"{nome} recusou: {texto(resultado)[:600]}")
        return resultado

    def text(self, nome: str, **argumentos) -> str:
        return texto(self.call(nome, **argumentos))


def main(argv: list[str] | None = None) -> int:
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")
    parser = argparse.ArgumentParser(description="Cliente da ponte do Blockbench")
    parser.add_argument("--url", default=URL_PADRAO, help="endereco da ponte")
    sub = parser.add_subparsers(dest="comando", required=True)
    sub.add_parser("tools")
    s = sub.add_parser("schema")
    s.add_argument("nomes", nargs="+")
    c = sub.add_parser("call")
    c.add_argument("nome")
    c.add_argument("argumentos", nargs="?", default="{}")
    c.add_argument("--img", help="prefixo dos arquivos de imagem devolvidos")
    c.add_argument("--timeout", type=float, default=60.0)
    args = parser.parse_args(argv)

    ponte = Ponte(args.url, timeout=getattr(args, "timeout", 60.0))
    try:
        if args.comando == "tools":
            for ferramenta in ponte.tools():
                print(ferramenta["name"])
        elif args.comando == "schema":
            for ferramenta in ponte.tools():
                if ferramenta["name"] in args.nomes:
                    print(f"## {ferramenta['name']}")
                    print(json.dumps(ferramenta.get("inputSchema", {}), ensure_ascii=False))
        else:
            resultado = ponte.call(args.nome, **json.loads(args.argumentos))
            if args.img:
                for i, (ext, dados) in enumerate(imagens(resultado)):
                    caminho = f"{args.img}{i}.{ext}"
                    with open(caminho, "wb") as saida:
                        saida.write(dados)
                    print(f"imagem gravada em {caminho}")
            print(texto(resultado))
    except (PonteError, ValueError, OSError) as erro:
        print(f"ERRO: {erro}", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
