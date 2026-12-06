"""Decodifica um chunk de um arquivo de regiao (.mca) do Minecraft 1.21 direto do disco.

Evidencia independente do servidor: mostra quais blocos estao gravados no arquivo de regiao
depois de o processo do servidor ja ter sido encerrado. Tambem desenha cortes (plantas) do
chunk em texto, para revisar uma construcao sem abrir o cliente.

Uso:
    python region_dump.py <arquivo.mca> --chunk 0 0 --show 8,63,6 9,63,13
    python region_dump.py <arquivo.mca> --chunk 0 0 --cut y=63 --box 0,0,15,15
    python region_dump.py <arquivo.mca> --chunk 0 0 --cut x=8 --box 3,56,15,67

    --show X,Y,Z  : coordenadas absolutas de blocos a conferir (varias permitidas)
    --cut  y=N|x=N|z=N : plano do corte (y = planta horizontal; x e z = cortes verticais)
    --box   X1,A,X2,B   : para y=N e o retangulo x1,z1,x2,z2; para x=N ou z=N e z1,y1,z2,y2
                          (ou x1,y1,x2,y2), em coordenadas absolutas
    --legend       : imprime a contagem de todos os blocos do chunk

Autoria: GLM 5.4 (tarefa M1-T1). Ferramenta de teste; nao faz parte do JAR do mod.
"""

import argparse
import struct
import sys
import zlib
from pathlib import Path

sys.dont_write_bytecode = True  # nao deixa __pycache__ na pasta de testes
sys.path.insert(0, str(Path(__file__).resolve().parent))
from nbt_dump import read_payload, read_named_tag  # noqa: E402  (reusa o leitor de NBT)

SECTOR = 4096
MASK64 = (1 << 64) - 1

# Um caractere por material, para os cortes em texto.
GLYPHS = {
    "minecraft:air": ".",
    "helheim:return_brazier": "*",
    "minecraft:emerald_block": "E",
    "minecraft:stone_bricks": "B",
    "minecraft:cracked_stone_bricks": "b",
    "minecraft:chiseled_stone_bricks": "j",
    "minecraft:deepslate_bricks": "K",
    "minecraft:deepslate_tiles": "T",
    "minecraft:cracked_deepslate_tiles": "t",
    "minecraft:deepslate_tile_slab": "=",
    "minecraft:polished_blackstone_bricks": "P",
    "minecraft:polished_blackstone": "p",
    "minecraft:iron_bars": "+",
    "minecraft:lantern": "L",
    "minecraft:barrel": "R",
    "minecraft:crafting_table": "C",
    "minecraft:dark_oak_fence": "f",
    "minecraft:snow_block": "s",
    "minecraft:snow": ",",
    "minecraft:stone": "#",
    "minecraft:deepslate": "%",
    "minecraft:tuff": "u",
    "minecraft:gravel": "g",
    "minecraft:calcite": "c",
    "minecraft:packed_ice": "i",
    "minecraft:ice": "I",
    "minecraft:blue_ice": "J",
    "minecraft:soul_soil": "o",
    "minecraft:water": "~",
    "minecraft:bedrock": "@",
    "minecraft:short_grass": "'",
    "minecraft:tall_grass": '"',
    "minecraft:soul_fire": "w",
}


def read_chunk(path, chunk_x, chunk_z):
    raw = Path(path).read_bytes()
    index = chunk_x + chunk_z * 32
    offset, count = struct.unpack_from(">IB", raw, index * 4)
    offset >>= 8
    if offset == 0:
        raise SystemExit("chunk (%d, %d) nao existe em %s" % (chunk_x, chunk_z, path))
    start = offset * SECTOR
    length, compression = struct.unpack_from(">IB", raw, start)[0], raw[start + 4]
    data = raw[start + 5:start + 4 + length]
    if compression == 1:
        import gzip
        data = gzip.decompress(data)
    elif compression == 2:
        data = zlib.decompress(data)
    elif compression != 3:
        raise SystemExit("compressao %d nao suportada" % compression)
    _, tag, _ = read_named_tag(data, 0, named=True)
    return tag


