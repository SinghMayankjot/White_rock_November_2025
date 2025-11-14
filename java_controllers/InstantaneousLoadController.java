package com.gbe.mimir.controller;

import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletResponse;

import org.joda.time.format.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.gbe.mimir.home.LoadCurve;
import com.gbe.mimir.home.LoadCurveEnvelope;
import com.gbe.mimir.home.MISOInstantaneousLoadHome;
import com.gbe.mimir.home.NYISOInstantaneousLoadHome;
import com.gbe.mimir.home.PJMInstantaneousLoadHome;
import com.gbe.mimir.location.home.PJMRegionZone;
import com.gbe.mimir.location.home.PJMRegionZoneHome;

@RestController
public class InstantaneousLoadController {
	private PJMInstantaneousLoadHome pjm;
	private MISOInstantaneousLoadHome miso;
	private NYISOInstantaneousLoadHome nyiso;
	
	private PJMRegionZoneHome regionZoneHome;
	
	@RequestMapping(value = "/load/5min/pjm/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getPjmFiveMinuteLoad(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try{
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = pjm.getInstantaneousLoad(date);
			re.setLoadCurves(payload);
		}catch(Exception e){
			
		}
		return re;
	}
	@RequestMapping(value = "/load/5min/miso/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getMisoFiveMinuteLoad(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try{
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = miso.getInstantaneousLoad(date);
			re.setLoadCurves(payload);
		}catch(Exception e){
			
		}
		return re;
	}
	@RequestMapping(value = "/load/5min/miso/rtgen/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getMisoFiveMinuteRTGen(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try{
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = miso.getRealTimeGen(date);
			re.setLoadCurves(payload);
		}catch(Exception e){
			
		}
		return re;
	}
	@RequestMapping(value = "/load/5min/miso/rtgen-cap/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getMisoFiveMinuteRTGenWithCapacity(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try{
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = miso.getRealTimeGenWithCapacity(date);
			re.setLoadCurves(payload);
		}catch(Exception e){
			
		}
		return re;
	}
	@RequestMapping(value = "/load/5min/nyiso/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getNyisoFiveMinuteLoad(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try{
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = nyiso.getInstantaneousLoad(date);
			re.setLoadCurves(payload);
		}catch(Exception e){
			
		}
		return re;
	}
	@RequestMapping(value = "/load/5min/nyiso/minus-imports/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getNyisoFiveMinuteMinutesImportsLoad(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try{
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = nyiso.getInstantaneousLoadMinusImports(date);
			re.setLoadCurves(payload);
		}catch(Exception e){
			
		}
		return re;
	}
	@RequestMapping(value = "/load/5min/nyiso/test/{oprdate}", method = RequestMethod.GET, produces = "text/comma-separated-values")
	public LoadCurveEnvelope getNyisoFiveMinuteMinutesImportsLoadCSV(@PathVariable String oprdate){
		LoadCurveEnvelope re = new LoadCurveEnvelope();
		try{
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Map<String, LoadCurve> payload = nyiso.getInstantaneousLoadMinusImports(date);
			re.setLoadCurves(payload);
		}catch(Exception e){
			
		}
		return re;
	}
	
	@RequestMapping(value = "/load/hourly/pjm/{oprdate}/csv", method = RequestMethod.GET, produces = "text/comma-separated-values")
	public void getPJMHourlyRealTimeLoad(HttpServletResponse response,  @PathVariable String oprdate){
		
		try{
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			List<Integer> rtLoad = pjm.getPjmRTLoad(date);
			for (Integer integer : rtLoad) {
				response.getWriter().print(String.format("%s\n",integer));
			}
		}catch(Exception e){
			
		}
		
	}
	@RequestMapping(value = "/load/hourly/pjm/sample/25/{oprdate}/csv", method = RequestMethod.GET, produces = "text/comma-separated-values")
	public void getPJMTwentyFiveMinuteLoadSample(HttpServletResponse response,  @PathVariable String oprdate){
		try{
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			List<Integer> rtLoad = pjm.getPjmRTLoadAtTwentyFive(date);
			for (Integer integer : rtLoad) {
				response.getWriter().print(String.format("%s\n",integer));
			}
		}catch(Exception e){
			
		}
		
	}
	@RequestMapping(value = "/load/hourly/pjm/sample/55/{oprdate}/csv", method = RequestMethod.GET, produces = "text/comma-separated-values")
	public void getPJMFiftyFiveMinuteLoadSample(HttpServletResponse response,  @PathVariable String oprdate){
		try{
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			List<Integer> rtLoad = pjm.getPjmRTLoadAtFiftyFive(date);
			for (Integer integer : rtLoad) {
				response.getWriter().print(String.format("%s\n",integer));
			}
		}catch(Exception e){
			e.printStackTrace();
		}
		
	}
	@RequestMapping(value = "/load/hourly/pjm/{oprdate}/{region}/csv", method = RequestMethod.GET, produces = "text/comma-separated-values")
	public void getPJMHourlyRealTimeLoadForRegions(HttpServletResponse response,  @PathVariable String oprdate, @PathVariable String region){
		try{
			PJMRegionZone pjmRegionZoneInterface = (PJMRegionZone) regionZoneHome.getMap().get(region);
			List<String> loadIdentifier = pjmRegionZoneInterface.getLoadIdentifier();
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			List<Integer> rtLoad = pjm.getPjmRTLoadForRegion(date, loadIdentifier);
			for (Integer integer : rtLoad) {
				response.getWriter().print(String.format("%s\n",integer));
			}
		}catch(Exception e){
			
		}
		
	}
	
	
	public NYISOInstantaneousLoadHome getNyiso() {
		return nyiso;
	}
	public void setNyiso(NYISOInstantaneousLoadHome nyiso) {
		this.nyiso = nyiso;
	}
	public MISOInstantaneousLoadHome getMiso() {
		return miso;
	}
	public void setMiso(MISOInstantaneousLoadHome miso) {
		this.miso = miso;
	}
	public PJMInstantaneousLoadHome getPjm() {
		return pjm;
	}
	public void setPjm(PJMInstantaneousLoadHome pjm) {
		this.pjm = pjm;
	}
	public PJMRegionZoneHome getRegionZoneHome() {
		return regionZoneHome;
	}
	public void setRegionZoneHome(PJMRegionZoneHome regionZoneHome) {
		this.regionZoneHome = regionZoneHome;
	}

}
