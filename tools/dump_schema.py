import subprocess
from pathlib import Path

tables = subprocess.check_output(
    [
        "mysql",
        "-uroot",
        "-N",
        "-e",
        "SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA='chuanghui_mes' ORDER BY TABLE_TYPE, TABLE_NAME",
    ],
    text=True,
    encoding="utf-8",
).strip().splitlines()

chunks = []
for t in tables:
    ddl = subprocess.check_output(
        [
            "mysql",
            "-uroot",
            "--default-character-set=utf8mb4",
            "-e",
            f"SHOW CREATE TABLE chuanghui_mes.`{t}`\\G",
        ],
        text=True,
        encoding="utf-8",
    )
    chunks.append(ddl)

out = Path(r"E:\projects\project-mes\schema.sql")
out.write_text("\n".join(chunks), encoding="utf-8")
print("tables", len(tables), "bytes", out.stat().st_size)
