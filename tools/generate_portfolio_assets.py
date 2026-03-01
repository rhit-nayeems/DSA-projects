import csv
import os
from collections import defaultdict
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont
import matplotlib.pyplot as plt

ROOT = Path(__file__).resolve().parents[1]
ASSETS_DEMOS = ROOT / "assets" / "demos"
ASSETS_GRAPHS = ROOT / "assets" / "graphs"
ASSETS_DEMOS.mkdir(parents=True, exist_ok=True)
ASSETS_GRAPHS.mkdir(parents=True, exist_ok=True)


def _font(size=18):
    try:
        return ImageFont.truetype("arial.ttf", size)
    except Exception:
        return ImageFont.load_default()


def draw_char_tree(draw, chars, x, y, width, level=0, max_level=4):
    if not chars or level > max_level:
        return

    mid = len(chars) // 2
    cx = x + width // 2
    cy = y + level * 70

    r = 18
    draw.ellipse((cx - r, cy - r, cx + r, cy + r), fill=(240, 248, 255), outline=(20, 40, 80), width=2)
    draw.text((cx - 6, cy - 9), chars[mid], fill=(10, 20, 40), font=_font(18))

    left = chars[:mid]
    right = chars[mid + 1:]

    if left:
        child_x = x + width // 4
        child_y = y + (level + 1) * 70
        draw.line((cx, cy + r, child_x, child_y - r), fill=(60, 80, 120), width=2)
        draw_char_tree(draw, left, x, y, width // 2, level + 1, max_level)

    if right:
        child_x = x + (3 * width) // 4
        child_y = y + (level + 1) * 70
        draw.line((cx, cy + r, child_x, child_y - r), fill=(60, 80, 120), width=2)
        draw_char_tree(draw, right, x + width // 2, y, width // 2, level + 1, max_level)


def generate_editor_tree_demo_gif(out_path: Path):
    ops = [
        ("Start with empty editor tree", ""),
        ("Add chars: R o p e", "Rope"),
        ("Insert space + T", "Rope T"),
        ("Append: r e e", "Rope Tree"),
        ("Split at index 4", "Rope | Tree"),
        ("Concat back", "Rope Tree"),
        ("Delete middle space", "RopeTree"),
        ("Insert dash", "Rope-Tree"),
    ]

    frames = []
    W, H = 900, 520

    for op, text in ops:
        img = Image.new("RGB", (W, H), (248, 250, 252))
        draw = ImageDraw.Draw(img)

        draw.rectangle((0, 0, W, 70), fill=(16, 61, 107))
        draw.text((20, 18), "Editor Trees Demo", fill=(255, 255, 255), font=_font(30))

        draw.text((20, 90), f"Operation: {op}", fill=(30, 45, 66), font=_font(22))
        draw.rectangle((20, 130, W - 20, 190), outline=(106, 132, 171), width=2)
        draw.text((30, 147), f"Text: {text}", fill=(19, 34, 53), font=_font(26))

        clean = [c for c in text if c.isalnum()]
        draw_char_tree(draw, clean[:31], 40, 240, W - 80)

        draw.text((20, H - 38), "Portfolio note: shows rope-like split/concat workflow", fill=(70, 85, 105), font=_font(18))

        frames.append(img)

    frames[0].save(out_path, save_all=True, append_images=frames[1:], duration=900, loop=0)


def generate_graph_surfing_demo_gif(out_path: Path):
    nodes = {
        "A": (120, 260),
        "B": (260, 140),
        "C": (260, 380),
        "D": (420, 260),
        "E": (580, 160),
        "F": (580, 360),
        "G": (760, 260),
    }

    edges = [
        ("A", "B"), ("A", "C"),
        ("B", "D"), ("C", "D"),
        ("D", "E"), ("D", "F"),
        ("E", "G"), ("F", "G"),
    ]

    bfs_layers = [
        ("Start BFS at A", {"A"}, set()),
        ("Discover layer 1", {"B", "C"}, {"A"}),
        ("Discover layer 2", {"D"}, {"A", "B", "C"}),
        ("Discover layer 3", {"E", "F"}, {"A", "B", "C", "D"}),
        ("Discover target", {"G"}, {"A", "B", "C", "D", "E", "F"}),
        ("Shortest path A->B->D->E->G", set(), {"A", "B", "D", "E", "G"}),
    ]

    path_edges = {("A", "B"), ("B", "D"), ("D", "E"), ("E", "G")}

    frames = []
    W, H = 920, 520
    for caption, frontier, visited in bfs_layers:
        img = Image.new("RGB", (W, H), (252, 252, 249))
        draw = ImageDraw.Draw(img)

        draw.rectangle((0, 0, W, 70), fill=(21, 87, 36))
        draw.text((20, 18), "Graph Surfing Demo", fill=(255, 255, 255), font=_font(30))
        draw.text((20, 88), caption, fill=(30, 45, 66), font=_font(24))

        for u, v in edges:
            ux, uy = nodes[u]
            vx, vy = nodes[v]
            color = (173, 181, 189)
            width = 3
            if (u, v) in path_edges and caption.startswith("Shortest path"):
                color = (220, 38, 38)
                width = 5
            draw.line((ux, uy, vx, vy), fill=color, width=width)

        for label, (x, y) in nodes.items():
            fill = (226, 232, 240)
            outline = (71, 85, 105)
            if label in visited:
                fill = (187, 247, 208)
                outline = (22, 101, 52)
            if label in frontier:
                fill = (254, 240, 138)
                outline = (161, 98, 7)
            if caption.startswith("Shortest path") and label in {"A", "B", "D", "E", "G"}:
                fill = (254, 202, 202)
                outline = (185, 28, 28)

            r = 24
            draw.ellipse((x - r, y - r, x + r, y + r), fill=fill, outline=outline, width=3)
            draw.text((x - 6, y - 10), label, fill=(15, 23, 42), font=_font(20))

        draw.text((20, H - 38), "Portfolio note: BFS traversal and shortest-path reconstruction", fill=(70, 85, 105), font=_font(18))
        frames.append(img)

    frames[0].save(out_path, save_all=True, append_images=frames[1:], duration=900, loop=0)


def _read_csv_rows(path: Path):
    if not path.exists():
        return []
    with path.open("r", encoding="utf-8") as f:
        return list(csv.DictReader(f))


def plot_bst_avl(csv_path: Path, out_path: Path):
    rows = _read_csv_rows(csv_path)
    if not rows:
        return

    by_size = defaultdict(lambda: {"bst": [], "avl": []})
    for r in rows:
        s = int(r["size"])
        by_size[s]["bst"].append(float(r["bst_height"]))
        by_size[s]["avl"].append(float(r["avl_height"]))

    sizes = sorted(by_size.keys())
    bst = [sum(by_size[s]["bst"]) / len(by_size[s]["bst"]) for s in sizes]
    avl = [sum(by_size[s]["avl"]) / len(by_size[s]["avl"]) for s in sizes]

    plt.figure(figsize=(8, 5))
    plt.plot(sizes, bst, marker="o", label="BST height")
    plt.plot(sizes, avl, marker="o", label="AVL height")
    plt.title("BST vs AVL Height")
    plt.xlabel("Number of inserted keys")
    plt.ylabel("Tree height")
    plt.grid(alpha=0.3)
    plt.legend()
    plt.tight_layout()
    plt.savefig(out_path, dpi=140)
    plt.close()


def plot_scc_scaling(csv_path: Path, out_path: Path):
    rows = _read_csv_rows(csv_path)
    if not rows:
        return

    by_size = defaultdict(lambda: {"baseline": [], "tarjan": [], "kosaraju": []})
    for r in rows:
        s = int(r["size"])
        by_size[s]["baseline"].append(float(r["baseline_ms"]))
        by_size[s]["tarjan"].append(float(r["tarjan_ms"]))
        by_size[s]["kosaraju"].append(float(r["kosaraju_ms"]))

    sizes = sorted(by_size.keys())
    baseline = [sum(by_size[s]["baseline"]) / len(by_size[s]["baseline"]) for s in sizes]
    tarjan = [sum(by_size[s]["tarjan"]) / len(by_size[s]["tarjan"]) for s in sizes]
    kosaraju = [sum(by_size[s]["kosaraju"]) / len(by_size[s]["kosaraju"]) for s in sizes]

    plt.figure(figsize=(8, 5))
    plt.plot(sizes, baseline, marker="o", label="Current SCC")
    plt.plot(sizes, tarjan, marker="o", label="Tarjan")
    plt.plot(sizes, kosaraju, marker="o", label="Kosaraju")
    plt.title("SCC Scaling Comparison")
    plt.xlabel("Vertices")
    plt.ylabel("Average runtime (ms)")
    plt.grid(alpha=0.3)
    plt.legend()
    plt.tight_layout()
    plt.savefig(out_path, dpi=140)
    plt.close()


def plot_editor_rope(csv_path: Path, out_path: Path):
    rows = _read_csv_rows(csv_path)
    if not rows:
        return

    sizes = [int(r["size"]) for r in rows]
    split = [float(r["avg_split_us"]) for r in rows]
    concat = [float(r["avg_concat_us"]) for r in rows]

    plt.figure(figsize=(8, 5))
    plt.plot(sizes, split, marker="o", label="avg split us")
    plt.plot(sizes, concat, marker="o", label="avg concat us")
    plt.title("EditTree Rope-like Stress")
    plt.xlabel("Text size")
    plt.ylabel("Average operation time (us)")
    plt.grid(alpha=0.3)
    plt.legend()
    plt.tight_layout()
    plt.savefig(out_path, dpi=140)
    plt.close()


def main():
    editor_gif = ASSETS_DEMOS / "editor-tree-demo.gif"
    graph_gif = ASSETS_DEMOS / "graph-surfing-demo.gif"

    generate_editor_tree_demo_gif(editor_gif)
    generate_graph_surfing_demo_gif(graph_gif)

    plot_bst_avl(
        ROOT / "binary-search-tree-project" / "analysis" / "bst-avl-comparison.csv",
        ASSETS_GRAPHS / "bst-avl-height.png",
    )
    plot_scc_scaling(
        ROOT / "graph-surfing-project" / "analysis" / "scc-scaling-results.csv",
        ASSETS_GRAPHS / "graph-scc-scaling.png",
    )
    plot_editor_rope(
        ROOT / "editor-trees-project" / "analysis" / "editortree-rope-stress.csv",
        ASSETS_GRAPHS / "editor-rope-stress.png",
    )

    print(f"Wrote demo GIFs to: {ASSETS_DEMOS}")
    print(f"Wrote graph PNGs to: {ASSETS_GRAPHS}")


if __name__ == "__main__":
    main()
