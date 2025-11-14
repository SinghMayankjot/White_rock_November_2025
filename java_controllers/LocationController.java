package com.gbe.mimir.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.gbe.mimir.location.home.LocationHome;
import com.gbe.mimir.location.home.PJMRegionZoneHome;
import com.gbe.mimir.location.home.PJMRegionZoneInterface;
import com.gbe.mimir.wx.home.City;
import com.gbe.mimir.wx.home.CityEnvelope;
import com.gbe.mimir.wx.home.CityHome;
import com.google.common.collect.Lists;

@RestController
public class LocationController {
	private LocationHome locationHome;
	private CityHome cityHome;
	private PJMRegionZoneHome pjmRegionalZoneHome;
	public LocationController() {

	}
	
	@RequestMapping(value ={ "/location/miso/bubbly"}, method = RequestMethod.GET, produces = "application/json")
	public List<String> getBubblyHubs(@PathVariable Optional<String> id){
		List<String> re = Lists.newArrayList();
		try{
			re = getLocationHome().getBubblyHubs();
			 
		}catch(Exception e){
			e.printStackTrace();
		}
		return re;
	}
	@RequestMapping(value ={ "/location/all-cities"}, method = RequestMethod.GET, produces = "application/json")
	public CityEnvelope getAllCities(@PathVariable Optional<String> id){
		CityEnvelope re = new CityEnvelope();
		List<City> allCities = cityHome.getAllCities();
		re.setPayload(allCities);
		return re;
	}
	@RequestMapping(value ={ "/location/all-cities-with-regions"}, method = RequestMethod.GET, produces = "application/json")
	public CityEnvelope getAllCitiesWithRegions(@PathVariable Optional<String> id){
		CityEnvelope re = new CityEnvelope();
		List<City> allCities = cityHome.getAllCitiesWithSubRegions();
		re.setPayload(allCities);
		return re;
	}
	@RequestMapping(value ={ "/location/get-code/{id}"}, method = RequestMethod.GET, produces = "application/json")
	public Integer getCodeWithStation(@PathVariable Optional<String> id){
		Integer returnInt = cityHome.getCodeWithStation(id);
		return returnInt;
	}
	@RequestMapping(value ={ "/location/pjm/{id}"}, method = RequestMethod.GET, produces = "application/json")
	public PJMRegionZoneInterface getPJMRegionZoneWithFormulaKey(@PathVariable Optional<String> id){
		PJMRegionZoneInterface pjmRegionZoneInterface = pjmRegionalZoneHome.getMap().get(id.get());
		System.out.println(pjmRegionZoneInterface.getClass());
		return pjmRegionZoneInterface;
	}
	
	

	public LocationHome getLocationHome() {
		return locationHome;
	}

	public void setLocationHome(LocationHome locationHome) {
		this.locationHome = locationHome;
	}

	public CityHome getCityHome() {
		return cityHome;
	}

	public void setCityHome(CityHome cityHome) {
		this.cityHome = cityHome;
	}

	public PJMRegionZoneHome getPjmRegionalZoneHome() {
		return pjmRegionalZoneHome;
	}

	public void setPjmRegionalZoneHome(PJMRegionZoneHome pjmRegionalZoneHome) {
		this.pjmRegionalZoneHome = pjmRegionalZoneHome;
	}
	
	

	


}
