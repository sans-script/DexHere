"""Check that every native library in an APK has 16 KiB aligned ELF load segments."""

import struct
import sys
import zipfile

PAGE_SIZE = 16384


def check_library(name, data):
    if data[:4] != b"\x7fELF" or data[5] != 1 or data[4] not in (1, 2):
        raise ValueError(f"{name}: expected a little-endian ELF library")
    is_64 = data[4] == 2
    phoff = struct.unpack_from("<Q" if is_64 else "<I", data, 32 if is_64 else 28)[0]
    phsize, phcount = struct.unpack_from("<HH", data, 54 if is_64 else 42)
    loads = 0
    for index in range(phcount):
        offset = phoff + index * phsize
        if struct.unpack_from("<I", data, offset)[0] != 1:
            continue
        loads += 1
        align = struct.unpack_from("<Q" if is_64 else "<I", data, offset + (48 if is_64 else 28))[0]
        if align < PAGE_SIZE or align % PAGE_SIZE:
            raise ValueError(f"{name}: LOAD segment alignment {align:#x} is below 16 KiB")
    if not loads:
        raise ValueError(f"{name}: no LOAD segments")
    print(f"{name}: 16 KiB ELF alignment OK")


def main():
    with zipfile.ZipFile(sys.argv[1]) as apk:
        libraries = [name for name in apk.namelist() if name.startswith("lib/") and name.endswith(".so")]
        if not libraries:
            raise ValueError("No native libraries found")
        for name in libraries:
            check_library(name, apk.read(name))


if __name__ == "__main__":
    try:
        main()
    except (ValueError, struct.error, IndexError, zipfile.BadZipFile) as error:
        sys.exit(str(error))
