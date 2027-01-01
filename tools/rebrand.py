#!/usr/bin/env python3
"""编译前运行：把写死的 app.gamenative 换成自编包名。两个包名必须等长，二进制里才能原地替换。
只认带点的字面量；app/gamenative、Java_app_gamenative 这类 JNI 名不动。"""
import pathlib, re, subprocess, sys

OLD = "app.gamenative"
NEW = sys.argv[1] if len(sys.argv) > 1 else "me.kiyor.wgame"
assert len(OLD) == len(NEW), "包名必须等长"
root = pathlib.Path(__file__).resolve().parent.parent / "app/src"

n = 0
for p in root.glob("main/java/**/*"):
    if p.suffix not in (".java", ".kt"):
        continue
    s = p.read_text()
    # 只换路径：/data/data/app.gamenative/… 和 …app.gamenative/storage
    t = re.sub(r"(/data/(?:data|user/0)/)" + re.escape(OLD) + r"(?=/)", r"\g<1>" + NEW, s)
    t = t.replace(OLD + "/storage", NEW + "/storage")
    if t != s:
        p.write_text(t)
        n += 1
        print("源码", p.relative_to(root))

# 后面跟 "." 的是 Java 类名，不换
pat = re.compile(re.escape(OLD.encode()) + rb"(?!\.)")
for p in root.rglob("*.so"):
    b = p.read_bytes()
    c, k = pat.subn(NEW.encode(), b)
    if k:
        assert len(b) == len(c)
        p.write_bytes(c)
        n += 1
        print("so  ", p.relative_to(root), k)
print("改了", n, "个文件")
