"""Le um arquivo NBT do Minecraft (playerdata ou dado salvo) direto do disco, sem o servidor.

Evidencia independente de persistencia: mostra o que esta gravado no arquivo depois de o
processo do servidor ja ter sido encerrado.

Uso:
    python nbt_dump.py player --dir <world/playerdata> --name <nome do jogador>
    python nbt_dump.py file <caminho do arquivo .dat>

Autoria: GLM 5.4 (tarefa M1-T1). Ferramenta de teste; nao faz parte do JAR do mod.
"""

import argparse
import gzip
import hashlib
import struct
import sys
import uuid
from pathlib import Path

BYTE, SHORT, INT, LONG, FLOAT, DOUBLE, BYTE_ARRAY, STRING, LIST, COMPOUND, INT_ARRAY, LONG_ARRAY = range(1, 13)


def read_named_tag(data, offset, named=True):
    tag_type = data[offset]
    offset += 1
    name = ""
    if tag_type == 0:
        return name, None, offset
    if named:
        length = struct.unpack_from(">H", data, offset)[0]
        offset += 2
        name = data[offset:offset + length].decode("utf-8")
        offset += length
    value, offset = read_payload(data, offset, tag_type)
    return name, value, offset


def read_payload(data, offset, tag_type):
    if tag_type == BYTE:
        return struct.unpack_from(">b", data, offset)[0], offset + 1
    if tag_type == SHORT:
        return struct.unpack_from(">h", data, offset)[0], offset + 2
    if tag_type == INT:
        return struct.unpack_from(">i", data, offset)[0], offset + 4
    if tag_type == LONG:
        return struct.unpack_from(">q", data, offset)[0], offset + 8
    if tag_type == FLOAT:
        return struct.unpack_from(">f", data, offset)[0], offset + 4
    if tag_type == DOUBLE:
        return struct.unpack_from(">d", data, offset)[0], offset + 8
    if tag_type == BYTE_ARRAY:
        count = struct.unpack_from(">i", data, offset)[0]
        offset += 4
        return list(struct.unpack_from(">%db" % count, data, offset)), offset + count
    if tag_type == STRING:
        length = struct.unpack_from(">H", data, offset)[0]
        offset += 2
        return data[offset:offset + length].decode("utf-8"), offset + length
    if tag_type == LIST:
        element_type = data[offset]
        count = struct.unpack_from(">i", data, offset + 1)[0]
        offset += 5
        items = []
        for _ in range(count):
            value, offset = read_payload(data, offset, element_type)
            items.append(value)
        return items, offset
    if tag_type == COMPOUND:
        result = {}
        while True:
            name, value, offset = read_named_tag(data, offset, named=True)
            if value is None and name == "" and data[offset - 1] == 0:
                break
            result[name] = value
        return result, offset
    if tag_type == INT_ARRAY:
        count = struct.unpack_from(">i", data, offset)[0]
        offset += 4
        return list(struct.unpack_from(">%di" % count, data, offset)), offset + 4 * count
    if tag_type == LONG_ARRAY:
        count = struct.unpack_from(">i", data, offset)[0]
        offset += 4
        return list(struct.unpack_from(">%dq" % count, data, offset)), offset + 8 * count
    raise ValueError("tipo de tag NBT desconhecido: %d" % tag_type)


def load(path):
    raw = Path(path).read_bytes()
    if raw[:2] == b"\x1f\x8b":
        raw = gzip.decompress(raw)
    name, value, _ = read_named_tag(raw, 0, named=True)
    return value


def offline_uuid(name):
    digest = hashlib.md5(("OfflinePlayer:" + name).encode("utf-8")).digest()
    return str(uuid.UUID(bytes=digest, version=3))


def dump_player(tag):
    out = []
    out.append("  Dimension: %s" % tag.get("Dimension"))
    pos = tag.get("Pos", [])
    out.append("  Pos: (%.3f, %.3f, %.3f)" % tuple(pos))
    out.append("  Health: %s" % tag.get("Health"))
    out.append("  playerGameType: %s (0 = sobrevivencia)" % tag.get("playerGameType"))
    out.append("  Rotation (yaw, pitch): %s" % tag.get("Rotation"))
    out.append("  Inventory:")
    def slot_number(value):
        return value & 0xFF if isinstance(value, int) else value

    for item in sorted(tag.get("Inventory", []), key=lambda i: slot_number(i.get("Slot", -1))):
        custom = item.get("components", {}).get("minecraft:custom_name")
        slot = slot_number(item.get("Slot"))
        out.append("    slot %3s%s: %-28s x%-2s %s" % (slot, " (mao secundaria)" if slot == 150 else "               ", item.get("id"), item.get("count"), custom or ""))
    data = tag.get("neoforge:attachments", {})
    out.append("  neoforge:attachments (anexos persistentes do NeoForge): %s" % (data if data else "{}"))
    return out


def dump_generic(tag):
    return ["  " + repr(tag)]


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    sub = parser.add_subparsers(dest="mode", required=True)
    player = sub.add_parser("player")
    player.add_argument("--dir", required=True)
    player.add_argument("--name", required=True)
    file = sub.add_parser("file")
    file.add_argument("path")
    args = parser.parse_args()

    if args.mode == "player":
        path = Path(args.dir) / (offline_uuid(args.name) + ".dat")
        print("  jogador: %s" % args.name)
        print("  UUID offline: %s" % offline_uuid(args.name))
        print("  arquivo: %s (%d bytes)" % (path, path.stat().st_size if path.exists() else 0))
        if not path.exists():
            print("  AUSENTE")
            return 1
        tag = load(path)
        lines = dump_player(tag)
    else:
        path = Path(args.path)
        print("  arquivo: %s (%d bytes)" % (path, path.stat().st_size))
        tag = load(path)
        lines = dump_player(tag) if "Inventory" in tag and "Pos" in tag else dump_generic(tag)
    for line in lines:
        print(line)
    return 0


if __name__ == "__main__":
    sys.exit(main())