class Chunk:
    """Blocos de um chunk, com acesso por coordenadas absolutas."""

    def __init__(self, tag, chunk_x, chunk_z):
        self.min_x = chunk_x * 16
        self.min_z = chunk_z * 16
        self.sections = {}
        for section in tag.get("sections", []):
            y = section["Y"]
            self.sections[y] = self._decode(section.get("block_states", {}))

    @staticmethod
    def _decode(block_states):
        palette = []
        for entry in block_states.get("palette", []):
            palette.append(entry["Name"])
        data = block_states.get("data")
        if not data:
            return [0] * 4096, palette
        bits = max(4, (max(0, len(palette) - 1)).bit_length())
        per_long = 64 // bits
        blocks = []
        for value in data:
            value &= MASK64
            for i in range(per_long):
                blocks.append((value >> (i * bits)) & ((1 << bits) - 1))
        return blocks[:4096], palette

    def block(self, x, y, z):
        section = self.sections.get(y >> 4)
        if section is None:
            return "minecraft:air"
        blocks, palette = section
        index = ((y & 15) * 16 + (z & 15)) * 16 + (x & 15)
        return palette[blocks[index]]

    def counts(self):
        total = {}
        for blocks, palette in self.sections.values():
            for index in blocks:
                total[palette[index]] = total.get(palette[index], 0) + 1
        return total


def cut(chunk, plane, box):
    x1, a1, x2, a2 = box
    rows = []
    if plane.startswith("y="):
        y = int(plane[2:])
        for z in range(a1, a2 + 1):
            rows.append(("z=%d" % z, "".join(GLYPHS.get(chunk.block(x, y, z), "?") for x in range(x1, x2 + 1))))
    elif plane.startswith("x="):
        x = int(plane[2:])
        for y in range(a2, a1 - 1, -1):
            rows.append(("y=%d" % y, "".join(GLYPHS.get(chunk.block(x, y, z), "?") for z in range(x1, x2 + 1))))
    elif plane.startswith("z="):
        z = int(plane[2:])
        for y in range(a2, a1 - 1, -1):
            rows.append(("y=%d" % y, "".join(GLYPHS.get(chunk.block(x, y, z), "?") for x in range(x1, x2 + 1))))
    else:
        raise SystemExit("corte invalido: %s" % plane)
    return rows


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("region")
    parser.add_argument("--chunk", nargs=2, type=int, default=[0, 0], metavar=("X", "Z"))
    parser.add_argument("--show", nargs="*", default=[], metavar="X,Y,Z")
    parser.add_argument("--cut", nargs="*", default=[], metavar="y=N|x=N|z=N")
    parser.add_argument("--box", nargs="*", default=[], metavar="X1,A,X2,B")
    parser.add_argument("--legend", action="store_true")
    args = parser.parse_args()

    tag = read_chunk(args.region, args.chunk[0], args.chunk[1])
    chunk = Chunk(tag, args.chunk[0], args.chunk[1])
    print("  arquivo: %s (%d bytes)" % (args.region, Path(args.region).stat().st_size))
    print("  chunk (%d, %d): status %s, DataVersion %s, %d secoes" % (args.chunk[0], args.chunk[1], tag.get("Status"), tag.get("DataVersion"), len(chunk.sections)))

    for spec in args.show:
        x, y, z = (int(part) for part in spec.split(","))
        print("  bloco em (%d, %d, %d): %s" % (x, y, z, chunk.block(x, y, z)))

    for index, plane in enumerate(args.cut):
        box = [int(part) for part in args.box[index].split(",")]
        rows = cut(chunk, plane, box)
        print("  corte %s, caixa %s:" % (plane, args.box[index]))
        width = max(len(label) for label, _ in rows)
        for label, line in rows:
            print("    %s |%s|" % (label.rjust(width), line))

    if args.legend:
        print("  blocos no chunk (contagem):")
        for name, count in sorted(chunk.counts().items(), key=lambda item: -item[1]):
            print("    %-44s %6d  %s" % (name, count, GLYPHS.get(name, "?")))
    return 0


if __name__ == "__main__":
    sys.exit(main())
