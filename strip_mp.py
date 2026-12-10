#!/usr/bin/env python3
"""Gỡ attribute MethodParameters (chứa tên tham số null) khỏi file .class.

javac 21 sinh MethodParameters với entry '<no name>' (name_index=0) cho các
tham số synthetic mandated (this$0 của inner class). d8 8.2.2-dev trong
build-tools android-14 NPE khi đọc attribute này. MethodParameters không
cần cho runtime Android nên gỡ bỏ an toàn: chỉ xóa attribute khỏi method,
không đụng constant pool hay bytecode.
"""
import struct
import sys
import os


def strip_file(path):
    data = open(path, "rb").read()
    if data[:4] != b"\xca\xfe\xba\xbe":
        return 0
    # Parse lần 1 để tìm vị trí methods
    pos = 8
    cp_count = struct.unpack(">H", data[pos:pos + 2])[0]
    pos += 2
    cp_utf8 = {}
    i = 1
    while i < cp_count:
        tag = data[pos]
        pos += 1
        if tag == 1:
            ln = struct.unpack(">H", data[pos:pos + 2])[0]
            pos += 2
            cp_utf8[i] = data[pos:pos + ln].decode("utf-8", "replace")
            pos += ln
        elif tag in (7, 8, 16, 19, 20):
            pos += 2
        elif tag == 15:
            pos += 3
        elif tag in (3, 4, 9, 10, 11, 12, 17, 18):
            pos += 4
        elif tag in (5, 6):
            pos += 8
            i += 1
        else:
            raise ValueError("tag lạ: %d" % tag)
        i += 1
    pos += 6
    if_count = struct.unpack(">H", data[pos:pos + 2])[0]
    pos += 2 + if_count * 2
    fields_count = struct.unpack(">H", data[pos:pos + 2])[0]
    pos += 2
    for _ in range(fields_count):
        pos += 6
        ac = struct.unpack(">H", data[pos:pos + 2])[0]
        pos += 2
        for _ in range(ac):
            ln = struct.unpack(">I", data[pos + 2:pos + 6])[0]
            pos += 6 + ln
    methods_start = pos
    methods_count = struct.unpack(">H", data[pos:pos + 2])[0]
    pos += 2
    new_methods = bytearray()
    new_methods += struct.pack(">H", methods_count)
    removed = 0
    for _ in range(methods_count):
        new_methods += data[pos:pos + 6]
        pos += 6
        ac = struct.unpack(">H", data[pos:pos + 2])[0]
        pos += 2
        attrs = []
        for _ in range(ac):
            name_idx = struct.unpack(">H", data[pos:pos + 2])[0]
            ln = struct.unpack(">I", data[pos + 2:pos + 6])[0]
            if cp_utf8.get(name_idx) == "MethodParameters":
                removed += 1
            else:
                attrs.append(data[pos:pos + 6 + ln])
            pos += 6 + ln
        new_methods += struct.pack(">H", len(attrs))
        for a in attrs:
            new_methods += a
    new_data = data[:methods_start] + bytes(new_methods) + data[pos:]
    if removed:
        open(path, "wb").write(new_data)
    return removed


if __name__ == "__main__":
    total = 0
    for root, _dirs, files in os.walk(sys.argv[1]):
        for f in files:
            if f.endswith(".class"):
                total += strip_file(os.path.join(root, f))
    print("Da go %d attribute MethodParameters" % total)
