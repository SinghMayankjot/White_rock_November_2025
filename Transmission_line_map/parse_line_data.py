#!/usr/bin/env python3
"""
Parser for the compressed transmission line dataset stored in ``line_data.txt``.

The file contains JSON with a base64 encoded gzip blob under the ``text`` key.
This script decodes and decompresses that blob into Python objects that model
the per-line records and exposes a small CLI for quick inspection.
"""

from __future__ import annotations

import argparse
import base64
import dataclasses
import datetime as dt
import gzip
import io
import json
from pathlib import Path
from typing import Any, Dict, Iterable, List


def _safe_int(value: Any, default: int = 0) -> int:
    if value in (None, ""):
        return default
    return int(value)


def _safe_float(value: Any, default: float = 0.0) -> float:
    if value in (None, ""):
        return default
    return float(value)


@dataclasses.dataclass
class TransmissionLineRecord:
    """Representation of a single transmission line entry."""

    iso: str
    facility_id: int
    from_zone: str
    to_zone: str
    from_station: str
    from_station_id: int
    to_station: str
    to_station_id: int
    facility_name: str
    line_type: str
    voltage_kv: float
    from_lat: float
    from_lon: float
    to_lat: float
    to_lon: float
    tie: str
    status: str
    extras: Dict[str, Any] = dataclasses.field(default_factory=dict)

    @classmethod
    def from_raw(cls, payload: Dict[str, Any]) -> "TransmissionLineRecord":
        """Build an instance from a dict while keeping unexpected fields."""

        mapping = {
            "iso": payload.get("ISO"),
            "facility_id": _safe_int(payload.get("FACILITYID")),
            "from_zone": payload.get("FROMZONE"),
            "to_zone": payload.get("TOZONE"),
            "from_station": payload.get("FROMSTATION"),
            "from_station_id": _safe_int(payload.get("FROMSTATIONID")),
            "to_station": payload.get("TOSTATION"),
            "to_station_id": _safe_int(payload.get("TOSTATIONID")),
            "facility_name": payload.get("FACILITYNAME"),
            "line_type": payload.get("TYPE"),
            "voltage_kv": _safe_float(payload.get("VOLTAGE")),
            "from_lat": _safe_float(payload.get("FROMLAT")),
            "from_lon": _safe_float(payload.get("FROMLON")),
            "to_lat": _safe_float(payload.get("TOLAT")),
            "to_lon": _safe_float(payload.get("TOLON")),
            "tie": payload.get("TIE"),
            "status": payload.get("STATUS"),
        }

        remaining = {
            key: value
            for key, value in payload.items()
            if key
            not in {
                "ISO",
                "FACILITYID",
                "FROMZONE",
                "TOZONE",
                "FROMSTATION",
                "FROMSTATIONID",
                "TOSTATION",
                "TOSTATIONID",
                "FACILITYNAME",
                "TYPE",
                "VOLTAGE",
                "FROMLAT",
                "FROMLON",
                "TOLAT",
                "TOLON",
                "TIE",
                "STATUS",
            }
        }

        return cls(**mapping, extras=remaining)


@dataclasses.dataclass
class LineDataSet:
    """Container for all metadata and parsed transmission line records."""

    status: int
    rows_reported: int
    start_time: dt.datetime
    end_time: dt.datetime
    duration_ms: int
    lines: List[TransmissionLineRecord]

    @property
    def actual_rows(self) -> int:
        return len(self.lines)


def _decode_gzip_base64(payload: str) -> str:
    """Decode the base64 string and decompress the gzip payload."""

    compressed = base64.b64decode(payload)
    with gzip.GzipFile(fileobj=io.BytesIO(compressed)) as gz:
        return gz.read().decode("utf-8")


def _epoch_ms_to_datetime(epoch_ms: int) -> dt.datetime:
    """Convert an epoch timestamp in milliseconds to an aware datetime."""

    return dt.datetime.fromtimestamp(epoch_ms / 1000, tz=dt.timezone.utc)


def parse_line_data_file(path: Path) -> LineDataSet:
    """
    Parse the provided file into a LineDataSet.

    Parameters
    ----------
    path:
        Path to the ``line_data.txt`` file that contains JSON with ``text``.
    """

    with path.open("r", encoding="utf-8") as handle:
        wrapper = json.load(handle)

    if "text" not in wrapper:
        raise ValueError(f"File {path} did not contain the expected 'text' key.")

    decoded = _decode_gzip_base64(wrapper["text"])
    payload = json.loads(decoded)

    lines = [TransmissionLineRecord.from_raw(entry) for entry in payload["results"]]
    return LineDataSet(
        status=int(payload["status"]),
        rows_reported=int(payload["rows"]),
        start_time=_epoch_ms_to_datetime(int(payload["startDate"])),
        end_time=_epoch_ms_to_datetime(int(payload["endDate"])),
        duration_ms=int(payload["duration"]),
        lines=lines,
    )


def _format_record(record: TransmissionLineRecord) -> str:
    """Build a human friendly string for quick CLI inspection."""

    return (
        f"{record.facility_name} ({record.voltage_kv:.1f} kV) "
        f"{record.from_station} -> {record.to_station} [{record.status}]"
    )


def _iter_records_preview(records: Iterable[TransmissionLineRecord], limit: int) -> List[str]:
    preview: List[str] = []
    for idx, record in enumerate(records):
        if idx >= limit:
            break
        preview.append(_format_record(record))
    return preview


def main() -> None:
    parser = argparse.ArgumentParser(description="Parse the PJM transmission line data file.")
    parser.add_argument(
        "path",
        nargs="?",
        default="line_data.txt",
        type=Path,
        help="Path to the encoded data file (default: line_data.txt)",
    )
    parser.add_argument(
        "--preview",
        type=int,
        default=5,
        help="Number of records to preview in the CLI output.",
    )
    parser.add_argument(
        "--json",
        action="store_true",
        help="Print the parsed records as JSON instead of a human summary.",
    )

    args = parser.parse_args()
    dataset = parse_line_data_file(args.path)

    if args.json:
        serialisable = [
            dataclasses.asdict(line) for line in dataset.lines[: args.preview or len(dataset.lines)]
        ]
        print(json.dumps(serialisable, indent=2, ensure_ascii=False))
        return

    print(
        f"Status: {dataset.status}, rows reported: {dataset.rows_reported}, "
        f"parsed: {dataset.actual_rows}"
    )
    print(
        f"Window: {dataset.start_time.isoformat()} -> {dataset.end_time.isoformat()} "
        f"(duration {dataset.duration_ms} ms)"
    )

    if dataset.lines and args.preview != 0:
        for entry in _iter_records_preview(dataset.lines, args.preview):
            print(f"- {entry}")
    else:
        print("No records available.")


if __name__ == "__main__":
    main()
