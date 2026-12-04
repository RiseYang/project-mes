import subprocess
from pathlib import Path

sql = """
SELECT TABLE_NAME, COLUMN_NAME, COLUMN_TYPE, IS_NULLABLE, COLUMN_KEY, COLUMN_DEFAULT, EXTRA, COLUMN_COMMENT
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA='chuanghui_mes'
ORDER BY TABLE_NAME, ORDINAL_POSITION;
"""
out = subprocess.check_output(
    ["mysql", "-uroot", "--default-character-set=utf8mb4", "-e", sql],
    text=True,
    encoding="utf-8",
)
Path(r"E:\projects\project-mes\docs\columns.tsv").write_text(out, encoding="utf-8")
print("bytes", len(out), "lines", out.count("\n"))
