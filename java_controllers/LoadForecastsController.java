package com.gbe.mimir.controller;

import java.io.IOException;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;
import org.joda.time.LocalDate;
import org.joda.time.LocalDateTime;
import org.joda.time.format.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.gbe.mimir.home.ForecastChangeEnvelope;
import com.gbe.mimir.home.ForecastHourlyChanges;
import com.gbe.mimir.home.GBEPJMLoadForecastHome;
import com.gbe.mimir.home.Load;
import com.gbe.mimir.home.LoadCurve;
import com.gbe.mimir.home.LoadCurveEnvelope;
import com.gbe.mimir.home.LoadForecastRtCompareDto;
import com.gbe.mimir.home.MISOLoadForecastHome;
import com.gbe.mimir.home.MisoTeslaForecastHome;
import com.gbe.mimir.home.NYISODayAheadLoadForecastHome;
import com.gbe.mimir.home.NYISOLoadForecastHome;
import com.gbe.mimir.home.NYISOTeslaForecastHome;
import com.gbe.mimir.home.NodalHome;
import com.gbe.mimir.home.PJMDAForecastHome;
import com.gbe.mimir.home.PJMLoadForecastHome;
import com.gbe.mimir.home.PJMNode;
import com.gbe.mimir.home.PJMPRTForecastHome;
import com.gbe.mimir.home.PJMTeslaForecastHome;
import com.gbe.mimir.home.PjmForecastNames;
import com.gbe.mimir.home.TeslaInternalModelHome;
import com.gbe.mimir.load.home.ForecastTimestampDto;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;

@RestController
public class LoadForecastsController {
	private PJMLoadForecastHome pjmLoadForecastHome;
	private PJMTeslaForecastHome teslaHome;
	private PJMPRTForecastHome prtHome;
	private PJMDAForecastHome pjmDAHome;
	private GBEPJMLoadForecastHome gbePJMForecastHome;
	private TeslaInternalModelHome teslaInternalModelHome;
	private NodalHome nodalHome;

	private MISOLoadForecastHome misoLoadForecastHome;
	private MisoTeslaForecastHome misoTeslaForecastHome;

	private NYISOLoadForecastHome nyisoLoadForecastHome;
	private NYISODayAheadLoadForecastHome nyisoDAHome;
	private NYISOTeslaForecastHome nyisoTeslaForecastHome;

	private Logger log = Logger.getLogger(LoadForecastsController.class);

	private LocalDate epoch = new LocalDate(2019,3,15);

	public LoadForecastsController() {

	}

