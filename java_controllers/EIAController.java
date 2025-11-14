package com.gbe.mimir.controller;

import java.util.Date;
import java.util.Map;
import java.util.Optional;

import org.joda.time.format.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.gbe.mimir.home.LoadCurve;
import com.gbe.mimir.home.LoadCurveEnvelope;

@RestController
public class EIAController {
	private EIALoadHome eiaLoadHome;


	@RequestMapping(value ={ "/eia/load/hourly/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getEIAActualLoad(@PathVariable Optional<String> oprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		Map<String, LoadCurve> actualLoad = getEiaLoadHome().getActualLoad(oprDate);
		LoadCurveEnvelope returnEnvelope = new LoadCurveEnvelope();
		returnEnvelope.setLoadCurves(actualLoad);
		return returnEnvelope;
	}
	@RequestMapping(value ={ "/eia/load/forecast/hourly/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getEIALoadForecast(@PathVariable Optional<String> oprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		Map<String, LoadCurve> actualLoad = getEiaLoadHome().getLoadForecast(oprDate);
		LoadCurveEnvelope returnEnvelope = new LoadCurveEnvelope();
		returnEnvelope.setLoadCurves(actualLoad);
		return returnEnvelope;
	}

	@RequestMapping(value ={ "/eia/generation/hourly/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getEIANetGeneration(@PathVariable Optional<String> oprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		Map<String, LoadCurve> actualLoad = getEiaLoadHome().getNetGeneration(oprDate);
		LoadCurveEnvelope returnEnvelope = new LoadCurveEnvelope();
		returnEnvelope.setLoadCurves(actualLoad);
		return returnEnvelope;
	}

	@RequestMapping(value ={ "/eia/total-intercharge/hourly/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getEIATotalIntercharge(@PathVariable Optional<String> oprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		Map<String, LoadCurve> actualLoad = getEiaLoadHome().getTotalIntercharge(oprDate);
		LoadCurveEnvelope returnEnvelope = new LoadCurveEnvelope();
		returnEnvelope.setLoadCurves(actualLoad);
		return returnEnvelope;
	}

	public EIALoadHome getEiaLoadHome() {
		return eiaLoadHome;
	}


	public void setEiaLoadHome(EIALoadHome eiaLoadHome) {
		this.eiaLoadHome = eiaLoadHome;
	}

}
