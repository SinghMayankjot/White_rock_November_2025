package com.gbe.mimir.controller;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.servlet.http.HttpServletResponse;

import org.joda.time.format.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.gbe.mimir.home.LoadLossesCurve;
import com.gbe.mimir.home.LoadLossesCurveEnvelope;
import com.gbe.mimir.load.home.FiveMinuteLoad;
import com.gbe.mimir.load.home.FiveMinuteLoadEnvelope;
import com.gbe.mimir.load.home.MISOLoadHome;
import com.gbe.mimir.load.home.PJMLoadHome;
import com.gbe.mimir.location.home.PJMRegionZone;
import com.gbe.mimir.location.home.PJMRegionZoneAggregate;
import com.gbe.mimir.location.home.PJMRegionZoneDifferential;
import com.gbe.mimir.location.home.PJMRegionZoneHome;
import com.gbe.mimir.location.home.PJMRegionZoneInterface;

@RestController
public class LoadController {
	private PJMLoadHome pjmLoadHome;
	private MISOLoadHome misoLoadHome;
	private PJMRegionZoneHome regionZoneHome;

	@RequestMapping(value ={ "/load/5min/pjm/last-four/{id}"}, method = RequestMethod.GET, produces = "application/json")
	public FiveMinuteLoadEnvelope getFiveMinutePJMLoad(@PathVariable Optional<String> id){
		String idString = id.get();
		FiveMinuteLoadEnvelope re = new FiveMinuteLoadEnvelope();
		PJMRegionZoneInterface pjmRegionZoneInterface = regionZoneHome.getMap().get(idString);
		if (pjmRegionZoneInterface instanceof PJMRegionZoneDifferential){
			PJMRegionZoneDifferential differentail = (PJMRegionZoneDifferential) pjmRegionZoneInterface;
			List<FiveMinuteLoad> last3FiveMinuteLoads = pjmLoadHome.getLast3FiveMinuteLoads(differentail);
			re.setLoads(last3FiveMinuteLoads);
		}
		if (pjmRegionZoneInterface instanceof PJMRegionZoneAggregate){
			PJMRegionZoneAggregate differentail = (PJMRegionZoneAggregate) pjmRegionZoneInterface;
			List<FiveMinuteLoad> last3FiveMinuteLoads = pjmLoadHome.getLast3FiveMinuteLoads(differentail);
			re.setLoads(last3FiveMinuteLoads);
		}
		if (pjmRegionZoneInterface instanceof PJMRegionZone){
			List<FiveMinuteLoad> last3FiveMinuteLoads = pjmLoadHome.getLast3FiveMinuteLoads(pjmRegionZoneInterface);
			re.setLoads(last3FiveMinuteLoads);
		}
		return re;
	}
	
	@RequestMapping(value = "/load/5min/pjm/grid/{id}/{oprdate}/csv")
	public void getPJMRealTimeCSV(HttpServletResponse response,@PathVariable String id,@PathVariable String oprdate) {
		response.setContentType("text/plain; charset=utf-8");
		PJMRegionZoneInterface pjmRegionZoneInterface = regionZoneHome.getMap().get(id);
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
		List<String> csvsFromDataBase = pjmLoadHome.getFiveMinMinuteLoadGrid(pjmRegionZoneInterface, date);
		try{
			for (String string : csvsFromDataBase) {
				response.getWriter().print(String.format("%s\n",string));
			}
		}catch (Exception e){
			e.printStackTrace();
		}
	}
	
	@RequestMapping(value = "/load/5min/miso/grid/{oprdate}/csv")
	public void getMISORealTimeCSV(HttpServletResponse response,@PathVariable String oprdate) {
		response.setContentType("text/plain; charset=utf-8");
		
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
		List<String> csvsFromDataBase = getMisoLoadHome().getFiveMinMinuteLoadGrid(date);
		try{
			for (String string : csvsFromDataBase) {
				response.getWriter().print(String.format("%s\n",string));
			}
		}catch (Exception e){
			e.printStackTrace();
		}
	}
	@RequestMapping(value ={ "/load/5min/pjm/regions/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public FiveMinuteLoadEnvelope getPJMFiveMinuteLoadAllRegionsForDate(@PathVariable Optional<String> oprdate){
		FiveMinuteLoadEnvelope re = new FiveMinuteLoadEnvelope();
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<FiveMinuteLoad> last3FiveMinuteLoads = pjmLoadHome.getFiveMinuteLoadForAllRegionsForOprDate(oprDate);
		re.setLoads(last3FiveMinuteLoads);
		return re;
	}	
	@RequestMapping(value = "/load/pjm/iso/loadlosses/{month}", method = RequestMethod.GET, produces = "application/json")
	public LoadLossesCurveEnvelope getLoadLossesCurve(@PathVariable Integer month){
		
		LoadLossesCurveEnvelope re = new LoadLossesCurveEnvelope();
		try{
			Map<String, LoadLossesCurve> payload = pjmLoadHome.getLoadLossesCurve(month);
			re.setLoadLossesCurves(payload);
		}catch(Exception e){
			e.printStackTrace();
		}
		return re;
	}	
	
	@RequestMapping(value ={ "/load/5min/pjm/implied/{region}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public FiveMinuteLoadEnvelope getPJMFiveMinuteImpliedLoadRegionForDate(@PathVariable Optional<String> region, @PathVariable Optional<String> oprdate){
		FiveMinuteLoadEnvelope re = new FiveMinuteLoadEnvelope();
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<FiveMinuteLoad> last3FiveMinuteLoads = pjmLoadHome.getFiveMinuteImpliedLoadForRegionForOprDate(oprDate,region.get());
		re.setLoads(last3FiveMinuteLoads);
		return re;
	}	
	

	public PJMLoadHome getPjmLoadHome() {
		return pjmLoadHome;
	}

	public void setPjmLoadHome(PJMLoadHome pjmLoadHome) {
		this.pjmLoadHome = pjmLoadHome;
	}

	public PJMRegionZoneHome getRegionZoneHome() {
		return regionZoneHome;
	}

	public void setRegionZoneHome(PJMRegionZoneHome regionZoneHome) {
		this.regionZoneHome = regionZoneHome;
	}

	public MISOLoadHome getMisoLoadHome() {
		return misoLoadHome;
	}

	public void setMisoLoadHome(MISOLoadHome misoLoadHome) {
		this.misoLoadHome = misoLoadHome;
	}
	
	
	

}