	@RequestMapping(value = "/load/pjm/iso/current/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getCurrentLoad(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try{
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = pjmLoadForecastHome.getMostRecentForecast(date);
			re.setLoadCurves(payload);
		}catch(Exception e){
			log.error(e);
		}
		return re;
	}


	@RequestMapping(value = "/load/pjm/iso/original/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getOriginalLoad(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try {
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = pjmLoadForecastHome.getOriginalForecast(date);
			re.setLoadCurves(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}


	@RequestMapping(value = "/load/pjm/iso/last/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getLastLoad(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try {
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = pjmLoadForecastHome.getLastForecast(date);
			re.setLoadCurves(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}

	@RequestMapping(value = "/load/pjm/iso/changes/{regionkey}/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public ForecastChangeEnvelope getISOChanges(@PathVariable String regionkey,@PathVariable String oprdate){
		ForecastChangeEnvelope re = new ForecastChangeEnvelope();
		try {
			PJMNode pjmNode = nodalHome.getLookupMap().get(regionkey.toUpperCase());
			if(pjmNode == null){
				return re;
			}
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			List<ForecastHourlyChanges> payload = pjmLoadForecastHome.getChanges(date, pjmNode);
			re.setPayload(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}
	@RequestMapping(value = "/load/pjm/changes/{forecast}/{regionkey}/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public ForecastChangeEnvelope getPrtChanges(@PathVariable String forecast, @PathVariable String regionkey,@PathVariable String oprdate){
		ForecastChangeEnvelope re = new ForecastChangeEnvelope();
		try {
			PjmForecastNames forecastEnum = PjmForecastNames.valueOf(forecast.toUpperCase());
			if (forecastEnum == null) {
				log.error(String.format("getForecastEnum(%s) does not match any of prt, dtn, teslagbe, teslamda, wsi, teslaensemble",forecast));
				return re;
			}

			PJMNode pjmNode = nodalHome.getLookupMap().get(regionkey.toUpperCase());
			if(pjmNode == null){
				log.error(String.format("could find PjmNode for regionKey %s in lookup",regionkey.toUpperCase()));
				return re;
			}
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			List<ForecastHourlyChanges> payload = pjmLoadForecastHome.getNonIsoForecastChanges(forecastEnum, date, pjmNode);
			re.setPayload(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}
	@RequestMapping(value = "/load/pjm/changes/forecastTimestamps", method = RequestMethod.GET, produces = "application/json")
	public List<ForecastTimestampDto> getLatestTeslaForecastTimestamps() {
		return pjmLoadForecastHome.getLatestTeslaForecastTimestamps();
	}
	@RequestMapping(value = "/load/pjm/iso/current/five-minute/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getAllISOFiveMinuteLoad(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try{
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> mostRecentFiveMinuteLoadForecast = pjmLoadForecastHome.getMostRecentFiveMinuteLoadForecast(date);
			re.setLoadCurves(mostRecentFiveMinuteLoadForecast);
		}catch(Exception e){
			log.error(e);
		}
		return re;
	}

	@RequestMapping(value = "/load/pjm/prt/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getPJMPRTLoad(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try {
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = getPrtHome().getPRTForecast(date);
			re.setLoadCurves(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}

	@RequestMapping(value = "/load/pjm/prt/addlosses/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public List<Load> getPJMPRTForecastWithLosses(@PathVariable String oprdate){
		try {
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			List<Load> payload = getPrtHome().getPRTForecastAdjusted(date,"Western Region",null);
			return payload;
		} catch (Exception e) {
			log.error(e);
		}
		return Collections.emptyList();
	}

	//
	@RequestMapping(value = "/load/pjm/tesla/mda/current/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getPJMTeslaMDAForecast(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try {
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = getTeslaHome().getTeslaForecast(date);
			re.setLoadCurves(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}
	@RequestMapping(value = "/load/pjm/tesla/mda/original/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getPJMTeslaMDAOriginalForecast(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try {
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = getTeslaHome().getTeslaOriginalForecast(date);
			re.setLoadCurves(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}
	//
	@RequestMapping(value = "/load/pjm/tesla/tesla/current/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getPJMTeslaTeslaForecast(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try {
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = getTeslaHome().getTeslaTeslaForecast(date);
			re.setLoadCurves(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}
	@RequestMapping(value = "/load/pjm/tesla/tesla/original/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getPJMTeslaTeslaOriginalForecast(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try {
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = getTeslaHome().getTeslaTeslaOriginalForecast(date);
			re.setLoadCurves(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}
	@RequestMapping(value = "/load/pjm/tesla/wsi/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getTeslaWSI(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try {
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = null;
			if (date.compareTo(epoch.toDate()) < 0)
				payload = getTeslaInternalModelHome().getTeslaWSILoadForecast(date);
			else
				payload = getTeslaHome().getTeslaWSILoadForecast(date);
			re.setLoadCurves(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}
	@RequestMapping(value = "/load/pjm/tesla/dtn/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getTeslaDTN(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try {
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = null;
			if (date.compareTo(epoch.toDate()) < 0)
				payload = getTeslaInternalModelHome().getTeslaDTNLoadForecast(date);
			else
				payload = getTeslaHome().getTeslaDTNLoadForecast(date);
			re.setLoadCurves(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}
	@RequestMapping(value = "/load/pjm/tesla/gbe/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getTeslaGBE(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try {
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = null;
			if (date.compareTo(epoch.toDate()) < 0)
				payload = getTeslaInternalModelHome().getTeslaGBELoadForecast(date);
			else
				payload = getTeslaHome().getTeslaGBELoadForecast(date);
			re.setLoadCurves(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}
	@RequestMapping(value = "/load/pjm/gbe/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getPJMGBELoadForecast(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try {
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = getGbePJMForecastHome().getMostRecentForecast(date);
			re.setLoadCurves(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}
	@RequestMapping(value = "/load/pjm/gbe/internal/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getPJMGBEInternalLoadForecast(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try {
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = getGbePJMForecastHome().getInternalLoadForecast(date);
			re.setLoadCurves(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}
	@RequestMapping(value = "/load/pjm/da/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getPJMDALoad(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try {
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = getPjmDAHome().getDALoadForecast(date);
			re.setLoadCurves(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}
	/*
	 * AMPERON
	 */
	@RequestMapping(value = "/load/pjm/amperon/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getPjmAmperon(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try {
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = pjmLoadForecastHome.getLatestAmeronForecast(date);
			re.setLoadCurves(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}
	@RequestMapping(value = "/load/pjm/amperonwithlosses/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getPjmAmperonWithLosses(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try {
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = pjmLoadForecastHome.getAmeronForecastWithLosses(date,"Western Region",null);
			re.setLoadCurves(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}
	@RequestMapping(value = "/load/miso/amperon/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getMisoAmperon(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try{
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = misoLoadForecastHome.getLastestAmeronForecast(date);
			re.setLoadCurves(payload);
		}catch(Exception e){
			log.error(e);
		}
		return re;
	}
	@RequestMapping(value = "/load/nyiso/amperon/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getNyisoAmperon(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try{
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = nyisoLoadForecastHome.getLastestAmeronForecast(date);
			re.setLoadCurves(payload);
		}catch(Exception e){
			log.error(e);
		}
		return re;
	}
	/*
	 * Meteologica
	 */
	@RequestMapping(value = "/load/pjm/meteologica/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getPjmMeteological(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try {
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = pjmLoadForecastHome.getLatestMeteologicaForecast(date);
			re.setLoadCurves(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}
	@RequestMapping(value = "/load/pjm/meteologica/original/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getPjmMeteologicalOriginal(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try {
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = pjmLoadForecastHome.getMeteologicaOriginalForecast(date);
			re.setLoadCurves(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}

	@RequestMapping(value = "/load/miso/meteologica/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getMisoMeteological(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try {
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = misoLoadForecastHome.getLatestMeteologicaForecast(date);
			re.setLoadCurves(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}
	@RequestMapping(value = "/load/miso/meteologica/original/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getMisoMeteologicalOriginal(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try {
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = misoLoadForecastHome.getMeteologicaOriginalForecast(date);
			re.setLoadCurves(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}
	/*
	 * MISO
	 */
	@RequestMapping(value = "/load/miso/iso/current/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getCurrentMISOLoad(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try{
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = misoLoadForecastHome.getMostRecentForecast(date);
			re.setLoadCurves(payload);
		}catch(Exception e){
			log.error(e);
		}
		return re;
	}
	@RequestMapping(value = "/load/miso/iso/zones/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getMISORegionalLoad(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try{
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = misoLoadForecastHome.getMostRecentZonesForecast(date);
			re.setLoadCurves(payload);
		}catch(Exception e){
			log.error(e);
		}
		return re;
	}
	@RequestMapping(value = "/load/miso/iso/original/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getOriginalMISOLoad(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try{
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = misoLoadForecastHome.getOriginalForecast(date);
			re.setLoadCurves(payload);
		}catch(Exception e){
			log.error(e);
		}
		return re;
	}
	@RequestMapping(value = "/load/miso/da/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getMisoDALoad(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try{
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = misoLoadForecastHome.getDayAheadForecast(date);
			re.setLoadCurves(payload);
		}catch(Exception e){
			log.error(e);
		}
		return re;
	}
	@RequestMapping(value = "/load/miso/da-nsi/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getMisoDANSILoad(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try{
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = misoLoadForecastHome.getDayAheadForecastWithNextDayNSI(date);
			re.setLoadCurves(payload);
		}catch(Exception e){
			log.error(e);
		}
		return re;
	}

	@RequestMapping(value = "/load/miso/iso/changes/{regionkey}/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public ForecastChangeEnvelope getMisoISOChanges(@PathVariable String regionkey,@PathVariable String oprdate){
		ForecastChangeEnvelope re = new ForecastChangeEnvelope();
		try {

			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			List<ForecastHourlyChanges> payload = misoLoadForecastHome.getChanges(date, regionkey);
			re.setPayload(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}
	@RequestMapping(value = "/load/miso/tesla/mda/current/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getMisoTeslaMDACurrentForecast(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try {
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = getMisoTeslaForecastHome().getTeslaForecast(date);
			re.setLoadCurves(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}
	@RequestMapping(value = "/load/miso/tesla/zones/{oprdate}/{wx}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getMisoTeslaZonesForecast(@PathVariable String oprdate, @PathVariable String wx){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try {
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = getMisoTeslaForecastHome().getTeslaZonesForecast(date,wx);
			re.setLoadCurves(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}
	@RequestMapping(value = "/load/nyiso/iso/current/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getCurrentNYISOLoad(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try{
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = nyisoLoadForecastHome.getMostRecentForecast(date);
			re.setLoadCurves(payload);
		}catch(Exception e){
			log.error(e);
		}
		return re;
	}
	@RequestMapping(value = "/load/nyiso/da/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getNYISODALoadForecast(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try{
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = nyisoDAHome.getNYISODALoad(date);
			re.setLoadCurves(payload);
		}catch(Exception e){
			log.error(e);
		}
		return re;
	}
	@RequestMapping(value = "/load/nyiso/da-with-internal-gen/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getNYISODAWithInternalGen(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try{
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = nyisoDAHome.getNYISODAInternalGenLoad(date);
			re.setLoadCurves(payload);
		}catch(Exception e){
			log.error(e);
		}
		return re;
	}
	@RequestMapping(value = "/load/nyiso/da-deviation/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getNYISODeviationData(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try{
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = nyisoDAHome.getNYISODALoadDeviation(date);
			re.setLoadCurves(payload);
		}catch(Exception e){
			log.error(e);
		}
		return re;
	}

	@RequestMapping(value = "/load/nyiso/tesla/mda/current/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getNYIOSTeslaMDACurrentForecast(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try {
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = getNyisoTeslaForecastHome().getTeslaForecast(date);
			re.setLoadCurves(payload);
		} catch (Exception e) {
			log.error(e);
		}
		return re;
	}

	@RequestMapping(value = "/load/pjm/da/{oprdate}/{region}/csv")
	public void getPJMDayAheadCSV(HttpServletResponse response,@PathVariable String region,@PathVariable String oprdate) {
		try {
			PJMNode pjmNode = nodalHome.getLookupMap().get(region.toUpperCase());
			String id = pjmNode.getDaForecastKey();
			response.setContentType("text/plain; charset=utf-8");
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> daLoadForecast = getPjmDAHome().getDALoadForecast(date);
			if (daLoadForecast!=null && daLoadForecast.containsKey(id)) {
				LoadCurve loadCurve = daLoadForecast.get(id);
				List<Load> loads = loadCurve.getLoads();
				for (Load load : loads) {
					String loadAsString = String.format("%.0f\n", load.getLoadLevel());
					response.getWriter().print(loadAsString);
				}
			}
		} catch (IOException e) {
			log.error(e);
		}
	}
	@RequestMapping(value = "/load/pjm/iso/current/{oprdate}/{region}/csv")
	public void getPJMISOLoadForecastCurrentCSV(HttpServletResponse response,@PathVariable String region,@PathVariable String oprdate) {
		try {
			PJMNode pjmNode = nodalHome.getLookupMap().get(region.toUpperCase());
			String id = pjmNode.getISOForecastKey();
			response.setContentType("text/plain; charset=utf-8");
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> forecasts = getPjmLoadForecastHome().getMostRecentForecast(date);
			LoadCurve loadCurve = forecasts.get(id);
			List<Load> loads = loadCurve.getLoads();
			for (Load load : loads) {
				String loadAsString = String.format("%.0f\n", load.getLoadLevel());
				response.getWriter().print(loadAsString);
			}
		} catch (IOException e) {
			log.error(e);
		}
	}
	@RequestMapping(value = "/load/pjm/iso/original/{oprdate}/{region}/csv")
	public void getPJMISOLoadForecastOriginalCSV(HttpServletResponse response,@PathVariable String region,@PathVariable String oprdate) {
		try {
			PJMNode pjmNode = nodalHome.getLookupMap().get(region.toUpperCase());
			String id = pjmNode.getISOForecastKey();
			response.setContentType("text/plain; charset=utf-8");
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> forecasts = getPjmLoadForecastHome().getOriginalForecast(date);
			LoadCurve loadCurve = forecasts.get(id);
			List<Load> loads = loadCurve.getLoads();
			for (Load load : loads) {
				String loadAsString = String.format("%.0f\n", load.getLoadLevel());
				response.getWriter().print(loadAsString);
			}
		} catch (IOException e) {
			log.error(e);
		}
	}

	@RequestMapping(value = "/load/pjm/prt/{oprdate}/{region}/csv")
	public void getPJMPRTLoadForecastCSV(HttpServletResponse response,@PathVariable String region,@PathVariable String oprdate) {
		try {
			response.setContentType("text/plain; charset=utf-8");
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> daLoadForecast = getPrtHome().getPRTForecast(date);
			PJMNode pjmNode = nodalHome.getLookupMap().get(region.toUpperCase());
			LoadCurve loadCurve = daLoadForecast.get(pjmNode.getPrtLoadKey());
			if(daLoadForecast.isEmpty() || loadCurve==null) {
				createReponseOfZeros(response, 24);
				return;
			}
			List<Load> loads = loadCurve.getLoads();
			for (Load load : loads) {
				String loadAsString = String.format("%.0f\n", load.getLoadLevel());
				response.getWriter().print(loadAsString);
			}
		} catch (IOException e) {
			log.error(e);
		}
	}
	@RequestMapping(value = "/load/pjm/tesla/mda/{oprdate}/{region}/csv")
	public void getPJMTeslaLoadForecastCSV(HttpServletResponse response,@PathVariable String region,@PathVariable String oprdate) {
		try {
			response.setContentType("text/plain; charset=utf-8");
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> forecastMap = getTeslaHome().getTeslaForecast(date);
			PJMNode pjmNode = nodalHome.getLookupMap().get(region.toUpperCase());
			if (!forecastMap.containsKey(pjmNode.getTeslaLoadKey())) {
				return;
			}
			LoadCurve loadCurve = forecastMap.get(pjmNode.getTeslaLoadKey());
			List<Load> loads = loadCurve.getLoads();
			for (Load load : loads) {
				String loadAsString = String.format("%.0f\n", load.getLoadLevel());
				response.getWriter().print(loadAsString);
			}
		} catch (IOException e) {
			log.error(e);
		}
	}
	@RequestMapping(value = "/load/pjm/tesla/wsi/{oprdate}/{region}/csv")
	public void getPJMTeslaWSILoadForecastCSV(HttpServletResponse response,@PathVariable String region,@PathVariable String oprdate) {
		try {
			response.setContentType("text/plain; charset=utf-8");
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();

			Map<String, LoadCurve> daLoadForecast = null;
			if(date.compareTo(epoch.toDate())<0)
				daLoadForecast = teslaInternalModelHome.getTeslaWSILoadForecast(date);
			else
				daLoadForecast = teslaHome.getTeslaWSILoadForecast(date); //

			PJMNode pjmNode = nodalHome.getLookupMap().get(region.toUpperCase());
			if(daLoadForecast.containsKey(pjmNode.getTeslaLoadKey())) {
				LoadCurve loadCurve = daLoadForecast.get(pjmNode.getTeslaLoadKey());
				List<Load> loads = loadCurve.getLoads();
				for (Load load : loads) {
					String loadAsString = String.format("%.0f\n", load.getLoadLevel());
					response.getWriter().print(loadAsString);
				}
			}else{
				log.error(String.format("Data for region: %s, for date: %s does not exist", region, oprdate));
			}
		} catch (Exception e) {
			log.error(e);
		}
	}
	@RequestMapping(value = "/load/pjm/tesla/dtn/{oprdate}/{region}/csv")
	public void getPJMTeslaDTNLoadForecastCSV(HttpServletResponse response,@PathVariable String region,@PathVariable String oprdate) {
		try {
			response.setContentType("text/plain; charset=utf-8");
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> daLoadForecast = null;
			if(date.compareTo(epoch.toDate())<0)
				daLoadForecast = teslaInternalModelHome.getTeslaDTNLoadForecast(date);
			else
				daLoadForecast = teslaHome.getTeslaDTNLoadForecast(date);
			LoadCurve loadCurve = daLoadForecast.get("PJM RTO Total");
			List<Load> loads = loadCurve.getLoads();
			for (Load load : loads) {
				String loadAsString = String.format("%.0f\n", load.getLoadLevel());
				response.getWriter().print(loadAsString);
			}
		} catch (IOException e) {
			log.error(e);
		}
	}
	@RequestMapping(value = "/load/pjm/tesla/gbe/{oprdate}/{region}/csv")
	public void getPJMTeslaGBELoadForecastCSV(HttpServletResponse response,@PathVariable String region,@PathVariable String oprdate) {
		try {
			response.setContentType("text/plain; charset=utf-8");
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> daLoadForecast = null;
			if(date.compareTo(epoch.toDate())<0)
				daLoadForecast = teslaInternalModelHome.getTeslaGBELoadForecast(date);
			else
				daLoadForecast = teslaHome.getTeslaGBELoadForecast(date);
			PJMNode pjmNode = nodalHome.getLookupMap().get(region.toUpperCase());
			LoadCurve loadCurve = daLoadForecast.get(pjmNode.getTeslaLoadKey());
			if (loadCurve != null && loadCurve.getLoads() != null) {
				List<Load> loads = loadCurve.getLoads();
				for (Load load : loads) {
					String loadAsString = String.format("%.0f\n", load.getLoadLevel());
					response.getWriter().print(loadAsString);
				}
			} else {
				log.error(String.format("/load/pjm/tesla/gbe/%s/%s/csv - No Forecast found.",oprdate,region) );
				for (int he = 1; he < 25;he++) {
					response.getWriter().print("0\n");
				}
			}
		} catch (IOException e) {
			log.error(e);
		}
	}
	@RequestMapping(value = "/load/pjm/gbe/{oprdate}/{region}/csv")
	public void getPJMGBELoadForecastCSV(HttpServletResponse response,@PathVariable String region,@PathVariable String oprdate) {
		try {
			response.setContentType("text/plain; charset=utf-8");
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> daLoadForecast = gbePJMForecastHome.getMostRecentForecast(date);
			PJMNode pjmNode = nodalHome.getLookupMap().get(region.toUpperCase());
			LoadCurve loadCurve = daLoadForecast.get(pjmNode.getISOForecastKey());
			if (daLoadForecast.isEmpty() || loadCurve==null) {
				createReponseOfZeros(response, 24);
				return;
			}
			List<Load> loads = loadCurve.getLoads();
			for (Load load : loads) {
				String loadAsString = String.format("%.0f\n", load.getLoadLevel());
				response.getWriter().print(loadAsString);
			}

		} catch (IOException e) {
			log.error(e);
		}
	}
	@RequestMapping(value = "/load/pjm/tesla/mda/all/{oprdate}/csv/pivot")
	public void getPJMTeslaLoadForecastAllCSV(HttpServletResponse response,@PathVariable String oprdate) {
		try {
			response.setContentType("text/plain; charset=utf-8");
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> daLoadForecast = getTeslaHome().getTeslaForecast(date);
			List<String> header = Lists.newArrayList(nodalHome.getTeslaPJMNodeNames());
			header.add(0, "HE");
			Joiner on = Joiner.on(",");
			String join = on.join(header);
			String headerString = String.format("%s\n", join);
			response.getWriter().print(headerString);
			for (int i = 0; i < 24; i++) {
				List<Integer> hourlist = Lists.newArrayList();
				hourlist.add(i+1);
				for (String s : nodalHome.getTeslaPJMNodeNames()) {
					LoadCurve loadCurve = daLoadForecast.get(s);
					Load load = loadCurve.getLoads().get(i);
					int intValue = load.getLoadLevel().intValue();
					hourlist.add(intValue);
				}
				String hourLine = on.join(hourlist);
				String hourString = String.format("%s\n", hourLine);
				response.getWriter().print(hourString);
			}
		} catch (IOException e) {
			log.error(e);
		}
	}
	@RequestMapping(value = "/load/nyiso/iso/all/{oprdate}/csv/pivot")
	public void getNyisoLoadForecastAllCSV(HttpServletResponse response,@PathVariable String oprdate) {
		try {
			response.setContentType("text/plain; charset=utf-8");
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();

			Map<String, LoadCurve> daLoadForecast = nyisoLoadForecastHome.getMostRecentForecast(date);
			List<String> header = Lists.newArrayList(daLoadForecast.keySet());
			List<String> zones = Lists.newArrayList( daLoadForecast.keySet());
			Collections.sort(header);
			Collections.sort(zones);
			header.add(0, "HE");
			Joiner on = Joiner.on(",");
			String join = on.join(header);
			String headerString = String.format("%s\n", join);
			response.getWriter().print(headerString);
			for (int i = 0; i < 24; i++) {
				List<Integer> hourlist = Lists.newArrayList();
				hourlist.add(i+1);
				for (String s : zones) {
					LoadCurve loadCurve = daLoadForecast.get(s);
					Load load = loadCurve.getLoads().get(i);
					int intValue = load.getLoadLevel().intValue();
					hourlist.add(intValue);
				}
				String hourLine = on.join(hourlist);
				String hourString = String.format("%s\n", hourLine);
				response.getWriter().print(hourString);
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	@RequestMapping(value = "/load/nyiso/tesla/mda/current/{region}/{oprdate}/csv", method = RequestMethod.GET, produces = "application/json")
	public void getCurrentTeslaNYISOLoadForRegion(HttpServletResponse response,@PathVariable String oprdate, @PathVariable String region){

		try {
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			List<Integer> totals = getNyisoTeslaForecastHome().getTeslaForecastForRegionAndDate(region,date);
			for (Integer load : totals) {
				String loadAsString = String.format("%s\n", load);
				response.getWriter().print(loadAsString);
			}

		} catch (Exception e) {
			log.error(e);
		}

	}
	//-----------------------------
	@RequestMapping(value = "/load/pjm/compareallfrcst/{forecastendts}/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public void getCompareAll(HttpServletResponse response, @PathVariable String forecastendts,@PathVariable String oprdate){
		try{
			Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			LocalDateTime forecastEndDate = DateTimeFormat.forPattern("MMddyyyyHHmm").parseLocalDateTime(forecastendts);
			Date forecastStartDate = forecastEndDate.minusHours(1).toDate();
			int forecastHourEnding = forecastEndDate.getHourOfDay();
			List<LoadForecastRtCompareDto> list = pjmLoadForecastHome.getCompareForcastsToRt(forecastStartDate,forecastEndDate.toDate(),oprDate,forecastHourEnding);
			String header = "Region,oprDate,HE,Forecast HE,DTN,TeslaGBE,Tesla(mda),WSI,PRT,Tesla Ensemble,ISO\n";
			response.getWriter().print(header);
			for (LoadForecastRtCompareDto dto : list) {
				response.getWriter().print(dto.toCsv());
			}
		}catch(Exception e){
			log.error(e);
		}
	}
	/*
	 * ---- More CSV
	 */
	@RequestMapping(value = "/load/pjm/meteologica/{oprdate}/{region}/csv")
	public void getPjmMeteologicaLoadForecastCSV(HttpServletResponse response,@PathVariable String region,@PathVariable String oprdate) {
		try {
			response.setContentType("text/plain; charset=utf-8");
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> forecastMap = pjmLoadForecastHome.getLatestMeteologicaForecast(date);
			PJMNode pjmNode = nodalHome.getLookupMap().get(region.toUpperCase());
			if (!forecastMap.containsKey(pjmNode.getTeslaLoadKey())) {
				return;
			}
			LoadCurve loadCurve = forecastMap.get(pjmNode.getTeslaLoadKey());
			List<Load> loads = loadCurve.getLoads();
			for (Load load : loads) {
				String loadAsString = String.format("%.0f\n", load.getLoadLevel());
				response.getWriter().print(loadAsString);
			}
		} catch (IOException e) {
			log.error(e);
		}
	}
	@RequestMapping(value = "/load/pjm/amperon/{oprdate}/{region}/csv")
	public void getPjmAmperonLoadForecastCSV(HttpServletResponse response,@PathVariable String region,@PathVariable String oprdate) {
		try {
			response.setContentType("text/plain; charset=utf-8");
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> forecastMap = pjmLoadForecastHome.getLatestAmeronForecast(date);
			PJMNode pjmNode = nodalHome.getLookupMap().get(region.toUpperCase());
			if (!forecastMap.containsKey(pjmNode.getTeslaLoadKey())) {
				return;
			}
			LoadCurve loadCurve = forecastMap.get(pjmNode.getTeslaLoadKey());
			List<Load> loads = loadCurve.getLoads();
			for (Load load : loads) {
				String loadAsString = String.format("%.0f\n", load.getLoadLevel());
				response.getWriter().print(loadAsString);
			}
		} catch (IOException e) {
			log.error(e);
		}
	}
	@RequestMapping(value = "/load/pjm/meteologica/addlosses/{oprdate}/csv")
	public void getPjmMeteologicaLoadForecastWithLossesCSV(HttpServletResponse response,@PathVariable String oprdate) {
		try {
			String region = "WESTERN";
			response.setContentType("text/plain; charset=utf-8");
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> forecastMap = pjmLoadForecastHome.getMeteologicaForecastWithLosses(date,null);
			PJMNode pjmNode = nodalHome.getLookupMap().get(region);
			if (!forecastMap.containsKey(pjmNode.getTeslaLoadKey())) {
				return;
			}
			LoadCurve loadCurve = forecastMap.get(pjmNode.getTeslaLoadKey());
			List<Load> loads = loadCurve.getLoads();
			for (Load load : loads) {
				String loadAsString = String.format("%.0f\n", load.getLoadLevel());
				response.getWriter().print(loadAsString);
			}
		} catch (IOException e) {
			log.error(e);
		}
	}
	@RequestMapping(value = "/load/pjm/amperon/addlosses/{oprdate}/csv")
	public void getPjmAmperonLoadForecastWithLossesCSV(HttpServletResponse response,@PathVariable String oprdate) {
		try {
			response.setContentType("text/plain; charset=utf-8");
			String region = "Western Region";
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> forecastMap = pjmLoadForecastHome.getAmeronForecastWithLosses(date,region,null);
			if (!forecastMap.containsKey(region)) {
				return;
			}
			LoadCurve loadCurve = forecastMap.get(region);
			List<Load> loads = loadCurve.getLoads();
			for (Load load : loads) {
				String loadAsString = String.format("%.0f\n", load.getLoadLevel());
				response.getWriter().print(loadAsString);
			}
		} catch (IOException e) {
			log.error(e);
		}
	}
	@RequestMapping(value = "/load/pjm/prt/addlosses/{oprdate}/csv")
	public void getPJMPRTForecastWithLossesCSV(HttpServletResponse response, @PathVariable String oprdate){
		try {
			response.setContentType("text/plain; charset=utf-8");
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			List<Load> payload = getPrtHome().getPRTForecastAdjusted(date,"Western Region",null);
			for (Load load : payload) {
				String loadAsString = String.format("%.0f\n", load.getLoadLevel());
				response.getWriter().print(loadAsString);
			}
		} catch (Exception e) {
			log.error(e);
		}
	}
	//------------------------------
	private void createReponseOfZeros(HttpServletResponse response, Integer rows) throws IOException {

		for (int i = 0; i < rows; i++) {
			String loadAsString = String.format("%.0f\n", new Double(0));
			response.getWriter().print(loadAsString);
		}
	}

	public PJMLoadForecastHome getPjmLoadForecastHome() {
		return pjmLoadForecastHome;
	}


	public void setPjmLoadForecastHome(PJMLoadForecastHome home) {
		this.pjmLoadForecastHome = home;
	}


	public PJMTeslaForecastHome getTeslaHome() {
		return teslaHome;
	}


	public void setTeslaHome(PJMTeslaForecastHome teslaHome) {
		this.teslaHome = teslaHome;
	}


	public PJMPRTForecastHome getPrtHome() {
		return prtHome;
	}


	public void setPrtHome(PJMPRTForecastHome prtHome) {
		this.prtHome = prtHome;
	}


	public PJMDAForecastHome getPjmDAHome() {
		return pjmDAHome;
	}


	public void setPjmDAHome(PJMDAForecastHome pjmDAHome) {
		this.pjmDAHome = pjmDAHome;
	}


	public GBEPJMLoadForecastHome getGbePJMForecastHome() {
		return gbePJMForecastHome;
	}


	public void setGbePJMForecastHome(GBEPJMLoadForecastHome gbePJMForecastHome) {
		this.gbePJMForecastHome = gbePJMForecastHome;
	}


	public TeslaInternalModelHome getTeslaInternalModelHome() {
		return teslaInternalModelHome;
	}


	public void setTeslaInternalModelHome(TeslaInternalModelHome teslaInternalModelHome) {
		this.teslaInternalModelHome = teslaInternalModelHome;
	}


	public MISOLoadForecastHome getMisoLoadForecastHome() {
		return misoLoadForecastHome;
	}


	public void setMisoLoadForecastHome(MISOLoadForecastHome misoLoadForecastHome) {
		this.misoLoadForecastHome = misoLoadForecastHome;
	}


	public MisoTeslaForecastHome getMisoTeslaForecastHome() {
		return misoTeslaForecastHome;
	}


	public void setMisoTeslaForecastHome(MisoTeslaForecastHome misoTeslaForecastHome) {
		this.misoTeslaForecastHome = misoTeslaForecastHome;
	}


	public NYISOLoadForecastHome getNyisoLoadForecastHome() {
		return nyisoLoadForecastHome;
	}


	public void setNyisoLoadForecastHome(NYISOLoadForecastHome nyisoLoadForecastHome) {
		this.nyisoLoadForecastHome = nyisoLoadForecastHome;
	}


	public NYISOTeslaForecastHome getNyisoTeslaForecastHome() {
		return nyisoTeslaForecastHome;
	}


	public void setNyisoTeslaForecastHome(NYISOTeslaForecastHome nyisoTeslaForecastHome) {
		this.nyisoTeslaForecastHome = nyisoTeslaForecastHome;
	}


	public NodalHome getNodalHome() {
		return nodalHome;
	}


	public void setNodalHome(NodalHome nodalHome) {
		this.nodalHome = nodalHome;
	}


	public NYISODayAheadLoadForecastHome getNyisoDAHome() {
		return nyisoDAHome;
	}


	public void setNyisoDAHome(NYISODayAheadLoadForecastHome nyisoDAHome) {
		this.nyisoDAHome = nyisoDAHome;
	}



}
