#!/usr/bin/env python3
"""
Parser for the compressed line outage dataset stored in ``line_outages.txt``.

This mirrors ``parse_line_data.py`` but targets the outage metadata feed.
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
from typing import Any, Dict, Iterable, List, Optional


def _safe_int(value: Any, default: Optional[int] = None) -> Optional[int]:
    if value in (None, ""):
        return default
    return int(value)


def _safe_float(value: Any, default: Optional[float] = None) -> Optional[float]:
    if value in (None, ""):
        return default
    return float(value)


def _as_bool(value: Any) -> Optional[bool]:
    if value in (None, ""):
        return None
    if isinstance(value, bool):
        return value
    if isinstance(value, str):
        lowered = value.strip().lower()
        if lowered in ("y", "yes", "true", "1"):
            return True
        if lowered in ("n", "no", "false", "0"):
            return False
    return bool(value)


@dataclasses.dataclass
class LineOutageRecord:
    """Representation of a single outage entry."""

    ticket_id: str
    facility: str
    facility_id: Optional[int]
    zone: Optional[str]
    iso: Optional[str]
    kv: Optional[float]
    issue: Optional[str]
    start_date: Optional[str]
    end_date: Optional[str]
    publish_date: Optional[str]
    last_publish_date: Optional[str]
    start_date_utc: Optional[str]
    end_date_utc: Optional[str]
    publish_date_utc: Optional[str]
    last_publish_date_utc: Optional[str]
    planned_start_date: Optional[str]
    planned_end_date: Optional[str]
    planned_start_date_utc: Optional[str]
    planned_end_date_utc: Optional[str]
    status: Optional[str]
    outage_type: Optional[str]
    type_detail: Optional[str]
    description: Optional[str]
    from_station: Optional[str]
    to_station: Optional[str]
    from_station_id: Optional[int]
    to_station_id: Optional[int]
    from_zone: Optional[str]
    to_zone: Optional[str]
    from_lat: Optional[float]
    from_lon: Optional[float]
    to_lat: Optional[float]
    to_lon: Optional[float]
    planned: Optional[bool]
    active: Optional[bool]
    is_actual: Optional[bool]
    extras: Dict[str, Any] = dataclasses.field(default_factory=dict)

    @classmethod
    def from_raw(cls, payload: Dict[str, Any]) -> "LineOutageRecord":
        known_keys = {
            "TICKETID",
            "FACILITY",
            "FACILITYID",
            "ZONE",
            "ISO",
            "KV",
            "ISSUE",
            "STARTDATE",
            "ENDDATE",
            "PUBLISHDATE",
            "LASTPUBLISHDATE",
            "STARTDATE_UTC",
            "ENDDATE_UTC",
            "PUBLISHDATE_UTC",
            "LASTPUBLISHDATE_UTC",
            "PLANNED_STARTDATE",
            "PLANNED_ENDDATE",
            "PLANNED_STARTDATE_UTC",
            "PLANNED_ENDDATE_UTC",
            "STATUS",
            "TYPE",
            "TYPE_DETAIL",
            "DESCRIPTION",
            "FROMSTATION",
            "TOSTATION",
            "FROMSTATIONID",
            "TOSTATIONID",
            "FROMZONE",
            "TOZONE",
            "FROM_LAT",
            "FROM_LON",
            "TO_LAT",
            "TO_LON",
            "PLANNED",
            "ACTIVE",
            "ISACTUAL",
        }

        mapping = {
            "ticket_id": payload.get("TICKETID"),
            "facility": payload.get("FACILITY"),
            "facility_id": _safe_int(payload.get("FACILITYID")),
            "zone": payload.get("ZONE"),
            "iso": payload.get("ISO"),
            "kv": _safe_float(payload.get("KV")),
            "issue": payload.get("ISSUE"),
            "start_date": payload.get("STARTDATE"),
            "end_date": payload.get("ENDDATE"),
            "publish_date": payload.get("PUBLISHDATE"),
            "last_publish_date": payload.get("LASTPUBLISHDATE"),
            "start_date_utc": payload.get("STARTDATE_UTC"),
            "end_date_utc": payload.get("ENDDATE_UTC"),
            "publish_date_utc": payload.get("PUBLISHDATE_UTC"),
            "last_publish_date_utc": payload.get("LASTPUBLISHDATE_UTC"),
            "planned_start_date": payload.get("PLANNED_STARTDATE"),
            "planned_end_date": payload.get("PLANNED_ENDDATE"),
            "planned_start_date_utc": payload.get("PLANNED_STARTDATE_UTC"),
            "planned_end_date_utc": payload.get("PLANNED_ENDDATE_UTC"),
            "status": payload.get("STATUS"),
            "outage_type": payload.get("TYPE"),
            "type_detail": payload.get("TYPE_DETAIL"),
            "description": payload.get("DESCRIPTION"),
            "from_station": payload.get("FROMSTATION"),
            "to_station": payload.get("TOSTATION"),
            "from_station_id": _safe_int(payload.get("FROMSTATIONID")),
            "to_station_id": _safe_int(payload.get("TOSTATIONID")),
            "from_zone": payload.get("FROMZONE"),
            "to_zone": payload.get("TOZONE"),
            "from_lat": _safe_float(payload.get("FROM_LAT")),
            "from_lon": _safe_float(payload.get("FROM_LON")),
            "to_lat": _safe_float(payload.get("TO_LAT")),
            "to_lon": _safe_float(payload.get("TO_LON")),
            "planned": _as_bool(payload.get("PLANNED")),
            "active": _as_bool(payload.get("ACTIVE")),
            "is_actual": _as_bool(payload.get("ISACTUAL")),
        }

        extras = {k: v for k, v in payload.items() if k not in known_keys}
        return cls(**mapping, extras=extras)


@dataclasses.dataclass
class LineOutageDataSet:
    status: int
    rows_reported: int
    start_time: dt.datetime
    end_time: dt.datetime
    duration_ms: int
    outages: List[LineOutageRecord]

    @property
    def actual_rows(self) -> int:
        return len(self.outages)


def _decode_gzip_base64(payload: str) -> str:
    compressed = base64.b64decode(payload)
    with gzip.GzipFile(fileobj=io.BytesIO(compressed)) as gz:
        return gz.read().decode("utf-8")


def _epoch_ms_to_datetime(epoch_ms: int) -> dt.datetime:
    return dt.datetime.fromtimestamp(epoch_ms / 1000, tz=dt.timezone.utc)


def parse_line_outages_file(path: Path) -> LineOutageDataSet:
    with path.open("r", encoding="utf-8") as handle:
        wrapper = json.load(handle)

    if "text" not in wrapper:
        raise ValueError(f"File {path} did not contain the expected 'text' key.")

    decoded = _decode_gzip_base64(wrapper["text"])
    payload = json.loads(decoded)
    outages = [LineOutageRecord.from_raw(entry) for entry in payload["results"]]
    return LineOutageDataSet(
        status=int(payload["status"]),
        rows_reported=int(payload["rows"]),
        start_time=_epoch_ms_to_datetime(int(payload["startDate"])),
        end_time=_epoch_ms_to_datetime(int(payload["endDate"])),
        duration_ms=int(payload["duration"]),
        outages=outages,
    )


def _format_record(record: LineOutageRecord) -> str:
    label = record.facility or "Unknown facility"
    window = f"{record.start_date} -> {record.end_date or 'ongoing'}"
    return f"{record.ticket_id}: {label} ({record.kv or '?'} kV) {record.issue or 'N/A'} [{window}] {record.status or 'Unknown'}"


def _iter_preview(records: Iterable[LineOutageRecord], limit: int) -> List[str]:
    preview: List[str] = []
    for idx, record in enumerate(records):
        if idx >= limit:
            break
        preview.append(_format_record(record))
    return preview


def main() -> None:
    parser = argparse.ArgumentParser(description="Parse the PJM line outage data file.")
    parser.add_argument(
        "path",
        nargs="?",
        type=Path,
        default="line_outages.txt",
        help="Path to the encoded outage data file (default: line_outages.txt)",
    )
    parser.add_argument(
        "--preview",
        type=int,
        default=5,
        help="Number of outage records to show; 0 disables preview.",
    )
    parser.add_argument(
        "--json",
        action="store_true",
        help="Emit JSON for the preview records instead of text.",
    )

    args = parser.parse_args()
    dataset = parse_line_outages_file(args.path)

    if args.json:
        serialisable = [
            dataclasses.asdict(record) for record in dataset.outages[: args.preview or len(dataset.outages)]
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
    if dataset.outages and args.preview != 0:
        for line in _iter_preview(dataset.outages, args.preview):
            print(f"- {line}")
    else:
        print("No outage records available.")


if __name__ == "__main__":
    main()
