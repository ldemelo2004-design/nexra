#!/usr/bin/env python3
"""Create an unsigned APK with streamed, uncompressed model chunks."""
import argparse
import hashlib
import json
import os
import shutil
import zipfile

CHUNK = 128 * 1024 * 1024
LIMIT = 2_100_000_000
BUFFER = 1024 * 1024

def package(apk, model, target, name, expected, license_path):
    size = os.path.getsize(model)
    assert 4 < size < 2_050_000_000
    assert os.path.getsize(apk) + size < LIMIT
    parts = (size + CHUNK - 1) // CHUNK
    digest = hashlib.sha256()
    with zipfile.ZipFile(apk) as original, zipfile.ZipFile(target, "w", allowZip64=False) as output:
        for info in original.infolist():
            upper = info.filename.upper()
            if upper.startswith("META-INF/") and (upper.endswith((".RSA", ".DSA", ".EC", ".SF")) or upper == "META-INF/MANIFEST.MF"):
                continue
            assert not info.filename.startswith("assets/offline/")
            with original.open(info) as source, output.open(info, "w") as dest:
                shutil.copyfileobj(source, dest, BUFFER)
        with open(model,"rb") as src:
            assert src.read(4)==b"GGUF"
            src.seek(0)
            for i in range(parts):
                remain=min(CHUNK,size-i*CHUNK)
                info=zipfile.ZipInfo("assets/offline/part-%03d.gguf"%i)
                info.compress_type=zipfile.ZIP_STORED
                info.file_size=remain
                with output.open(info,"w") as dest:
                    while remain:
                        block=src.read(min(BUFFER,remain))
                        if not block: raise IOError("Unexpected EOF")
                        digest.update(block);dest.write(block);remain-=len(block)
            assert not src.read(1)
        assert digest.hexdigest()==expected
        output.writestr("assets/offline/manifest.json",json.dumps(dict(name=name,sha256=expected,bytes=size,parts=parts)))
        output.write(license_path,"assets/offline/LICENSE.txt")
        output.writestr("assets/offline/NOTICE.txt","Qwen3.5 from Qwen; Apache-2.0. GGUF quantization redistributed from its named source. See model manifest and repository documentation.")
    assert os.path.getsize(target)<LIMIT

def verify(apk,expected):
    with zipfile.ZipFile(apk) as z:
        manifest=json.loads(z.read("assets/offline/manifest.json"))
        h=hashlib.sha256();n=0
        for i in range(manifest["parts"]):
            info=z.getinfo("assets/offline/part-%03d.gguf"%i)
            assert info.compress_type==zipfile.ZIP_STORED
            with z.open(info) as source:
                while block:=source.read(BUFFER):
                    h.update(block);n+=len(block)
        assert n==manifest["bytes"] and h.hexdigest()==manifest["sha256"]==expected
    assert os.path.getsize(apk)<LIMIT
    print("Verified embedded model:",manifest["name"],n,"bytes; APK:",os.path.getsize(apk))

if __name__=="__main__":
    p=argparse.ArgumentParser()
    s=p.add_subparsers(dest="cmd",required=True)
    x=s.add_parser("package")
    for arg in ("apk","model","target","name","expected","license"):x.add_argument(arg)
    x=s.add_parser("verify");x.add_argument("apk");x.add_argument("expected")
    a=p.parse_args()
    if a.cmd=="package":package(a.apk,a.model,a.target,a.name,a.expected,a.license)
    else:verify(a.apk,a.expected)
