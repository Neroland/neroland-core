#!/usr/bin/env python3
"""Paints the ore blocks, the asteroid-belt textures and the Field Repair Kit model.

This script owns ONLY the files listed in ``outputs()`` below: every ore block
but the Embedded Meteor Ore (textures, block models and, for an ore found in
more than one stone, the block state), the ferronickel and
iridium storage blocks and item forms, Volatile Ice (animated) with its shard,
Living Planks, Heartsap and the Field Repair Kit texture sheet and element model. It never lists or
rewrites any other texture, so art made elsewhere is safe.

Everything is drawn from explicit pixel maps (rows of palette letters) and from
the small input pictures in ``tools/ore_art``, so the output is the same on
every run. See "Ores" below for how an ore is put together.

Usage (from the repository root, needs Pillow)::

    python3 tools/gen_textures.py            # write the files
    python3 tools/gen_textures.py --check    # exit 1 if a file is missing or differs
    python3 tools/gen_textures.py --sync-hosts ../nerospace    # copy the other worlds' stones first

``--check`` compares decoded pixels for the PNGs and parsed JSON for the model
and the animation file, so a re-encoded but identical image still passes.

Block textures are written through ``neroland_style.save_block``, the shared
finishing step, and compared in their finished form.
"""

from __future__ import annotations

import json
import shutil
import sys
from pathlib import Path

from PIL import Image

from neroland_style import finish, is_finished, save_block

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "common" / "src" / "main" / "resources" / "assets" / "nerolandcore"
BLOCK = ASSETS / "textures" / "block"
ITEM = ASSETS / "textures" / "item"
MODEL = ASSETS / "models" / "item"
BLOCK_MODEL = ASSETS / "models" / "block"
BLOCKSTATE = ASSETS / "blockstates"
ORE_MODEL_1_21_11 = (ROOT / "common" / "src" / "main" / "resources-1.21.11" / "assets" / "nerolandcore" / "models" / "block"
                     / "ore_in_stone.json")
ORE_ART = ROOT / "tools" / "ore_art"


def rgb(code: str) -> tuple[int, int, int, int]:
    return (int(code[0:2], 16), int(code[2:4], 16), int(code[4:6], 16), 255)


CLEAR = (0, 0, 0, 0)

# --------------------------------------------------------------------------------------------------------------------
# Palettes
# --------------------------------------------------------------------------------------------------------------------

# Asteroid rock: charcoal with a blue-violet cast. a = pit, e = lit crater rim.
ROCK = {"a": "17151e", "b": "23212d", "c": "302e3d", "d": "3f3d50", "e": "56546c"}

# Ferronickel: warm silver with a faint gold tinge. 1 = highlight, 5 = deep shade.
FERRO = {"1": "f8f3e6", "2": "d6ceba", "3": "aaa292", "4": "797266", "5": "49433d", "O": "292521"}
# Two extra tones for the low-contrast etched bands of the storage block.
FERRO_BLOCK = dict(FERRO, m="bcb4a2", n="958d7f")

# Iridium: cold white. t/u/v = the thin iridescent edge (teal, blue, violet).
IRID = {"1": "ffffff", "2": "e3ebf5", "3": "b5c2d6", "4": "7d8ba8", "5": "4b5777", "O": "242a42",
        "t": "45e0cc", "u": "58a4f6", "v": "a472f2"}

# Ilmenite: dark slate metal. 1 = cleavage edge, 5 = deep shade.
ILMEN = {"1": "c9c9c2", "2": "9a9a94", "3": "6e6e7c", "4": "4d4d58", "5": "2f2f36"}

# Volatile ice: pale mint ice, dark cracks, light from inside them.
ICE = {"P": "e6fff5", "Q": "b6f3e3", "R": "84dccd", "S": "54b3ab", "T": "58767e", "k": "113540",
       "O": "0c2a33"}
GLOW = ["0f3a44", "3f8f6a", "c8e86a", "fffbd0"]  # dim .. bright
# Brightness of a crack pixel whose phase is (digit - frame) steps away from the pulse.
PULSE = [3, 2, 0, 0, 0, 1]
ICE_FRAMES = len(PULSE)
ICE_FRAMETIME = 10

# Field Repair Kit: dark blue-grey steel, teal accents, one amber stripe.
KIT = {"0": "12171c", "1": "1c232a", "2": "2b353d", "3": "3a4852", "4": "4d5f6b", "5": "6b8291",
       "6": "8fa7b6", "L": "20272e", "M": "161b20", "t": "1aaebd", "T": "24d0de", "U": "82f8ff",
       "W": "d8ffff", "y": "ffce2c", "Y": "ffe98a", "z": "b8861a", "s": "b9c4cc", "S": "e6edf1",
       "g": "74808a"}


# Living wood: honey-coloured planks. 1 = lit edge, 5 = the gap between two boards, h/v/w = the glowing vein from its warm
# edge to its bright core.
LIVING = {"1": "fbcf94", "2": "f0b878", "3": "e6a763", "4": "d08a48", "5": "a85c2c", "h": "ffc873", "v": "ffe08a",
          "w": "fffad2"}

# Heartsap: a drop of amber around a light. o = outline, 1 = highlight, r = deep edge, c/w = the light inside.
HEARTSAP = {"o": "a8501c", "1": "fff0cf", "2": "ffd296", "3": "ffb36b", "4": "f79443", "r": "e07a2c", "c": "ffdc7a",
            "w": "fffbe0"}


def palette(*parts: dict[str, str]) -> dict[str, tuple[int, int, int, int]]:
    out: dict[str, tuple[int, int, int, int]] = {".": CLEAR}
    for part in parts:
        for key, code in part.items():
            out[key] = rgb(code)
    return out


