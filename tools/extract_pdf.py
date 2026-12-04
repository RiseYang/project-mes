import fitz
from pathlib import Path

src = Path(r"C:\Users\panqi\OneDrive\Desktop\MES") / "（创慧服饰）大货订单-MES系统 12-31 数据表（MES系统以数据表为准）.pdf"
doc = fitz.open(src)
parts = []
for i, page in enumerate(doc, 1):
    text = page.get_text("text")
    parts.append(f"\n\n===== PAGE {i} =====\n{text}")
out = Path(r"E:\projects\project-mes\docs\pdf-extract.txt")
out.parent.mkdir(parents=True, exist_ok=True)
out.write_text("".join(parts), encoding="utf-8")
print("pages", doc.page_count, "chars", out.stat().st_size)
