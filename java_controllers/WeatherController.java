package com.gbe.mimir.controller;

import java.util.ArrayList;
import java.util.Date;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;

import org.joda.time.LocalDate;
import org.joda.time.format.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.gbe.mimir.wx.home.CloudCoverDTO;
import com.gbe.mimir.wx.home.DTNForecastHome;
import com.gbe.mimir.wx.home.FarmerGridHome;
import com.gbe.mimir.wx.home.FarmerGridModel;
import com.gbe.mimir.wx.home.GBEWxHome;
import com.gbe.mimir.wx.home.SunriseSunset;
import com.gbe.mimir.wx.home.SunriseSunsetEnvelope;
import com.gbe.mimir.wx.home.SunriseSunsetHome;
import com.gbe.mimir.wx.home.TheWeatherCompanyHome;
import com.gbe.mimir.wx.home.WSIActual;
import com.gbe.mimir.wx.home.WSIForecast;
import com.gbe.mimir.wx.home.WSIForecastHome;
import com.gbe.mimir.wx.home.WXActualsEnvelope;
import com.gbe.mimir.wx.home.WXCloudCoverEnvelope;
import com.gbe.mimir.wx.home.WXForecastEnvelope;
import com.gbe.mimir.wx.home.WXWundergroundEnvelope;
import com.gbe.mimir.wx.home.WundergroundHome;
import com.gbe.mimir.wx.home.WundergroundKey;
import com.gbe.mimir.wx.home.WundergroundModel;

@RestController
public class WeatherController {
	private Date twcEpoch = new LocalDate(2019,03,01).toDate();
	private LocalDate thirtyYearAverageBaseYear = new LocalDate(2019,01,01);
	private SunriseSunsetHome sunriseSunsetHome;
	private GBEWxHome gbeHome;
	private WSIForecastHome wsiHome;
	private WundergroundHome wundergroundHome;
	private TheWeatherCompanyHome theWeatherCompanyHome;
	private FarmerGridHome gridHome;
	private DTNForecastHome dtnHome;

	@RequestMapping(value = "/wx/sunrise-sunset/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public SunriseSunsetEnvelope getSunriseSunset(@PathVariable String oprdate){
		SunriseSunsetEnvelope re = new SunriseSunsetEnvelope();
		try{
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, SunriseSunset> sunriseSunet = sunriseSunsetHome.getSunriseSunset(date);
			re.setSunriseSunsets(sunriseSunet);
		}catch(Exception e){

		}
		return re;
	}

