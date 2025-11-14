package com.gbe.mimir.controller;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.joda.time.format.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.gbe.mimir.constraints.home.DaReservesMarketDTO;
import com.gbe.mimir.constraints.home.PjmReserveQuantitiesHome;
import com.gbe.mimir.constraints.home.PjmReserveQuantityDto;
import com.gbe.mimir.constraints.home.PjmReserveQuantityEnvelope;

@RestController
public class PjmReserveQuantitesController {
	private PjmReserveQuantitiesHome pjmReserveQuantitiesHome;

	public PjmReserveQuantitesController() {
	}

	@RequestMapping(value ={ "/reservequantities/pjm/iso/current/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public PjmReserveQuantityEnvelope getAllPjmMessagesForInterval(@PathVariable Optional<String> oprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<PjmReserveQuantityDto> list = pjmReserveQuantitiesHome.getReservQuantitiesList(oprDate,false);
		return new PjmReserveQuantityEnvelope(list);
	}
	@RequestMapping(value ={ "/reservequantities/pjm/iso/current/interval/latest"}, method = RequestMethod.GET, produces = "application/json")
	public PjmReserveQuantityEnvelope getAllCurrentPJMReserveQuantities(){
		List<PjmReserveQuantityDto> list = pjmReserveQuantitiesHome.getMostRecentIntervalList(false);
		return new PjmReserveQuantityEnvelope(list);
	}
	@RequestMapping(value ={ "/reservequantities/pjm/iso/current/market/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public PjmReserveQuantityEnvelope getAllPjmMarketMessagesForInterval(@PathVariable Optional<String> oprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<PjmReserveQuantityDto> list = pjmReserveQuantitiesHome.getReservQuantitiesList(oprDate,true);
		return new PjmReserveQuantityEnvelope(list);
	}
	@RequestMapping(value ={ "/reservequantities/pjm/iso/current/market/interval/latest"}, method = RequestMethod.GET, produces = "application/json")
	public PjmReserveQuantityEnvelope getAllCurrentPjmReserveQuantitesDispatch(){
		List<PjmReserveQuantityDto> list = pjmReserveQuantitiesHome.getMostRecentIntervalList(true);
		return new PjmReserveQuantityEnvelope(list);
	}
	@RequestMapping(value ={ "/reservequantities/pjm/da/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public List<DaReservesMarketDTO> getPjmReserveQuantitesDa(@PathVariable Optional<String> oprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<DaReservesMarketDTO> list = pjmReserveQuantitiesHome.getReservQuantitiesDA(oprDate);
		return list;
	}

	public PjmReserveQuantitiesHome getPjmReserveQuantitiesHome() {
		return pjmReserveQuantitiesHome;
	}
	public void setPjmReserveQuantitiesHome(PjmReserveQuantitiesHome pjmReserveQuantitiesHome) {
		this.pjmReserveQuantitiesHome = pjmReserveQuantitiesHome;
	}
}
