import zlib, struct, sys
N = 512
CONCEPT = int(sys.argv[1]) if len(sys.argv) > 1 else 1
OUT = sys.argv[2] if len(sys.argv) > 2 else "icon-512.png"
BG = (0x0B, 0x0B, 0x0C)
YEL = (0xFF, 0xC2, 0x1A)
DIM = (0x8A, 0x6A, 0x0C)
WHT = (0xF4, 0xF0, 0xE6)
LIME = (0xB6, 0xF2, 0x3A)
LIMED = (0x5E, 0x7D, 0x1E)
CYAN = (0x22, 0xD3, 0xEE)

def seg(ax, ay, bx, by, r):
    dx, dy = bx - ax, by - ay
    l2 = dx * dx + dy * dy
    def f(x, y):
        t = ((x - ax) * dx + (y - ay) * dy) / l2
        t = 0 if t < 0 else 1 if t > 1 else t
        px, py = ax + t * dx - x, ay + t * dy - y
        return px * px + py * py <= r * r
    return f

def path(pts, r):
    fs = [seg(pts[i][0], pts[i][1], pts[i + 1][0], pts[i + 1][1], r) for i in range(len(pts) - 1)]
    return lambda x, y: any(f(x, y) for f in fs)

def poly(pts):
    n = len(pts)
    def f(x, y):
        c = False
        j = n - 1
        for i in range(n):
            xi, yi = pts[i]
            xj, yj = pts[j]
            if (yi > y) != (yj > y) and x < (xj - xi) * (y - yi) / (yj - yi) + xi:
                c = not c
            j = i
        return c
    return f

def circle(cx, cy, r):
    return lambda x, y: (x - cx) ** 2 + (y - cy) ** 2 <= r * r

def bowl(cx, cy, r1, r2):
    def f(x, y):
        d = (x - cx) ** 2 + (y - cy) ** 2
        return y >= cy and r1 * r1 <= d <= r2 * r2
    return f

def rect(x0, y0, x1, y1):
    return lambda x, y: x0 <= x <= x1 and y0 <= y <= y1

def grad(c1, c2):
    def g(ux, uy):
        t = 0 if uy < 0.05 else 1 if uy > 0.95 else (uy - 0.05) / 0.9
        return tuple(int(c1[i] + (c2[i] - c1[i]) * t) for i in range(3))
    return g

def build(c):
    if c == 1:
        # warm gradient disc, black lightning bolt dropping into a tray
        return BG, [
            (grad((0xFF, 0xD2, 0x3A), (0xFF, 0x5A, 0x00)), circle(0.5, 0.5, 0.45)),
            (BG, poly([(0.36, 0.16), (0.66, 0.16), (0.56, 0.40), (0.70, 0.40), (0.44, 0.76), (0.50, 0.50), (0.34, 0.50)])),
            (BG, path([(0.30, 0.74), (0.30, 0.82), (0.70, 0.82), (0.70, 0.74)], 0.025)),
        ]
    if c == 2:
        # lime open box with flaps, white arrow dropping in, motion trail
        return BG, [
            (LIME, path([(0.18, 0.60), (0.18, 0.90), (0.82, 0.90), (0.82, 0.60)], 0.05)),
            (LIME, path([(0.18, 0.60), (0.06, 0.44)], 0.05)),
            (LIME, path([(0.82, 0.60), (0.94, 0.44)], 0.05)),
            (WHT, path([(0.5, 0.28), (0.5, 0.64)], 0.055)),
            (WHT, path([(0.32, 0.46), (0.5, 0.64), (0.68, 0.46)], 0.055)),
            (LIMED, path([(0.5, 0.13), (0.5, 0.19)], 0.03)),
            (LIMED, path([(0.5, 0.02), (0.5, 0.07)], 0.022)),
        ]
    # 3: Arabic nun as a cyan bowl, white arrow dropping in as its dot
    return BG, [
        (CYAN, bowl(0.5, 0.52, 0.22, 0.38)),
        (CYAN, rect(0.72, 0.40, 0.88, 0.52)),
        (CYAN, circle(0.80, 0.40, 0.08)),
        (WHT, path([(0.5, 0.04), (0.5, 0.38)], 0.06)),
        (WHT, path([(0.34, 0.24), (0.5, 0.40), (0.66, 0.24)], 0.06)),
    ]
  bg, layers = build(CONCEPT)
S = 0.68 * N
OX = (N - S) / 2
OY = (N - S) / 2
if CONCEPT == 1:
    S = 0.78 * N; OX = OY = (N - S) / 2
if CONCEPT == 3:
    S = 0.74 * N; OX = OY = (N - S) / 2
rows = []
for py in range(N):
    row = bytearray([0])
    for px in range(N):
        acc = [0, 0, 0]
        for sy in (0.25, 0.75):
            for sx in (0.25, 0.75):
                ux = (px + sx - OX) / S
                uy = (py + sy - OY) / S
                col = bg
                for color, fn in layers:
                    if fn(ux, uy):
                        col = color(ux, uy) if callable(color) else color
                acc[0] += col[0]; acc[1] += col[1]; acc[2] += col[2]
        row += bytes((acc[0] // 4, acc[1] // 4, acc[2] // 4))
    rows.append(bytes(row))
raw = b"".join(rows)
def chunk(t, d):
    c = struct.pack(">I", len(d)) + t + d
    return c + struct.pack(">I", zlib.crc32(t + d) & 0xffffffff)
png = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", N, N, 8, 2, 0, 0, 0)) + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b"")
open(OUT, "wb").write(png)