	@RequestMapping(value="/wx/forecast/gbe/current/{city}/{oprdate}", method = RequestMethod.GET, produces="application/json")
	public WXForecastEnvelope getGbeCurrent(@PathVariable String city, @PathVariable String oprdate){
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
		Map<Integer, WSIForecast> currentGBEForecast = gbeHome.getCurrentGBEForecast(date, city);
		WXForecastEnvelope env = new WXForecastEnvelope();

		env.setPayload(currentGBEForecast);
		return env;
	}
	@RequestMapping(value="/wx/forecast/thirtyyearaverage/{city}/{oprdate}", method = RequestMethod.GET, produces="application/json")
	public WXForecastEnvelope getThirtyYearAverage(@PathVariable String city, @PathVariable String oprdate){
		LocalDate oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate);
		Date date = oprDate.withYear(thirtyYearAverageBaseYear.getYear()).toDate();
		Map<Integer, WSIForecast> currentGBEForecast = gbeHome.getThirtyYearAverage(date, city);
		WXForecastEnvelope env = new WXForecastEnvelope();
		env.setPayload(currentGBEForecast);
		return env;
	}
	@RequestMapping(value="/wx/forecast/gbe/morning/{city}/{oprdate}", method = RequestMethod.GET, produces="application/json")
	public WXForecastEnvelope getGbeMorning(@PathVariable String city, @PathVariable String oprdate){
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
		Map<Integer, WSIForecast> currentGBEForecast = gbeHome.getGBEMorningForecast(date, city);
		WXForecastEnvelope env = new WXForecastEnvelope();
		env.setPayload(new Hashtable<>());
		return env;
	}
	@RequestMapping(value="/wx/forecast/gbe/previous-day/{city}/{oprdate}", method = RequestMethod.GET, produces="application/json")
	public WXForecastEnvelope getGbePreviousDay(@PathVariable String city, @PathVariable String oprdate){
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
		Map<Integer, WSIForecast> currentGBEForecast = gbeHome.getPreviousDayForecast(date, city);
		WXForecastEnvelope env = new WXForecastEnvelope();
		env.setPayload(currentGBEForecast);
		return env;
	}
	@RequestMapping(value="/wx/forecast/gbe/latest-high/{city}/{oprdate}", method = RequestMethod.GET, produces="application/json")
	public WXForecastEnvelope getGbeLatestHigh4Day(@PathVariable String city, @PathVariable String oprdate){
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
		Map<Integer, WSIForecast> currentGBEForecast = gbeHome.getLatestHighForecast(date, city);
		WXForecastEnvelope env = new WXForecastEnvelope();
		env.setPayload(currentGBEForecast);
		return env;
	}
	@RequestMapping(value="/wx/forecast/gbe/latest-low/{city}/{oprdate}", method = RequestMethod.GET, produces="application/json")
	public WXForecastEnvelope getGbeLatestLow4Day(@PathVariable String city, @PathVariable String oprdate){
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
		Map<Integer, WSIForecast> currentGBEForecast = gbeHome.getLatestLowForecast(date, city);
		WXForecastEnvelope env = new WXForecastEnvelope();
		env.setPayload(currentGBEForecast);
		return env;
	}
	@RequestMapping(value="/wx/forecast/wsi/current/{city}/{oprdate}", method = RequestMethod.GET, produces="application/json")
	public WXForecastEnvelope getWSICurrent(@PathVariable String city, @PathVariable String oprdate){
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
		Map<Integer, WSIForecast> currentGBEForecast = null;
		if (date.compareTo(twcEpoch) < 0)
			currentGBEForecast = wsiHome.getCurrentForecast(date, city);
		else
			currentGBEForecast = theWeatherCompanyHome.getCurrentForecast(date, city);
		WXForecastEnvelope env = new WXForecastEnvelope();
		env.setPayload(currentGBEForecast);
		return env;
	}
	@RequestMapping(value="/wx/forecast/wsi/morning/{city}/{oprdate}", method = RequestMethod.GET, produces="application/json")
	public WXForecastEnvelope getWSIMorning(@PathVariable String city, @PathVariable String oprdate){
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
		Map<Integer, WSIForecast> currentGBEForecast = null;
		if (date.compareTo(twcEpoch) < 0)
			currentGBEForecast = wsiHome.getMorningForecasts(date, city);
		else
			currentGBEForecast = theWeatherCompanyHome.getMorningForecasts(date, city);
		WXForecastEnvelope env = new WXForecastEnvelope();
		env.setPayload(currentGBEForecast);
		return env;
	}
	@RequestMapping(value="/wx/forecast/wsi/reliability/{city}/{oprdate}", method = RequestMethod.GET, produces="application/json")
	public WXForecastEnvelope getWSIReliability(@PathVariable String city, @PathVariable String oprdate){
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
		Map<Integer, WSIForecast> currentGBEForecast = null;
		if (date.compareTo(twcEpoch) < 0)
			currentGBEForecast = wsiHome.getReliabilityForecasts(date, city);
		else
			currentGBEForecast = theWeatherCompanyHome.getReliabilityForecasts(date, city);
		WXForecastEnvelope env = new WXForecastEnvelope();
		env.setPayload(currentGBEForecast);
		return env;
	}
	@RequestMapping(value="/wx/forecast/wsi/12z/{city}/{oprdate}", method = RequestMethod.GET, produces="application/json")
	public WXForecastEnvelope getWSI12z(@PathVariable String city, @PathVariable String oprdate){
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
		Map<Integer, WSIForecast> currentGBEForecast = null;
		if (date.compareTo(twcEpoch) < 0)
			currentGBEForecast = wsiHome.getTwelveZeeForecasts(date, city);
		else
			currentGBEForecast = theWeatherCompanyHome.getTwelveZeeForecasts(date, city);
		WXForecastEnvelope env = new WXForecastEnvelope();
		env.setPayload(currentGBEForecast);
		return env;
	}
	@RequestMapping(value="/wx/forecast/wsi/cloud-cover/{city}/{oprdate}", method = RequestMethod.GET, produces="application/json")
	public WXCloudCoverEnvelope getWSICloudCover(@PathVariable String city, @PathVariable String oprdate){
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).minusDays(1).toDate();
		Map<Integer, CloudCoverDTO> currentGBEForecast = null;
		if (date.compareTo(twcEpoch) < 0)
			currentGBEForecast = wsiHome.getPreviousDaysCloudCover(date, city);
		else
			currentGBEForecast = theWeatherCompanyHome.getPreviousDaysCloudCover(date, city);
		WXCloudCoverEnvelope env = new WXCloudCoverEnvelope();
		env.setPayload(currentGBEForecast);
		return env;
	}
	@RequestMapping(value="/wx/forecast/dtn/current/{city}/{oprdate}", method = RequestMethod.GET, produces="application/json")
	public WXForecastEnvelope getDTNCurrent(@PathVariable String city, @PathVariable String oprdate){
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
		Map<Integer, WSIForecast> currentGBEForecast = dtnHome.getCurrentForecast(date, city);
		WXForecastEnvelope env = new WXForecastEnvelope();
		env.setPayload(currentGBEForecast);
		return env;
	}
	@RequestMapping(value="/wx/actual/hourly/{city}/{oprdate}", method = RequestMethod.GET, produces="application/json")
	public WXActualsEnvelope getHourlyActual(@PathVariable String city, @PathVariable String oprdate){
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
		Map<Integer, WSIActual> wsiActual = null;
		if (date.compareTo(twcEpoch) < 0)
			wsiActual = wsiHome.getWSIActual(date, city);
		else
			wsiActual = theWeatherCompanyHome.getWSIActual(date, city);
		WXActualsEnvelope env = new WXActualsEnvelope();
		env.setPayload(wsiActual);
		return env;
	}
	@RequestMapping(value="/wx/actual/real-time/{city}/{oprdate}", method = RequestMethod.GET, produces="application/json")
	public WXWundergroundEnvelope getRealTimeActual(@PathVariable String city, @PathVariable String oprdate){

		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
		Integer integer = new Integer(city);
		Map<WundergroundKey, List<WundergroundModel>> payload = null;
		if (date.compareTo(twcEpoch) < 0)
			payload = wundergroundHome.getActualsForCityAndStation(integer,date);
		else
			payload = theWeatherCompanyHome.getActualsForCityAndStation(integer,date);
		WXWundergroundEnvelope env = new WXWundergroundEnvelope();
		env.setPayload(payload);
		return env;
	}



	@RequestMapping(value="/wx/grid", method = RequestMethod.GET, produces="application/json")
	public FarmerGridModel getGrid(){
		FarmerGridModel model = getGridHome().getTwcModel();//the grid currently only works with today
		return model;
	}



	public SunriseSunsetHome getSunriseSunsetHome() {
		return sunriseSunsetHome;
	}

	public void setSunriseSunsetHome(SunriseSunsetHome sunriseSunsetHome) {
		this.sunriseSunsetHome = sunriseSunsetHome;
	}


	public GBEWxHome getGbeHome() {
		return gbeHome;
	}


	public void setGbeHome(GBEWxHome gbeHome) {
		this.gbeHome = gbeHome;
	}

	public WSIForecastHome getWsiHome() {
		return wsiHome;
	}

	public void setWsiHome(WSIForecastHome wsiHome) {
		this.wsiHome = wsiHome;
	}

	public WundergroundHome getWundergroundHome() {
		return wundergroundHome;
	}

	public void setWundergroundHome(WundergroundHome wundergroundHome) {
		this.wundergroundHome = wundergroundHome;
	}

	public FarmerGridHome getGridHome() {
		return gridHome;
	}

	public void setGridHome(FarmerGridHome gridHome) {
		this.gridHome = gridHome;
	}

	public DTNForecastHome getDtnHome() {
		return dtnHome;
	}

	public void setDtnHome(DTNForecastHome dtnHome) {
		this.dtnHome = dtnHome;
	}
	public void setTheWeatherCompanyHome(TheWeatherCompanyHome weatherCompanyHome) {
		this.theWeatherCompanyHome = weatherCompanyHome;
	}

	public Date getTwcEpoch() {
		return twcEpoch;
	}

	public void setTwcEpoch(Date twcEpoch) {
		this.twcEpoch = twcEpoch;
	}


}
