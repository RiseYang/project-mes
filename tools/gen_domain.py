# -*- coding: utf-8 -*-
"""Generate MyBatis-Plus entities and mappers from chuanghui_mes."""
import subprocess
from pathlib import Path

ROOT = Path(r"E:\projects\project-mes\mes-service\src\main\java\site\projectmes")

sql = """
SELECT TABLE_NAME, COLUMN_NAME, DATA_TYPE, COLUMN_TYPE, EXTRA, COLUMN_KEY, IS_NULLABLE, COLUMN_COMMENT
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA='chuanghui_mes' AND TABLE_NAME LIKE 'mes\\_%'
ORDER BY TABLE_NAME, ORDINAL_POSITION
"""
raw = subprocess.check_output(
    ["mysql", "-uroot", "--default-character-set=utf8mb4", "-N", "-B", "-e", sql],
    encoding="utf-8",
)

def pascal(name: str) -> str:
    parts = name.split("_")
    if parts[0] == "mes":
        parts = parts[1:]
    return "".join(p.capitalize() for p in parts)

def camel(name: str) -> str:
    p = pascal(name)
    return p[0].lower() + p[1:]

JAVA_TYPE = {
    "bigint": "Long",
    "int": "Integer",
    "tinyint": "Integer",
    "smallint": "Integer",
    "decimal": "BigDecimal",
    "date": "LocalDate",
    "datetime": "LocalDateTime",
    "varchar": "String",
    "char": "String",
    "enum": "String",
    "json": "String",
    "text": "String",
}

tables: dict[str, list] = {}
for line in raw.splitlines():
    table, col, data_type, column_type, extra, key, nullable, *comment = line.split("\t")
    comment = "\t".join(comment) if comment else ""
    tables.setdefault(table, []).append(
        dict(col=col, data=data_type, extra=extra, key=key, nullable=nullable, comment=comment.replace("*/", ""))
    )

domain = ROOT / "domain"
mapper = ROOT / "mapper"
domain.mkdir(parents=True, exist_ok=True)
mapper.mkdir(parents=True, exist_ok=True)

for table, cols in tables.items():
    cls = pascal(table)
    imports = set()
    fields = []
    for c in cols:
        jt = JAVA_TYPE[c["data"]]
        if jt == "BigDecimal":
            imports.add("java.math.BigDecimal")
        elif jt == "LocalDate":
            imports.add("java.time.LocalDate")
        elif jt == "LocalDateTime":
            imports.add("java.time.LocalDateTime")
        fname = camel(c["col"])
        generated = "GENERATED" in (c["extra"] or "").upper()
        ann = ""
        if c["key"] == "PRI":
            ann = "    @TableId(type = IdType.AUTO)\n"
            imports.add("com.baomidou.mybatisplus.annotation.IdType")
            imports.add("com.baomidou.mybatisplus.annotation.TableId")
        elif generated:
            ann = "    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)\n"
            imports.add("com.baomidou.mybatisplus.annotation.FieldStrategy")
            imports.add("com.baomidou.mybatisplus.annotation.TableField")
        doc = f"    /** {c['comment']} */\n" if c["comment"] else ""
        fields.append(f"{doc}{ann}    private {jt} {fname};\n")

    import_block = "\n".join(f"import {i};" for i in sorted(imports))
    body = "\n".join(fields)
    java = f"""package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
{import_block}

@Data
@TableName("{table}")
public class {cls} {{
{body}}}
"""
    (domain / f"{cls}.java").write_text(java, encoding="utf-8")
    (mapper / f"{cls}Mapper.java").write_text(
        f"""package site.projectmes.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import site.projectmes.domain.{cls};

public interface {cls}Mapper extends BaseMapper<{cls}> {{
}}
""",
        encoding="utf-8",
    )

print("entities", len(tables))
