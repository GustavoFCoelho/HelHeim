"""Confere, nos recursos do JAR construido, o tipo de renderizacao de cada bloco do mod.

E a mesma regra que o NeoForge 21.1.268 aplica no cliente ao assar os modelos:

    ExtendedBlockModelDeserializer              le "render_type" do JSON do modelo
    BlockGeometryBakingContext.getRenderTypeHint   herda a dica do pai mais proximo que a declare
    SimpleUnbakedGeometry.bake                  resolve a dica em NamedRenderTypeManager
    SimpleBakedModel.getRenderTypes              usa a dica; sem dica, cai em ItemBlockRenderTypes
    ItemBlockRenderTypes.BLOCK_RENDER_TYPES      mapa dos blocos do vanilla, com padrao SOLID
    NamedRenderTypeManager                      solid, cutout, cutout_mipped, cutout_mipped_all,
                                                translucent, tripwire

Um bloco so ganha recorte se o seu proprio modelo (ou um pai da cadeia) declarar "render_type".
Os blocos do vanilla recebem a camada pelo mapa interno; um bloco de mod que apenas referencia um
modelo do vanilla fica com SOLID, e as faces transparentes dele sao desenhadas com fundo opaco.

Uso:
    python validate_assets.py <jar do mod> <client jar do vanilla 1.21.1> [--expect bloco=camada ...]

    --expect helheim:return_brazier=minecraft:cutout

Exit 0 se tudo estiver certo, 1 se alguma conferencia falhar.

Autoria: GLM 5.4 (tarefa M1-T1, rodada 2). Ferramenta de teste; nao faz parte do JAR do mod.
"""

import argparse
import json
import struct
import sys
import zipfile
import zlib

REGISTERED = {
    "minecraft:solid": "solid",
    "minecraft:cutout": "cutout",
    "minecraft:cutout_mipped": "cutout_mipped",
    "minecraft:cutout_mipped_all": "cutout_mipped_all",
    "minecraft:translucent": "translucent",
    "minecraft:tripwire": "tripwire",
}
TRANSPARENT_LAYERS = {"minecraft:cutout", "minecraft:cutout_mipped", "minecraft:cutout_mipped_all", "minecraft:translucent"}
# Modelos sem arquivo proprio: encadeiam a cadeia de pais.
VIRTUAL_MODELS = {"minecraft:builtin/generated", "minecraft:builtin/entity"}


def model_file(model_id):
    namespace, _, path = model_id.partition(":")
    return "assets/%s/models/%s.json" % (namespace or "minecraft", path)


def read_json(jars, name):
    for label, jar in jars:
        try:
            return label, json.loads(jar.read(name).decode("utf-8"))
        except KeyError:
            continue
    return None, None


def load_model(model_id, jars):
    where, model = read_json(jars, model_file(model_id))
    if model is None:
        raise SystemExit("modelo ausente: %s (%s)" % (model_id, model_file(model_id)))
    return where, model


def normalize(model_id):
    """Identificador de modelo como o jogo o interpreta: sem namespace, o padrao e minecraft."""
    return model_id if ":" in model_id else "minecraft:" + model_id


def chain(model_id, jars):
    """Cadeia de pais do modelo, do filho para a raiz (BlockModel.resolveParent)."""
    seen = set()
    current = normalize(model_id)
    result = []
    while current and current not in VIRTUAL_MODELS and current not in seen:
        seen.add(current)
        where, model = load_model(current, jars)
        result.append((current, where, model))
        current = normalize(model["parent"]) if model.get("parent") else None
    return result


def render_type_hint(models):
    """BlockGeometryBakingContext.getRenderTypeHint: a dica do modelo ou a do pai mais próximo."""
    for model_id, _, model in models:
        if "render_type" in model:
            return model_id, model["render_type"]
    return None, None


def textures_of(models):
    """Texturas resolvidas da cadeia: as do filho sobrescrevem as do pai."""
    merged = {}
    for _, _, model in reversed(models):
        merged.update(model.get("textures", {}))
    referenced = set()
    for _, _, model in models:
        for element in model.get("elements", []):
            for face in element.get("faces", {}).values():
                referenced.add(face.get("texture", ""))
    return merged, referenced


