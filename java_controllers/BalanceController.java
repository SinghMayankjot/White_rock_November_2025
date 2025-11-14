package com.gbe.mimir.controller;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.joda.time.format.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.gbe.mimir.balance.home.BalanceGridDailyModel;
import com.gbe.mimir.balance.home.BalanceHome;
import com.gbe.mimir.balance.home.BalanceZoneModel;
import com.gbe.mimir.balance.home.DARTLossesGridDailyModel;
import com.gbe.mimir.balance.home.DartLossesZoneModel;
import com.gbe.mimir.balance.home.MisoZoneHome;
import com.gbe.mimir.balance.home.PJMZoneHome;

@RestController
public class BalanceController {
	private PJMZoneHome pjmZoneHome;
	private MisoZoneHome misoZoneHome;
	private BalanceHome balanceHome;
	
	@RequestMapping(value ={ "/balance/pjm/get-zones"}, method = RequestMethod.GET, produces = "application/json")
	public List<String> getPJMDispatchZOne(){
		try{
			return pjmZoneHome.getDispatchZones();
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
		
	}
	@RequestMapping(value ={ "/balance/miso/get-zones"}, method = RequestMethod.GET, produces = "application/json")
	public List<String> getMisoZones(){
		try{
			return misoZoneHome.getAllMisoZones();
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
		
	}
	@RequestMapping(value ={ "/balance/pjm/get-daily-model/{zone}"}, method = RequestMethod.GET, produces = "application/json")
	public BalanceGridDailyModel getDailyModel(@PathVariable String zone){
		try{
			BalanceGridDailyModel dailyModel = balanceHome.getDailyModel(zone);
			return dailyModel;
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
		
	}
	@RequestMapping(value ={ "/balance/pjm/get-dart-losses-model/{zone}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public DARTLossesGridDailyModel getDartLossesModel(@PathVariable String zone, @PathVariable String oprdate){
		try{
			Date orpDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			DARTLossesGridDailyModel dartLossesDailyModel = balanceHome.getDARTLossesDailyModel(zone,orpDate);
			return dartLossesDailyModel;
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}
	@RequestMapping(value ={ "/balance/miso/get-dart-losses-model/{zone}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public DARTLossesGridDailyModel getMisoDartLossesModel(@PathVariable String zone, @PathVariable String oprdate){
		try{
			Date orpDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			DARTLossesGridDailyModel dartLossesDailyModel = balanceHome.getMISODARTLossesDailyModel(zone,orpDate);
			return dartLossesDailyModel;
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}
	@RequestMapping(value ={ "/balance/pjm/get-zone-models"}, method = RequestMethod.GET, produces = "application/json")
	public BalanceZoneModelEnvelope getBalanceZoneModels(){
		try{
			List<BalanceZoneModel> allDTOS = balanceHome.getAllDTOS();
			return BalanceZoneModelEnvelope.createModel(allDTOS);
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}
	@RequestMapping(value ={ "/balance/pjm/get-all-dart-losses"}, method = RequestMethod.GET, produces = "application/json")
	public BalanceDartLossesEnvelope getBalanceDartLossesZoneModels(){
		try{
			List<DartLossesZoneModel> allDTOS = balanceHome.getAllDartLossesDTOs();
			return BalanceDartLossesEnvelope.createModel(allDTOS);
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}
	@RequestMapping(value ={ "/balance/miso/get-all-dart-losses"}, method = RequestMethod.GET, produces = "application/json")
	public BalanceDartLossesEnvelope getMISOBalanceDartLossesZoneModels(){
		try{
			List<DartLossesZoneModel> allDTOS = balanceHome.getAllMISODartLossesDTOs();
			return BalanceDartLossesEnvelope.createModel(allDTOS);
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}
	
	public PJMZoneHome getPjmZoneHome() {
		return pjmZoneHome;
	}

	public void setPjmZoneHome(PJMZoneHome pjmZoneHome) {
		this.pjmZoneHome = pjmZoneHome;
	}

	public MisoZoneHome getMisoZoneHome() {
		return misoZoneHome;
	}

	public void setMisoZoneHome(MisoZoneHome misoZoneHome) {
		this.misoZoneHome = misoZoneHome;
	}
	public BalanceHome getBalanceHome() {
		return balanceHome;
	}
	public void setBalanceHome(BalanceHome balanceHome) {
		this.balanceHome = balanceHome;
	}

}