def paint(rows: list[str], pal: dict[str, tuple[int, int, int, int]], width: int = 16) -> Image.Image:
    for y, row in enumerate(rows):
        if len(row) != width:
            raise ValueError(f"row {y} is {len(row)} wide, expected {width}: {row!r}")
    image = Image.new("RGBA", (width, len(rows)), CLEAR)
    for y, row in enumerate(rows):
        for x, letter in enumerate(row):
            image.putpixel((x, y), pal[letter])
    return image


def stamp(image: Image.Image, x0: int, y0: int, rows: list[str], pal: dict[str, tuple[int, int, int, int]]) -> None:
    for dy, row in enumerate(rows):
        for dx, letter in enumerate(row):
            if letter != ".":
                image.putpixel((x0 + dx, y0 + dy), pal[letter])


# --------------------------------------------------------------------------------------------------------------------
# Blocks
# --------------------------------------------------------------------------------------------------------------------

# Tileable. Craters are a dark pit with the far (lower right) rim lit.
ROCK_ROWS = [
    "ccdccbccccddcccb",
    "cdcccbbccdccccab",
    "ccccbccccccccdbe",
    "bccbadccdccbcccc",
    "ccdcdecddcbbccdc",
    "cddccccdcccbcddc",
    "cccbcccccbccccdc",
    "dcbbccdcccccbccc",
    "dccccddcccccbccd",
    "cccccdccbccbadcc",
    "cbcccccbbcccdecc",
    "cbbcdcccccdccccb",
    "cccddcccccddccbb",
    "dcccccbccabccccc",
    "ccbccccdcbeccdcc",
    "cbbccdccccccddcc",
]


def rock() -> Image.Image:
    return paint(ROCK_ROWS, palette(ROCK))


def ferronickel_mineral() -> Image.Image:
    pal = palette(FERRO)
    image = Image.new("RGBA", (16, 16), CLEAR)
    # Angular slabs; the 2/4 diagonals are the etched crossing bands.
    stamp(image, 1, 1, [
        "...1111111",
        "..12422435",
        ".14224235.",
        "12242245..",
        "5555555...",
    ], pal)
    stamp(image, 10, 7, [
        ".111.",
        "1245.",
        "1425.",
        "1245.",
        "1425.",
        "1245.",
        "555..",
    ], pal)
    stamp(image, 2, 9, [
        ".11111",
        "124245",
        "14245.",
        "5555..",
    ], pal)
    stamp(image, 13, 2, ["12", "45"], pal)
    return image


def iridium_mineral() -> Image.Image:
    pal = palette(IRID)
    image = Image.new("RGBA", (16, 16), CLEAR)
    crystal = [
        ".11.",
        "t123",
        "t234",
        ".uv.",
    ]
    bead = [
        ".1.",
        "t13",
        ".v.",
    ]
    stamp(image, 2, 1, crystal, pal)
    stamp(image, 9, 9, crystal, pal)
    stamp(image, 10, 2, bead, pal)
    stamp(image, 6, 6, bead, pal)
    stamp(image, 1, 9, bead, pal)
    stamp(image, 5, 12, bead, pal)
    stamp(image, 13, 6, ["1", "v"], pal)
    stamp(image, 13, 13, ["1", "u"], pal)
    return image


def ilmenite_mineral() -> Image.Image:
    """Slate-grey metal plates, each with a bright cleavage edge."""
    pal = palette(ILMEN)
    image = Image.new("RGBA", (16, 16), CLEAR)
    stamp(image, 1, 2, [
        "..1111.",
        ".123334",
        "1233345",
        "233345.",
        "55555..",
    ], pal)
    stamp(image, 10, 6, [
        ".111.",
        "12334",
        "23345",
        "2345.",
        "555..",
    ], pal)
    stamp(image, 3, 10, [
        "..111..",
        ".123341",
        "1233345",
        ".55555.",
    ], pal)
    stamp(image, 11, 1, ["11.", "234", ".55"], pal)
    stamp(image, 12, 13, ["111", "235"], pal)
    return image


# --------------------------------------------------------------------------------------------------------------------
# Ores
# --------------------------------------------------------------------------------------------------------------------
#
# An ore is its mineral, always the same pixels, set into the stone it is found in, with a dark edge of one pixel.
#
# * In vanilla stone (``VANILLA_STONES``): the texture holds the mineral and its edge only, the rest is clear. The block
#   model draws the game's own stone by id and lays the texture over it, so the stone always matches its surroundings,
#   with a resource pack too. NEVER bake a vanilla texture into one of these files.
# * In the stone of another world: the stone is Neroland art from Nerospace, copied to ``tools/ore_art/host`` and baked
#   in, because Core has to work without Nerospace. ``--sync-hosts <nerospace checkout>`` copies it again.
#
# An ore that is found in more than one stone has a texture and a model for each, picked by its ``host`` block state
# property. ``ORES`` must list the same stones in the same order as ``ore/OreHost.java`` (``OreHostTest`` checks it).
#
# The minerals are pictures in ``tools/ore_art/mineral``, or drawn above.

