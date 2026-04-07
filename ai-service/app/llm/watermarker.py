"""Unicode Zero-Width Character 기반 디지털 워터마크.

buyer UUID를 ZWC 시퀀스로 인코딩하여 텍스트에 삽입한다.
- U+200B (ZERO WIDTH SPACE)       → 비트 00
- U+200C (ZERO WIDTH NON-JOINER)  → 비트 01
- U+200D (ZERO WIDTH JOINER)      → 비트 10
- U+FEFF (ZERO WIDTH NO-BREAK SP) → 비트 11
"""

import hashlib
import logging
import re
import uuid

logger = logging.getLogger(__name__)

# 2-bit 인코딩 테이블
ENCODE_MAP = {0: "\u200b", 1: "\u200c", 2: "\u200d", 3: "\ufeff"}
DECODE_MAP = {v: k for k, v in ENCODE_MAP.items()}
ZWC_PATTERN = re.compile(r"[\u200b\u200c\u200d\ufeff]+")


def _uuid_to_bits(buyer_id: str) -> list[int]:
    """UUID를 2-bit 청크 리스트로 변환한다."""
    uid = uuid.UUID(buyer_id)
    raw = uid.bytes  # 16 bytes = 128 bits
    bits: list[int] = []
    for byte in raw:
        bits.append((byte >> 6) & 0x03)
        bits.append((byte >> 4) & 0x03)
        bits.append((byte >> 2) & 0x03)
        bits.append(byte & 0x03)
    return bits  # 64 2-bit values


def _bits_to_uuid(bits: list[int]) -> str | None:
    """2-bit 청크 리스트를 UUID로 복원한다."""
    if len(bits) < 64:
        return None
    raw = bytearray(16)
    for i in range(16):
        b = (bits[i * 4] << 6) | (bits[i * 4 + 1] << 4) | (bits[i * 4 + 2] << 2) | bits[i * 4 + 3]
        raw[i] = b
    try:
        return str(uuid.UUID(bytes=bytes(raw)))
    except ValueError:
        return None


def _encode_zwc(buyer_id: str) -> str:
    """buyer UUID를 ZWC 문자열로 인코딩한다."""
    bits = _uuid_to_bits(buyer_id)
    return "".join(ENCODE_MAP[b] for b in bits)


def _compute_hash(buyer_id: str) -> str:
    """buyer ID의 SHA-256 해시를 계산한다."""
    return hashlib.sha256(buyer_id.encode()).hexdigest()


def insert_watermark(content: str, buyer_id: str) -> tuple[str, str]:
    """콘텐츠에 워터마크를 삽입한다.

    문장 경계(마침표, 줄바꿈) 뒤에 ZWC 시퀀스를 삽입한다.
    반환: (watermarked_content, watermark_hash)
    """
    zwc = _encode_zwc(buyer_id)
    watermark_hash = _compute_hash(buyer_id)

    # 첫 번째 줄바꿈 또는 마침표 뒤에 삽입
    insertion_points = [m.start() + 1 for m in re.finditer(r"[.\n]", content)]

    if insertion_points:
        pos = insertion_points[0]
        watermarked = content[:pos] + zwc + content[pos:]
    else:
        # 경계가 없으면 텍스트 끝에 삽입
        watermarked = content + zwc

    return watermarked, watermark_hash


def extract_watermark(content: str) -> tuple[str | None, str | None, float]:
    """콘텐츠에서 워터마크를 추출한다.

    반환: (buyer_id, watermark_hash, confidence)
    """
    matches = ZWC_PATTERN.findall(content)
    if not matches:
        return None, None, 0.0

    # 가장 긴 ZWC 시퀀스를 워터마크로 간주
    longest = max(matches, key=len)
    bits = [DECODE_MAP[ch] for ch in longest if ch in DECODE_MAP]

    buyer_id = _bits_to_uuid(bits)
    if buyer_id is None:
        return None, None, 0.0

    watermark_hash = _compute_hash(buyer_id)

    # 신뢰도: 64 bits 완전 매칭이면 1.0, 부분이면 비율
    confidence = min(len(bits) / 64, 1.0)

    return buyer_id, watermark_hash, confidence
