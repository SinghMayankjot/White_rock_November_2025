"""Utilities to call the Mimir endpoints used in ``call_mimir.ipynb`` and
assemble tidy pandas DataFrames for five-minute, hourly, and day-ahead data.

Each helper below calls the same controller methods that appear in the notebook,
normalizes the response payloads, drops the bad ``-07:00`` suffix that sometimes
appears on ``opr_date``, and adds an ``iso`` column before joining on the
requested keys.
"""

from __future__ import annotations

import logging
import re
from dataclasses import dataclass
from typing import Any, Dict, Iterable, List, Sequence

import pandas as pd

from mimir_client import MimirClient, PathValue

logger = logging.getLogger(__name__)


@dataclass(frozen=True)
class EndpointCall:
    iso: str
    method: str
    kwargs: Dict[str, Any]
    date_keys: Sequence[str] = ()


FIVE_MINUTE_CALLS: Sequence[EndpointCall] = [
    EndpointCall("MISO", "lmp_get_miso_five_minute_lmp", {"hub": "INDIANA.HUB"}, ("oprdate",)),
    EndpointCall("PJM", "lmp_get_pjm_five_minute_lmp", {"hub": "51288"}, ("oprdate",)),
    EndpointCall("NYISO", "lmp_get_nyiso_five_minute_lmp", {"ptid": "61847"}, ("oprdate",)),
    EndpointCall("ISONE", "lmp_get_isone_five_minute_lmp", {"locationid": "4000"}, ("oprdate",)),
    EndpointCall("ERCOT", "lmp_get_ercot_five_minute_lmp", {"hub": "HB_NORTH"}, ("oprdate",)),
    EndpointCall("AESO", "lmp_get_aeso_five_minute_lmp", {"hub": "aeso"}, ("oprdate",)),
]

HOURLY_CALLS: Sequence[EndpointCall] = [
    EndpointCall("MISO", "lmp_get_miso_hourly_lmp", {"hub": "INDIANA.HUB"}, ("oprdate",)),
    EndpointCall("PJM", "lmp_get_pjm_hourly_lmp", {"hub": "51288"}, ("oprdate",)),
    EndpointCall("IESO", "lmp_get_ieso_hourly_lmp", {"hub": "Ontario"}, ("oprdate",)),
    EndpointCall("NYISO", "lmp_get_nyiso_hourly_lmp", {"ptid": "61847"}, ("oprdate",)),
    EndpointCall("ISONE", "lmp_get_isone_hourly_lmp", {"locationid": "4000"}, ("oprdate",)),
    EndpointCall("ERCOT", "lmp_get_ercot_hourly_lmp", {"hub": "HB_NORTH"}, ("oprdate",)),
    EndpointCall("AESO", "lmp_get_aeso_hourly_lmp", {"hub": "aeso"}, ("oprdate",)),
]

DAY_AHEAD_CALLS: Sequence[EndpointCall] = [
    EndpointCall("MISO", "price_get_miso_day_ahead_price", {"hub": "INDIANA.HUB"}, ("oprdate",)),
    EndpointCall("PJM", "price_get_pjm_day_ahead_price", {"hub": "WESTERN HUB"}, ("oprdate",)),
    EndpointCall("IESO", "price_get_ieso_day_ahead_price", {"hub": "Ontario"}, ("oprdate",)),
    EndpointCall("ISONE", "price_get_isone_day_ahead_price", {"hub": ".H.INTERNAL_HUB"}, ("oprdate",)),
    EndpointCall("ERCOT", "price_get_ercot_day_ahead_price", {"hub": "HB_NORTH"}, ("oprdate",)),
    EndpointCall("AESO", "price_get_aeso_day_ahead_price", {"hub": "aeso"}, ("oprdate",)),
]

_FIVE_MINUTE_KEYS = ["interval", "opr_date", "opr_hour"]
_HOURLY_KEYS = ["opr_date", "opr_hour"]
_DAY_AHEAD_KEYS = ["opr_date", "opr_hour"]

_TZ_SUFFIX_RE = re.compile(r"([+-]\d{2}:?\d{2})$")


def build_five_minute_dataframe(client: MimirClient, oprdate: PathValue) -> pd.DataFrame:
    """Return five-minute prices for every ISO on the requested operating date."""

    return _build_dataframe(client, FIVE_MINUTE_CALLS, join_columns=_FIVE_MINUTE_KEYS, target_date=oprdate)


def build_hourly_dataframe(client: MimirClient, oprdate: PathValue) -> pd.DataFrame:
    """Return hourly prices for every ISO on the requested operating date."""

    return _build_dataframe(client, HOURLY_CALLS, join_columns=_HOURLY_KEYS, target_date=oprdate)


def build_day_ahead_dataframe(client: MimirClient, oprdate: PathValue) -> pd.DataFrame:
    """Return day-ahead prices for every ISO on the requested operating date."""

    return _build_dataframe(client, DAY_AHEAD_CALLS, join_columns=_DAY_AHEAD_KEYS, target_date=oprdate)