def decode_png(data):
    """Decodifica um PNG simples (sem entrelacamento) e devolve (largura, altura, amostras)."""
    if data[:8] != b"\x89PNG\r\n\x1a\n":
        raise ValueError("nao e PNG")
    offset = 8
    width = height = depth = color = interlace = None
    palette = None
    transparency = None
    payload = b""
    while offset < len(data):
        length, kind = struct.unpack_from(">I4s", data, offset)
        body = data[offset + 8:offset + 8 + length]
        offset += 12 + length
        if kind == b"IHDR":
            width, height, depth, color, _, _, interlace = struct.unpack(">IIBBBBB", body)
        elif kind == b"PLTE":
            palette = body
        elif kind == b"tRNS":
            transparency = body
        elif kind == b"IDAT":
            payload += body
        elif kind == b"IEND":
            break
    if interlace:
        raise ValueError("PNG entrelacado nao suportado")
    channels = {0: 1, 2: 3, 3: 1, 4: 2, 6: 4}[color]
    raw = zlib.decompress(payload)
    stride = (width * channels * depth + 7) // 8
    previous = bytearray(stride)
    rows = []
    position = 0
    for _ in range(height):
        filter_type = raw[position]
        line = bytearray(raw[position + 1:position + 1 + stride])
        position += 1 + stride
        for i in range(stride):
            left = line[i - channels] if i >= channels else 0
            up = previous[i]
            upper_left = previous[i - channels] if i >= channels else 0
            if filter_type == 1:
                line[i] = (line[i] + left) & 255
            elif filter_type == 2:
                line[i] = (line[i] + up) & 255
            elif filter_type == 3:
                line[i] = (line[i] + ((left + up) >> 1)) & 255
            elif filter_type == 4:
                estimate = left + up - upper_left
                distances = (abs(estimate - left), abs(estimate - up), abs(estimate - upper_left))
                nearest = (left, up, upper_left)[distances.index(min(distances))]
                line[i] = (line[i] + nearest) & 255
        rows.append(line)
        previous = line
    return width, height, rows, depth, color, palette, transparency


