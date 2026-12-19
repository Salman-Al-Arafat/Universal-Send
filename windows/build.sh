#!/bin/sh
# Build Universal Send for Windows (64-bit, static, portable single exe)
# Requires mingw-w64: x86_64-w64-mingw32-gcc + windres
set -e
cd "$(dirname "$0")"
OUT="${1:-Universal-Send.exe}"
x86_64-w64-mingw32-windres resource.rc -O coff -o resource.o
x86_64-w64-mingw32-gcc -O2 -Wall -DUNICODE -D_UNICODE -mwindows -static -static-libgcc \
  -o "$OUT" main.c resource.o \
  -lws2_32 -lwinhttp -lcomctl32 -lcomdlg32 -lshell32 -liphlpapi \
  -lgdi32 -luser32 -lkernel32 -ladvapi32 -lole32
echo "Built $OUT"
