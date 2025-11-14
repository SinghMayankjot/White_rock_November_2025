package com.gbe.mimir.controller;

import com.gbe.mimir.home.LoadCurve;
import com.gbe.mimir.home.LoadCurveEnvelope;
import com.gbe.mimir.ieso.home.IesoLoadHome;
import org.apache.log4j.Logger;
import org.joda.time.format.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.Map;

@RestController
public class IesoController {

    private Logger log = Logger.getLogger(IesoController.class);
    private IesoLoadHome iesoLoadHome;

    /** Rest API endpoints */
    /** Method retrieves real time 5 min load provided by IESO
     * @param oprdate - path param that represents the date in MMddyyyy format
     * Optional request parameters: oprHour=<1–24>, location=<text>
     * @return LoadCurveEnvelope that contains day worth of data to display in the
     */
    @RequestMapping(value = "/load/ieso/actual/{oprdate}", method = RequestMethod.GET, produces = "application/json")
    public LoadCurveEnvelope getIesoActual(
            @PathVariable String oprdate,
            @RequestParam(value = "oprHour", required = false) Integer oprHour,
            @RequestParam(value = "location", required = false) String location
    ) {
        LoadCurveEnvelope re = new LoadCurveEnvelope();
        try {
            // parse incoming date (MMddyyyy → Date)
            Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
            Map<String, LoadCurve> payload = iesoLoadHome.getIesoActualLoad(date, oprHour, location);
            re.setLoadCurves(payload);
        } catch (Exception e) {
            log.error("Error fetching IESO 5-min load for " + oprdate, e);
        }
        return re;
    }

    /** Method retrieves load (demand) forecast provided by IESO
     * @param oprdate - path param that represents the date in MMddyyyy format
     * Optional request parameters: oprHour=<1–24>, location=<text>, fromTimestamp=2025-06-26 00:00:00, toTimestamp=2025-06-26 23:59:59
     * @return LoadCurveEnvelope that contains day worth of data to display in the
     */
    @RequestMapping(value = "/load/ieso/demand-forecast/{oprdate}", method = RequestMethod.GET, produces = "application/json")
    public LoadCurveEnvelope getIesoDemandForecast(
            @PathVariable String oprdate,
            @RequestParam(value = "oprHour", required = false) Integer oprHour,
            @RequestParam(value = "location", required = false) String location,
            @RequestParam(value = "fromTimestamp", required = false) String fromTimestamp,      // Expects value as 2024-07-01 00:30:00
            @RequestParam(value = "toTimestamp", required = false) String toTimestamp           // Expects value as 2024-07-01 23:35:55
    ) {
        LoadCurveEnvelope re = new LoadCurveEnvelope();
        try {
            Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
            Map<String, LoadCurve> payload = iesoLoadHome.getIesoDemandForecastLoad(date, oprHour, location, fromTimestamp, toTimestamp);
            re.setLoadCurves(payload);
        } catch (Exception e) {
            log.error("Error fetching IESO Demand Forecast " + oprdate, e);
        }

        return re;
    }

    /** Method retrieves load (calculated market demand) forecast provided by IESO
     * @param oprdate - path param that represents the date in MMddyyyy format
     * Optional request parameters: oprHour=<1–24>, location=<text>, fromTimestamp=2025-06-26 00:00:00, toTimestamp=2025-06-26 23:59:59
     * @return LoadCurveEnvelope that contains day worth of data to display in the
     */
    @RequestMapping(value = "/load/ieso/market-demand-forecast/{oprdate}", method = RequestMethod.GET, produces = "application/json")
    public LoadCurveEnvelope getIesoMarketDemandForecast(
            @PathVariable String oprdate,
            @RequestParam(value = "oprHour", required = false) Integer oprHour,
            @RequestParam(value = "location", required = false) String location,
            @RequestParam(value = "fromTimestamp", required = false) String fromTimestamp,      // Expects value as 2024-07-01 00:30:00
            @RequestParam(value = "toTimestamp", required = false) String toTimestamp           // Expects value as 2024-07-01 23:35:55
    ) {
        LoadCurveEnvelope re = new LoadCurveEnvelope();
        try {
            Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
            Map<String, LoadCurve> payload = iesoLoadHome.getIesoMarketDemandForecastLoad(date, oprHour, location, fromTimestamp, toTimestamp);
            re.setLoadCurves(payload);
        } catch (Exception e) {
            log.error("Error fetching IESO Market Demand Forecast " + oprdate, e);
        }

        return re;
    }

    /** Method retrieves load (demand) forecast provided by TESLA
     * @param oprdate - path param that represents the date in MMddyyyy format
     * Optional request parameters: oprHour=<1–24>, location=<text>, fromTimestamp=2025-06-26 00:00:00, toTimestamp=2025-06-26 23:59:59
     * @return LoadCurveEnvelope that contains day worth of data to display in the
     */
    @RequestMapping(value = "/load/ieso/tesla/forecast/{oprdate}", method = RequestMethod.GET, produces = "application/json")
    public LoadCurveEnvelope getIesoTeslaForecast(
            @PathVariable String oprdate,
            @RequestParam(value = "oprHour", required = false) Integer oprHour,
            @RequestParam(value = "location", required = false) String location,
            @RequestParam(value = "fromTimestamp", required = false) String fromTimestamp,      // Expects value as 2024-07-01 00:30:00
            @RequestParam(value = "toTimestamp", required = false) String toTimestamp           // Expects value as 2024-07-01 23:35:55
    ) {
        LoadCurveEnvelope re = new LoadCurveEnvelope();
        try {
            Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
            Map<String, LoadCurve> payload = iesoLoadHome.getIesoTeslaForecastLoad(date, oprHour, location, fromTimestamp, toTimestamp);
            re.setLoadCurves(payload);
        } catch (Exception e) {
            log.error("Error fetching IESO Tesla Forecast " + oprdate, e);
        }

        return re;
    }

    /** Method retrieves load (demand) forecast provided by METEOLOGICA
     * @param oprdate - path param that represents the date in MMddyyyy format
     * Optional request parameters: oprHour=<1–24>, location=<text>, fromTimestamp=2025-06-26 00:00:00, toTimestamp=2025-06-26 23:59:59
     * @return LoadCurveEnvelope that contains day worth of data to display in the
     */
    @RequestMapping(value = "/load/ieso/meteologica/forecast/{oprdate}", method = RequestMethod.GET, produces = "application/json")
    public LoadCurveEnvelope getIesoMeteologicaForecast(
            @PathVariable String oprdate,
            @RequestParam(value = "oprHour", required = false) Integer oprHour,
            @RequestParam(value = "location", required = false) String location,
            @RequestParam(value = "fromTimestamp", required = false) String fromTimestamp,      // Expects value as 2024-07-01 00:30:00
            @RequestParam(value = "toTimestamp", required = false) String toTimestamp           // Expects value as 2024-07-01 23:35:55
    ) {
        LoadCurveEnvelope re = new LoadCurveEnvelope();
        try {
            Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
            Map<String, LoadCurve> payload = iesoLoadHome.getIesoMeteologicaForecastLoad(date, oprHour, location, fromTimestamp, toTimestamp);
            re.setLoadCurves(payload);
        } catch (Exception e) {
            log.error("Error fetching IESO Meteologica Forecast " + oprdate, e);
        }

        return re;
    }

    /** Setters */
    public void setIesoLoadHome(IesoLoadHome iesoLoadHome) {
        this.iesoLoadHome = iesoLoadHome;
    }
}