"""Make a phone-sized APK: keep only arm64-v8a native libs and deflate dex. Re-sign afterwards.
Usage: python slim_apk.py in.apk out-unsigned.apk"""
import sys
import zipfile

src, dst = sys.argv[1], sys.argv[2]
with zipfile.ZipFile(src) as zi, zipfile.ZipFile(dst, "w") as zo:
    for info in zi.infolist():
        name = info.filename
        if name.startswith("lib/") and not name.startswith("lib/arm64-v8a/"):
            continue
        if name.startswith("META-INF/") and name.rsplit(".", 1)[-1] in ("SF", "RSA", "EC", "DSA", "MF"):
            continue
        data = zi.read(name)
        out = zipfile.ZipInfo(name, date_time=info.date_time)
        out.external_attr = info.external_attr
        if name.endswith(".dex"):
            out.compress_type = zipfile.ZIP_DEFLATED
        else:
            out.compress_type = info.compress_type
        zo.writestr(out, data, compresslevel=9 if out.compress_type == zipfile.ZIP_DEFLATED else None)
print("ok")
