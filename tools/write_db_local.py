from pathlib import Path

text = Path(r"D:\Program Files\MySQL\MySQL Server 8.0\my.ini").read_text(encoding="utf-8", errors="replace")
section = None
password = None
hits = []
for line in text.splitlines():
    stripped = line.strip()
    if stripped.startswith("[") and stripped.endswith("]"):
        section = stripped[1:-1].lower()
        continue
    if "password" in stripped.lower() and "=" in stripped and not stripped.startswith("#"):
        hits.append(section or "")
        if password is None:
            password = stripped.split("=", 1)[1].strip().strip('"').strip("'")
print("sections", ",".join(hits))
if not password:
    raise SystemExit("no client password")
target = Path(r"E:\projects\project-mes\mes-service\src\main\resources\datasource-local.yml")
escaped = password.replace("\\", "\\\\").replace('"', '\\"')
target.write_text(f'spring:\n  datasource:\n    password: "{escaped}"\n', encoding="utf-8")
print("wrote datasource-local.yml", len(password))
