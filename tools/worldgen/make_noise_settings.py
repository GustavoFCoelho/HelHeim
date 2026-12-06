"""Gera a regra de terreno de Helheim (noise settings) a partir do overworld.json do Minecraft 1.21.1.

Autoria: GLM 5.4 (tarefa M1-T1).

Uso:
    python make_noise_settings.py <caminho>/overworld.json <saida>/helheim.json

O que é mantido do arquivo original: roteador de ruído (noise_router), alvo de spawn
(spawn_target) e parâmetros físicos (nível do mar, aquíferos, veios de minério).
O que é substituído: a regra de superfície, pela paleta funerária de Helheim.
O arquivo original é baixado do jogo vanilla; nenhum conteúdo vanilla é redistribuído
além dos valores numéricos de configuração de mundo que ele define.
"""

import json
import sys


def seq(*items):
    return {"type": "minecraft:sequence", "sequence": list(items)}


def cond(if_true, then_run):
    return {"type": "minecraft:condition", "if_true": if_true, "then_run": then_run}


def block(name):
    return {"type": "minecraft:block", "result_state": {"Name": name}}


def floor_depth(offset):
    return {
        "type": "minecraft:stone_depth",
        "surface_type": "floor",
        "add_surface_depth": False,
        "secondary_depth_range": 0,
        "offset": offset,
    }


def band(low, high, noise="minecraft:surface"):
    return {"type": "minecraft:noise_threshold", "noise": noise, "min_threshold": low, "max_threshold": high}


def gradient(name, low, high):
    return {
        "type": "minecraft:vertical_gradient",
        "random_name": name,
        "true_at_and_below": low,
        "false_at_and_above": high,
    }


UNDERWATER = seq(
    cond(floor_depth(0), block("minecraft:gravel")),
    block("minecraft:stone"),
)

# Paleta da superfície exposta: neve dura com placas de gelo antigo, faixas de cinza de alma
# (solo de alma, onde o fogo azul pode nascer) e veios claros de calcita sobre tufo.
EXPOSED = seq(
    cond(band(0.62, 1.01), block("minecraft:packed_ice")),
    cond(band(-1.01, -0.62), block("minecraft:soul_soil")),
    cond(band(0.45, 1.01, "minecraft:surface_secondary"), block("minecraft:calcite")),
    block("minecraft:snow_block"),
)

SUBSURFACE = seq(
    cond(band(0.62, 1.01), block("minecraft:packed_ice")),
    cond(band(-1.01, -0.62), block("minecraft:soul_soil")),
    cond(band(0.45, 1.01, "minecraft:surface_secondary"), block("minecraft:calcite")),
    block("minecraft:tuff"),
)

SURFACE_RULE = seq(
    cond(gradient("minecraft:bedrock_floor", {"above_bottom": 0}, {"above_bottom": 5}), block("minecraft:bedrock")),
    cond(gradient("minecraft:deepslate", {"absolute": 0}, {"absolute": 192}), block("minecraft:deepslate")),
    cond(
        {
            "type": "minecraft:water",
            "offset": 0,
            "surface_depth_multiplier": 0,
            "add_stone_depth": False,
        },
        UNDERWATER,
    ),
    cond(floor_depth(0), EXPOSED),
    cond(floor_depth(1), SUBSURFACE),
    cond(floor_depth(2), seq(cond(band(-1.01, -0.62), block("minecraft:soul_soil")), block("minecraft:tuff"))),
    cond(floor_depth(3), block("minecraft:tuff")),
    # Mais fundo vale o default_block do arquivo: pedra.
)


def main() -> int:
    if len(sys.argv) != 3:
        print(__doc__)
        return 2
    with open(sys.argv[1], encoding="utf-8") as handle:
        vanilla = json.load(handle)

    settings = {
        "sea_level": vanilla["sea_level"],
        "disable_mob_generation": True,
        "aquifers_enabled": vanilla["aquifers_enabled"],
        "ore_veins_enabled": vanilla["ore_veins_enabled"],
        "legacy_random_source": vanilla["legacy_random_source"],
        "default_block": vanilla["default_block"],
        "default_fluid": vanilla["default_fluid"],
        "noise": vanilla["noise"],
        "noise_router": vanilla["noise_router"],
        "spawn_target": vanilla["spawn_target"],
        "surface_rule": SURFACE_RULE,
    }

    with open(sys.argv[2], "w", encoding="utf-8", newline="\n") as handle:
        json.dump(settings, handle, indent=2, ensure_ascii=False)
        handle.write("\n")

    print(f"gerado: {sys.argv[2]}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