# Every ore and the stones it is found in. The first one is the default: a placed ore, and the item.
ORES = {
    "nerosium": ("stone", "anorthosite", "lunar_basalt"),
    "deepslate_nerosium": ("deepslate",),
    "nerosteel": ("stone", "deepslate", "anorthosite", "lunar_basalt"),
    "xertz_quartz": ("stone", "deepslate"), "cindrite": ("stone", "deepslate"), "glacite": ("stone", "deepslate"),
    "amber_sap": ("stone", "deepslate"),
    "ilmenite": ("lunar_basalt", "anorthosite", "regolith"),
    "cheese": ("regolith", "anorthosite"),
    "hematite": ("red_regolith", "martian_sandstone", "stone", "deepslate"),
    "voidglass": ("nyx_stone", "blackstone", "stone", "deepslate"),
    "brine_salt": ("shell_ice", "europa_ice", "lineae_salt"),
    "ferronickel": ("asteroid_rock",), "iridium": ("asteroid_rock",), "cinnabar": ("scorched_basalt",),
    "europium": ("vent_basalt",), "vent_sulfide": ("vent_basalt",), "callistite": ("callisto_ice",),
    "ganymedite": ("ganymede_ice",), "jovium": ("metallic_hydrogen",), "cronium": ("saturn_ice",),
    "caelite": ("uranus_ice",), "abyssite": ("neptune_ice",), "charonite": ("nitrogen_ice",),
    "clathrate": ("titan_ice",), "tesserite": ("venus_basalt",),
}
DRAWN_MINERALS = {"ferronickel": ferronickel_mineral, "iridium": iridium_mineral, "ilmenite": ilmenite_mineral}

# The game's own stones, with the texture of their top and bottom where it is another one.
VANILLA_STONES = {"stone": None, "deepslate": "deepslate_top", "blackstone": "blackstone_top"}
# The edge on them, where nothing may be mixed with the stone below: (shadow side, light side), opaque.
STONE_EDGE = {"stone": (rgb("555558"), rgb("68686b")), "deepslate": (rgb("2a2a2e"), rgb("3c3c40")),
              "blackstone": (rgb("120e12"), rgb("1c171c"))}
# The edge on baked stone: how much of the stone's light is left, in percent, on the shadow side and the light side.
WORLD_EDGE = (58, 80)
# Softer on bright stone; stronger where the mineral's colours are close to the stone's.
WORLD_EDGES = {"caelite": (72, 90), "charonite": (74, 92), "brine_salt": (72, 88), "cronium": (56, 78),
               "callistite": (38, 66), "ganymedite": (48, 74), "voidglass": (45, 75),
               # One stone where the ore would sink into it with its usual edge.
               "brine_salt europa_ice": (62, 78), "hematite martian_sandstone": (34, 52),
               "ilmenite anorthosite": (46, 64)}


def mineral(ore: str) -> Image.Image:
    if ore in DRAWN_MINERALS:
        return DRAWN_MINERALS[ore]()
    with Image.open(ORE_ART / "mineral" / f"{ore}.png") as image:
        return image.convert("RGBA")


def edge(art: Image.Image, x: int, y: int) -> int | None:
    """0 = just below or right of the mineral (in its shadow), 1 = another direct neighbour, None = neither."""
    top = y - y % 16

    def at(dx: int, dy: int) -> bool:
        return art.getpixel(((x + dx) % 16, top + (y + dy) % 16))[3] > 0

    if at(0, 0):
        return None
    if at(0, -1) or at(-1, 0):
        return 0
    return 1 if at(0, 1) or at(1, 0) else None


def stone_ore(ore: str, stone: str) -> Image.Image:
    image = mineral(ore)
    art = image.copy()
    for y in range(image.height):
        for x in range(16):
            side = edge(art, x, y)
            if side is not None:
                image.putpixel((x, y), STONE_EDGE[stone][side])
    return image