def _build_dataframe(
    client: MimirClient,
    calls: Sequence[EndpointCall],
    *,
    join_columns: Sequence[str],
    target_date: PathValue,
) -> pd.DataFrame:
    frames: List[pd.DataFrame] = []
    for call in calls:
        try:
            response = _invoke(client, call, target_date)
        except Exception as exc:  # pragma: no cover - defensive logging
            logger.warning("Failed to call %s (%s): %s", call.method, call.iso, exc)
            continue
        records = _unwrap_response(response)
        df = _records_to_frame(records)
        if df.empty:
            logger.info("No rows returned for %s (%s)", call.method, call.iso)
            continue
        df = _normalize_columns(df)
        df = _standardize_opr_date_column(df)
        df = _ensure_join_columns(df, join_columns)
        df = _clean_opr_date(df)
        df["iso"] = call.iso
        frames.append(df)

    if not frames:
        return pd.DataFrame(columns=[*join_columns, "iso"])

    ordered_cols: List[str] = []
    for frame in frames:
        for col in frame.columns:
            if col not in ordered_cols:
                ordered_cols.append(col)
    joined = pd.concat(frames, ignore_index=True, sort=False)[ordered_cols]
    joined = (
        joined.groupby(list(join_columns) + ["iso"], as_index=False)
        .first()
        .sort_values(list(join_columns) + ["iso"])
        .reset_index(drop=True)
    )
    return joined


def _invoke(client: MimirClient, call: EndpointCall, target_date: PathValue) -> Any:
    handler = getattr(client, call.method)
    kwargs = dict(call.kwargs)
    for key in call.date_keys:
        kwargs[key] = target_date
    return handler(**kwargs)


def _unwrap_response(response: Any) -> Iterable[Dict[str, Any]]:
    if isinstance(response, list):
        return response
    if isinstance(response, dict):
        for key in ("payload", "data", "results", "items"):
            value = response.get(key)
            if isinstance(value, list):
                return value
        return [response]
    return [response]


def _records_to_frame(records: Iterable[Dict[str, Any]]) -> pd.DataFrame:
    try:
        frame = pd.DataFrame(records)
    except ValueError:
        frame = pd.DataFrame()
    return frame


def _normalize_columns(df: pd.DataFrame) -> pd.DataFrame:
    def snake_case(name: str) -> str:
        name = re.sub(r"(.)([A-Z][a-z]+)", r"\1_\2", name)
        name = re.sub(r"([a-z0-9])([A-Z])", r"\1_\2", name)
        return re.sub(r"__+", "_", name).strip("_").lower()

    renamed = df.rename(columns=lambda col: snake_case(str(col)))
    return renamed


def _ensure_join_columns(df: pd.DataFrame, join_columns: Sequence[str]) -> pd.DataFrame:
    for column in join_columns:
        if column not in df.columns:
            df[column] = pd.NA
    # Keep join columns first for readability.
    other_cols = [col for col in df.columns if col not in join_columns]
    ordered = df[join_columns + other_cols]
    return ordered


def _clean_opr_date(df: pd.DataFrame) -> pd.DataFrame:
    if "opr_date" in df.columns:
        df["opr_date"] = (
            df["opr_date"]
            .astype(str)
            .str.replace(_TZ_SUFFIX_RE, "", regex=True)
            .str.replace("T", " ", regex=False)
            .str.strip()
        )
    return df


def _standardize_opr_date_column(df: pd.DataFrame) -> pd.DataFrame:
    if "opr_date" in df.columns:
        return df
    if "oprdate" in df.columns:
        df = df.rename(columns={"oprdate": "opr_date"})
    return df


if __name__ == "__main__":  # pragma: no cover - convenience entry point
    import argparse

    logging.basicConfig(level=logging.INFO, format="%(levelname)s %(message)s")
    parser = argparse.ArgumentParser(description="Fetch ISO prices for a specific operating date.")
    parser.add_argument("--base-url", default="http://panda.gbefund.org:8080/Mimir/rest/", help="Mimir REST base URL.")
    parser.add_argument(
        "--date",
        required=True,
        help="Operating date (accepts MMddyyyy, ddMMyyyy, yyyy-MM-dd, or a datetime string).",
    )
    parser.add_argument("--api-key", help="Optional bearer token.")
    args = parser.parse_args()

    client = MimirClient(base_url=args.base_url, api_key=args.api_key)
    five_minute_df = build_five_minute_dataframe(client, args.date)
    hourly_df = build_hourly_dataframe(client, args.date)
    day_ahead_df = build_day_ahead_dataframe(client, args.date)

    print("Five-minute rows:", len(five_minute_df))
    print("Hourly rows:", len(hourly_df))
    print("Day-ahead rows:", len(day_ahead_df))
