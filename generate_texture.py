"""Generuje teksturę santa_sleigh.png (192x64, przezroczyste tło, pixel-art).
Uruchom: python3 tools/generate_texture.py   (wymaga: pip install pillow)"""
from PIL import Image, ImageDraw

W, H = 96, 32          # rysujemy w niskiej rozdzielczości, potem x2
img = Image.new("RGBA", (W, H), (0, 0, 0, 0))
d = ImageDraw.Draw(img)

RED = (200, 30, 40, 255); DRED = (140, 20, 30, 255)
WHITE = (250, 250, 250, 255); SKIN = (240, 190, 160, 255)
GOLD = (235, 190, 60, 255); BROWN = (130, 80, 40, 255); DBROWN = (90, 55, 30, 255)
BLACK = (30, 25, 25, 255); ANTLER = (200, 170, 120, 255); NOSE = (255, 40, 40, 255)

def px(x, y, c): d.point((x, y), fill=c)
def rect(x0, y0, x1, y1, c): d.rectangle([x0, y0, x1, y1], fill=c)

# --- sanie (lewa strona) ---
rect(4, 17, 30, 23, RED)            # korpus
rect(4, 17, 30, 18, DRED)
rect(2, 15, 5, 19, RED)             # tył wyższy
rect(28, 15, 32, 19, RED)           # przód
rect(5, 24, 31, 25, GOLD)           # płoza
for x, y in [(2, 22), (3, 23), (4, 24)]: px(x, y, GOLD)
for x, y in [(32, 24), (33, 23), (34, 21), (34, 20)]: px(x, y, GOLD)
rect(9, 23, 9, 24, GOLD); rect(26, 23, 26, 24, GOLD)
rect(6, 20, 29, 20, GOLD)           # złota lamówka
# worek z prezentami
rect(6, 9, 13, 16, BROWN); rect(7, 8, 12, 9, DBROWN); px(9, 7, GOLD); px(10, 7, GOLD)
rect(8, 11, 11, 12, RED)
# --- Mikołaj ---
rect(16, 11, 23, 17, RED)           # tułów
rect(16, 15, 23, 15, BLACK)         # pas
px(19, 15, GOLD); px(20, 15, GOLD)
rect(17, 6, 22, 10, SKIN)           # twarz
rect(17, 9, 22, 12, WHITE)          # broda
rect(17, 4, 22, 6, RED)             # czapka
rect(16, 6, 23, 6, WHITE)           # futerko
px(23, 3, RED); px(24, 4, RED); px(25, 6, RED); px(25, 7, WHITE); px(26, 7, WHITE)  # kitka
px(20, 8, BLACK)                    # oko
rect(23, 12, 27, 13, RED); px(28, 12, WHITE)   # ręka z lejcami

# --- lejce ---
d.line([(28, 13), (44, 17)], fill=GOLD)
d.line([(44, 17), (70, 17)], fill=GOLD)
d.line([(70, 17), (84, 15)], fill=GOLD)

def reindeer(x, y, rudolph=False, phase=0):
    # korpus
    rect(x, y, x + 9, y + 4, BROWN); rect(x, y + 3, x + 9, y + 4, DBROWN)
    rect(x + 7, y - 3, x + 10, y, BROWN)           # szyja
    rect(x + 9, y - 5, x + 13, y - 2, BROWN)       # głowa
    px(x + 13, y - 3, NOSE if rudolph else BLACK)  # nos
    px(x + 11, y - 4, BLACK)                       # oko
    # poroże
    px(x + 9, y - 6, ANTLER); px(x + 8, y - 7, ANTLER); px(x + 7, y - 8, ANTLER); px(x + 9, y - 8, ANTLER)
    px(x + 11, y - 6, ANTLER); px(x + 12, y - 7, ANTLER); px(x + 13, y - 8, ANTLER); px(x + 11, y - 8, ANTLER)
    # ogon
    px(x - 1, y, WHITE); px(x - 1, y + 1, WHITE)
    # nogi (biegnące)
    if phase == 0:
        rect(x + 1, y + 5, x + 1, y + 8, DBROWN); rect(x + 3, y + 5, x + 3, y + 7, DBROWN)
        rect(x + 7, y + 5, x + 8, y + 7, DBROWN); rect(x + 9, y + 5, x + 10, y + 6, DBROWN)
    else:
        rect(x, y + 5, x + 1, y + 7, DBROWN); rect(x + 3, y + 5, x + 3, y + 8, DBROWN)
        rect(x + 7, y + 5, x + 7, y + 8, DBROWN); rect(x + 9, y + 5, x + 9, y + 7, DBROWN)
    # uprząż
    rect(x + 5, y, x + 5, y + 2, GOLD)

reindeer(38, 14, phase=0)
reindeer(51, 14, phase=1)
reindeer(64, 14, phase=0)
# Rudolf z przodu – lekko wyżej, czerwony nos
reindeer(77, 12, rudolph=True, phase=1)
# poświata nosa Rudolfa
for dx, dy in [(1, 0), (0, -1), (0, 1)]:
    px(77 + 13 + dx, 12 - 3 + dy, (255, 120, 120, 200))

img = img.resize((W * 2, H * 2), Image.NEAREST)
img.save("src/main/resources/assets/santasleigh/textures/gui/santa_sleigh.png", optimize=True)
print("OK", img.size)