def world_ore(ore: str, stone: str) -> Image.Image:
    with Image.open(ORE_ART / "host" / f"{stone}.png") as host:
        image = host.convert("RGBA")
    art = mineral(ore)
    light = WORLD_EDGES.get(f"{ore} {stone}") or WORLD_EDGES.get(ore, WORLD_EDGE)
    for top in range(0, image.height, 16):  # a stone that moves is a strip of frames, and its ore moves with it
        for y in range(16):
            for x in range(16):
                side = edge(art, x, y)
                if side is not None:
                    r, g, b, a = image.getpixel((x, top + y))
                    image.putpixel((x, top + y), tuple(c * light[side] // 100 for c in (r, g, b)) + (a,))
        image.alpha_composite(art, (0, top))
    return image


def ore_overlay_model(layer: str) -> dict:
    """A full block drawn twice in the same place: the stone, then the ore's texture over it."""
    def cube(texture: str, end: str) -> dict:
        return {"from": [0, 0, 0], "to": [16, 16, 16], "faces": {
            side: {"uv": [0, 0, 16, 16], "texture": end if side in ("down", "up") else texture, "cullface": side}
            for side in ("down", "up", "north", "south", "west", "east")}}
    return {
        "parent": "minecraft:block/block",
        "render_type": layer,
        "textures": {"particle": "#stone", "end": "#stone"},
        "elements": [cube("#stone", "#end"), cube("#ore", "#ore")],
    }


def ore_outputs() -> dict[Path, object]:
    # Forge and NeoForge read the layer from the model. The mipped one keeps the stone calm in the distance; 1.21.11
    # merged it into the plain one. (Fabric sets it in its client entry point, and from 26.1 the sprites decide.)
    files: dict[Path, object] = {
        BLOCK_MODEL / "ore_in_stone.json": ore_overlay_model("minecraft:cutout_mipped"),
        ORE_MODEL_1_21_11: ore_overlay_model("minecraft:cutout"),
    }
    for ore, stones in ORES.items():
        for stone in stones:
            name = f"{ore}_ore" if stone == stones[0] else f"{ore}_ore_{stone}"
            # A strip of frames (Amber Sap, Martian Sandstone) shows squashed without its animation file.
            for animation in (ORE_ART / "mineral" / f"{ore}.png.mcmeta", ORE_ART / "host" / f"{stone}.png.mcmeta"):
                if animation.exists():
                    files[BLOCK / f"{name}.png.mcmeta"] = json.loads(animation.read_text(encoding="utf-8"))
            if stone in VANILLA_STONES:
                files[BLOCK / f"{name}.png"] = stone_ore(ore, stone)
                textures = {"stone": f"minecraft:block/{stone}", "ore": f"nerolandcore:block/{name}"}
                if VANILLA_STONES[stone]:
                    textures["end"] = f"minecraft:block/{VANILLA_STONES[stone]}"
                files[BLOCK_MODEL / f"{name}.json"] = {"parent": "nerolandcore:block/ore_in_stone", "textures": textures}
            else:
                files[BLOCK / f"{name}.png"] = world_ore(ore, stone)
                files[BLOCK_MODEL / f"{name}.json"] = {
                    "parent": "minecraft:block/cube_all", "textures": {"all": f"nerolandcore:block/{name}"}}
        if len(stones) > 1:
            files[BLOCKSTATE / f"{ore}_ore.json"] = {"variants": {
                f"host={stone}": {"model": f"nerolandcore:block/{ore}_ore" + ("" if stone == stones[0] else f"_{stone}")}
                for stone in stones}}
    return files


def sync_hosts(nerospace: Path) -> int:
    """Copies the stones of the other worlds from a Nerospace checkout."""
    source = nerospace / "common" / "src" / "main" / "resources" / "assets" / "nerospace" / "textures" / "block"
    for stone in sorted({stone for stones in ORES.values() for stone in stones} - set(VANILLA_STONES)):
        target = ORE_ART / "host" / f"{stone}.png"
        with Image.open(source / f"{stone}.png") as image:
            stone_art = image.convert("RGBA")
        if not target.exists() or Image.open(target).convert("RGBA").tobytes() != stone_art.tobytes():
            stone_art.save(target, format="PNG", optimize=True)
        animation = source / f"{stone}.png.mcmeta"
        if animation.exists():
            shutil.copyfile(animation, target.with_name(animation.name))
    return 0


def ferronickel_block() -> Image.Image:
    # A bevelled plate. The etch is two families of straight bands that cross, drawn at low contrast
    # (m lighter, n darker than the face) so a wall of these stays calm.
    return paint([
        "1222222222222224",
        "2mmmmmmmmmmmmm45",
        "2m3n3m33n3m33n45",
        "2m33n3333n333345",
        "2m3m3n33m3n33m45",
        "2mm333nm333nm345",
        "2mn333mn333mn345",
        "2m3n3m33n3m33n45",
        "2m33n3333n333345",
        "2m3m3n33m3n33m45",
        "2mm333nm333nm345",
        "2mn333mn333mn345",
        "2m3n3m33n3m33n45",
        "2m33n3333n333345",
        "2444444444444445",
        "4555555555555555",
    ], palette(FERRO_BLOCK))


def iridium_block() -> Image.Image:
    # Two polished panels with a diagonal sheen; the seam between them carries the iridescent line.
    return paint([
        "1111111111111114",
        "1222221222222234",
        "1222212222221234",
        "1222122222212234",
        "1221222222122334",
        "1212222221223334",
        "1333333333333334",
        "4ttttuuuuuuvvvv5",
        "1111111111111114",
        "1222222122222234",
        "1222221222221234",
        "1222212222212234",
        "1222122222122334",
        "1221222221223334",
        "1333333333333334",
        "4444444444444445",
    ], palette(IRID))


# Rock at the corners, ice plates between; digits are crack pixels, numbered along the crack.
ICE_ROWS = [
    "dcRQQQQQQQRSccbc",
    "cRPPPPPPQR0PPQcb",
    "RPPQQQQQR0PQSQQc",
    "QPQQQTQR1PQSQQQR",
    "QPSQQQR1PQQQQTQR",
    "QQQSQR2PQQQQQQRS",
    "RQQRR2PQQQQQRRSc",
    "SRRR43PQQQQR11Sb",
    "RR54P3PQQR00PQRc",
    "b5PPQR4P55PQQQRc",
    "cRPQQQR4PQQQSRSc",
    "cQPQQQR5PQQTQScc",
    "RQQQTQQR5PQQRScd",
    "cRQQQQRRS0PRScbc",
    "dcRRQRRSc0Sccccb",
    "ccbcSRScbcccbccc",
]


def volatile_ice_frame(frame: int) -> Image.Image:
    pal = palette(ROCK, ICE)
    for digit in range(ICE_FRAMES):
        pal[str(digit)] = rgb(GLOW[PULSE[(digit - frame) % ICE_FRAMES]])
    return paint(ICE_ROWS, pal)


def volatile_ice() -> Image.Image:
    strip = Image.new("RGBA", (16, 16 * ICE_FRAMES), CLEAR)
    for frame in range(ICE_FRAMES):
        strip.paste(volatile_ice_frame(frame), (0, 16 * frame))
    return strip


def volatile_ice_mcmeta() -> dict:
    return {"animation": {"interpolate": True, "frametime": ICE_FRAMETIME}}


# Two wide boards, tileable both ways. The vein of each runs along the grain and off both sides.
LIVING_PLANKS = [
    "1111111111115111",
    "2222332222225322",
    "33hvwwvh22335223",
    "hvwh33hvh322544h",
    "vh322233vwwwvvvv",
    "3344422233hhhh33",
    "4444444444445444",
    "5555555555555555",
    "1111511111111111",
    "3222522wwv223322",
    "23325vvh3hvh2222",
    "hh3vvh332233vwh3",
    "wvvwh223344223vv",
    "3hh4332222233hh3",
    "4444544444444444",
    "5555555555555555",
]


def living_planks() -> Image.Image:
    return paint(LIVING_PLANKS, palette(LIVING))


# --------------------------------------------------------------------------------------------------------------------
# Items
# --------------------------------------------------------------------------------------------------------------------

def raw_ferronickel() -> Image.Image:
    # A broken chunk: lit top, a cut face showing the bands, a dark fracture on the right.
    return paint([
        "................",
        "................",
        ".....OOOOO......",
        "...OO11112OO....",
        "..O111112233O...",
        "..O2211223344O..",
        "..O4224233445O..",
        "..O2422434455O..",
        "..O2242434455O..",
        "...O422434455O..",
        "...O24243455O...",
        "....O224345O....",
        ".....OOOOOO.....",
        "................",
        "................",
        "................",
    ], palette(FERRO))


def ferronickel_ingot() -> Image.Image:
    # A chamfered bar: lit top face, banded front face, cut corners.
    return paint([
        "................",
        "................",
        "................",
        "................",
        "...OOOOOOOOOO...",
        "..O1111111111O..",
        ".O111111111112O.",
        "O11111111111123O",
        "O24224224224245O",
        "O22422422422445O",
        ".O224224224245O.",
        "..O4444444455O..",
        "...OOOOOOOOOO...",
        "................",
        "................",
        "................",
    ], palette(FERRO))


def ferronickel_nugget() -> Image.Image:
    # An angular chip.
    return paint([
        "................",
        "................",
        "................",
        "................",
        "........OO......",
        ".......O12O.....",
        "......O1242O....",
        ".....O122424O...",
        "....O1242243O...",
        "....O2422435O...",
        ".....O44555O....",
        "......OOOOO.....",
        "................",
        "................",
        "................",
        "................",
    ], palette(FERRO))


def ferronickel_dust() -> Image.Image:
    return paint([
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        ".......OO.......",
        "......O12O...O..",
        ".....O1223O.O3O.",
        "....O122334O.O..",
        "..OO1223233O....",
        ".O122323343OOO..",
        "O12232334334445O",
        ".OOOOOOOOOOOOOO.",
        "................",
        "................",
    ], palette(FERRO))


def ferronickel_plate() -> Image.Image:
    return paint([
        "................",
        "................",
        "..OOOOOOOOO.....",
        "..O111111112O...",
        "..O1422422423O..",
        "..O12422422423O.",
        "..O12242241243O.",
        "..O14224214223O.",
        "..O12422422423O.",
        "..O12241242243O.",
        "..O14214224223O.",
        "..O12422422423O.",
        "..O14444444445O.",
        "..OOOOOOOOOOOOO.",
        "................",
        "................",
    ], palette(FERRO))


def raw_iridium() -> Image.Image:
    # A dark rock nodule studded with bright crystals.
    return paint([
        "................",
        "................",
        ".....OOOOOO.....",
        "...OOedddccOO...",
        "..Oedc11dcccbO..",
        ".Oedct123cc1cO..",
        ".Odcct234ct13bO.",
        ".OdccbuvbccvbbO.",
        ".Occ1cbb11cbbbO.",
        "..Ot13bt123bbO..",
        "..Obvbbt234baO..",
        "...OObbbuvbOO...",
        ".....OOOOOO.....",
        "................",
        "................",
        "................",
    ], palette(ROCK, IRID))


def iridium_ingot() -> Image.Image:
    # A stepped bar: narrow upper tier on a wide base, iridescent along both lower edges.
    return paint([
        "................",
        "................",
        "................",
        "....OOOOOOOO....",
        "...O11111112O...",
        "...O22222223O...",
        "...O33333334O...",
        ".OOOttuuuvvvOOO.",
        "O11111111111112O",
        "O22222222222223O",
        "O22222222222234O",
        "O33333333333344O",
        "OtttttuuuuuvvvvO",
        ".OOOOOOOOOOOOOO.",
        "................",
        "................",
    ], palette(IRID))


def iridium_nugget() -> Image.Image:
    # A faceted bead.
    return paint([
        "................",
        "................",
        "................",
        "................",
        "......OOOO......",
        ".....O1112O.....",
        "....O112223O....",
        "....Ot12234O....",
        "....Ot22334O....",
        "....Ot23344O....",
        ".....Ouvv4O.....",
        "......OOOO......",
        "................",
        "................",
        "................",
        "................",
    ], palette(IRID))


def iridium_dust() -> Image.Image:
    # Two peaks and a few loose glints, so the heap differs from ferronickel by shape too.
    return paint([
        "................",
        "................",
        "................",
        "................",
        "..1.........t...",
        ".....OO.........",
        "....O12O........",
        "...O1123O..OO...",
        "...O1223O.O12O..",
        "..O12233OO1223O.",
        "..O122333t2233O.",
        ".O1223334u22334O",
        ".O2233344v23344O",
        ".OOOOOOOOOOOOOO.",
        "................",
        "................",
    ], palette(IRID))


def iridium_plate() -> Image.Image:
    return paint([
        "................",
        "..OOOOOOOOOOOO..",
        "..O1111111111O..",
        "..O1222221222O..",
        "..O1222212223O..",
        "..O1222122223O..",
        "..O1221222123O..",
        "..O1212221223O..",
        "..O1122212223O..",
        "...O122122223O..",
        "....O12222233O..",
        ".....O3tuuvvvO..",
        "......OOOOOOOO..",
        "................",
        "................",
        "................",
    ], palette(IRID))


def volatile_ice_shard() -> Image.Image:
    pal = palette(ICE)
    for level, code in enumerate(GLOW):
        pal[str(level)] = rgb(code)
    return paint([
        "................",
        "..........OO....",
        ".........OPQO...",
        "........OPP3RO..",
        ".......OPQ3QRO..",
        "......OPQ32RSO..",
        ".....OPQQ2RRO...",
        "....OPQQ3QRSO...",
        "...OPPQ32RSO....",
        "...OQQ3QRRSO....",
        "..OPQ32RSSO.....",
        "..OQ21RSOO......",
        ".OQRRSSO........",
        ".ORSSOO.........",
        "..OOO...........",
        "................",
    ], pal)


HEARTSAP_DROP = [
    "................",
    ".......o........",
    ".......oo.......",
    "......o2o.......",
    "......o23o......",
    ".....o1233o.....",
    ".....o1c33o.....",
    "....o12cc33o....",
    "...o112cwc34o...",
    "...o11cwwc34o...",
    "...o12cwwc34o...",
    "...o223cc334o...",
    "...o3233334ro...",
    "....o33344ro....",
    ".....oorroo.....",
    ".......oo.......",
]


def heartsap() -> Image.Image:
    return paint(HEARTSAP_DROP, palette(HEARTSAP))


# --------------------------------------------------------------------------------------------------------------------
# Field Repair Kit: 32x32 sheet and element model
# --------------------------------------------------------------------------------------------------------------------

# Sheet regions as (x, y, width, height) in texels. One texel is one model unit.
FRONT = (0, 0, 12, 4)       # tray front, outside
BACK = (0, 4, 12, 4)        # tray back and sides, outside
LINING = (0, 8, 12, 4)      # inside of the walls
RIM = (0, 12, 12, 1)        # top of a wall
UNDER = (0, 13, 12, 7)      # underside
LID_OUT = (0, 20, 12, 8)    # lid, outside
LID_IN = (12, 20, 12, 8)    # lid, inside
FLOOR = (12, 0, 10, 6)      # tray floor (foam)
EDGE = (12, 6, 8, 2)        # lid and corner edges
TOOL = (22, 0, 4, 6)        # bright tool steel
GRIP = (26, 0, 2, 6)        # amber tool grip
CELL = (22, 6, 3, 4)        # glowing cell, side
CELL_TOP = (25, 6, 3, 3)    # glowing cell, top
CAP = (28, 0, 2, 2)         # cell cap / latch steel
HANDLE = (12, 8, 6, 2)      # carry handle
STRAP = (12, 10, 10, 1)     # lid strap
ROLL = (22, 10, 3, 3)       # tape roll in the lid
PATCH = (25, 10, 3, 3)      # patch plates in the lid
LATCH = (28, 2, 1, 2)       # latch


def field_repair_kit_sheet() -> Image.Image:
    pal = palette(KIT)
    sheet = Image.new("RGBA", (32, 32), CLEAR)
    stamp(sheet, 0, 0, [               # FRONT: lit top edge, teal line, amber warning stripe
        "566666666665",
        "4yzyzy33TT34",
        "433333333332",
        "222222222221",
    ], pal)
    stamp(sheet, 0, 4, [               # BACK / sides
        "566666666665",
        "433333333332",
        "433433334332",
        "222222222221",
    ], pal)
    stamp(sheet, 0, 8, [               # LINING
        "LLLLLLLLLLLL",
        "MLLLLLLLLLLM",
        "MMLLLLLLLLMM",
        "MMMMMMMMMMMM",
    ], pal)
    stamp(sheet, 0, 12, ["455555555554"], pal)   # RIM
    stamp(sheet, 0, 13, [              # UNDER
        "111111111111",
        "122222222221",
        "120222222021",
        "122222222221",
        "120222222021",
        "122222222221",
        "111111111111",
    ], pal)
    stamp(sheet, 0, 20, [              # LID_OUT: plate, amber stripe, teal hex-nut mark
        "566666666665",
        "433333333332",
        "4333TTTT3332",
        "433T3333T332",
        "433T3333T332",
        "4333TTTT3332",
        "4yzyzyzyzyz2",
        "222222222221",
    ], pal)
    stamp(sheet, 12, 20, [             # LID_IN
        "MMMMMMMMMMMM",
        "MLLLLLLLLLLM",
        "MLLLLLLLLLLM",
        "MLL2LLLL2LLM",
        "MLLLLLLLLLLM",
        "MLLLLLLLLLLM",
        "MLLLLLLLLLLM",
        "MMMMMMMMMMMM",
    ], pal)
    stamp(sheet, 12, 0, [              # FLOOR: foam with tool cut-outs
        "LLLLLLLLLL",
        "LMMLMLMMML",
        "LMMLMLMMML",
        "LLMLMLMMML",
        "LLMLMLLLLL",
        "LLLLLLLLLL",
    ], pal)
    stamp(sheet, 12, 6, [              # EDGE
        "55555555",
        "22222222",
    ], pal)
    stamp(sheet, 22, 0, [              # TOOL
        "SSss",
        "Sssg",
        "Sssg",
        "Sssg",
        "Sssg",
        "sggg",
    ], pal)
    stamp(sheet, 26, 0, [              # GRIP
        "Yy",
        "yy",
        "yz",
        "Yy",
        "yz",
        "zz",
    ], pal)
    stamp(sheet, 22, 6, [              # CELL side
        "WUT",
        "WUT",
        "UTt",
        "UTt",
    ], pal)
    stamp(sheet, 25, 6, [              # CELL top
        "UWU",
        "WWU",
        "UUT",
    ], pal)
    stamp(sheet, 28, 0, ["65", "53"], pal)       # CAP
    stamp(sheet, 28, 2, ["T", "5"], pal)          # LATCH
    stamp(sheet, 12, 8, [              # HANDLE
        "233332",
        "111111",
    ], pal)
    stamp(sheet, 12, 10, ["tTTtTTtTTt"], pal)    # STRAP
    stamp(sheet, 22, 10, [             # ROLL
        "YyY",
        "y1z",
        "yzz",
    ], pal)
    stamp(sheet, 25, 10, [             # PATCH
        "Sss",
        "ssg",
        "sgg",
    ], pal)
    return sheet


def uv(region: tuple[int, int, int, int], width: float | None = None, height: float | None = None) -> list[float]:
    """UV (0..16 units) of the top-left ``width`` x ``height`` texels of a sheet region."""
    x, y, w, h = region
    w = w if width is None else min(width, w)
    h = h if height is None else min(height, h)
    return [x / 2, y / 2, (x + w) / 2, (y + h) / 2]


def box(name: str, start: list[float], end: list[float], faces: dict[str, tuple[int, int, int, int]],
        lid: bool = False, shade: bool = True) -> dict:
    sx, sy, sz = (end[i] - start[i] for i in range(3))
    size = {"north": (sx, sy), "south": (sx, sy), "east": (sz, sy), "west": (sz, sy),
            "up": (sx, sz), "down": (sx, sz)}
    element: dict = {"name": name, "from": start, "to": end}
    if lid:
        # The lid and everything strapped into it lean back together on the hinge line.
        element["rotation"] = {"angle": 22.5, "axis": "x", "origin": [8, 4, 12]}
    if not shade:
        element["shade"] = False
    element["faces"] = {
        side: {"uv": uv(region, *size[side]), "texture": "#kit"} for side, region in faces.items()
    }
    return element


def field_repair_kit_model() -> dict:
    elements = [
        # Tray
        box("tray_front", [2, 0, 4], [14, 4, 5],
            {"north": FRONT, "south": LINING, "up": RIM, "down": UNDER, "east": EDGE, "west": EDGE}),
        box("tray_back", [2, 0, 11], [14, 4, 12],
            {"north": LINING, "south": BACK, "up": RIM, "down": UNDER, "east": EDGE, "west": EDGE}),
        box("tray_left", [2, 0, 5], [3, 4, 11], {"west": BACK, "east": LINING, "up": RIM, "down": UNDER}),
        box("tray_right", [13, 0, 5], [14, 4, 11], {"east": BACK, "west": LINING, "up": RIM, "down": UNDER}),
        box("tray_floor", [3, 0, 5], [13, 1, 11], {"up": FLOOR, "down": UNDER}),
        # Lid, folded back
        box("lid_panel", [2, 4, 12], [14, 12, 13],
            {"north": LID_IN, "south": LID_OUT, "up": RIM, "down": EDGE, "east": EDGE, "west": EDGE}, lid=True),
        box("lid_top", [2, 11, 11], [14, 12, 12],
            {"north": RIM, "up": RIM, "down": LINING, "east": EDGE, "west": EDGE}, lid=True),
        box("lid_hinge", [2, 4, 11], [14, 5, 12],
            {"north": RIM, "up": LINING, "down": EDGE, "east": EDGE, "west": EDGE}, lid=True),
        box("lid_left", [2, 5, 11], [3, 11, 12], {"north": RIM, "west": BACK, "east": LINING}, lid=True),
        box("lid_right", [13, 5, 11], [14, 11, 12], {"north": RIM, "east": BACK, "west": LINING}, lid=True),
        # Strapped into the lid
        box("strap", [3, 7.5, 11.5], [13, 8.5, 12], {"north": STRAP, "up": STRAP, "down": STRAP}, lid=True),
        box("tape_roll", [4, 6.5, 11], [7, 9.5, 12],
            {"north": ROLL, "up": GRIP, "down": GRIP, "east": GRIP, "west": GRIP}, lid=True),
        box("patch_plates", [9, 6.5, 11.25], [12, 9.5, 12],
            {"north": PATCH, "up": TOOL, "down": TOOL, "east": TOOL, "west": TOOL}, lid=True),
        # Tools in the tray
        box("spanner_shaft", [4, 1, 6.5], [5, 1.5, 10.5], {"up": TOOL, "east": TOOL, "west": TOOL, "south": TOOL}),
        box("spanner_head", [3.5, 1, 5.5], [5.5, 1.5, 6.5],
            {"up": TOOL, "north": TOOL, "south": TOOL, "east": TOOL, "west": TOOL}),
        box("driver_grip", [6.5, 1, 8], [7.5, 2, 10.5],
            {"up": GRIP, "north": GRIP, "south": GRIP, "east": GRIP, "west": GRIP}),
        box("driver_shaft", [6.75, 1.25, 5.5], [7.25, 1.75, 8],
            {"up": TOOL, "north": TOOL, "east": TOOL, "west": TOOL}),
        box("cell", [9.5, 1, 6], [12.5, 5, 9],
            {"north": CELL, "south": CELL, "east": CELL, "west": CELL, "up": CELL_TOP}, shade=False),
        box("cell_cap", [10, 5, 6.5], [12, 5.5, 8.5],
            {"north": CAP, "south": CAP, "east": CAP, "west": CAP, "up": CAP}),
        # Outside fittings
        box("handle_mount_left", [5, 1.5, 3], [6, 2.5, 4],
            {"up": HANDLE, "down": HANDLE, "east": HANDLE, "west": HANDLE}),
        box("handle_mount_right", [10, 1.5, 3], [11, 2.5, 4],
            {"up": HANDLE, "down": HANDLE, "east": HANDLE, "west": HANDLE}),
        box("handle_bar", [5, 1.5, 2.5], [11, 2.5, 3],
            {"north": HANDLE, "south": HANDLE, "up": HANDLE, "down": HANDLE, "east": HANDLE, "west": HANDLE}),
        box("latch_left", [3, 3, 3.5], [4, 5, 4],
            {"north": LATCH, "south": LATCH, "up": LATCH, "east": LATCH, "west": LATCH}),
        box("latch_right", [12, 3, 3.5], [13, 5, 4],
            {"north": LATCH, "south": LATCH, "up": LATCH, "east": LATCH, "west": LATCH}),
    ]
    return {
        "texture_size": [32, 32],
        "gui_light": "side",
        "textures": {
            "kit": "nerolandcore:item/field_repair_kit",
            "particle": "nerolandcore:item/field_repair_kit",
        },
        "elements": elements,
        "display": {
            "gui": {"rotation": [30, 215, 0], "translation": [1, 1.15, 0], "scale": [0.85, 0.85, 0.85]},
            "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.5, 0.5, 0.5]},
            "fixed": {"rotation": [0, 180, 0], "translation": [0, 1.5, -1], "scale": [0.9, 0.9, 0.9]},
            "head": {"rotation": [0, 180, 0], "translation": [0, 14, 0], "scale": [1, 1, 1]},
            "firstperson_righthand": {"rotation": [10, 215, 0], "translation": [0, 3, 0], "scale": [0.5, 0.5, 0.5]},
            "firstperson_lefthand": {"rotation": [10, 145, 0], "translation": [0, 3, 0], "scale": [0.5, 0.5, 0.5]},
            "thirdperson_righthand": {"rotation": [70, 215, 0], "translation": [0, 2.5, 1],
                                      "scale": [0.45, 0.45, 0.45]},
            "thirdperson_lefthand": {"rotation": [70, 145, 0], "translation": [0, 2.5, 1],
                                     "scale": [0.45, 0.45, 0.45]},
        },
    }


# --------------------------------------------------------------------------------------------------------------------
# Writing and checking
# --------------------------------------------------------------------------------------------------------------------

def tether() -> Image.Image:
    """A braided cord in greys, for a tint. Each quarter of the width is one side of the cord; it tiles along v."""
    image = Image.new("RGBA", (16, 16))
    shades = (236, 206, 158, 104)
    for y in range(16):
        for x in range(16):
            strand = (x + y) % 8 if x // 4 % 2 == 0 else (y - x) % 8
            grey = shades[min(3, abs(strand - 3) if strand < 7 else 3)]
            image.putpixel((x, y), (grey, grey, grey, 255))
    return image


def hologram_plain() -> Image.Image:
    return Image.new("RGBA", (16, 16), (255, 255, 255, 255))


def hologram_scanlines() -> Image.Image:
    """White, with every other row fainter."""
    image = hologram_plain()
    for y in range(1, 16, 2):
        for x in range(16):
            image.putpixel((x, y), (255, 255, 255, 150))
    return image


def outputs() -> dict[Path, object]:
    """Every file this script owns, mapped to its content (an image or a JSON value)."""
    return {
        **ore_outputs(),
        BLOCK / "ferronickel_block.png": ferronickel_block(),
        BLOCK / "iridium_block.png": iridium_block(),
        BLOCK / "volatile_ice.png": volatile_ice(),
        BLOCK / "volatile_ice.png.mcmeta": volatile_ice_mcmeta(),
        BLOCK / "living_planks.png": living_planks(),
        ITEM / "heartsap.png": heartsap(),
        ITEM / "raw_ferronickel.png": raw_ferronickel(),
        ITEM / "ferronickel_ingot.png": ferronickel_ingot(),
        ITEM / "ferronickel_nugget.png": ferronickel_nugget(),
        ITEM / "ferronickel_dust.png": ferronickel_dust(),
        ITEM / "ferronickel_plate.png": ferronickel_plate(),
        ITEM / "raw_iridium.png": raw_iridium(),
        ITEM / "iridium_ingot.png": iridium_ingot(),
        ITEM / "iridium_nugget.png": iridium_nugget(),
        ITEM / "iridium_dust.png": iridium_dust(),
        ITEM / "iridium_plate.png": iridium_plate(),
        ITEM / "volatile_ice_shard.png": volatile_ice_shard(),
        ITEM / "field_repair_kit.png": field_repair_kit_sheet(),
        MODEL / "field_repair_kit.json": field_repair_kit_model(),
        ASSETS / "textures" / "entity" / "tether.png": tether(),
        ASSETS / "textures" / "effect" / "hologram_plain.png": hologram_plain(),
        ASSETS / "textures" / "effect" / "hologram_scanlines.png": hologram_scanlines(),
    }


def json_text(value: object) -> str:
    return json.dumps(value, indent=2) + "\n"


def matches(path: Path, content: object) -> bool:
    if not path.is_file():
        return False
    if isinstance(content, Image.Image):
        with Image.open(path) as found:
            if path.parent == BLOCK:
                if not is_finished(found):
                    return False
                content = finish(content, path.stem, ASSETS.name)
            found = found.convert("RGBA")
            return found.size == content.size and found.tobytes() == content.tobytes()
    try:
        return json.loads(path.read_text(encoding="utf-8")) == content
    except ValueError:
        return False


def main(argv: list[str]) -> int:
    if "--sync-hosts" in argv:
        sync_hosts(Path(argv[argv.index("--sync-hosts") + 1]))
    check = "--check" in argv
    stale = []
    for path, content in outputs().items():
        if matches(path, content):
            continue
        stale.append(path.relative_to(ROOT).as_posix())
        if not check:
            path.parent.mkdir(parents=True, exist_ok=True)
            if isinstance(content, Image.Image) and path.parent == BLOCK:
                save_block(content, str(path))
            elif isinstance(content, Image.Image):
                content.save(path, format="PNG", optimize=True)
            else:
                path.write_text(json_text(content), encoding="utf-8", newline="\n")
    if check and stale:
        print("Out of date (run python3 tools/gen_textures.py):")
        for name in stale:
            print("  " + name)
        return 1
    print(("Checked" if check else "Wrote") + f" {len(outputs())} files" + ("" if check else f", {len(stale)} changed"))
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