def alpha_of(rows, width, depth, color, transparency):
    """Devolve (total de pixels, quantidade com alpha < 255). None se o formato nao foi avaliado."""
    channels = {0: 1, 2: 3, 3: 1, 4: 2, 6: 4}[color]
    if color in (0, 2):
        return None  # sem canal alpha; so haveria transparencia por chave de cor
    total = 0
    transparent = 0
    mask = (1 << depth) - 1
    for line in rows:
        for pixel in range(width):
            values = []
            for channel in range(channels):
                bit = (pixel * channels + channel) * depth
                values.append((line[bit >> 3] >> (8 - depth - (bit & 7))) & mask)
            total += 1
            if color == 3:
                index = values[0]
                transparent += transparency is not None and index < len(transparency) and transparency[index] < 255
            else:
                transparent += values[-1] < mask
    return total, transparent


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("mod_jar")
    parser.add_argument("vanilla_jar")
    parser.add_argument("--expect", action="append", default=[], metavar="bloco=camada")
    args = parser.parse_args()

    failures = []
    try:
        mod = zipfile.ZipFile(args.mod_jar)
        vanilla = zipfile.ZipFile(args.vanilla_jar)
    except (zipfile.BadZipFile, OSError) as error:
        print("  FALHA: nao foi possivel abrir os JARs: %s" % error)
        return 1
    jars = [("mod", mod), ("vanilla", vanilla)]

    print("  JAR do mod: %s" % args.mod_jar)
    print("  JAR do vanilla: %s" % args.vanilla_jar)

    blockstates = sorted(name for name in mod.namelist() if name.startswith("assets/") and "/blockstates/" in name and name.endswith(".json"))
    if not blockstates:
        print("  FALHA: o JAR do mod nao tem blockstates")
        return 1

    resolved = {}
    for name in blockstates:
        namespace = name.split("/")[1]
        block = "%s:%s" % (namespace, name.rsplit("/", 1)[1][:-5])
        definition = json.loads(mod.read(name).decode("utf-8"))
        models = set()

        def collect(node):
            """Variações simples, lista de variações e multipart: coleta todo "model" do blockstate."""
            if isinstance(node, list):
                for item in node:
                    collect(item)
            elif isinstance(node, dict):
                if "model" in node:
                    models.add(node["model"])
                for value in node.values():
                    if isinstance(value, (dict, list)):
                        collect(value)

        collect(definition)
        if not models:
            failures.append("%s: blockstate sem modelos" % block)
            continue
        print("  bloco %s  (%s, %d variante(s) de modelo)" % (block, name, len(models)))

        textures_used = set()
        layers = set()
        for model_id in sorted(models):
            if ":" not in model_id:
                model_id = "minecraft:" + model_id
            models_chain = chain(model_id, jars)
            hint_at, hint = render_type_hint(models_chain)
            effective = hint if hint is not None else "minecraft:solid"
            layers.add(effective)
            resolved[(block, model_id)] = (effective, hint_at)
            path = " -> ".join(where + ":" + mid for mid, where, _ in models_chain)
            print("    modelo %s" % model_id)
            print("      cadeia de pais: %s" % path)
            if hint is None:
                print("      render_type: nenhum modelo da cadeia declara -> padrao do NeoForge para bloco fora do mapa do vanilla: solid")
            else:
                print("      render_type: %s (declarado em %s)" % (hint, hint_at))
            if effective not in REGISTERED:
                failures.append("%s: camada %s nao esta entre as registradas no NamedRenderTypeManager" % (block, effective))
            merged, referenced = textures_of(models_chain)
            for reference in sorted(referenced):
                if not reference.startswith("#") or reference[1:] not in merged:
                    continue
                texture = merged[reference[1:]]
                if ":" not in texture:
                    texture = "minecraft:" + texture
                texture_namespace, _, texture_path = texture.partition(":")
                texture_name = "assets/%s/textures/%s.png" % (texture_namespace or "minecraft", texture_path)
                data = None
                for _, jar in jars:
                    try:
                        data = jar.read(texture_name)
                        break
                    except KeyError:
                        continue
                if data is None:
                    failures.append("%s: textura ausente: %s" % (block, texture))
                    continue
                try:
                    width, height, rows, depth, color, palette, transparency = decode_png(data)
                    alphas = alpha_of(rows, width, depth, color, transparency)
                except Exception as error:  # formato nao avaliado
                    print("      textura %-12s %s (%s): nao avaliada (%s)" % (reference, texture, texture_name, error))
                    continue
                if alphas is None:
                    print("      textura %-12s %s: formato nao avaliado (profundidade %d, cor %d)" % (reference, texture, depth, color))
                    continue
                total, transparent = alphas
                share = 100.0 * transparent / total if total else 0.0
                print("      textura %-12s %s (%dx%d): %d de %d pixels transparentes (%.0f%%)" % (reference, texture, width, height, transparent, total, share))
                if transparent:
                    textures_used.add(texture)

        if len(layers) != 1:
            failures.append("%s: variantes com camadas diferentes: %s" % (block, sorted(layers)))
        layer = next(iter(layers))
        if textures_used and layer == "minecraft:solid":
            failures.append("%s: usa texturas com pixels transparentes (%s) mas renderiza na camada solid: fundo opaco" % (block, sorted(textures_used)))

    # A fogueira das almas do vanilla, para comparacao: a cadeia nao declara camada nenhuma.
    vanilla_chain = chain("minecraft:block/soul_campfire", jars)
    vanilla_hint_at, vanilla_hint = render_type_hint(vanilla_chain)
    print("  comparacao: minecraft:block/soul_campfire tem render_type declarado? %s"
          % ("sim, em %s" % vanilla_hint_at if vanilla_hint else "nao; no vanilla ela recebe cutout pelo mapa interno ItemBlockRenderTypes, que so vale para blocos do proprio jogo"))
    if vanilla_hint is not None:
        print("  aviso: a cadeia do vanilla passou a declarar render_type; a dica do mod virou redundante (nao nociva)")

    expectations = dict(item.split("=", 1) for item in args.expect)
    for (block, _), (effective, _) in sorted(resolved.items()):
        if block in expectations and effective != expectations[block]:
            failures.append("%s: camada %s, esperado %s" % (block, effective, expectations[block]))
    for block, expected in expectations.items():
        if block not in {item[0] for item in resolved}:
            failures.append("%s: bloco esperado nao tem blockstate no JAR" % block)

    if failures:
        print("  RESULTADO: FALHOU")
        for failure in failures:
            print("    - %s" % failure)
        return 1
    print("  RESULTADO: OK (%d blockstate(s), %d modelo(s) conferidos)" % (len(blockstates), len(resolved)))
    return 0


if __name__ == "__main__":
    sys.exit(main())
