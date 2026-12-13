"""Draws Ars Facio's 16x16 glyph icons: a parchment tile with a teal (effect) border and a dark rune.

Run from the repository root: python3 tools/glyph_textures.py
"""
import math
import os
from PIL import Image

OUT = "src/main/resources/assets/ars_facio/textures/item"
DARK = (38, 36, 40, 255)
INK = (44, 38, 34, 255)
TEAL = [(24, 140, 140, 255), (34, 178, 172, 255), (18, 104, 108, 255)]
PAPER_IN = (232, 214, 172)
PAPER_OUT = (170, 140, 96)

RUNES = {
    # circular saw: a toothed ring around a hub
    "glyph_saw": [
        "...#.#.#..",
        "..#######.",
        ".##.....##",
        "##..###..#",
        ".#..#.#..#",
        "##..###..#",
        ".##.....##",
        "..#######.",
        "...#.#.#..",
        "..........",
    ],
    # a spout pouring a drop into a bowl
    "glyph_pour": [
        "######....",
        ".....##...",
        "......#...",
        "......#...",
        "......#...",
        ".....###..",
        ".....###..",
        "..........",
        "#........#",
        ".########.",
    ],
    # two rollers pressing a sheet
    "glyph_roll": [
        "..####....",
        ".#....#...",
        ".#.##.#...",
        ".#....#...",
        "..####....",
        "##########",
        "..####....",
        ".#....#...",
        ".#.##.#...",
        "..####....",
    ],
    # a bolt
    "glyph_charge": [
        "......##..",
        ".....##...",
        "....##....",
        "...##.....",
        "..######..",
        ".....##...",
        "....##....",
        "...##.....",
        "..##......",
        "..#.......",
    ],
    # a crafting grid with one cell filled
    "glyph_assemble": [
        "##########",
        "#..#..#..#",
        "#..#..#..#",
        "##########",
        "#..####..#",
        "#..####..#",
        "##########",
        "#..#..#..#",
        "#..#..#..#",
        "##########",
    ],
    # a crucible over a flame, with a drop
    "glyph_melt": [
        "....#.....",
        "...###....",
        "....#.....",
        "#........#",
        "##......##",
        ".########.",
        "..######..",
        "...#..#...",
        "..#.##.#..",
        "...####...",
    ],
    # metal pouring into an ingot mould
    "glyph_cast": [
        ".###......",
        "...##.....",
        "....#.....",
        "....#.....",
        "....#.....",
        "#........#",
        "#.######.#",
        "##########",
        ".########.",
        "..........",
    ],
    # a grinding wheel throwing sparks
    "glyph_grind": [
        "....#..#..",
        "..#...#...",
        "....#.....",
        "..######..",
        ".#......#.",
        "#..####..#",
        "#..#..#..#",
        "#..####..#",
        ".#......#.",
        "..######..",
    ],
    # a mesh with grains falling through
    "glyph_sift": [
        "##########",
        "#.#.#.#.##",
        "##.#.#.#.#",
        "#.#.#.#.##",
        "##########",
        "..........",
        ".#...#....",
        "...#...#..",
        ".#...#....",
        "...#...#..",
    ],
    # a hammer
    "glyph_hammer": [
        ".######...",
        "#######...",
        ".######...",
        "...##.....",
        "...##.....",
        "...##.....",
        "...##.....",
        "...##.....",
        "...##.....",
        "...##.....",
    ],
    # a sprout from a seed
    "glyph_cultivate": [
        "......##..",
        "..##.###..",
        ".####.#...",
        "..#####...",
        "....##....",
        "....#.....",
        "....#.....",
        "...###....",
        "..#####...",
        "##########",
    ],
    # a retort dripping into a flask
    "glyph_distil": [
        ".###......",
        "#...#.....",
        "#...####..",
        ".###....#.",
        ".........#",
        ".......#.#",
        "......###.",
        ".....#...#",
        ".....#...#",
        "......###.",
    ],
    # a furnace with a fire inside
    "glyph_kiln": [
        "..######..",
        ".#......#.",
        "#........#",
        "#.######.#",
        "#.#....#.#",
        "#.#.#..#.#",
        "#.#.##.#.#",
        "#.#####..#",
        "#........#",
        "##########",
    ],
    # the alchemical triangle in a circle
    "glyph_alchemy": [
        "..######..",
        ".#..##..#.",
        "#..#..#..#",
        "#..#..#..#",
        "#.#....#.#",
        "#.#....#.#",
        "##......##",
        "#########.",
        ".#......#.",
        "..######..",
    ],
}


def base():
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = im.load()
    for y in range(16):
        for x in range(16):
            # rounded tile: drop the corner pixels
            if (x in (0, 15)) and (y in (0, 15)):
                continue
            edge = min(x, y, 15 - x, 15 - y)
            if edge == 0:
                px[x, y] = DARK
            elif edge == 1:
                px[x, y] = TEAL[((x + y) // 2) % 2]
            elif edge == 2 and ((x * 7 + y * 3) % 5 == 0):
                px[x, y] = TEAL[2]
            else:
                d = math.hypot(x - 7.5, y - 7.5) / 7.5
                t = max(0.0, min(1.0, (d - 0.45) / 0.55))
                c = tuple(round(a + (b - a) * t) for a, b in zip(PAPER_IN, PAPER_OUT))
                px[x, y] = c + (255,)
    return im


def main():
    os.makedirs(OUT, exist_ok=True)
    for name, rows in RUNES.items():
        assert len(rows) == 10 and all(len(r) == 10 for r in rows), name
        im = base()
        px = im.load()
        for y, row in enumerate(rows):
            for x, ch in enumerate(row):
                if ch == "#":
                    px[3 + x, 3 + y] = INK
        im.save(os.path.join(OUT, name + ".png"))
        print("wrote", name)


if __name__ == "__main__":
    main()
