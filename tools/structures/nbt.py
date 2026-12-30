"""Reads and writes the binary format of structure files. Every value is kept as a pair (type, value), so nothing gets lost."""
import gzip
import io
import struct

END, BYTE, SHORT, INT, LONG, FLOAT, DOUBLE, BYTES, STRING, LIST, COMPOUND, INTS, LONGS = range(13)
NUMBERS = {BYTE: '>b', SHORT: '>h', INT: '>i', LONG: '>q', FLOAT: '>f', DOUBLE: '>d'}


def _number(file, code):
    return struct.unpack(code, file.read(struct.calcsize(code)))[0]


def _read(file, kind):
    if kind in NUMBERS:
        return _number(file, NUMBERS[kind])
    if kind == STRING:
        return file.read(_number(file, '>H')).decode('utf-8')
    if kind == LIST:
        inner = _number(file, '>b')
        return inner, [_read(file, inner) for _ in range(_number(file, '>i'))]
    if kind == COMPOUND:
        result = {}
        while (inner := _number(file, '>b')) != END:
            key = _read(file, STRING)
            result[key] = (inner, _read(file, inner))
        return result
    if kind == BYTES:
        return file.read(_number(file, '>i'))
    code = '>i' if kind == INTS else '>q'
    return [_number(file, code) for _ in range(_number(file, '>i'))]


def _write(file, kind, value):
    if kind in NUMBERS:
        file.write(struct.pack(NUMBERS[kind], value))
    elif kind == STRING:
        data = value.encode('utf-8')
        file.write(struct.pack('>H', len(data)) + data)
    elif kind == LIST:
        inner, values = value
        file.write(struct.pack('>bi', inner if values else END, len(values)))
        for entry in values:
            _write(file, inner, entry)
    elif kind == COMPOUND:
        for key, (inner, entry) in value.items():
            file.write(struct.pack('>b', inner))
            _write(file, STRING, key)
            _write(file, inner, entry)
        file.write(b'\0')
    elif kind == BYTES:
        file.write(struct.pack('>i', len(value)) + value)
    else:
        file.write(struct.pack('>i', len(value)))
        for entry in value:
            file.write(struct.pack('>i' if kind == INTS else '>q', entry))


def load(data):
    file = io.BytesIO(gzip.decompress(data))
    assert _number(file, '>b') == COMPOUND
    _read(file, STRING)
    return _read(file, COMPOUND)


def save(path, root):
    file = io.BytesIO()
    file.write(struct.pack('>b', COMPOUND))
    _write(file, STRING, '')
    _write(file, COMPOUND, root)
    path.parent.mkdir(parents=True, exist_ok=True)
    # A fixed time keeps the files the same when nothing has changed.
    path.write_bytes(gzip.compress(file.getvalue(), 9, mtime=0))


def tag(value):
    """Turns plain Python values into typed ones. Whole numbers become ints and fractions doubles."""
    if isinstance(value, tuple):
        return value
    if isinstance(value, bool):
        return BYTE, int(value)
    if isinstance(value, int):
        return INT, value
    if isinstance(value, float):
        return DOUBLE, value
    if isinstance(value, str):
        return STRING, value
    if isinstance(value, dict):
        return COMPOUND, {key: tag(entry) for key, entry in value.items()}
    entries = [tag(entry) for entry in value]
    return LIST, (entries[0][0] if entries else END, [entry[1] for entry in entries])
