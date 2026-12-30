"""Draws the icon: a slot of the inventory with a gem in it, and the sign for endless where the number stands."""
import os
import numpy as np
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
GEM = """
.....#########.....
....#abbbaaaab#....
...#abbbaaaabcc#...
..#abbbaaaaabccc#..
.#abbbaaaaaabcccc#.
#abbbbbbbbbbbccccc#
#dccccccccccccdddd#
.#dcbcccccccdddde#.
..#dcbcccccdddde#..
...#dcbcccdddde#...
....#dcbcdddde#....
.....#dcbddde#.....
......#dcdde#......
.......#dde#.......
........#e#........
.........#.........
""".split()
SIGN = """
..####...####..
.######.######.
##...#####...##
##....###....##
##....###....##
##...#####...##
.######.######.
..####...####..
""".split()
COLOR = {'#': (10, 52, 66), 'a': (214, 255, 250), 'b': (138, 244, 236), 'c': (74, 212, 216), 'd': (38, 160, 178), 'e': (24, 116, 140)}
N = 36
y, x = np.mgrid[0:N, 0:N]
out = (np.array([74, 62, 112]) * (1.25 - np.hypot(x - 17, y - 14) / 40)[..., None])
out[:2, :] = out[:, :2] = (26, 20, 46)
out[-2:, :] = out[:, -2:] = (168, 152, 220)


def draw(rows, left, top, color):
    for r, row in enumerate(rows):
        for k, c in enumerate(row):
            if c != '.':
                out[top + r, left + k] = color(c)


# the gems behind it say that there are many
for step in (3, 2, 1, 0):
    draw(GEM, 6 + 2 * step, 9 - 2 * step, lambda c: np.array(COLOR[c]) * (1 - 0.17 * step))
draw(SIGN, 19, 25, lambda c: (62, 48, 20))
draw(SIGN, 18, 24, lambda c: (255, 236, 150))
Image.fromarray(out.clip(0, 255).astype(np.uint8)).resize((N * 11, N * 11), Image.NEAREST).save(HERE + '/../src/main/resources/assets/endless-stacks/icon.png')
