package com.gbe.mimir.controller;

import java.util.Date;
import java.util.Map;

import org.apache.log4j.Logger;
import org.joda.time.LocalDate;
import org.joda.time.LocalDateTime;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.gbe.mimir.ercot.home.ErcotHome;
import com.gbe.mimir.home.LoadCurve;
import com.gbe.mimir.home.LoadCurveEnvelope;

@RestController
public class ErcotController {
	private Logger log = Logger.getLogger(getClass());
	private DateTimeFormatter mimirDatePattern = DateTimeFormat.forPattern("MMddyyyy");

	private ErcotHome ercotHome;

	@RequestMapping(value ={ "/load/ercot/fiveMinuteActuals/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getErcotFiveMinuteLoad(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try {
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = ercotHome.getFiveMinuteLoadActuals(date);
			re.setLoadCurves(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}
	@RequestMapping(value ={ "/load/ercot/actual/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getErcotActualLoad(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try {
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = ercotHome.getLoadActuals(date);
			re.setLoadCurves(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}
	@RequestMapping(value ={ "/load/ercot/tesla/{wx}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getErcotTeslaWxLoadForecast(@PathVariable String wx, @PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try {
			wx = wx.toUpperCase();
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = ercotHome.getTeslaForecast(wx, date);
			re.setLoadCurves(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}
	@RequestMapping(value ={ "/load/ercot/tesla/original/{wx}/{forecastdate}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getErcotTeslaOriginalWxLoadForecast(@PathVariable String wx, @PathVariable String forecastdate,@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try {
			wx = wx.toUpperCase();
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			LocalDate forecastDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(forecastdate);
			LocalDateTime endForecastTimestamp = new LocalDateTime(forecastDate.toDate()).plusDays(1).minusSeconds(1);
			Map<String, LoadCurve> payload = ercotHome.getTeslaBestForecast(wx, forecastDate.toDate(), endForecastTimestamp.toDate(), date);
			re.setLoadCurves(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}
	@RequestMapping(value ={ "/load/ercot/forecast/5min/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getErcot5MinLoadForecast(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try {
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = ercotHome.getErcotFiveMinuteLoadForecast(date);
			re.setLoadCurves(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}
	@RequestMapping(value ={ "/load/ercot/forecast/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getErcotLoadForecast(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try {
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = ercotHome.getErcotForecast(date);
			re.setLoadCurves(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}
	@RequestMapping(value ={ "/load/ercot/original/forecast/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getErcotDaLoadForecast(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try {
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = ercotHome.getErcotOriginalLoadForecast(date);
			re.setLoadCurves(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}
	/*
	 * Meteologica
	 */
	@RequestMapping(value = "/load/ercot/forecast/meteologica/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getErcotMeteological(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try {
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = ercotHome.getLatestMeteologicaForecast(date);
			re.setLoadCurves(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}
	@RequestMapping(value = "/load/ercot/forecast/meteologica/original/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getErcotMeteologicalOriginal(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try {
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = ercotHome.getMeteologicaOriginalForecast(date);
			re.setLoadCurves(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}
	public void setErcotHome(ErcotHome ercotHome) {
		this.ercotHome = ercotHome;
	}
}
