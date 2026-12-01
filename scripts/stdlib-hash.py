#!/usr/bin/env python3
"""The hash StdlibShippedTest compares with msc-templates/src/main/stdlib-graphs/<platform>/sources.sha256.

  stdlib-hash.py tree <dir>             hash the .java files under an unpacked sources layout (used by stdlib-graph.sh)
  stdlib-hash.py write <repo> <platform> <dir>   write that layout (what the sources jars hold) under <dir>, no Gradle
  stdlib-hash.py sum <repo> <platform>   print the digest of the checkout's sources (what stdlib-graph.sh writes, so --check agrees)
  stdlib-hash.py diff <repo> <platform> <dir>   name the files of the unpacked layout <dir> that differ from the checkout; exit 1 if any
  stdlib-hash.py check <repo> <platform>...   hash the sources straight from the checkout and compare; exit 1 if stale
"""
import hashlib, os, sys

VANILLA = "io.github.imnotstable.msc.stdlib.vanilla"
LOADERS = ("fabric", "neoforge", "forge")


def digest(files):
    """files: {path relative to the layout root: bytes}. The one hash both modes use."""
    h = hashlib.sha256()
    for p in sorted(files):
        h.update((p + "\n").encode())
        h.update(files[p])
    return h.hexdigest()


def java_files(base, prefix, rename=None):
    out = {}
    for d, _, fs in os.walk(base):
        for f in fs:
            if f.endswith(".java"):
                # A CRLF working copy (Windows editor) must hash like the LF blob git commits (eol=lf)
                data = open(os.path.join(d, f), "rb").read().replace(b"\r\n", b"\n")
                p = prefix + os.path.relpath(os.path.join(d, f), base).replace(os.sep, "/")
                if rename:  # the msc.stdlib-vanilla build plugin renames the package (path and text) per loader
                    p = p.replace("/stdlib/vanilla/", "/stdlib/" + rename + "/")
                    data = data.replace(VANILLA.encode(), (VANILLA.rsplit(".", 1)[0] + "." + rename).encode())
                out[p] = data
    return out


def from_checkout(repo, platform):
    files = java_files(os.path.join(repo, "msc-stdlib/src/main/java"), "msc-stdlib/")
    mod = "msc-stdlib-" + platform
    files.update(java_files(os.path.join(repo, mod, "src/main/java"), mod + "/"))
    if platform in LOADERS:
        files.update(java_files(os.path.join(repo, "msc-stdlib-vanilla/src/main/java"), mod + "/", platform))
    return files


if __name__ == "__main__":
    if sys.argv[1] == "tree":
        print(digest(java_files(sys.argv[2], "")))
    elif sys.argv[1] == "sum":
        print(digest(from_checkout(sys.argv[2], sys.argv[3])))
    elif sys.argv[1] == "diff":
        a, b = from_checkout(sys.argv[2], sys.argv[3]), java_files(sys.argv[4], "")
        names = sorted(n for n in a.keys() | b.keys() if a.get(n) != b.get(n))
        print(chr(10).join(names))
        sys.exit(1 if names else 0)
    elif sys.argv[1] == "write":
        for p, data in from_checkout(sys.argv[2], sys.argv[3]).items():
            os.makedirs(os.path.dirname(os.path.join(sys.argv[4], p)), exist_ok=True)
            open(os.path.join(sys.argv[4], p), "wb").write(data)
    else:
        repo, stale = sys.argv[2], False
        for platform in sys.argv[3:]:
            want = open(os.path.join(repo, "msc-templates/src/main/stdlib-graphs", platform, "sources.sha256")).read().strip()
            fresh = digest(from_checkout(repo, platform)) == want
            stale |= not fresh
            print(platform, "fresh" if fresh else "STALE")
        sys.exit(1 if stale else 0)
