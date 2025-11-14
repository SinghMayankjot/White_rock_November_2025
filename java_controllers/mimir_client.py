from __future__ import annotations
"""Auto-generated Mimir client."""

"""
This file was generated from the Java controllers on 2025-11-13T17:17:38+00:00.
Date parameters are encoded as MMddyyyy and datetimes as MMddyyyyHHmm.
"""



import datetime as _dt
from typing import Any, Mapping, Optional, Union

import requests

PathValue = Union[str, int, float, _dt.date, _dt.datetime]
QueryParams = Optional[Mapping[str, Any]]

_DATE_INPUT_FORMATS = ("%m%d%Y", "%d%m%Y", "%Y-%m-%d")
_DATETIME_INPUT_FORMATS = (
    "%m%d%Y%H%M",
    "%d%m%Y%H%M",
    "%Y-%m-%d %H:%M",
    "%Y-%m-%dT%H:%M",
    "%Y-%m-%dT%H:%M:%S",
)


class MimirClient:
    """Thin wrapper over the Mimir HTTP endpoints."""

    def __init__(self, base_url: str, *, api_key: Optional[str] = None,
                 session: Optional["requests.Session"] = None,
                 timeout: float = 30.0) -> None:
        self.base_url = base_url.rstrip('/')
        self.api_key = api_key
        self.session = session or requests.Session()
        self.timeout = timeout

    def _serialize_path_value(self, name: str, value: PathValue) -> str:
        if value is None:
            raise ValueError(f"Path parameter '{name}' cannot be None")
        if isinstance(value, str):
            normalized = value.strip()
            if not normalized:
                raise ValueError(f"Path parameter '{name}' cannot be blank")
            dt_value = self._try_parse_datetime_str(normalized)
            if dt_value:
                return dt_value.strftime('%m%d%Y%H%M')
            date_value = self._try_parse_date_str(normalized)
            if date_value:
                return date_value.strftime('%m%d%Y')
            return normalized
        if isinstance(value, _dt.datetime):
            return value.strftime('%m%d%Y%H%M')
        if isinstance(value, _dt.date):
            return value.strftime('%m%d%Y')
        return str(value)

    def _request(self, method: str, path: str, *, params: QueryParams = None,
                 headers: Optional[Mapping[str, str]] = None,
                 parse_json: bool = True, **kwargs: Any) -> Any:
        url = f"{self.base_url}{path}"
        request_headers = {'Accept': 'application/json'}
        if headers:
            request_headers.update(headers)
        if self.api_key and not any(k.lower() == "authorization" for k in request_headers):
            request_headers['Authorization'] = f'Bearer {self.api_key}'
        response = self.session.request(
            method, url, params=params, timeout=self.timeout,
            headers=request_headers, **kwargs
        )
        response.raise_for_status()
        if parse_json:
            return response.json()
        return response.content

    @staticmethod
    def _try_parse_date_str(value: str) -> Optional[_dt.date]:
        for fmt in _DATE_INPUT_FORMATS:
            try:
                return _dt.datetime.strptime(value, fmt).date()
            except ValueError:
                continue
        try:
            return _dt.date.fromisoformat(value)
        except ValueError:
            return None

    @staticmethod
    def _try_parse_datetime_str(value: str) -> Optional[_dt.datetime]:
        for fmt in _DATETIME_INPUT_FORMATS:
            try:
                return _dt.datetime.strptime(value, fmt)
            except ValueError:
                continue
        cleaned = value.rstrip('Z')
        try:
            parsed = _dt.datetime.fromisoformat(cleaned)
        except ValueError:
            return None
        if parsed.tzinfo:
            return parsed.astimezone(_dt.timezone.utc).replace(tzinfo=None)
        return parsed

    # AceController
    def ace_get_ace_for_opr_date(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /ace/pjm/forOprDate/{oprdate} (AceController.getAceForOprDate)"""
        path = f"/ace/pjm/forOprDate/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ace_get_ace(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /ace/pjm (AceController.getAce)"""
        path = "/ace/pjm"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ace_get_daily_average(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /ace/pjm/daily-average (AceController.getDailyAverage)"""
        path = "/ace/pjm/daily-average"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ace_get_last_hour_average(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /ace/pjm/last-hour-average (AceController.getLastHourAverage)"""
        path = "/ace/pjm/last-hour-average"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ace_get_miso_ace(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /ace/miso/current/today (AceController.getMisoAce)"""
        path = "/ace/miso/current/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ace_get_miso_daily_average(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /ace/miso/current/daily-average (AceController.getMisoDailyAverage)"""
        path = "/ace/miso/current/daily-average"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ace_get_miso_last_hour_average(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /ace/miso/current/last-hour-average (AceController.getMisoLastHourAverage)"""
        path = "/ace/miso/current/last-hour-average"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ace_get_spp_ace(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /ace/spp/current/today (AceController.getSppAce)"""
        path = "/ace/spp/current/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ace_get_spp_daily_average(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /ace/spp/current/daily-average (AceController.getSppDailyAverage)"""
        path = "/ace/spp/current/daily-average"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ace_get_spp_last_hour_average(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /ace/spp/current/last-hour-average (AceController.getSppLastHourAverage)"""
        path = "/ace/spp/current/last-hour-average"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ace_get_ercot_frequency(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /frequency/ercot/current/today (AceController.getErcotFrequency)"""
        path = "/frequency/ercot/current/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ace_get_ercot_frequency_daily_average(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /frequency/ercot/current/daily-average (AceController.getErcotFrequencyDailyAverage)"""
        path = "/frequency/ercot/current/daily-average"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ace_get_ercot_frequency_last_hour_average(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /frequency/ercot/current/last-hour-average (AceController.getErcotFrequencyLastHourAverage)"""
        path = "/frequency/ercot/current/last-hour-average"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # AesoController
    def aeso_get_system_marginal_price(self, rowcount: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/rt/aeso/systemMarginalPrice/{rowcount}/csv (AesoController.getSystemMarginalPrice)"""
        path = f"/price/rt/aeso/systemMarginalPrice/{self._serialize_path_value('rowcount', rowcount)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def aeso_get_supply(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/current/aeso/ActualForecast/csv (AesoController.getSupply)"""
        path = "/price/current/aeso/ActualForecast/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def aeso_get_actual_forecast_between_dates(self, oprstart: PathValue, oprend: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/current/aeso/ActualForecastBetween/{oprstart}/{oprend}/csv (AesoController.getActualForecastBetweenDates)"""
        path = f"/price/current/aeso/ActualForecastBetween/{self._serialize_path_value('oprstart', oprstart)}/{self._serialize_path_value('oprend', oprend)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def aeso_get_current_supply_demand(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/aeso/current/supply/csv (AesoController.getCurrentSupplyDemand)"""
        path = "/generation/aeso/current/supply/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def aeso_get_current_supply_summary_report(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/aeso/current/supplySummaryReport/csv (AesoController.getCurrentSupplySummaryReport)"""
        path = "/generation/aeso/current/supplySummaryReport/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def aeso_get_current_summary_report(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/aeso/current/SummaryReport/csv (AesoController.getCurrentSummaryReport)"""
        path = "/generation/aeso/current/SummaryReport/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def aeso_get_generation_supply_demand_summary_report(self, oprstart: PathValue, oprend: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/aeso/summarySupplyDemandReportBetween/{oprstart}/{oprend}/csv (AesoController.getGenerationSupplyDemandSummaryReport)"""
        path = f"/generation/aeso/summarySupplyDemandReportBetween/{self._serialize_path_value('oprstart', oprstart)}/{self._serialize_path_value('oprend', oprend)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def aeso_get_seven_day_capability_report(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/aeso/sevenDayCapabilityReport/csv (AesoController.getSevenDayCapabilityReport)"""
        path = "/generation/aeso/sevenDayCapabilityReport/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def aeso_get_multi_day_historical_capability_report(self, numberOfDays: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/aeso/multiDayCapabilityReport/{numberOfDays}/csv (AesoController.getMultiDayHistoricalCapabilityReport)"""
        path = f"/generation/aeso/multiDayCapabilityReport/{self._serialize_path_value('numberOfDays', numberOfDays)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def aeso_get_current_interchange(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /tieflows/aeso/current/InterchangeReport/csv (AesoController.getCurrentInterchange)"""
        path = "/tieflows/aeso/current/InterchangeReport/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def aeso_get_hourly_interchange_between_dates(self, oprstart: PathValue, oprend: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /tieflows/aeso/hourlyInterchangeBetween/{oprstart}/{oprend}/csv (AesoController.getHourlyInterchangeBetweenDates)"""
        path = f"/tieflows/aeso/hourlyInterchangeBetween/{self._serialize_path_value('oprstart', oprstart)}/{self._serialize_path_value('oprend', oprend)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def aeso_get_load_forecast(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/aeso/forecast/{oprdate} (AesoController.getLoadForecast)"""
        path = f"/load/aeso/forecast/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def aeso_get_actual_load(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/aeso/actual/{oprdate} (AesoController.getActualLoad)"""
        path = f"/load/aeso/actual/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def aeso_get_daily_outages(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/outages/aeso/daily (AesoController.getDailyOutages)"""
        path = "/generation/outages/aeso/daily"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def aeso_get_monthly_outages(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/outages/aeso/monthly (AesoController.getMonthlyOutages)"""
        path = "/generation/outages/aeso/monthly"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def aeso_get_seven_day_availability(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/availability/aeso/seven-day (AesoController.getSevenDayAvailability)"""
        path = "/generation/availability/aeso/seven-day"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def aeso_get_monthly_outage_changes_report(self, fromtimestamp: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/outages/aeso/monthly-changes/{fromtimestamp} (AesoController.getMonthlyOutageChangesReport)"""
        path = f"/generation/outages/aeso/monthly-changes/{self._serialize_path_value('fromtimestamp', fromtimestamp)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def aeso_get_daily_outage_changes_report(self, fromtimestamp: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/outages/aeso/daily-changes/{fromtimestamp} (AesoController.getDailyOutageChangesReport)"""
        path = f"/generation/outages/aeso/daily-changes/{self._serialize_path_value('fromtimestamp', fromtimestamp)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # AncillaryController
    def ancillary_get_pjm_most_recent_interval_list(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /ancillary/pjm/iso/current/interval (AncillaryController.getPjmMostRecentIntervalList)"""
        path = "/ancillary/pjm/iso/current/interval"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ancillary_get_todays_reserv_quantities_list(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /ancillary/pjm/iso/todays/reservequantity (AncillaryController.getTodaysReservQuantitiesList)"""
        path = "/ancillary/pjm/iso/todays/reservequantity"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ancillary_get_reserv_quantities_for_opr_date(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /ancillary/pjm/iso/oprDate/{oprdate} (AncillaryController.getReservQuantitiesForOprDate)"""
        path = f"/ancillary/pjm/iso/oprDate/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ancillary_get_miso_most_recent_interval_list(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /ancillary/miso/iso/current/interval (AncillaryController.getMisoMostRecentIntervalList)"""
        path = "/ancillary/miso/iso/current/interval"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ancillary_get_todays_miso_ancillary_mcp_list(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /ancillary/miso/iso/todays/intervals (AncillaryController.getTodaysMisoAncillaryMCPList)"""
        path = "/ancillary/miso/iso/todays/intervals"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ancillary_get_miso_ancillary_for_opr_date(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /ancillary/miso/iso/oprDate/{oprdate} (AncillaryController.getMisoAncillaryForOprDate)"""
        path = f"/ancillary/miso/iso/oprDate/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ancillary_get_miso_ancillary_for_opr_timestamp(self, oprdate: PathValue, oprhour: PathValue, oprminute: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /ancillary/miso/iso/oprTimestamp/{oprdate}/{oprhour}/{oprminute} (AncillaryController.getMisoAncillaryForOprTimestamp)"""
        path = f"/ancillary/miso/iso/oprTimestamp/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('oprhour', oprhour)}/{self._serialize_path_value('oprminute', oprminute)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # BalanceController
    def balance_get_pjm_dispatch_z_one(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /balance/pjm/get-zones (BalanceController.getPJMDispatchZOne)"""
        path = "/balance/pjm/get-zones"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def balance_get_miso_zones(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /balance/miso/get-zones (BalanceController.getMisoZones)"""
        path = "/balance/miso/get-zones"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def balance_get_daily_model(self, zone: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /balance/pjm/get-daily-model/{zone} (BalanceController.getDailyModel)"""
        path = f"/balance/pjm/get-daily-model/{self._serialize_path_value('zone', zone)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def balance_get_dart_losses_model(self, zone: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /balance/pjm/get-dart-losses-model/{zone}/{oprdate} (BalanceController.getDartLossesModel)"""
        path = f"/balance/pjm/get-dart-losses-model/{self._serialize_path_value('zone', zone)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def balance_get_miso_dart_losses_model(self, zone: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /balance/miso/get-dart-losses-model/{zone}/{oprdate} (BalanceController.getMisoDartLossesModel)"""
        path = f"/balance/miso/get-dart-losses-model/{self._serialize_path_value('zone', zone)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def balance_get_balance_zone_models(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /balance/pjm/get-zone-models (BalanceController.getBalanceZoneModels)"""
        path = "/balance/pjm/get-zone-models"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def balance_get_balance_dart_losses_zone_models(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /balance/pjm/get-all-dart-losses (BalanceController.getBalanceDartLossesZoneModels)"""
        path = "/balance/pjm/get-all-dart-losses"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def balance_get_miso_balance_dart_losses_zone_models(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /balance/miso/get-all-dart-losses (BalanceController.getMISOBalanceDartLossesZoneModels)"""
        path = "/balance/miso/get-all-dart-losses"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # ConstraintsController
    def constraints_get_all_pjm_messages_for_interval(self, oprdate: PathValue, oprhour: PathValue, oprminute: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /constraints/pjm/iso/interval/{oprdate}/{oprhour}/{oprminute} (ConstraintsController.getAllPjmMessagesForInterval)"""
        path = f"/constraints/pjm/iso/interval/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('oprhour', oprhour)}/{self._serialize_path_value('oprminute', oprminute)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def constraints_get_latest_pjm_messages(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /constraints/pjm/iso/current (ConstraintsController.getLatestPjmMessages)"""
        path = "/constraints/pjm/iso/current"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def constraints_get_pjm_messages_for_last_hour(self, oprdate: PathValue, oprhour: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /constraints/pjm/iso/forhour/{oprdate}/{oprhour} (ConstraintsController.getPjmMessagesForLastHour)"""
        path = f"/constraints/pjm/iso/forhour/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('oprhour', oprhour)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def constraints_get_da_pjm_constraints_for_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /constraints/pjm/da/today (ConstraintsController.getDAPjmConstraintsForToday)"""
        path = "/constraints/pjm/da/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def constraints_get_da_pjm_constraints_for_date(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /constraints/pjm/da/{oprdate} (ConstraintsController.getDAPjmConstraintsForDate)"""
        path = f"/constraints/pjm/da/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def constraints_get_da_pjm_constraints_for_d_interval(self, fromdateHour: PathValue, todateHour: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /constraints/pjm/da/interval/{fromdateHour}/{todateHour} (ConstraintsController.getDAPjmConstraintsForDInterval)"""
        path = f"/constraints/pjm/da/interval/{self._serialize_path_value('fromdateHour', fromdateHour)}/{self._serialize_path_value('todateHour', todateHour)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def constraints_get_all_miso_messages_for_interval(self, oprdate: PathValue, oprhour: PathValue, oprminute: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /constraints/miso/iso/interval/{oprdate}/{oprhour}/{oprminute} (ConstraintsController.getAllMisoMessagesForInterval)"""
        path = f"/constraints/miso/iso/interval/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('oprhour', oprhour)}/{self._serialize_path_value('oprminute', oprminute)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def constraints_get_all_current_miso_constraints(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /constraints/miso/iso/current (ConstraintsController.getAllCurrentMisoConstraints)"""
        path = "/constraints/miso/iso/current"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def constraints_get_all_current_miso_north_south_constraints(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /constraints/miso/iso/northsouth/current (ConstraintsController.getAllCurrentMisoNorthSouthConstraints)"""
        path = "/constraints/miso/iso/northsouth/current"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def constraints_get_constraint_for_interval(self, oprdate: PathValue, oprhour: PathValue, oprminute: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /constraints/miso/iso/northsouth/interval/{oprdate}/{oprhour}/{oprminute} (ConstraintsController.getConstraintForInterval)"""
        path = f"/constraints/miso/iso/northsouth/interval/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('oprhour', oprhour)}/{self._serialize_path_value('oprminute', oprminute)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def constraints_get_all_current_miso_rsg(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /constraints/miso/iso/rsg/current (ConstraintsController.getAllCurrentMisoRsg)"""
        path = "/constraints/miso/iso/rsg/current"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def constraints_get_rsg_for_interval(self, oprdate: PathValue, oprhour: PathValue, oprminute: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /constraints/miso/iso/rsg/interval/{oprdate}/{oprhour}/{oprminute} (ConstraintsController.getRsgForInterval)"""
        path = f"/constraints/miso/iso/rsg/interval/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('oprhour', oprhour)}/{self._serialize_path_value('oprminute', oprminute)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def constraints_get_rsg_for_day(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /constraints/miso/iso/rsg/forday/{oprdate} (ConstraintsController.getRsgForDay)"""
        path = f"/constraints/miso/iso/rsg/forday/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # EIAController
    def eia_get_eia_actual_load(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /eia/load/hourly/{oprdate} (EIAController.getEIAActualLoad)"""
        path = f"/eia/load/hourly/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def eia_get_eia_load_forecast(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /eia/load/forecast/hourly/{oprdate} (EIAController.getEIALoadForecast)"""
        path = f"/eia/load/forecast/hourly/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def eia_get_eia_net_generation(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /eia/generation/hourly/{oprdate} (EIAController.getEIANetGeneration)"""
        path = f"/eia/generation/hourly/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def eia_get_eia_total_intercharge(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /eia/total-intercharge/hourly/{oprdate} (EIAController.getEIATotalIntercharge)"""
        path = f"/eia/total-intercharge/hourly/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # ErcotController
    def ercot_get_ercot_five_minute_load(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/ercot/fiveMinuteActuals/{oprdate} (ErcotController.getErcotFiveMinuteLoad)"""
        path = f"/load/ercot/fiveMinuteActuals/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ercot_get_ercot_actual_load(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/ercot/actual/{oprdate} (ErcotController.getErcotActualLoad)"""
        path = f"/load/ercot/actual/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ercot_get_ercot_tesla_wx_load_forecast(self, wx: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/ercot/tesla/{wx}/{oprdate} (ErcotController.getErcotTeslaWxLoadForecast)"""
        path = f"/load/ercot/tesla/{self._serialize_path_value('wx', wx)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ercot_get_ercot_tesla_original_wx_load_forecast(self, wx: PathValue, forecastdate: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/ercot/tesla/original/{wx}/{forecastdate}/{oprdate} (ErcotController.getErcotTeslaOriginalWxLoadForecast)"""
        path = f"/load/ercot/tesla/original/{self._serialize_path_value('wx', wx)}/{self._serialize_path_value('forecastdate', forecastdate)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ercot_get_ercot5_min_load_forecast(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/ercot/forecast/5min/{oprdate} (ErcotController.getErcot5MinLoadForecast)"""
        path = f"/load/ercot/forecast/5min/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ercot_get_ercot_load_forecast(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/ercot/forecast/{oprdate} (ErcotController.getErcotLoadForecast)"""
        path = f"/load/ercot/forecast/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ercot_get_ercot_da_load_forecast(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/ercot/original/forecast/{oprdate} (ErcotController.getErcotDaLoadForecast)"""
        path = f"/load/ercot/original/forecast/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ercot_get_ercot_meteological(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/ercot/forecast/meteologica/{oprdate} (ErcotController.getErcotMeteological)"""
        path = f"/load/ercot/forecast/meteologica/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ercot_get_ercot_meteological_original(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/ercot/forecast/meteologica/original/{oprdate} (ErcotController.getErcotMeteologicalOriginal)"""
        path = f"/load/ercot/forecast/meteologica/original/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # GasNominationController
    def gas_nomination_get_ace_for_opr_date_and_location(self, oprdate: PathValue, location_id: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /gas/nomination/{oprdate}/{location_id} (GasNominationController.getAceForOprDateAndLocation)"""
        path = f"/gas/nomination/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('location_id', location_id)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def gas_nomination_get_ace_for_opr_date(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /gas/nomination/{oprdate} (GasNominationController.getAceForOprDate)"""
        path = f"/gas/nomination/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # GenerationController
    def generation_get_daily_genscape_pjm_generation_snapshot(self, oprdate: PathValue, compdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/daily/genscape/pjm/{oprdate}/{compdate} (GenerationController.getDailyGenscapePJMGenerationSnapshot)"""
        path = f"/generation/daily/genscape/pjm/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('compdate', compdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def generation_get_daily_genscape_miso_generation_snapshot(self, oprdate: PathValue, compdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/daily/genscape/miso/{oprdate}/{compdate} (GenerationController.getDailyGenscapeMisoGenerationSnapshot)"""
        path = f"/generation/daily/genscape/miso/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('compdate', compdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def generation_get_daily_genscape_nyiso_generation_snapshot(self, oprdate: PathValue, compdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/daily/genscape/nyiso/{oprdate}/{compdate} (GenerationController.getDailyGenscapeNyisoGenerationSnapshot)"""
        path = f"/generation/daily/genscape/nyiso/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('compdate', compdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def generation_get_daily_genscapeiso_ne_generation_snapshot(self, oprdate: PathValue, compdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/daily/genscape/isone/{oprdate}/{compdate} (GenerationController.getDailyGenscapeisoNeGenerationSnapshot)"""
        path = f"/generation/daily/genscape/isone/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('compdate', compdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def generation_get_daily_yes_pjm_generation_snapshot(self, oprdate: PathValue, compdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/daily/yes/pjm/{oprdate}/{compdate} (GenerationController.getDailyYesPJMGenerationSnapshot)"""
        path = f"/generation/daily/yes/pjm/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('compdate', compdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def generation_get_daily_yes_transmission_lines_snapshot(self, oprdate: PathValue, compdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/daily/yes/lines/{oprdate}/{compdate} (GenerationController.getDailyYesTransmissionLinesSnapshot)"""
        path = f"/generation/daily/yes/lines/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('compdate', compdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def generation_get_todays_pjm_wind_gen_as_curve(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/daily/genscape/today/rtcurve (GenerationController.getTodaysPjmWindGenAsCurve)"""
        path = "/generation/daily/genscape/today/rtcurve"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def generation_get_todays_pjm_wind_gen_as_curve_2(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/daily/genscape/actualscurve/{oprdate} (GenerationController.getTodaysPjmWindGenAsCurve)"""
        path = f"/generation/daily/genscape/actualscurve/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def generation_get_pjm_wind_forecast_today(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/daily/wsiFarmsForecast/{oprdate} (GenerationController.getPjmWindForecastToday)"""
        path = f"/generation/daily/wsiFarmsForecast/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def generation_get_rt_delta_report_now(self, greaterthan: PathValue, lessthan: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/rt/deltareport/now/{greaterthan}/{lessthan} (GenerationController.getRtDeltaReportNow)"""
        path = f"/generation/rt/deltareport/now/{self._serialize_path_value('greaterthan', greaterthan)}/{self._serialize_path_value('lessthan', lessthan)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def generation_get_day_over_day_report(self, odate: PathValue, cdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/rt/dayodayreport/{odate}/{cdate} (GenerationController.getDayOverDayReport)"""
        path = f"/generation/rt/dayodayreport/{self._serialize_path_value('odate', odate)}/{self._serialize_path_value('cdate', cdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def generation_get_pjm_hourly_fuel_mix_for_day_csv(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/hourly/pjm/fuelmix/{oprdate}/csv (GenerationController.getPJMHourlyFuelMixForDayCSV)"""
        path = f"/generation/hourly/pjm/fuelmix/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def generation_get_pjm_hourly_fuel_mix_for_two_dates(self, oprdate: PathValue, compdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/hourly/pjm/fuelmix/{oprdate}/{compdate}/csv (GenerationController.getPJMHourlyFuelMixForTwoDates)"""
        path = f"/generation/hourly/pjm/fuelmix/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('compdate', compdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def generation_get_pjm_hourly_fuel_mix_for_two_dates_with_deltas_csv(self, oprdate: PathValue, compdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/hourly/pjm/fuelmix/{oprdate}/{compdate}/deltas/csv (GenerationController.getPJMHourlyFuelMixForTwoDatesWithDeltasCSV)"""
        path = f"/generation/hourly/pjm/fuelmix/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('compdate', compdate)}/deltas/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def generation_get_pjm_hourly_fuel_mix_for_two_dates_with_deltas(self, oprdate: PathValue, compdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/hourly/pjm/fuelmix/{oprdate}/{compdate}/deltas (GenerationController.getPJMHourlyFuelMixForTwoDatesWithDeltas)"""
        path = f"/generation/hourly/pjm/fuelmix/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('compdate', compdate)}/deltas"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def generation_get_pjm_hourly_fuel_mix_curve(self, startdate: PathValue, enddate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/hourly/pjm/fuelmix/curve/{startdate}/{enddate} (GenerationController.getPJMHourlyFuelMixCurve)"""
        path = f"/generation/hourly/pjm/fuelmix/curve/{self._serialize_path_value('startdate', startdate)}/{self._serialize_path_value('enddate', enddate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def generation_get_pjm_hourly_fuel_mix_for_day(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/hourly/pjm/fuelmix/{oprdate} (GenerationController.getPJMHourlyFuelMixForDay)"""
        path = f"/generation/hourly/pjm/fuelmix/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def generation_get_generation_meta_data(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/pjm/map/metadata (GenerationController.getGenerationMetaData)"""
        path = "/generation/pjm/map/metadata"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def generation_get_pjm_zone_hourly_generation(self, oprdate: PathValue, zone: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/pjm/hourly/zone/{oprdate}/{zone} (GenerationController.getPjmZoneHourlyGeneration)"""
        path = f"/generation/pjm/hourly/zone/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('zone', zone)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def generation_get_pjm_zone_hourly_generation_sum(self, oprdate: PathValue, zone: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/pjm/hourly/zone/sum/{oprdate}/{zone} (GenerationController.getPjmZoneHourlyGenerationSum)"""
        path = f"/generation/pjm/hourly/zone/sum/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('zone', zone)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def generation_get_pjm_zone_rt_generation(self, oprdate: PathValue, zone: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/pjm/rt/zone/{oprdate}/{zone} (GenerationController.getPjmZoneRTGeneration)"""
        path = f"/generation/pjm/rt/zone/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('zone', zone)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # GenscapeRtController
    def genscape_rt_get_plant_list(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/genscape/plantinfo/all (GenscapeRtController.getPlantList)"""
        path = "/generation/genscape/plantinfo/all"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def genscape_rt_get_plant_xref_list(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/genscape/plantinfo/xref (GenscapeRtController.getPlantXrefList)"""
        path = "/generation/genscape/plantinfo/xref"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def genscape_rt_get_plant_list_for_market(self, market: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/genscape/plantinfo/formarket/{market} (GenscapeRtController.getPlantListForMarket)"""
        path = f"/generation/genscape/plantinfo/formarket/{self._serialize_path_value('market', market)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def genscape_rt_get_unique_message_time_frame_list(self, fromtimestamp: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/genscape/plantrt/all/{fromtimestamp} (GenscapeRtController.getUniqueMessageTimeFrameList)"""
        path = f"/generation/genscape/plantrt/all/{self._serialize_path_value('fromtimestamp', fromtimestamp)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def genscape_rt_get_unique_message_plant_for_time_frame_list(self, fromtimestamp: PathValue, plantid: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/genscape/plantrt/plant/{fromtimestamp}/{plantid} (GenscapeRtController.getUniqueMessagePlantForTimeFrameList)"""
        path = f"/generation/genscape/plantrt/plant/{self._serialize_path_value('fromtimestamp', fromtimestamp)}/{self._serialize_path_value('plantid', plantid)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def genscape_rt_get_plant_updates_by_hour_for_time_frame_list(self, oprdate: PathValue, oprhour: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/genscape/plantrt/hourly/from/{oprdate}/{oprhour} (GenscapeRtController.getPlantUpdatesByHourForTimeFrameList)"""
        path = f"/generation/genscape/plantrt/hourly/from/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('oprhour', oprhour)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def genscape_rt_xx_xget_plant_updates_by_hour_for_time_frame_list(self, oprdate: PathValue, plantid: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/genscape/plantrt/daily/{oprdate}/{plantid} (GenscapeRtController.XXXgetPlantUpdatesByHourForTimeFrameList)"""
        path = f"/generation/genscape/plantrt/daily/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('plantid', plantid)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def genscape_rt_get_last_forecast_for_opr_date(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/genscape/plantrt/lasthourlyobservation (GenscapeRtController.getLastForecastForOprDate)"""
        path = "/generation/genscape/plantrt/lasthourlyobservation"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def genscape_rt_get_last_transmission_intervals_from_timestamp(self, hoursback: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /transmission/genscape/fromhoursback/{hoursback} (GenscapeRtController.getLastTransmissionIntervalsFromTimestamp)"""
        path = f"/transmission/genscape/fromhoursback/{self._serialize_path_value('hoursback', hoursback)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def genscape_rt_get_last_hourly_observation_run_timestamp(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /transmission/genscape/lasthourlyobservation/timestamp (GenscapeRtController.getLastHourlyObservationRunTimestamp)"""
        path = "/transmission/genscape/lasthourlyobservation/timestamp"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def genscape_rt_get_last_one_hundred_frequency_events(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /genscape/frequencyevent/lastonehundred (GenscapeRtController.getLastOneHundredFrequencyEvents)"""
        path = "/genscape/frequencyevent/lastonehundred"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # IesoController
    def ieso_get_ieso_actual(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/ieso/actual/{oprdate} (IesoController.getIesoActual)"""
        path = f"/load/ieso/actual/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ieso_get_ieso_demand_forecast(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/ieso/demand-forecast/{oprdate} (IesoController.getIesoDemandForecast)"""
        path = f"/load/ieso/demand-forecast/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ieso_get_ieso_market_demand_forecast(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/ieso/market-demand-forecast/{oprdate} (IesoController.getIesoMarketDemandForecast)"""
        path = f"/load/ieso/market-demand-forecast/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ieso_get_ieso_tesla_forecast(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/ieso/tesla/forecast/{oprdate} (IesoController.getIesoTeslaForecast)"""
        path = f"/load/ieso/tesla/forecast/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ieso_get_ieso_meteologica_forecast(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/ieso/meteologica/forecast/{oprdate} (IesoController.getIesoMeteologicaForecast)"""
        path = f"/load/ieso/meteologica/forecast/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # InstantaneousLoadController
    def instantaneous_load_get_pjm_five_minute_load(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/5min/pjm/{oprdate} (InstantaneousLoadController.getPjmFiveMinuteLoad)"""
        path = f"/load/5min/pjm/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def instantaneous_load_get_miso_five_minute_load(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/5min/miso/{oprdate} (InstantaneousLoadController.getMisoFiveMinuteLoad)"""
        path = f"/load/5min/miso/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def instantaneous_load_get_miso_five_minute_rt_gen(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/5min/miso/rtgen/{oprdate} (InstantaneousLoadController.getMisoFiveMinuteRTGen)"""
        path = f"/load/5min/miso/rtgen/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def instantaneous_load_get_miso_five_minute_rt_gen_with_capacity(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/5min/miso/rtgen-cap/{oprdate} (InstantaneousLoadController.getMisoFiveMinuteRTGenWithCapacity)"""
        path = f"/load/5min/miso/rtgen-cap/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def instantaneous_load_get_nyiso_five_minute_load(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/5min/nyiso/{oprdate} (InstantaneousLoadController.getNyisoFiveMinuteLoad)"""
        path = f"/load/5min/nyiso/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def instantaneous_load_get_nyiso_five_minute_minutes_imports_load(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/5min/nyiso/minus-imports/{oprdate} (InstantaneousLoadController.getNyisoFiveMinuteMinutesImportsLoad)"""
        path = f"/load/5min/nyiso/minus-imports/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def instantaneous_load_get_nyiso_five_minute_minutes_imports_load_csv(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/5min/nyiso/test/{oprdate} (InstantaneousLoadController.getNyisoFiveMinuteMinutesImportsLoadCSV)"""
        path = f"/load/5min/nyiso/test/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def instantaneous_load_get_pjm_hourly_real_time_load(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/hourly/pjm/{oprdate}/csv (InstantaneousLoadController.getPJMHourlyRealTimeLoad)"""
        path = f"/load/hourly/pjm/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def instantaneous_load_get_pjm_twenty_five_minute_load_sample(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/hourly/pjm/sample/25/{oprdate}/csv (InstantaneousLoadController.getPJMTwentyFiveMinuteLoadSample)"""
        path = f"/load/hourly/pjm/sample/25/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def instantaneous_load_get_pjm_fifty_five_minute_load_sample(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/hourly/pjm/sample/55/{oprdate}/csv (InstantaneousLoadController.getPJMFiftyFiveMinuteLoadSample)"""
        path = f"/load/hourly/pjm/sample/55/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def instantaneous_load_get_pjm_hourly_real_time_load_for_regions(self, oprdate: PathValue, region: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/hourly/pjm/{oprdate}/{region}/csv (InstantaneousLoadController.getPJMHourlyRealTimeLoadForRegions)"""
        path = f"/load/hourly/pjm/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('region', region)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # IsoMessagesController
    def iso_messages_get_all_pjm_emergency_messages_for_range(self, startdate: PathValue, enddate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /isomessages/pjm/emergency/range/{startdate}/{enddate} (IsoMessagesController.getAllPjmEmergencyMessagesForRange)"""
        path = f"/isomessages/pjm/emergency/range/{self._serialize_path_value('startdate', startdate)}/{self._serialize_path_value('enddate', enddate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def iso_messages_get_all_pjm_curren_emergency_messages(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /isomessages/pjm/emergency/current/all (IsoMessagesController.getAllPjmCurrenEmergencyMessages)"""
        path = "/isomessages/pjm/emergency/current/all"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def iso_messages_get_all_pjm_curren_emergency_messages_active_only(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /isomessages/pjm/emergency/current/activeonly (IsoMessagesController.getAllPjmCurrenEmergencyMessagesActiveOnly)"""
        path = "/isomessages/pjm/emergency/current/activeonly"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def iso_messages_get_latest_miso_operation_notifcations(self, messagecountlimit: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /isomessages/miso/operations/notifications/current/{messagecountlimit} (IsoMessagesController.getLatestMisoOperationNotifcations)"""
        path = f"/isomessages/miso/operations/notifications/current/{self._serialize_path_value('messagecountlimit', messagecountlimit)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def iso_messages_get_all_miso_message_starting_from(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /isomessages/miso/operations/notifications/from/{oprdate} (IsoMessagesController.getAllMisoMessageStartingFrom)"""
        path = f"/isomessages/miso/operations/notifications/from/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # LMPController
    def lmp_get_bubbly_exante(self, hub: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /lmp/miso/exante/{hub}/{oprdate} (LMPController.getBubblyExante)"""
        path = f"/lmp/miso/exante/{self._serialize_path_value('hub', hub)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def lmp_get_pjm_five_minute_lmp(self, hub: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /lmp/5min/pjm/{hub}/{oprdate} (LMPController.getPJMFiveMinuteLMP)"""
        path = f"/lmp/5min/pjm/{self._serialize_path_value('hub', hub)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def lmp_get_miso_five_minute_lmp(self, hub: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /lmp/5min/miso/{hub}/{oprdate} (LMPController.getMISOFiveMinuteLMP)"""
        path = f"/lmp/5min/miso/{self._serialize_path_value('hub', hub)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def lmp_get_miso_five_minute_lmp_exante(self, hub: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /lmp/5min/miso/exante/{hub}/{oprdate} (LMPController.getMISOFiveMinuteLMPExante)"""
        path = f"/lmp/5min/miso/exante/{self._serialize_path_value('hub', hub)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def lmp_get_nyiso_five_minute_lmp(self, ptid: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /lmp/5min/nyiso/{ptid}/{oprdate} (LMPController.getNYISOFiveMinuteLMP)"""
        path = f"/lmp/5min/nyiso/{self._serialize_path_value('ptid', ptid)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def lmp_get_ieso_five_minute_lmp(self, hub: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /lmp/5min/ieso/{hub}/{oprdate} (LMPController.getIESOFiveMinuteLMP)"""
        path = f"/lmp/5min/ieso/{self._serialize_path_value('hub', hub)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def lmp_get_aeso_five_minute_lmp(self, hub: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /lmp/5min/aeso/{hub}/{oprdate} (LMPController.getAESOFiveMinuteLMP)"""
        path = f"/lmp/5min/aeso/{self._serialize_path_value('hub', hub)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def lmp_get_ercot_five_minute_lmp(self, hub: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /lmp/5min/ercot/{hub}/{oprdate} (LMPController.getErcotFiveMinuteLMP)"""
        path = f"/lmp/5min/ercot/{self._serialize_path_value('hub', hub)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def lmp_get_ercot_latest_five_minute_indicative_lmps(self, hub: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /lmp/5min/ercot/latest/indicative/{hub} (LMPController.getErcotLatestFiveMinuteIndicativeLmps)"""
        path = f"/lmp/5min/ercot/latest/indicative/{self._serialize_path_value('hub', hub)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def lmp_get_isone_five_minute_lmp(self, locationid: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /lmp/5min/isone/{locationid}/{oprdate} (LMPController.getISONEFiveMinuteLMP)"""
        path = f"/lmp/5min/isone/{self._serialize_path_value('locationid', locationid)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def lmp_get_pjm_hourly_lmp(self, hub: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /lmp/rt/pjm/{hub}/{oprdate} (LMPController.getPJMHourlyLMP)"""
        path = f"/lmp/rt/pjm/{self._serialize_path_value('hub', hub)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def lmp_get_miso_hourly_lmp(self, hub: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /lmp/rt/miso/{hub}/{oprdate} (LMPController.getMISOHourlyLMP)"""
        path = f"/lmp/rt/miso/{self._serialize_path_value('hub', hub)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def lmp_get_nyiso_hourly_lmp(self, ptid: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /lmp/rt/nyiso/{ptid}/{oprdate} (LMPController.getNYISOHourlyLMP)"""
        path = f"/lmp/rt/nyiso/{self._serialize_path_value('ptid', ptid)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def lmp_get_ieso_hourly_lmp(self, hub: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /lmp/rt/ieso/{hub}/{oprdate} (LMPController.getIESOHourlyLMP)"""
        path = f"/lmp/rt/ieso/{self._serialize_path_value('hub', hub)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def lmp_get_ieso_predispatch_price(self, hub: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/predispatch/ieso/{hub}/{oprdate} (LMPController.getIesoPredispatchPrice)"""
        path = f"/price/predispatch/ieso/{self._serialize_path_value('hub', hub)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def lmp_get_aeso_hourly_lmp(self, hub: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /lmp/rt/aeso/{hub}/{oprdate} (LMPController.getAesoHourlyLMP)"""
        path = f"/lmp/rt/aeso/{self._serialize_path_value('hub', hub)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def lmp_get_ercot_hourly_lmp(self, hub: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /lmp/rt/ercot/{hub}/{oprdate} (LMPController.getErcotHourlyLMP)"""
        path = f"/lmp/rt/ercot/{self._serialize_path_value('hub', hub)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def lmp_get_isone_hourly_lmp(self, locationid: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /lmp/rt/isone/{locationid}/{oprdate} (LMPController.getISONEHourlyLMP)"""
        path = f"/lmp/rt/isone/{self._serialize_path_value('locationid', locationid)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def lmp_get_miso_hourly_ilmp(self, hub: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /ilmp/rt/miso/{hub}/{oprdate} (LMPController.getMISOHourlyILMP)"""
        path = f"/ilmp/rt/miso/{self._serialize_path_value('hub', hub)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def lmp_get_nyiso_hourly_ilmp(self, ptid: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /ilmp/rt/nyiso/{ptid}/{oprdate} (LMPController.getNYISOHourlyILMP)"""
        path = f"/ilmp/rt/nyiso/{self._serialize_path_value('ptid', ptid)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def lmp_get_pjm5_min_lmp_for_region_date(self, node: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /lmp/5min/pjm/{node}/{oprdate}/csv (LMPController.getPJM5MinLMPForRegionDate)"""
        path = f"/lmp/5min/pjm/{self._serialize_path_value('node', node)}/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # LoadController
    def load_get_five_minute_pjm_load(self, id: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/5min/pjm/last-four/{id} (LoadController.getFiveMinutePJMLoad)"""
        path = f"/load/5min/pjm/last-four/{self._serialize_path_value('id', id)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_get_pjm_real_time_csv(self, id: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/5min/pjm/grid/{id}/{oprdate}/csv (LoadController.getPJMRealTimeCSV)"""
        path = f"/load/5min/pjm/grid/{self._serialize_path_value('id', id)}/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_get_miso_real_time_csv(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/5min/miso/grid/{oprdate}/csv (LoadController.getMISORealTimeCSV)"""
        path = f"/load/5min/miso/grid/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_get_pjm_five_minute_load_all_regions_for_date(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/5min/pjm/regions/{oprdate} (LoadController.getPJMFiveMinuteLoadAllRegionsForDate)"""
        path = f"/load/5min/pjm/regions/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_get_load_losses_curve(self, month: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/iso/loadlosses/{month} (LoadController.getLoadLossesCurve)"""
        path = f"/load/pjm/iso/loadlosses/{self._serialize_path_value('month', month)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_get_pjm_five_minute_implied_load_region_for_date(self, region: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/5min/pjm/implied/{region}/{oprdate} (LoadController.getPJMFiveMinuteImpliedLoadRegionForDate)"""
        path = f"/load/5min/pjm/implied/{self._serialize_path_value('region', region)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # LoadForecastsController
    def load_forecasts_get_current_load(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/iso/current/{oprdate} (LoadForecastsController.getCurrentLoad)"""
        path = f"/load/pjm/iso/current/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_original_load(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/iso/original/{oprdate} (LoadForecastsController.getOriginalLoad)"""
        path = f"/load/pjm/iso/original/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_last_load(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/iso/last/{oprdate} (LoadForecastsController.getLastLoad)"""
        path = f"/load/pjm/iso/last/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_iso_changes(self, regionkey: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/iso/changes/{regionkey}/{oprdate} (LoadForecastsController.getISOChanges)"""
        path = f"/load/pjm/iso/changes/{self._serialize_path_value('regionkey', regionkey)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_prt_changes(self, forecast: PathValue, regionkey: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/changes/{forecast}/{regionkey}/{oprdate} (LoadForecastsController.getPrtChanges)"""
        path = f"/load/pjm/changes/{self._serialize_path_value('forecast', forecast)}/{self._serialize_path_value('regionkey', regionkey)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_latest_tesla_forecast_timestamps(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/changes/forecastTimestamps (LoadForecastsController.getLatestTeslaForecastTimestamps)"""
        path = "/load/pjm/changes/forecastTimestamps"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_all_iso_five_minute_load(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/iso/current/five-minute/{oprdate} (LoadForecastsController.getAllISOFiveMinuteLoad)"""
        path = f"/load/pjm/iso/current/five-minute/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_pjmprt_load(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/prt/{oprdate} (LoadForecastsController.getPJMPRTLoad)"""
        path = f"/load/pjm/prt/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_pjmprt_forecast_with_losses(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/prt/addlosses/{oprdate} (LoadForecastsController.getPJMPRTForecastWithLosses)"""
        path = f"/load/pjm/prt/addlosses/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_pjm_tesla_mda_forecast(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/tesla/mda/current/{oprdate} (LoadForecastsController.getPJMTeslaMDAForecast)"""
        path = f"/load/pjm/tesla/mda/current/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_pjm_tesla_mda_original_forecast(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/tesla/mda/original/{oprdate} (LoadForecastsController.getPJMTeslaMDAOriginalForecast)"""
        path = f"/load/pjm/tesla/mda/original/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_pjm_tesla_tesla_forecast(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/tesla/tesla/current/{oprdate} (LoadForecastsController.getPJMTeslaTeslaForecast)"""
        path = f"/load/pjm/tesla/tesla/current/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_pjm_tesla_tesla_original_forecast(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/tesla/tesla/original/{oprdate} (LoadForecastsController.getPJMTeslaTeslaOriginalForecast)"""
        path = f"/load/pjm/tesla/tesla/original/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_tesla_wsi(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/tesla/wsi/{oprdate} (LoadForecastsController.getTeslaWSI)"""
        path = f"/load/pjm/tesla/wsi/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_tesla_dtn(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/tesla/dtn/{oprdate} (LoadForecastsController.getTeslaDTN)"""
        path = f"/load/pjm/tesla/dtn/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_tesla_gbe(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/tesla/gbe/{oprdate} (LoadForecastsController.getTeslaGBE)"""
        path = f"/load/pjm/tesla/gbe/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_pjmgbe_load_forecast(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/gbe/{oprdate} (LoadForecastsController.getPJMGBELoadForecast)"""
        path = f"/load/pjm/gbe/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_pjmgbe_internal_load_forecast(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/gbe/internal/{oprdate} (LoadForecastsController.getPJMGBEInternalLoadForecast)"""
        path = f"/load/pjm/gbe/internal/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_pjmda_load(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/da/{oprdate} (LoadForecastsController.getPJMDALoad)"""
        path = f"/load/pjm/da/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_pjm_amperon(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/amperon/{oprdate} (LoadForecastsController.getPjmAmperon)"""
        path = f"/load/pjm/amperon/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_pjm_amperon_with_losses(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/amperonwithlosses/{oprdate} (LoadForecastsController.getPjmAmperonWithLosses)"""
        path = f"/load/pjm/amperonwithlosses/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_miso_amperon(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/miso/amperon/{oprdate} (LoadForecastsController.getMisoAmperon)"""
        path = f"/load/miso/amperon/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_nyiso_amperon(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/nyiso/amperon/{oprdate} (LoadForecastsController.getNyisoAmperon)"""
        path = f"/load/nyiso/amperon/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_pjm_meteological(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/meteologica/{oprdate} (LoadForecastsController.getPjmMeteological)"""
        path = f"/load/pjm/meteologica/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_pjm_meteological_original(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/meteologica/original/{oprdate} (LoadForecastsController.getPjmMeteologicalOriginal)"""
        path = f"/load/pjm/meteologica/original/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_miso_meteological(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/miso/meteologica/{oprdate} (LoadForecastsController.getMisoMeteological)"""
        path = f"/load/miso/meteologica/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_miso_meteological_original(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/miso/meteologica/original/{oprdate} (LoadForecastsController.getMisoMeteologicalOriginal)"""
        path = f"/load/miso/meteologica/original/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_current_miso_load(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/miso/iso/current/{oprdate} (LoadForecastsController.getCurrentMISOLoad)"""
        path = f"/load/miso/iso/current/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_miso_regional_load(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/miso/iso/zones/{oprdate} (LoadForecastsController.getMISORegionalLoad)"""
        path = f"/load/miso/iso/zones/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_original_miso_load(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/miso/iso/original/{oprdate} (LoadForecastsController.getOriginalMISOLoad)"""
        path = f"/load/miso/iso/original/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_miso_da_load(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/miso/da/{oprdate} (LoadForecastsController.getMisoDALoad)"""
        path = f"/load/miso/da/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_miso_dansi_load(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/miso/da-nsi/{oprdate} (LoadForecastsController.getMisoDANSILoad)"""
        path = f"/load/miso/da-nsi/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_miso_iso_changes(self, regionkey: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/miso/iso/changes/{regionkey}/{oprdate} (LoadForecastsController.getMisoISOChanges)"""
        path = f"/load/miso/iso/changes/{self._serialize_path_value('regionkey', regionkey)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_miso_tesla_mda_current_forecast(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/miso/tesla/mda/current/{oprdate} (LoadForecastsController.getMisoTeslaMDACurrentForecast)"""
        path = f"/load/miso/tesla/mda/current/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_miso_tesla_zones_forecast(self, oprdate: PathValue, wx: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/miso/tesla/zones/{oprdate}/{wx} (LoadForecastsController.getMisoTeslaZonesForecast)"""
        path = f"/load/miso/tesla/zones/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('wx', wx)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_current_nyiso_load(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/nyiso/iso/current/{oprdate} (LoadForecastsController.getCurrentNYISOLoad)"""
        path = f"/load/nyiso/iso/current/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_nyisoda_load_forecast(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/nyiso/da/{oprdate} (LoadForecastsController.getNYISODALoadForecast)"""
        path = f"/load/nyiso/da/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_nyisoda_with_internal_gen(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/nyiso/da-with-internal-gen/{oprdate} (LoadForecastsController.getNYISODAWithInternalGen)"""
        path = f"/load/nyiso/da-with-internal-gen/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_nyiso_deviation_data(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/nyiso/da-deviation/{oprdate} (LoadForecastsController.getNYISODeviationData)"""
        path = f"/load/nyiso/da-deviation/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_nyios_tesla_mda_current_forecast(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/nyiso/tesla/mda/current/{oprdate} (LoadForecastsController.getNYIOSTeslaMDACurrentForecast)"""
        path = f"/load/nyiso/tesla/mda/current/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_pjm_day_ahead_csv(self, oprdate: PathValue, region: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/da/{oprdate}/{region}/csv (LoadForecastsController.getPJMDayAheadCSV)"""
        path = f"/load/pjm/da/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('region', region)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_pjmiso_load_forecast_current_csv(self, oprdate: PathValue, region: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/iso/current/{oprdate}/{region}/csv (LoadForecastsController.getPJMISOLoadForecastCurrentCSV)"""
        path = f"/load/pjm/iso/current/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('region', region)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_pjmiso_load_forecast_original_csv(self, oprdate: PathValue, region: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/iso/original/{oprdate}/{region}/csv (LoadForecastsController.getPJMISOLoadForecastOriginalCSV)"""
        path = f"/load/pjm/iso/original/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('region', region)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_pjmprt_load_forecast_csv(self, oprdate: PathValue, region: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/prt/{oprdate}/{region}/csv (LoadForecastsController.getPJMPRTLoadForecastCSV)"""
        path = f"/load/pjm/prt/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('region', region)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_pjm_tesla_load_forecast_csv(self, oprdate: PathValue, region: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/tesla/mda/{oprdate}/{region}/csv (LoadForecastsController.getPJMTeslaLoadForecastCSV)"""
        path = f"/load/pjm/tesla/mda/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('region', region)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_pjm_tesla_wsi_load_forecast_csv(self, oprdate: PathValue, region: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/tesla/wsi/{oprdate}/{region}/csv (LoadForecastsController.getPJMTeslaWSILoadForecastCSV)"""
        path = f"/load/pjm/tesla/wsi/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('region', region)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_pjm_tesla_dtn_load_forecast_csv(self, oprdate: PathValue, region: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/tesla/dtn/{oprdate}/{region}/csv (LoadForecastsController.getPJMTeslaDTNLoadForecastCSV)"""
        path = f"/load/pjm/tesla/dtn/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('region', region)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_pjm_tesla_gbe_load_forecast_csv(self, oprdate: PathValue, region: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/tesla/gbe/{oprdate}/{region}/csv (LoadForecastsController.getPJMTeslaGBELoadForecastCSV)"""
        path = f"/load/pjm/tesla/gbe/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('region', region)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_pjmgbe_load_forecast_csv(self, oprdate: PathValue, region: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/gbe/{oprdate}/{region}/csv (LoadForecastsController.getPJMGBELoadForecastCSV)"""
        path = f"/load/pjm/gbe/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('region', region)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_pjm_tesla_load_forecast_all_csv(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/tesla/mda/all/{oprdate}/csv/pivot (LoadForecastsController.getPJMTeslaLoadForecastAllCSV)"""
        path = f"/load/pjm/tesla/mda/all/{self._serialize_path_value('oprdate', oprdate)}/csv/pivot"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_nyiso_load_forecast_all_csv(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/nyiso/iso/all/{oprdate}/csv/pivot (LoadForecastsController.getNyisoLoadForecastAllCSV)"""
        path = f"/load/nyiso/iso/all/{self._serialize_path_value('oprdate', oprdate)}/csv/pivot"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_current_tesla_nyiso_load_for_region(self, region: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/nyiso/tesla/mda/current/{region}/{oprdate}/csv (LoadForecastsController.getCurrentTeslaNYISOLoadForRegion)"""
        path = f"/load/nyiso/tesla/mda/current/{self._serialize_path_value('region', region)}/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_compare_all(self, forecastendts: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/compareallfrcst/{forecastendts}/{oprdate} (LoadForecastsController.getCompareAll)"""
        path = f"/load/pjm/compareallfrcst/{self._serialize_path_value('forecastendts', forecastendts)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_pjm_meteologica_load_forecast_csv(self, oprdate: PathValue, region: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/meteologica/{oprdate}/{region}/csv (LoadForecastsController.getPjmMeteologicaLoadForecastCSV)"""
        path = f"/load/pjm/meteologica/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('region', region)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_pjm_amperon_load_forecast_csv(self, oprdate: PathValue, region: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/amperon/{oprdate}/{region}/csv (LoadForecastsController.getPjmAmperonLoadForecastCSV)"""
        path = f"/load/pjm/amperon/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('region', region)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_pjm_meteologica_load_forecast_with_losses_csv(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/meteologica/addlosses/{oprdate}/csv (LoadForecastsController.getPjmMeteologicaLoadForecastWithLossesCSV)"""
        path = f"/load/pjm/meteologica/addlosses/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_pjm_amperon_load_forecast_with_losses_csv(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/amperon/addlosses/{oprdate}/csv (LoadForecastsController.getPjmAmperonLoadForecastWithLossesCSV)"""
        path = f"/load/pjm/amperon/addlosses/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def load_forecasts_get_pjmprt_forecast_with_losses_csv(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /load/pjm/prt/addlosses/{oprdate}/csv (LoadForecastsController.getPJMPRTForecastWithLossesCSV)"""
        path = f"/load/pjm/prt/addlosses/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # LocationController
    def location_get_bubbly_hubs(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /location/miso/bubbly (LocationController.getBubblyHubs)"""
        path = "/location/miso/bubbly"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def location_get_all_cities(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /location/all-cities (LocationController.getAllCities)"""
        path = "/location/all-cities"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def location_get_all_cities_with_regions(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /location/all-cities-with-regions (LocationController.getAllCitiesWithRegions)"""
        path = "/location/all-cities-with-regions"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def location_get_code_with_station(self, id: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /location/get-code/{id} (LocationController.getCodeWithStation)"""
        path = f"/location/get-code/{self._serialize_path_value('id', id)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def location_get_pjm_region_zone_with_formula_key(self, id: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /location/pjm/{id} (LocationController.getPJMRegionZoneWithFormulaKey)"""
        path = f"/location/pjm/{self._serialize_path_value('id', id)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # MISOExpandedDayAheadController
    def miso_expanded_day_ahead_get_miso_expanded_day_ahead(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /report/miso/expanded-da/{oprdate} (MISOExpandedDayAheadController.getMisoExpandedDayAhead)"""
        path = f"/report/miso/expanded-da/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # MisoMultidayOperatingMarginController
    def miso_multiday_operating_margin_get_mom_fgen_summary_csv(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /opsum/miso/summary/latest/csv (MisoMultidayOperatingMarginController.getMOMFgenSummaryCSV)"""
        path = "/opsum/miso/summary/latest/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def miso_multiday_operating_margin_get_mom_fgen_region_summary_csv(self, region: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /opsum/miso/summary/region/latest/{region}/csv (MisoMultidayOperatingMarginController.getMOMFgenRegionSummaryCSV)"""
        path = f"/opsum/miso/summary/region/latest/{self._serialize_path_value('region', region)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # NYISOController
    def nyiso_get_nysioda_energy_model(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /nyiso/model/DA-Energy/{oprdate}/csv (NYISOController.getNYSIODAEnergyModel)"""
        path = f"/nyiso/model/DA-Energy/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # OutageController
    def outage_get_iir_outage_model(self, oprstart: PathValue, oprend: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /outage/iir/{oprstart}/{oprend} (OutageController.getIIROutageModel)"""
        path = f"/outage/iir/{self._serialize_path_value('oprstart', oprstart)}/{self._serialize_path_value('oprend', oprend)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def outage_get_nuclear_outage_model(self, oprstart: PathValue, oprend: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /outage/nuclear/{oprstart}/{oprend} (OutageController.getNuclearOutageModel)"""
        path = f"/outage/nuclear/{self._serialize_path_value('oprstart', oprstart)}/{self._serialize_path_value('oprend', oprend)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def outage_get_miso_long_term_outage_forecast(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /outage/forecast/miso/iso/longTerm (OutageController.getMisoLongTermOutageForecast)"""
        path = "/outage/forecast/miso/iso/longTerm"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def outage_get_miso_short_term_outage_forecast(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /outage/forecast/miso/iso/latest (OutageController.getMisoShortTermOutageForecast)"""
        path = "/outage/forecast/miso/iso/latest"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def outage_get_pjm_iir_forecast_generation_outages(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /outage/forecast/iir/pjm/outagesByArea (OutageController.getPjmIIRForecastGenerationOutages)"""
        path = "/outage/forecast/iir/pjm/outagesByArea"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def outage_get_seven_day_pjm_forecast_generation_outages(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /outage/forecast/pjm/sevenDayOutages/latest (OutageController.getSevenDayPjmForecastGenerationOutages)"""
        path = "/outage/forecast/pjm/sevenDayOutages/latest"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def outage_get_todays_pjm_forecast_yesterday_morning_list(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /outage/forecast/pjm/sevenDayOutages/todaysAsofYesterday (OutageController.getTodaysPjmForecastYesterdayMorningList)"""
        path = "/outage/forecast/pjm/sevenDayOutages/todaysAsofYesterday"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def outage_get_todays_forecast_for_posting_date_list(self, oprDateString: PathValue, postingDateString: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /outage/forecast/pjm/sevenDayOutages/todaysForecastForPostingDate/{oprDateString}/{postingDateString} (OutageController.getTodaysForecastForPostingDateList)"""
        path = f"/outage/forecast/pjm/sevenDayOutages/todaysForecastForPostingDate/{self._serialize_path_value('oprDateString', oprDateString)}/{self._serialize_path_value('postingDateString', postingDateString)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def outage_get_previous_three_days_forecasts(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /outage/forecast/pjm/sevenDayOutages/previousThreeDaysForecasts (OutageController.getPreviousThreeDaysForecasts)"""
        path = "/outage/forecast/pjm/sevenDayOutages/previousThreeDaysForecasts"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def outage_get_latest_forecast_generation_outages(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /outage/forecast/pjm/iso/generation/latest (OutageController.getLatestForecastGenerationOutages)"""
        path = "/outage/forecast/pjm/iso/generation/latest"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def outage_get_todays_forecast_generation_outages(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /outage/forecast/pjm/iso/generation/todays (OutageController.getTodaysForecastGenerationOutages)"""
        path = "/outage/forecast/pjm/iso/generation/todays"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def outage_is_todays_forecast_available(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /outage/forecast/pjm/iso/generation/isTodaysForecastAvailable (OutageController.isTodaysForecastAvailable)"""
        path = "/outage/forecast/pjm/iso/generation/isTodaysForecastAvailable"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def outage_get_current_summary_report(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /outage/aeso/current/dailyOutageReport/csv (OutageController.getCurrentSummaryReport)"""
        path = "/outage/aeso/current/dailyOutageReport/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def outage_get_five_month_daily_outage_report(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /outage/aeso/fiveMonth/dailyOutageReport/csv (OutageController.getFiveMonthDailyOutageReport)"""
        path = "/outage/aeso/fiveMonth/dailyOutageReport/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def outage_get_aeso_monthly_outage_report(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /outage/aeso/forecast/monthly/csv (OutageController.getAesoMonthlyOutageReport)"""
        path = "/outage/aeso/forecast/monthly/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # PJMDispatchController
    def pjm_dispatch_get_dispatches(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /dispatches/pjm/today (PJMDispatchController.getDispatches)"""
        path = "/dispatches/pjm/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # PJMOpSumController
    def pjm_op_sum_get_pjm_real_time_csv(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /opsum/pjm/all/csv (PJMOpSumController.getPJMRealTimeCSV)"""
        path = "/opsum/pjm/all/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def pjm_op_sum_get_pjm_historical365_csv(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /opsum/pjm/hist/365/csv (PJMOpSumController.getPJMHistorical365CSV)"""
        path = "/opsum/pjm/hist/365/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def pjm_op_sum_get_pjm_historical730_csv(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /opsum/pjm/hist/730/csv (PJMOpSumController.getPJMHistorical730CSV)"""
        path = "/opsum/pjm/hist/730/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def pjm_op_sum_get_pjm_historical_days_csv(self, season: PathValue, yearParam: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /opsum/pjm/hist/season/{season}/{yearParam}/csv (PJMOpSumController.getPJMHistoricalDaysCSV)"""
        path = f"/opsum/pjm/hist/season/{self._serialize_path_value('season', season)}/{self._serialize_path_value('yearParam', yearParam)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def pjm_op_sum_get_pjm_real_time_csv_2(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /opsum/pjm/{oprdate} (PJMOpSumController.getPJMRealTimeCSV)"""
        path = f"/opsum/pjm/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # PjmReserveQuantitesController
    def pjm_reserve_quantites_get_all_pjm_messages_for_interval(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /reservequantities/pjm/iso/current/{oprdate} (PjmReserveQuantitesController.getAllPjmMessagesForInterval)"""
        path = f"/reservequantities/pjm/iso/current/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def pjm_reserve_quantites_get_all_current_pjm_reserve_quantities(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /reservequantities/pjm/iso/current/interval/latest (PjmReserveQuantitesController.getAllCurrentPJMReserveQuantities)"""
        path = "/reservequantities/pjm/iso/current/interval/latest"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def pjm_reserve_quantites_get_all_pjm_market_messages_for_interval(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /reservequantities/pjm/iso/current/market/{oprdate} (PjmReserveQuantitesController.getAllPjmMarketMessagesForInterval)"""
        path = f"/reservequantities/pjm/iso/current/market/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def pjm_reserve_quantites_get_all_current_pjm_reserve_quantites_dispatch(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /reservequantities/pjm/iso/current/market/interval/latest (PjmReserveQuantitesController.getAllCurrentPjmReserveQuantitesDispatch)"""
        path = "/reservequantities/pjm/iso/current/market/interval/latest"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def pjm_reserve_quantites_get_pjm_reserve_quantites_da(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /reservequantities/pjm/da/{oprdate} (PjmReserveQuantitesController.getPjmReserveQuantitesDa)"""
        path = f"/reservequantities/pjm/da/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # PreferencesController
    def preferences_save_prefs(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """POST /prefs/save (PreferencesController.savePrefs)"""
        path = "/prefs/save"
        return self._request("POST", path, params=query, parse_json=parse_json, **request_kwargs)

    def preferences_get_prefs_prefs(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """POST /prefs/get (PreferencesController.getPrefsPrefs)"""
        path = "/prefs/get"
        return self._request("POST", path, params=query, parse_json=parse_json, **request_kwargs)

    def preferences_get_prefs_all_prefs(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """POST /prefs/get/all (PreferencesController.getPrefsAllPrefs)"""
        path = "/prefs/get/all"
        return self._request("POST", path, params=query, parse_json=parse_json, **request_kwargs)

    def preferences_get_all_layouts(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """POST /prefs/layouts/all (PreferencesController.getAllLayouts)"""
        path = "/prefs/layouts/all"
        return self._request("POST", path, params=query, parse_json=parse_json, **request_kwargs)

    def preferences_reset_state(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """POST /prefs/reset-state (PreferencesController.resetState)"""
        path = "/prefs/reset-state"
        return self._request("POST", path, params=query, parse_json=parse_json, **request_kwargs)

    def preferences_get_versions_timestamps(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """POST /prefs/backups/versions (PreferencesController.getVersionsTimestamps)"""
        path = "/prefs/backups/versions"
        return self._request("POST", path, params=query, parse_json=parse_json, **request_kwargs)


    # PriceController
    def price_get_miso_day_ahead_price(self, hub: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/da/miso/{hub}/{oprdate} (PriceController.getMisoDayAheadPrice)"""
        path = f"/price/da/miso/{self._serialize_path_value('hub', hub)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_pjm_day_ahead_price(self, hub: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/da/pjm/{hub}/{oprdate} (PriceController.getPjmDayAheadPrice)"""
        path = f"/price/da/pjm/{self._serialize_path_value('hub', hub)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_pjm_day_ahead_price_with_node_id(self, pnodeId: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/da/pjm/pnode/{pnodeId}/{oprdate} (PriceController.getPjmDayAheadPriceWithNodeId)"""
        path = f"/price/da/pjm/pnode/{self._serialize_path_value('pnodeId', pnodeId)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_isone_day_ahead_price(self, hub: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/da/isone/{hub}/{oprdate} (PriceController.getIsoneDayAheadPrice)"""
        path = f"/price/da/isone/{self._serialize_path_value('hub', hub)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_isone_day_ahead_price_with_location_id(self, locationid: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/da/isone/locationid/{locationid}/{oprdate} (PriceController.getIsoneDayAheadPriceWithLocationId)"""
        path = f"/price/da/isone/locationid/{self._serialize_path_value('locationid', locationid)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_nyiso_day_ahead_price(self, hub: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/da/nyiso/{hub}/{oprdate} (PriceController.getNyisoDayAheadPrice)"""
        path = f"/price/da/nyiso/{self._serialize_path_value('hub', hub)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_nyiso_day_ahead_price_with_ptid(self, ptid: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/da/nyiso/ptid/{ptid}/{oprdate} (PriceController.getNyisoDayAheadPriceWithPtid)"""
        path = f"/price/da/nyiso/ptid/{self._serialize_path_value('ptid', ptid)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_ieso_day_ahead_price(self, hub: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/da/ieso/{hub}/{oprdate} (PriceController.getIesoDayAheadPrice)"""
        path = f"/price/da/ieso/{self._serialize_path_value('hub', hub)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_aeso_day_ahead_price(self, hub: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/da/aeso/{hub}/{oprdate} (PriceController.getAesoDayAheadPrice)"""
        path = f"/price/da/aeso/{self._serialize_path_value('hub', hub)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_ercot_day_ahead_price(self, hub: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/da/ercot/{hub}/{oprdate} (PriceController.getErcotDayAheadPrice)"""
        path = f"/price/da/ercot/{self._serialize_path_value('hub', hub)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_miso_five_minute_lmp(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/5min/miso/all (PriceController.getMisoFiveMinuteLMP)"""
        path = "/price/5min/miso/all"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_current_pjm_dart(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/dart/pjm/current (PriceController.getCurrentPJMDart)"""
        path = "/price/dart/pjm/current"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_current_miso_dart(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/dart/miso/current (PriceController.getCurrentMisoDart)"""
        path = "/price/dart/miso/current"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_current_nyiso_dart(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/dart/nyiso/current (PriceController.getCurrentNyisoDart)"""
        path = "/price/dart/nyiso/current"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_current_isone_dart(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/dart/isone/current (PriceController.getCurrentISONEDart)"""
        path = "/price/dart/isone/current"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_current_ercot_dart(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/dart/ercot/current (PriceController.getCurrentErcotDart)"""
        path = "/price/dart/ercot/current"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_current_pjmnyiso_dart(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/dart/pjm-ny/current (PriceController.getCurrentPJMNYISODart)"""
        path = "/price/dart/pjm-ny/current"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_current_pjmmiso_dart(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/dart/pjm-miso/current (PriceController.getCurrentPJMMISODart)"""
        path = "/price/dart/pjm-miso/current"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_current_ieso_dart(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/dart/ieso/current (PriceController.getCurrentIESODart)"""
        path = "/price/dart/ieso/current"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_current_ieso_dart_2(self, minutes: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/ham/nyiso/{minutes} (PriceController.getCurrentIESODart)"""
        path = f"/price/ham/nyiso/{self._serialize_path_value('minutes', minutes)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_current_spp_dart(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/dart/spp/current (PriceController.getCurrentSPPDart)"""
        path = "/price/dart/spp/current"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_current_aeso_dart(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/dart/aeso/current (PriceController.getCurrentAESODart)"""
        path = "/price/dart/aeso/current"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_pjm_it_sced(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/itsced/pjm (PriceController.getPJMItSced)"""
        path = "/price/itsced/pjm"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_miso_cts(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/cts/miso (PriceController.getMisoCTS)"""
        path = "/price/cts/miso"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_convergence_model(self, hub: PathValue, range: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/itsced/pjm/{hub}/{range} (PriceController.getConvergenceModel)"""
        path = f"/price/itsced/pjm/{self._serialize_path_value('hub', hub)}/{self._serialize_path_value('range', range)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_pjm_day_ahead_csv(self, hub: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/da/pjm/{hub}/{oprdate}/csv (PriceController.getPJMDayAheadCSV)"""
        path = f"/price/da/pjm/{self._serialize_path_value('hub', hub)}/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_pjm_ancillary_day_ahead_price(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/da/pjm/ancillary/{oprdate} (PriceController.getPjmAncillaryDayAheadPrice)"""
        path = f"/price/da/pjm/ancillary/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_pjm_ancillary_rt_price(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/pjm/ancillary/grid/{oprdate} (PriceController.getPjmAncillaryRtPrice)"""
        path = f"/price/pjm/ancillary/grid/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_pjm_ancillary_hourly_price_avg(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/pjm/ancillary/hourly/grid/{oprdate} (PriceController.getPjmAncillaryHourlyPriceAvg)"""
        path = f"/price/pjm/ancillary/hourly/grid/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_pjm_real_time_csv(self, hub: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/rt/pjm/{hub}/{oprdate}/csv (PriceController.getPJMRealTimeCSV)"""
        path = f"/price/rt/pjm/{self._serialize_path_value('hub', hub)}/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_nyiso_darts_csv(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/dart/nyiso/{oprdate}/csv (PriceController.getNYISODartsCSV)"""
        path = f"/price/dart/nyiso/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_do_d_marks_report(self, tradedate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/ice/mtm/dod/power/{tradedate}/csv (PriceController.getDoDMarksReport)"""
        path = f"/price/ice/mtm/dod/power/{self._serialize_path_value('tradedate', tradedate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_do_d_gas_marks_report(self, tradedate: PathValue, contracts: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/ice/mtm/dod/gas/daily/{tradedate}/{contracts}/csv (PriceController.getDoDGasMarksReport)"""
        path = f"/price/ice/mtm/dod/gas/daily/{self._serialize_path_value('tradedate', tradedate)}/{self._serialize_path_value('contracts', contracts)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_do_d_term_gas_marks_report(self, tradedate: PathValue, contracts: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/ice/mtm/dod/gas/term/{tradedate}/{contracts}/csv (PriceController.getDoDTermGasMarksReport)"""
        path = f"/price/ice/mtm/dod/gas/term/{self._serialize_path_value('tradedate', tradedate)}/{self._serialize_path_value('contracts', contracts)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_ice_gas_price(self, hub: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/gas/ice/{hub}/{oprdate} (PriceController.getIceGasPrice)"""
        path = f"/price/gas/ice/{self._serialize_path_value('hub', hub)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_platts_gas_prices(self, flowStart: PathValue, flowEnd: PathValue, code: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/gas/platts/{flowStart}/{flowEnd}/{code} (PriceController.getPlattsGasPrices)"""
        path = f"/price/gas/platts/{self._serialize_path_value('flowStart', flowStart)}/{self._serialize_path_value('flowEnd', flowEnd)}/{self._serialize_path_value('code', code)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_hourly_assumptions(self, uid: PathValue, oprdate: PathValue, trader: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/user/hourly/a/{uid}/{oprdate}/{trader} (PriceController.getHourlyAssumptions)"""
        path = f"/price/user/hourly/a/{self._serialize_path_value('uid', uid)}/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('trader', trader)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_update_hourly_assumption(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """POST /price/user/hourly/a/update (PriceController.updateHourlyAssumption)"""
        path = "/price/user/hourly/a/update"
        return self._request("POST", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_delete_hourly_assumption(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """POST /price/user/hourly/a/delete (PriceController.deleteHourlyAssumption)"""
        path = "/price/user/hourly/a/delete"
        return self._request("POST", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_pjm_user_entered_price(self, uid: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/user/pjm/m/{uid}/{oprdate} (PriceController.getPJMUserEnteredPrice)"""
        path = f"/price/user/pjm/m/{self._serialize_path_value('uid', uid)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_pjm_user_entered_price_assumption(self, uid: PathValue, oprdate: PathValue, trader: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/user/pjm/a/{uid}/{oprdate}/{trader} (PriceController.getPJMUserEnteredPriceAssumption)"""
        path = f"/price/user/pjm/a/{self._serialize_path_value('uid', uid)}/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('trader', trader)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_miso_user_entered_price_assumption(self, uid: PathValue, oprdate: PathValue, trader: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/user/miso/a/{uid}/{oprdate}/{trader} (PriceController.getMisoUserEnteredPriceAssumption)"""
        path = f"/price/user/miso/a/{self._serialize_path_value('uid', uid)}/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('trader', trader)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_nyiso_user_entered_price_assumption(self, uid: PathValue, oprdate: PathValue, trader: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/user/nyiso/a/{uid}/{oprdate}/{trader} (PriceController.getNyisoUserEnteredPriceAssumption)"""
        path = f"/price/user/nyiso/a/{self._serialize_path_value('uid', uid)}/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('trader', trader)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_isone_user_entered_price_assumption(self, uid: PathValue, oprdate: PathValue, trader: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/user/isone/a/{uid}/{oprdate}/{trader} (PriceController.getIsoneUserEnteredPriceAssumption)"""
        path = f"/price/user/isone/a/{self._serialize_path_value('uid', uid)}/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('trader', trader)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_ieso_user_entered_price_assumption(self, uid: PathValue, oprdate: PathValue, trader: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/user/ieso/a/{uid}/{oprdate}/{trader} (PriceController.getIesoUserEnteredPriceAssumption)"""
        path = f"/price/user/ieso/a/{self._serialize_path_value('uid', uid)}/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('trader', trader)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_aeso_user_entered_price_assumption(self, uid: PathValue, oprdate: PathValue, trader: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/user/aeso/a/{uid}/{oprdate}/{trader} (PriceController.getAesoUserEnteredPriceAssumption)"""
        path = f"/price/user/aeso/a/{self._serialize_path_value('uid', uid)}/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('trader', trader)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_ercot_user_entered_price_assumption(self, uid: PathValue, oprdate: PathValue, trader: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/user/ercot/a/{uid}/{oprdate}/{trader} (PriceController.getErcotUserEnteredPriceAssumption)"""
        path = f"/price/user/ercot/a/{self._serialize_path_value('uid', uid)}/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('trader', trader)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_create_user_entered_price(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """POST /price/user/pjm/create (PriceController.createUserEnteredPrice)"""
        path = "/price/user/pjm/create"
        return self._request("POST", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_delete_user_entered_price(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """POST /price/user/pjm/delete (PriceController.deleteUserEnteredPrice)"""
        path = "/price/user/pjm/delete"
        return self._request("POST", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_create_user_entered_ancillary_price(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """POST /price/user/pjm/ancillary/create (PriceController.createUserEnteredAncillaryPrice)"""
        path = "/price/user/pjm/ancillary/create"
        return self._request("POST", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_delete_user_entered_ancillary_price(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """POST /price/user/pjm/ancillary/delete (PriceController.deleteUserEnteredAncillaryPrice)"""
        path = "/price/user/pjm/ancillary/delete"
        return self._request("POST", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_pjm_user_entered_ancillary_price(self, uid: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/user/pjm/ancillary/m/{uid}/{oprdate} (PriceController.getPJMUserEnteredAncillaryPrice)"""
        path = f"/price/user/pjm/ancillary/m/{self._serialize_path_value('uid', uid)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_pjm_user_entered_ancillary_price_assumption(self, oprdate: PathValue, trader: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/user/pjm/a/ancillary/{oprdate}/{trader} (PriceController.getPJMUserEnteredAncillaryPriceAssumption)"""
        path = f"/price/user/pjm/a/ancillary/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('trader', trader)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_create_user_entered_price_miso(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """POST /price/user/miso/create (PriceController.createUserEnteredPriceMiso)"""
        path = "/price/user/miso/create"
        return self._request("POST", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_deletee_user_entered_price_miso(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """POST /price/user/miso/delete (PriceController.deleteeUserEnteredPriceMiso)"""
        path = "/price/user/miso/delete"
        return self._request("POST", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_create_user_entered_price_nyiso(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """POST /price/user/nyiso/create (PriceController.createUserEnteredPriceNyiso)"""
        path = "/price/user/nyiso/create"
        return self._request("POST", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_delete_user_entered_price_nyiso(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """POST /price/user/nyiso/delete (PriceController.deleteUserEnteredPriceNyiso)"""
        path = "/price/user/nyiso/delete"
        return self._request("POST", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_create_user_entered_price_ieso(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """POST /price/user/ieso/create (PriceController.createUserEnteredPriceIeso)"""
        path = "/price/user/ieso/create"
        return self._request("POST", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_delete_user_entered_price_ieso(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """POST /price/user/ieso/delete (PriceController.deleteUserEnteredPriceIeso)"""
        path = "/price/user/ieso/delete"
        return self._request("POST", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_create_user_entered_price_nepool(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """POST /price/user/isone/create (PriceController.createUserEnteredPriceNepool)"""
        path = "/price/user/isone/create"
        return self._request("POST", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_delete_user_entered_price_nepool(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """POST /price/user/isone/delete (PriceController.deleteUserEnteredPriceNepool)"""
        path = "/price/user/isone/delete"
        return self._request("POST", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_create_user_entered_price_aeso(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """POST /price/user/aeso/create (PriceController.createUserEnteredPriceAeso)"""
        path = "/price/user/aeso/create"
        return self._request("POST", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_delete_user_entered_price_aeso(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """POST /price/user/aeso/delete (PriceController.deleteUserEnteredPriceAeso)"""
        path = "/price/user/aeso/delete"
        return self._request("POST", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_create_user_entered_price_ercot(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """POST /price/user/ercot/create (PriceController.createUserEnteredPriceErcot)"""
        path = "/price/user/ercot/create"
        return self._request("POST", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_delete_user_entered_price_ercot(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """POST /price/user/ercot/delete (PriceController.deleteUserEnteredPriceErcot)"""
        path = "/price/user/ercot/delete"
        return self._request("POST", path, params=query, parse_json=parse_json, **request_kwargs)

    def price_get_daily_settles(self, id: PathValue, oprstart: PathValue, oprend: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /price/daily/{id}/{oprstart}/{oprend} (PriceController.getDailySettles)"""
        path = f"/price/daily/{self._serialize_path_value('id', id)}/{self._serialize_path_value('oprstart', oprstart)}/{self._serialize_path_value('oprend', oprend)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # RampController
    def ramp_get_pjm_ramp_envelope(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /ramp/pjm (RampController.getPJMRampEnvelope)"""
        path = "/ramp/pjm"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ramp_get_pjm_ramp_for_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /ramp/pjm/today (RampController.getPJMRampForToday)"""
        path = "/ramp/pjm/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ramp_get_nyis_ramp_envelope(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /ramp/nyis (RampController.getNYISRampEnvelope)"""
        path = "/ramp/nyis"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ramp_get_nyis_ramp_for_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /ramp/nyis/today (RampController.getNYISRampForToday)"""
        path = "/ramp/nyis/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def ramp_get_miso_ramp_envelope(self, view: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /ramp/miso/{view} (RampController.getMisoRampEnvelope)"""
        path = f"/ramp/miso/{self._serialize_path_value('view', view)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # SheetsController
    def sheets_get_miso_bal_day_model(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /sheets/miso/balday/{oprdate} (SheetsController.getMisoBalDayModel)"""
        path = f"/sheets/miso/balday/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def sheets_get_miso_bal_day_model_json(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /sheets/miso/balday/{oprdate}/json (SheetsController.getMisoBalDayModelJSON)"""
        path = f"/sheets/miso/balday/{self._serialize_path_value('oprdate', oprdate)}/json"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def sheets_get_pjm_bal_day55(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /sheets/pjm/balday/{oprdate} (SheetsController.getPJMBalDay55)"""
        path = f"/sheets/pjm/balday/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def sheets_get_pjm_bal_day55_json(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /sheets/pjm/balday/{oprdate}/json (SheetsController.getPJMBalDay55JSON)"""
        path = f"/sheets/pjm/balday/{self._serialize_path_value('oprdate', oprdate)}/json"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def sheets_get_pjm_da_settles_json(self, startdate: PathValue, enddate: PathValue, pnodeid: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /sheets/pjm/dasettles/{startdate}/{enddate}/{pnodeid}/json (SheetsController.getPJMDaSettlesJSON)"""
        path = f"/sheets/pjm/dasettles/{self._serialize_path_value('startdate', startdate)}/{self._serialize_path_value('enddate', enddate)}/{self._serialize_path_value('pnodeid', pnodeid)}/json"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # SolarController
    def solar_get_todays_solar_generation(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/pjm/actual/today (SolarController.getTodaysSolarGeneration)"""
        path = "/solar/generation/pjm/actual/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_latest_solar_generation(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/pjm/actual/latestinterval (SolarController.getLatestSolarGeneration)"""
        path = "/solar/generation/pjm/actual/latestinterval"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_solar_generation_for_date(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/pjm/actual/date/{oprdate} (SolarController.getSolarGenerationForDate)"""
        path = f"/solar/generation/pjm/actual/date/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_most_solar_recent_forecast(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/pjm/forecast/today (SolarController.getMostSolarRecentForecast)"""
        path = "/solar/generation/pjm/forecast/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_most_recent_hourly_solar_btm(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/pjm/hourly/btm/forecast/current (SolarController.getMostRecentHourlySolarBtm)"""
        path = "/solar/generation/pjm/hourly/btm/forecast/current"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_most_recent_hourly_solar_forecast(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/pjm/hourly/rto/forecast/current (SolarController.getMostRecentHourlySolarForecast)"""
        path = "/solar/generation/pjm/hourly/rto/forecast/current"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_most_recent_met_hourly_solar_forecast(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/pjm/hourly/forecast/met/current (SolarController.getMostRecentMetHourlySolarForecast)"""
        path = "/solar/generation/pjm/hourly/forecast/met/current"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_forecast_avg_for_date_hour(self, oprdate: PathValue, oprhour: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/pjm/forecast/oprdate/oprhour/avg/{oprdate}/{oprhour} (SolarController.getForecastAvgForDateHour)"""
        path = f"/solar/generation/pjm/forecast/oprdate/oprhour/avg/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('oprhour', oprhour)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_last_forecast_for_opr_date(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/pjm/forecast/last/oprdate/{oprdate} (SolarController.getLastForecastForOprDate)"""
        path = f"/solar/generation/pjm/forecast/last/oprdate/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_met_last_forecast_for_opr_date(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/pjm/forecast/met/last/oprdate/{oprdate} (SolarController.getMetLastForecastForOprDate)"""
        path = f"/solar/generation/pjm/forecast/met/last/oprdate/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_met_last_forecast_for_opr_date_csv(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/pjm/forecast/met/last/oprdate/{oprdate}/csv (SolarController.getMetLastForecastForOprDateCSV)"""
        path = f"/solar/generation/pjm/forecast/met/last/oprdate/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_gbe_last_forecast_for_opr_date_csv(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/pjm/forecast/gbe/last/oprdate/{oprdate}/csv (SolarController.getGBELastForecastForOprDateCSV)"""
        path = f"/solar/generation/pjm/forecast/gbe/last/oprdate/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_pjm_actual_for_opr_date_csv(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/pjm/actual/5min/{oprdate}/csv (SolarController.getPJMActualForOprDateCSV)"""
        path = f"/solar/generation/pjm/actual/5min/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_pjm_last_forecast_for_opr_date_csv(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/pjm/forecast/5min/{oprdate}/csv (SolarController.getPJMLastForecastForOprDateCSV)"""
        path = f"/solar/generation/pjm/forecast/5min/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_pjm_actual_for_opr_date_hourly_csv(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/pjm/actual/hourly/{oprdate}/csv (SolarController.getPJMActualForOprDateHourlyCSV)"""
        path = f"/solar/generation/pjm/actual/hourly/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_pjm_last_forecast_for_opr_date_with_offset_csv(self, oprdate: PathValue, offset: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/pjm/forecast/hourly/{oprdate}/{offset}/csv (SolarController.getPJMLastForecastForOprDateWithOffsetCSV)"""
        path = f"/solar/generation/pjm/forecast/hourly/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('offset', offset)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_pjm_last_forecast_for_opr_date_latest_csv(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/pjm/forecast/hourly/{oprdate}/csv (SolarController.getPJMLastForecastForOprDateLatestCSV)"""
        path = f"/solar/generation/pjm/forecast/hourly/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_yesterdays_forecast_for_opr_date(self, forecastdate: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/pjm/forecast/publishedon/forecastdate/oprdate/{forecastdate}/{oprdate} (SolarController.getYesterdaysForecastForOprDate)"""
        path = f"/solar/generation/pjm/forecast/publishedon/forecastdate/oprdate/{self._serialize_path_value('forecastdate', forecastdate)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_yesterdays_meteologica_forecast_for_opr_date(self, forecastdate: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/pjm/forecast/met/publishedon/forecastdate/oprdate/{forecastdate}/{oprdate} (SolarController.getYesterdaysMeteologicaForecastForOprDate)"""
        path = f"/solar/generation/pjm/forecast/met/publishedon/forecastdate/oprdate/{self._serialize_path_value('forecastdate', forecastdate)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_most_solar_recent_btm(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/pjm/btm/today (SolarController.getMostSolarRecentBtm)"""
        path = "/solar/generation/pjm/btm/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_btm_avg_for_date_hour(self, oprdate: PathValue, oprhour: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/pjm/btm/oprdate/oprhour/avg/{oprdate}/{oprhour} (SolarController.getBtmAvgForDateHour)"""
        path = f"/solar/generation/pjm/btm/oprdate/oprhour/avg/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('oprhour', oprhour)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_solar_btm_for_date(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/pjm/btm/last/oprdate/{oprdate} (SolarController.getSolarBtmForDate)"""
        path = f"/solar/generation/pjm/btm/last/oprdate/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_yesterdays_btm_for_opr_date(self, forecastdate: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/pjm/btm/publishedon/forecastdate/oprdate/{forecastdate}/{oprdate} (SolarController.getYesterdaysBtmForOprDate)"""
        path = f"/solar/generation/pjm/btm/publishedon/forecastdate/oprdate/{self._serialize_path_value('forecastdate', forecastdate)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_forecast_deltas(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/pjm/forecast/deltas (SolarController.getForecastDeltas)"""
        path = "/solar/generation/pjm/forecast/deltas"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_behind_the_meter_deltas(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/pjm/btm/deltas (SolarController.getBehindTheMeterDeltas)"""
        path = "/solar/generation/pjm/btm/deltas"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_solar_rto_statistics_for_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/pjm/today/stats (SolarController.getSolarRtoStatisticsForToday)"""
        path = "/solar/generation/pjm/today/stats"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_solar_forecast_statistics_for_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/forecast/pjm/today/stats (SolarController.getSolarForecastStatisticsForToday)"""
        path = "/solar/forecast/pjm/today/stats"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_solar_btm_statistics_for_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/btm/pjm/today/stats (SolarController.getSolarBtmStatisticsForToday)"""
        path = "/solar/btm/pjm/today/stats"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_solar_max_curve_between_dates(self, startdate: PathValue, enddate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/pjm/max/hourly/{startdate}/{enddate} (SolarController.getSolarMaxCurveBetweenDates)"""
        path = f"/solar/generation/pjm/max/hourly/{self._serialize_path_value('startdate', startdate)}/{self._serialize_path_value('enddate', enddate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_miso_solar_gen_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/miso/today (SolarController.getMisoSolarGenToday)"""
        path = "/solar/generation/miso/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_miso_solar_gen_for_date(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/miso/{oprdate} (SolarController.getMisoSolarGenForDate)"""
        path = f"/solar/generation/miso/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_miso_solar_gen_for_date_csv(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/miso/{oprdate}/csv (SolarController.getMisoSolarGenForDateCSV)"""
        path = f"/solar/generation/miso/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_miso_solar_forecast_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/forecast/miso/da/today (SolarController.getMisoSolarForecastToday)"""
        path = "/solar/forecast/miso/da/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_miso_solar_forecast_for_opr_date(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/forecast/miso/da/{oprdate} (SolarController.getMisoSolarForecastForOprDate)"""
        path = f"/solar/forecast/miso/da/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_miso_solar_forecast_for_date_csv(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/forecast/miso/da/{oprdate}/csv (SolarController.getMisoSolarForecastForDateCSV)"""
        path = f"/solar/forecast/miso/da/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_todays_ercot_solar_generation(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/ercot/actual/today (SolarController.getTodaysErcotSolarGeneration)"""
        path = "/solar/generation/ercot/actual/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_solar_generation_actuals_for_date(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/ercot/actual/fordate/{oprdate} (SolarController.getSolarGenerationActualsForDate)"""
        path = f"/solar/generation/ercot/actual/fordate/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_solar_generation_hourly_for_date(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/ercot/hourly/fordate/{oprdate} (SolarController.getSolarGenerationHourlyForDate)"""
        path = f"/solar/generation/ercot/hourly/fordate/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_ercot_most_solar_recent_forecast(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/ercot/forecast/today (SolarController.getErcotMostSolarRecentForecast)"""
        path = "/solar/generation/ercot/forecast/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_ercot_reliability_solar_forecast(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/forecast/ercot/forecast/reliability/today (SolarController.getErcotReliabilitySolarForecast)"""
        path = "/solar/forecast/ercot/forecast/reliability/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_ercot_forecast_deltas(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/forecast/ercot/forecast/deltas (SolarController.getErcotForecastDeltas)"""
        path = "/solar/forecast/ercot/forecast/deltas"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_ercot_solar_rto_statistics_for_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/ercot/today/stats (SolarController.getErcotSolarRtoStatisticsForToday)"""
        path = "/solar/generation/ercot/today/stats"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_ercot_solar_forecast_statistics_for_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/forecast/ercot/today/stats (SolarController.getErcotSolarForecastStatisticsForToday)"""
        path = "/solar/forecast/ercot/today/stats"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_ercot_reliability_solar_forecast_stats(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/ercot/forecast/reliability/stats (SolarController.getErcotReliabilitySolarForecastStats)"""
        path = "/solar/ercot/forecast/reliability/stats"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def solar_get_miso_met_hourly_solar_forecast_for_opr_date(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /solar/generation/miso/hourly/forecast/met/fordate/{oprdate} (SolarController.getMisoMetHourlySolarForecastForOprDate)"""
        path = f"/solar/generation/miso/hourly/forecast/met/fordate/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # SynopticController
    def synoptic_get_hourly_actual(self, city: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /synoptic/actual/five-min/{city}/{oprdate} (SynopticController.getHourlyActual)"""
        path = f"/synoptic/actual/five-min/{self._serialize_path_value('city', city)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # TieFlowController
    def tie_flow_get_tie_flows(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /tieflows/pjm (TieFlowController.getTieFlows)"""
        path = "/tieflows/pjm"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def tie_flow_get_tie_flows_for_opr_date(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /tieflows/pjm/forOprDate/{oprdate} (TieFlowController.getTieFlowsForOprDate)"""
        path = f"/tieflows/pjm/forOprDate/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def tie_flow_get_current_pjm_tie_flows(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /tieflows/pjm/current (TieFlowController.getCurrentPJMTieFlows)"""
        path = "/tieflows/pjm/current"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def tie_flow_get_hourly_pjm_tie_flows(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /tieflows/hourly/pjm/{oprdate}/csv (TieFlowController.getHourlyPJMTieFlows)"""
        path = f"/tieflows/hourly/pjm/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def tie_flow_get_scheduled_tie_flows(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /tieflows/scheduled/pjm/{oprdate}/csv (TieFlowController.getScheduledTieFlows)"""
        path = f"/tieflows/scheduled/pjm/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def tie_flow_get_actual_tie_flows(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /tieflows/actual/pjm/{oprdate}/csv (TieFlowController.getActualTieFlows)"""
        path = f"/tieflows/actual/pjm/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def tie_flow_get_summary_of_real_time_tie_flows(self, region: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /tieflows/rt/{region}/{oprdate}/csv (TieFlowController.getSummaryOfRealTimeTieFlows)"""
        path = f"/tieflows/rt/{self._serialize_path_value('region', region)}/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def tie_flow_get_summary_of_day_tie_flows(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /tieflows/da/all/{oprdate}/csv (TieFlowController.getSummaryOfDayTieFlows)"""
        path = f"/tieflows/da/all/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def tie_flow_get_summary_of_day_tie_flows_2(self, region: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /tieflows/da/{region}/{oprdate}/csv (TieFlowController.getSummaryOfDayTieFlows)"""
        path = f"/tieflows/da/{self._serialize_path_value('region', region)}/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def tie_flow_get_flows_for(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """POST /tieflows/getFlowsFor/{oprdate} (TieFlowController.getFlowsFor)"""
        path = f"/tieflows/getFlowsFor/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("POST", path, params=query, parse_json=parse_json, **request_kwargs)

    def tie_flow_get_rti_flows_for(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """POST /tieflows/rti/getFlowsFor/{oprdate} (TieFlowController.getRTIFlowsFor)"""
        path = f"/tieflows/rti/getFlowsFor/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("POST", path, params=query, parse_json=parse_json, **request_kwargs)

    def tie_flow_get_day_ahead_flows_for(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """POST /tieflows/da/getFlowsFor/{oprdate} (TieFlowController.getDayAheadFlowsFor)"""
        path = f"/tieflows/da/getFlowsFor/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("POST", path, params=query, parse_json=parse_json, **request_kwargs)

    def tie_flow_get_nyiso_day_ahead_flows_for(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """POST /tieflows/da/nyiso/getFlowsFor/{oprdate} (TieFlowController.getNYISODayAheadFlowsFor)"""
        path = f"/tieflows/da/nyiso/getFlowsFor/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("POST", path, params=query, parse_json=parse_json, **request_kwargs)

    def tie_flow_get_miso_nsi_for(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /tieflows/miso/nsi/getFlowsFor/{oprdate} (TieFlowController.getMisoNSIFor)"""
        path = f"/tieflows/miso/nsi/getFlowsFor/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def tie_flow_get_pjm_rti_all_current_values(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /tieflows/pjm/rti/current/interval (TieFlowController.getPjmRtiAllCurrentValues)"""
        path = "/tieflows/pjm/rti/current/interval"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def tie_flow_get_pjm_rti_all_current_limit_of(self, limit: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /tieflows/pjm/rti/current/interval/limit/{limit} (TieFlowController.getPjmRtiAllCurrentLimitOf)"""
        path = f"/tieflows/pjm/rti/current/interval/limit/{self._serialize_path_value('limit', limit)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def tie_flow_get_pjm_rti_chart_data_for_interface(self, rtinterface: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /tieflows/pjm/rti/forday/{rtinterface}/{oprdate} (TieFlowController.getPjmRtiChartDataForInterface)"""
        path = f"/tieflows/pjm/rti/forday/{self._serialize_path_value('rtinterface', rtinterface)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def tie_flow_get_pjm_rti_chart_data_for_interface_forwarding(self, rtinterfaceP1: PathValue, rtinterfaceP2: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /tieflows/pjm/rti/forday/{rtinterfaceP1}/{rtinterfaceP2}/{oprdate} (TieFlowController.getPjmRtiChartDataForInterfaceForwarding)"""
        path = f"/tieflows/pjm/rti/forday/{self._serialize_path_value('rtinterfaceP1', rtinterfaceP1)}/{self._serialize_path_value('rtinterfaceP2', rtinterfaceP2)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def tie_flow_get_nerc_system_flows(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /tieflows/nerc/forday/{oprdate} (TieFlowController.getNercSystemFlows)"""
        path = f"/tieflows/nerc/forday/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def tie_flow_get_nerc_system_flows_for_id_day(self, id: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /tieflows/nerc/forday/{id}/{oprdate} (TieFlowController.getNercSystemFlowsForIdDay)"""
        path = f"/tieflows/nerc/forday/{self._serialize_path_value('id', id)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def tie_flow_get_net_tie_schedule_for(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /tieflows/pjm/da/totals/{oprdate} (TieFlowController.getNetTieScheduleFor)"""
        path = f"/tieflows/pjm/da/totals/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def tie_flow_get_net_tie_schedule_five_minute_for(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /tieflows/pjm/da/totals/fiveminutes/{oprdate} (TieFlowController.getNetTieScheduleFiveMinuteFor)"""
        path = f"/tieflows/pjm/da/totals/fiveminutes/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # TransmissionController
    def transmission_get_genscape_lines(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /transmission/genscape/get-lines/{oprdate} (TransmissionController.getGenscapeLines)"""
        path = f"/transmission/genscape/get-lines/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def transmission_get_genscape_line(self, lineId: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /transmission/genscape/get-lines/hourly/{lineId}/{oprdate}/csv (TransmissionController.getGenscapeLine)"""
        path = f"/transmission/genscape/get-lines/hourly/{self._serialize_path_value('lineId', lineId)}/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def transmission_get_genscape_lines_2(self, lineId: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /transmission/genscape/get-line/{lineId}/{oprdate} (TransmissionController.getGenscapeLines)"""
        path = f"/transmission/genscape/get-line/{self._serialize_path_value('lineId', lineId)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # WeatherController
    def weather_get_sunrise_sunset(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wx/sunrise-sunset/{oprdate} (WeatherController.getSunriseSunset)"""
        path = f"/wx/sunrise-sunset/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def weather_get_gbe_current(self, city: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wx/forecast/gbe/current/{city}/{oprdate} (WeatherController.getGbeCurrent)"""
        path = f"/wx/forecast/gbe/current/{self._serialize_path_value('city', city)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def weather_get_thirty_year_average(self, city: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wx/forecast/thirtyyearaverage/{city}/{oprdate} (WeatherController.getThirtyYearAverage)"""
        path = f"/wx/forecast/thirtyyearaverage/{self._serialize_path_value('city', city)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def weather_get_gbe_morning(self, city: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wx/forecast/gbe/morning/{city}/{oprdate} (WeatherController.getGbeMorning)"""
        path = f"/wx/forecast/gbe/morning/{self._serialize_path_value('city', city)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def weather_get_gbe_previous_day(self, city: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wx/forecast/gbe/previous-day/{city}/{oprdate} (WeatherController.getGbePreviousDay)"""
        path = f"/wx/forecast/gbe/previous-day/{self._serialize_path_value('city', city)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def weather_get_gbe_latest_high4_day(self, city: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wx/forecast/gbe/latest-high/{city}/{oprdate} (WeatherController.getGbeLatestHigh4Day)"""
        path = f"/wx/forecast/gbe/latest-high/{self._serialize_path_value('city', city)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def weather_get_gbe_latest_low4_day(self, city: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wx/forecast/gbe/latest-low/{city}/{oprdate} (WeatherController.getGbeLatestLow4Day)"""
        path = f"/wx/forecast/gbe/latest-low/{self._serialize_path_value('city', city)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def weather_get_wsi_current(self, city: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wx/forecast/wsi/current/{city}/{oprdate} (WeatherController.getWSICurrent)"""
        path = f"/wx/forecast/wsi/current/{self._serialize_path_value('city', city)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def weather_get_wsi_morning(self, city: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wx/forecast/wsi/morning/{city}/{oprdate} (WeatherController.getWSIMorning)"""
        path = f"/wx/forecast/wsi/morning/{self._serialize_path_value('city', city)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def weather_get_wsi_reliability(self, city: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wx/forecast/wsi/reliability/{city}/{oprdate} (WeatherController.getWSIReliability)"""
        path = f"/wx/forecast/wsi/reliability/{self._serialize_path_value('city', city)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def weather_get_wsi12z(self, city: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wx/forecast/wsi/12z/{city}/{oprdate} (WeatherController.getWSI12z)"""
        path = f"/wx/forecast/wsi/12z/{self._serialize_path_value('city', city)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def weather_get_wsi_cloud_cover(self, city: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wx/forecast/wsi/cloud-cover/{city}/{oprdate} (WeatherController.getWSICloudCover)"""
        path = f"/wx/forecast/wsi/cloud-cover/{self._serialize_path_value('city', city)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def weather_get_dtn_current(self, city: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wx/forecast/dtn/current/{city}/{oprdate} (WeatherController.getDTNCurrent)"""
        path = f"/wx/forecast/dtn/current/{self._serialize_path_value('city', city)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def weather_get_hourly_actual(self, city: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wx/actual/hourly/{city}/{oprdate} (WeatherController.getHourlyActual)"""
        path = f"/wx/actual/hourly/{self._serialize_path_value('city', city)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def weather_get_real_time_actual(self, city: PathValue, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wx/actual/real-time/{city}/{oprdate} (WeatherController.getRealTimeActual)"""
        path = f"/wx/actual/real-time/{self._serialize_path_value('city', city)}/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def weather_get_grid(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wx/grid (WeatherController.getGrid)"""
        path = "/wx/grid"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # WindController
    def wind_get_pjm_wind_generation(self, oprdate: PathValue, comparedate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/generation/pjm/{oprdate}/{comparedate} (WindController.getPJMWindGeneration)"""
        path = f"/wind/generation/pjm/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('comparedate', comparedate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_miso_wind_generation(self, oprdate: PathValue, comparedate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/generation/miso/{oprdate}/{comparedate} (WindController.getMISOWindGeneration)"""
        path = f"/wind/generation/miso/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('comparedate', comparedate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_pjm_previous_day_nine_wind_generation_forecast(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/generation/pjm/iso/9/{oprdate}/csv (WindController.getPJMPreviousDayNineWindGenerationForecast)"""
        path = f"/wind/generation/pjm/iso/9/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_pjm_previous_day_fifteen_wind_generation(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/generation/pjm/iso/15/{oprdate}/csv (WindController.getPJMPreviousDayFifteenWindGeneration)"""
        path = f"/wind/generation/pjm/iso/15/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_pjm_current_wind_generation_forecast(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/generation/pjm/iso/current/{oprdate}/csv (WindController.getPJMCurrentWindGenerationForecast)"""
        path = f"/wind/generation/pjm/iso/current/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_wsi_current_wind_generation_forecast(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/generation/pjm/wsi/current/{oprdate}/csv (WindController.getWSICurrentWindGenerationForecast)"""
        path = f"/wind/generation/pjm/wsi/current/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_miso_wind_gen_forecast_for_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/miso/iso/today (WindController.getMISOWindGenForecastForToday)"""
        path = "/wind/forecast/miso/iso/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_miso_wind_gen_list_for_an_opr_day(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/miso/iso/fordate/{oprdate} (WindController.getMisoWindGenListForAnOprDay)"""
        path = f"/wind/forecast/miso/iso/fordate/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_miso_wind_gen_forecast_for_now(self, oprdate: PathValue, oprhour: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/miso/iso/fordate/{oprdate}/{oprhour} (WindController.getMisoWindGenForecastForNow)"""
        path = f"/wind/forecast/miso/iso/fordate/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('oprhour', oprhour)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_wind_gen_forecast_stats_for_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/miso/iso/stats/today (WindController.getWindGenForecastStatsForToday)"""
        path = "/wind/forecast/miso/iso/stats/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_wind_gen_forecast_stats_for_date(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/miso/iso/stats/forDate/{oprdate} (WindController.getWindGenForecastStatsForDate)"""
        path = f"/wind/forecast/miso/iso/stats/forDate/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_miso_wind_gen_current(self, daysback: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/generation/miso/iso/previous/{daysback} (WindController.getMisoWindGenCurrent)"""
        path = f"/wind/generation/miso/iso/previous/{self._serialize_path_value('daysback', daysback)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_miso_wind_gen_for_opr_date(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/generation/miso/iso/current/{oprdate} (WindController.getMisoWindGenForOprDate)"""
        path = f"/wind/generation/miso/iso/current/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_miso_wind_gen_for_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/generation/miso/iso/current/today (WindController.getMisoWindGenForToday)"""
        path = "/wind/generation/miso/iso/current/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_miso_wind_gen_stats_for_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/generation/miso/iso/current/today/stats (WindController.getMisoWindGenStatsForToday)"""
        path = "/wind/generation/miso/iso/current/today/stats"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_miso_wsi_wind_gen_list_for_an_opr_day(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/miso/wsi/fordate/{oprdate} (WindController.getMisoWsiWindGenListForAnOprDay)"""
        path = f"/wind/forecast/miso/wsi/fordate/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_miso_wsi_best_morning_forecast_for_yesterday(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/miso/wsi/yesterdaymorning/today (WindController.getMisoWsiBestMorningForecastForYesterday)"""
        path = "/wind/forecast/miso/wsi/yesterdaymorning/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_miso_wsi_best_afternoon_forecast_for_yesterday(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/miso/wsi/yesterdayafternoon/today (WindController.getMisoWsiBestAfternoonForecastForYesterday)"""
        path = "/wind/forecast/miso/wsi/yesterdayafternoon/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_miso_wsi_wind_forecast_stats_for_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/generation/miso/wsi/current/today/stats (WindController.getMisoWsiWindForecastStatsForToday)"""
        path = "/wind/generation/miso/wsi/current/today/stats"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_miso_wsi_wind_stats_for_yesterday_morning_forecast(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/generation/miso/wsi/current/yesterdaymorning/stats (WindController.getMisoWsiWindStatsForYesterdayMorningForecast)"""
        path = "/wind/generation/miso/wsi/current/yesterdaymorning/stats"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_miso_wsi_wind_stats_for_yesterday_afternoon_forecast(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/generation/miso/wsi/current/yesterdayafternoon/stats (WindController.getMisoWsiWindStatsForYesterdayAfternoonForecast)"""
        path = "/wind/generation/miso/wsi/current/yesterdayafternoon/stats"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_wind_generation_for_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/generation/pjm/iso/current/today (WindController.getWindGenerationForToday)"""
        path = "/wind/generation/pjm/iso/current/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_hourly_wind_generation_for(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/generation/pjm/iso/hourly/{oprdate}/csv (WindController.getHourlyWindGenerationFor)"""
        path = f"/wind/generation/pjm/iso/hourly/{self._serialize_path_value('oprdate', oprdate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_wind_generation_for_opr_dates(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/generation/pjm/iso/fordate/{oprdate} (WindController.getWindGenerationForOprDates)"""
        path = f"/wind/generation/pjm/iso/fordate/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_wind_generation_for_opr_dates_five_minutes(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/generation/pjm/iso/fordate/fiveminutes/{oprdate} (WindController.getWindGenerationForOprDatesFiveMinutes)"""
        path = f"/wind/generation/pjm/iso/fordate/fiveminutes/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_pjm_generation_stats_for_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/generation/pjm/iso/current/today/stats (WindController.getPjmGenerationStatsForToday)"""
        path = "/wind/generation/pjm/iso/current/today/stats"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_pjm_wind5_min_forecast_for_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/pjm/iso/5min/today (WindController.getPjmWind5MinForecastForToday)"""
        path = "/wind/forecast/pjm/iso/5min/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_wind_forecast_between_opr_dates(self, startoprdate: PathValue, endoprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/pjm/iso/betweendates/{startoprdate}/{endoprdate} (WindController.getWindForecastBetweenOprDates)"""
        path = f"/wind/forecast/pjm/iso/betweendates/{self._serialize_path_value('startoprdate', startoprdate)}/{self._serialize_path_value('endoprdate', endoprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_best_morning_forecast_for_yesterday(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/pjm/iso/yesterdaymorning/today (WindController.getBestMorningForecastForYesterday)"""
        path = "/wind/forecast/pjm/iso/yesterdaymorning/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_percent_of_best_morning_forecast_for_yesterday(self, percent: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/pjm/iso/yesterdaymorning/percentage/{percent} (WindController.getPercentOfBestMorningForecastForYesterday)"""
        path = f"/wind/forecast/pjm/iso/yesterdaymorning/percentage/{self._serialize_path_value('percent', percent)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_best_afternoon_forecast_for_yesterday(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/pjm/iso/yesterdayafternoon/today (WindController.getBestAfternoonForecastForYesterday)"""
        path = "/wind/forecast/pjm/iso/yesterdayafternoon/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_pjm_wind_gen_stats_for_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/pjm/iso/current/today/stats (WindController.getPjmWindGenStatsForToday)"""
        path = "/wind/forecast/pjm/iso/current/today/stats"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_stats_for_yesterday_morning_forecast(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/pjm/iso/current/yesterdaymorning/stats (WindController.getStatsForYesterdayMorningForecast)"""
        path = "/wind/forecast/pjm/iso/current/yesterdaymorning/stats"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_stats_for_yesterday_afternoon_forecast(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/pjm/iso/current/yesterdayafternoon/stats (WindController.getStatsForYesterdayAfternoonForecast)"""
        path = "/wind/forecast/pjm/iso/current/yesterdayafternoon/stats"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_latest_pjm_wind_forecast_for(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/pjm/iso/latest/{oprdate} (WindController.getLatestPJMWindForecastFor)"""
        path = f"/wind/forecast/pjm/iso/latest/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_pjm_wind_gen_list_between_opr_dates(self, startoprdate: PathValue, endoprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/pjm/wsi/betweendates/{startoprdate}/{endoprdate} (WindController.getPjmWindGenListBetweenOprDates)"""
        path = f"/wind/forecast/pjm/wsi/betweendates/{self._serialize_path_value('startoprdate', startoprdate)}/{self._serialize_path_value('endoprdate', endoprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_pjm_best_morning_forecast_for_yesterday(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/pjm/wsi/yesterdaymorning/today (WindController.getPjmBestMorningForecastForYesterday)"""
        path = "/wind/forecast/pjm/wsi/yesterdaymorning/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_pjm_best_afternoon_forecast_for_yesterday(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/pjm/wsi/yesterdayafternoon/today (WindController.getPjmBestAfternoonForecastForYesterday)"""
        path = "/wind/forecast/pjm/wsi/yesterdayafternoon/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_pjm_wsi_wind_forecast_stats_for_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/generation/pjm/wsi/current/today/stats (WindController.getPjmWsiWindForecastStatsForToday)"""
        path = "/wind/generation/pjm/wsi/current/today/stats"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_pjm_wsi_wind_stats_for_yesterday_morning_forecast(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/generation/pjm/wsi/current/yesterdaymorning/stats (WindController.getPjmWsiWindStatsForYesterdayMorningForecast)"""
        path = "/wind/generation/pjm/wsi/current/yesterdaymorning/stats"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_pjm_wsi_wind_stats_for_yesterday_afternoon_forecast(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/generation/pjm/wsi/current/yesterdayafternoon/stats (WindController.getPjmWsiWindStatsForYesterdayAfternoonForecast)"""
        path = "/wind/generation/pjm/wsi/current/yesterdayafternoon/stats"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_pjm_wind_meteologica_forecast_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/pjm/meteologica/today (WindController.getPjmWindMeteologicaForecastToday)"""
        path = "/wind/forecast/pjm/meteologica/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_pjm_meteo_wind_gen_list_for_compare_date_morning(self, startoprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/pjm/meteologica/comparedate/{startoprdate}/1030 (WindController.getPjmMeteoWindGenListForCompareDateMorning)"""
        path = f"/wind/forecast/pjm/meteologica/comparedate/{self._serialize_path_value('startoprdate', startoprdate)}/1030"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_pjm_meteo_wind_gen_list_for_compare_date_afternoon(self, startoprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/pjm/meteologica/comparedate/{startoprdate}/1830 (WindController.getPjmMeteoWindGenListForCompareDateAfternoon)"""
        path = f"/wind/forecast/pjm/meteologica/comparedate/{self._serialize_path_value('startoprdate', startoprdate)}/1830"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_pjm_meteo_best_morning_forecast_for_yesterday(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/pjm/meteologica/yesterdaymorning/today (WindController.getPjmMeteoBestMorningForecastForYesterday)"""
        path = "/wind/forecast/pjm/meteologica/yesterdaymorning/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_pjm_meteo_best_afternoon_forecast_for_yesterday(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/pjm/meteologica/yesterdayafternoon/today (WindController.getPjmMeteoBestAfternoonForecastForYesterday)"""
        path = "/wind/forecast/pjm/meteologica/yesterdayafternoon/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_latest_pjm_meteo_for_opr_date_rto(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/pjm/meteologica/latest/rto/{oprdate} (WindController.getLatestPjmMeteoForOprDate_RTO)"""
        path = f"/wind/forecast/pjm/meteologica/latest/rto/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_latest_pjm_meteo_for_opr_date_west(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/pjm/meteologica/latest/west/{oprdate} (WindController.getLatestPjmMeteoForOprDate_WEST)"""
        path = f"/wind/forecast/pjm/meteologica/latest/west/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_latest_pjm_meteo_for_opr_date_mida(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/pjm/meteologica/latest/mida/{oprdate} (WindController.getLatestPjmMeteoForOprDate_MIDA)"""
        path = f"/wind/forecast/pjm/meteologica/latest/mida/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_latest_pjm_meteo_for_opr_date_south(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/pjm/meteologica/latest/south/{oprdate} (WindController.getLatestPjmMeteoForOprDate_SOUTH)"""
        path = f"/wind/forecast/pjm/meteologica/latest/south/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_spp_wind_actuals_for_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/spp/iso/current/today (WindController.getSppWindActualsForToday)"""
        path = "/wind/forecast/spp/iso/current/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_wind_actuals_for_opr_date(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/spp/iso/fordate/{oprdate} (WindController.getWindActualsForOprDate)"""
        path = f"/wind/forecast/spp/iso/fordate/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_spp_wind_st_forecast_for_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/spp/iso/stforecast/today (WindController.getSppWindStForecastForToday)"""
        path = "/wind/forecast/spp/iso/stforecast/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_wind_st_forecast_for_date(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/spp/iso/stforecast/fordate/{oprdate} (WindController.getWindStForecastForDate)"""
        path = f"/wind/forecast/spp/iso/stforecast/fordate/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_spp_wind_mt_forecast_for_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/spp/iso/mtforecast/today (WindController.getSppWindMtForecastForToday)"""
        path = "/wind/forecast/spp/iso/mtforecast/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_wind_mt_forecast_for_date(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/spp/iso/mtforecast/fordate/{oprdate} (WindController.getWindMtForecastForDate)"""
        path = f"/wind/forecast/spp/iso/mtforecast/fordate/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_spp_wind_yesterdays_mt_forecast_for_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/spp/iso/mtforecast/yesterday/fortoday (WindController.getSppWindYesterdaysMtForecastForToday)"""
        path = "/wind/forecast/spp/iso/mtforecast/yesterday/fortoday"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_spp_wind_gen_stats_for_actuals_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/spp/iso/current/stats/actuals/today (WindController.getSppWindGenStatsForActualsToday)"""
        path = "/wind/forecast/spp/iso/current/stats/actuals/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_spp_wind_gen_stats_for_short_term_forecast_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/spp/iso/current/stats/stforecast/today (WindController.getSppWindGenStatsForShortTermForecastToday)"""
        path = "/wind/forecast/spp/iso/current/stats/stforecast/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_spp_wind_gen_stats_for_mid_term_forecast_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/spp/iso/current/stats/mtforecast/today (WindController.getSppWindGenStatsForMidTermForecastToday)"""
        path = "/wind/forecast/spp/iso/current/stats/mtforecast/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_ercot_wind_actuals_for_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/generation/ercot/iso/current/today (WindController.getErcotWindActualsForToday)"""
        path = "/wind/generation/ercot/iso/current/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_ercot_wind_actuals_for_date(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/generation/ercot/iso/forDate/{oprdate} (WindController.getErcotWindActualsForDate)"""
        path = f"/wind/generation/ercot/iso/forDate/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_ercot_wind_gen_stats_for_actuals_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/generation/ercot/iso/current/stats/actuals/today (WindController.getErcotWindGenStatsForActualsToday)"""
        path = "/wind/generation/ercot/iso/current/stats/actuals/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_ercot_wind_gen_stats_for_actuals_for_date(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/generation/ercot/iso/current/stats/actuals/forDate/{oprdate} (WindController.getErcotWindGenStatsForActualsForDate)"""
        path = f"/wind/generation/ercot/iso/current/stats/actuals/forDate/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_ercot_wind_forecast_for_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/ercot/iso/current/today (WindController.getErcotWindForecastForToday)"""
        path = "/wind/forecast/ercot/iso/current/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_ercot_wind_yesterday_mornings_forecast_for_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/ercot/iso/yesterdaymorning/fortoday (WindController.getErcotWindYesterdayMorningsForecastForToday)"""
        path = "/wind/forecast/ercot/iso/yesterdaymorning/fortoday"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_ercot_wind_yesterday_mornings_forecast_for_date(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/ercot/iso/yesterdaymorning/fordate/{oprdate} (WindController.getErcotWindYesterdayMorningsForecastForDate)"""
        path = f"/wind/forecast/ercot/iso/yesterdaymorning/fordate/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_ercot_wind_yesterdays_forecast_for_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/ercot/iso/Reliability/fortoday (WindController.getErcotWindYesterdaysForecastForToday)"""
        path = "/wind/forecast/ercot/iso/Reliability/fortoday"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_ercot_wind_yesterdays_forecast_for_date(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/ercot/iso/Reliability/fordate/{oprdate} (WindController.getErcotWindYesterdaysForecastForDate)"""
        path = f"/wind/forecast/ercot/iso/Reliability/fordate/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_ercot_wind_forecast_stats_for_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/ercot/iso/stats/actuals/today (WindController.getErcotWindForecastStatsForToday)"""
        path = "/wind/forecast/ercot/iso/stats/actuals/today"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_reliability_forecast_stats_for_today(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/ercot/iso/Reliability/stats/fortoday (WindController.getReliabilityForecastStatsForToday)"""
        path = "/wind/forecast/ercot/iso/Reliability/stats/fortoday"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_yesterdays_forecast_stats_for_date(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/ercot/iso/Reliability/stats/fordate/{oprdate} (WindController.getYesterdaysForecastStatsForDate)"""
        path = f"/wind/forecast/ercot/iso/Reliability/stats/fordate/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_yesterdays_best_morning_forecast_stats_for_date(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/ercot/iso/bestmorning/stats/fordate/{oprdate} (WindController.getYesterdaysBestMorningForecastStatsForDate)"""
        path = f"/wind/forecast/ercot/iso/bestmorning/stats/fordate/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_best_morning_forecast_stats_for_date(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/ercot/iso/bestmorning/stats/fortoday (WindController.getBestMorningForecastStatsForDate)"""
        path = "/wind/forecast/ercot/iso/bestmorning/stats/fortoday"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_ercot_wind_forecast_deltas(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/ercot/forecast/deltas (WindController.getErcotWindForecastDeltas)"""
        path = "/wind/forecast/ercot/forecast/deltas"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_miso_meteo_wind_forecast_for_opr_date(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/miso/meteologica/fordate/{oprdate} (WindController.getMisoMeteoWindForecastForOprDate)"""
        path = f"/wind/forecast/miso/meteologica/fordate/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_miso_meteo_best_morning_forecast_for_opr_date(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/miso/meteologica/bestmorning/fordate/{oprdate} (WindController.getMisoMeteoBestMorningForecastForOprDate)"""
        path = f"/wind/forecast/miso/meteologica/bestmorning/fordate/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_miso_meteo_best_afternoon_forecast_for_opr_date(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/miso/meteologica/bestafternoon/fordate/{oprdate} (WindController.getMisoMeteoBestAfternoonForecastForOprDate)"""
        path = f"/wind/forecast/miso/meteologica/bestafternoon/fordate/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_miso_wsi_best_morning_forecast_for_yesterday_2(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/miso/wsi/yesterdaymorning/{oprdate} (WindController.getMisoWsiBestMorningForecastForYesterday)"""
        path = f"/wind/forecast/miso/wsi/yesterdaymorning/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def wind_get_miso_wsi_best_afternoon_forecast_for_yesterday_2(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /wind/forecast/miso/wsi/yesterdayafternoon/{oprdate} (WindController.getMisoWsiBestAfternoonForecastForYesterday)"""
        path = f"/wind/forecast/miso/wsi/yesterdayafternoon/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)


    # YesLpiRtController
    def yes_lpi_rt_get_plant_list(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/yeslpi/plantinfo/all (YesLpiRtController.getPlantList)"""
        path = "/generation/yeslpi/plantinfo/all"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def yes_lpi_rt_get_lasthours_interval_set(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/yesLpi/fiveminute/lastHoursintervals (YesLpiRtController.getLasthoursIntervalSet)"""
        path = "/generation/yesLpi/fiveminute/lastHoursintervals"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def yes_lpi_rt_get_intervals_for_opr_date(self, objectid: PathValue, startdate: PathValue, enddate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/yesLpi/fiveminute/allintervals/{objectid}/{startdate}/{enddate} (YesLpiRtController.getIntervalsForOprDate)"""
        path = f"/generation/yesLpi/fiveminute/allintervals/{self._serialize_path_value('objectid', objectid)}/{self._serialize_path_value('startdate', startdate)}/{self._serialize_path_value('enddate', enddate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def yes_lpi_rt_get_all_one_minute_plant_intervals_between(self, startTimestamp: PathValue, endTimestamp: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/yesLpi/plant/oneMinute/allintervalsBetween/{startTimestamp}/{endTimestamp} (YesLpiRtController.getAllOneMinutePlantIntervalsBetween)"""
        path = f"/generation/yesLpi/plant/oneMinute/allintervalsBetween/{self._serialize_path_value('startTimestamp', startTimestamp)}/{self._serialize_path_value('endTimestamp', endTimestamp)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def yes_lpi_rt_get_all_measurements_for(self, oprdate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/yesLpi/hourly/{oprdate} (YesLpiRtController.getAllMeasurementsFor)"""
        path = f"/generation/yesLpi/hourly/{self._serialize_path_value('oprdate', oprdate)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def yes_lpi_rt_get_unique_message_time_frame_list(self, oprdate: PathValue, yesObjectId: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/yesLpi/hourly/{oprdate}/{yesObjectId} (YesLpiRtController.getUniqueMessageTimeFrameList)"""
        path = f"/generation/yesLpi/hourly/{self._serialize_path_value('oprdate', oprdate)}/{self._serialize_path_value('yesObjectId', yesObjectId)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def yes_lpi_rt_get_gbe_lpi_transmission_lines(self, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/yesLpi/transmissionLine (YesLpiRtController.getGbeLpiTransmissionLines)"""
        path = "/generation/yesLpi/transmissionLine"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def yes_lpi_rt_get_gbe_lpi_transmission_lines_last_intervals(self, startTimestamp: PathValue, endTimestamp: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/yesLpi/transmission/oneMinute/intervalsBetween/{startTimestamp}/{endTimestamp} (YesLpiRtController.getGbeLpiTransmissionLinesLastIntervals)"""
        path = f"/generation/yesLpi/transmission/oneMinute/intervalsBetween/{self._serialize_path_value('startTimestamp', startTimestamp)}/{self._serialize_path_value('endTimestamp', endTimestamp)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def yes_lpi_rt_get_gbe_lpi_transmission_line_intervals_between(self, objectid: PathValue, startTimestamp: PathValue, endTimestamp: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/yesLpi/transmission/oneMinute/intervalsBetween/{objectid}/{startTimestamp}/{endTimestamp} (YesLpiRtController.getGbeLpiTransmissionLineIntervalsBetween)"""
        path = f"/generation/yesLpi/transmission/oneMinute/intervalsBetween/{self._serialize_path_value('objectid', objectid)}/{self._serialize_path_value('startTimestamp', startTimestamp)}/{self._serialize_path_value('endTimestamp', endTimestamp)}"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)

    def yes_lpi_rt_get_hourly_generation_from_lmpcsv(self, objectid: PathValue, oprDate: PathValue, *, query: QueryParams = None, parse_json: bool = True, **request_kwargs: Any) -> Any:
        """GET /generation/yesLpi/hourly/{objectid}/{oprDate}/csv (YesLpiRtController.getHourlyGenerationFromLMPCSV)"""
        path = f"/generation/yesLpi/hourly/{self._serialize_path_value('objectid', objectid)}/{self._serialize_path_value('oprDate', oprDate)}/csv"
        return self._request("GET", path, params=query, parse_json=parse_json, **request_kwargs)
