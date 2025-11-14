package com.gbe.mimir.controller;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import javax.servlet.http.HttpServletResponse;

import org.joda.time.LocalDate;
import org.joda.time.LocalTime;
import org.joda.time.LocalDateTime;
import org.joda.time.format.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.gbe.mimir.ancillary.home.MisoAncillaryMCPDto;
import com.gbe.mimir.ancillary.home.MisoAncillaryMCPEnvelop;
import com.gbe.mimir.ancillary.home.MisoAncillaryMCPHome;
import com.gbe.mimir.ancillary.home.PjmAncillaryDTO;
import com.gbe.mimir.ancillary.home.PjmAncillaryEnvelope;
import com.gbe.mimir.ancillary.home.PjmAncillaryHome;

@RestController
public class AncillaryController {
	private PjmAncillaryHome pjmAncillaryHome;
	private MisoAncillaryMCPHome misoAncillaryMCPHome;

	public AncillaryController() {
	}

	@RequestMapping(value ={ "/ancillary/pjm/iso/current/interval"}, method = RequestMethod.GET, produces = "application/json")
	public PjmAncillaryEnvelope getPjmMostRecentIntervalList(){
		List<PjmAncillaryDTO> list = pjmAncillaryHome.getMostRecentIntervalList();
		return new PjmAncillaryEnvelope(list);
	}
	@RequestMapping(value ={ "/ancillary/pjm/iso/todays/reservequantity"}, method = RequestMethod.GET, produces = "application/json")
	public PjmAncillaryEnvelope getTodaysReservQuantitiesList(){
		List<PjmAncillaryDTO> list = pjmAncillaryHome.getTodaysReservQuantitiesList();
		return new PjmAncillaryEnvelope(list);
	}
	@RequestMapping(value ={ "/ancillary/pjm/iso/oprDate/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public PjmAncillaryEnvelope getReservQuantitiesForOprDate(HttpServletResponse response,@PathVariable Optional<String> oprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<PjmAncillaryDTO> list = pjmAncillaryHome.getReservQuantitiesForOprDate(oprDate);
		return new PjmAncillaryEnvelope(list);
	}
	@RequestMapping(value ={ "/ancillary/miso/iso/current/interval"}, method = RequestMethod.GET, produces = "application/json")
	public List<MisoAncillaryMCPDto> getMisoMostRecentIntervalList(){
		List<MisoAncillaryMCPDto> list = misoAncillaryMCPHome.getMostRecentIntervalList();
		return list;
	}
	@RequestMapping(value ={ "/ancillary/miso/iso/todays/intervals"}, method = RequestMethod.GET, produces = "application/json")
	public List<MisoAncillaryMCPDto> getTodaysMisoAncillaryMCPList(){
		List<MisoAncillaryMCPDto> list = misoAncillaryMCPHome. getTodaysAncillaryMCPList();
		return list;
	}
	@RequestMapping(value ={ "/ancillary/miso/iso/oprDate/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public List<MisoAncillaryMCPDto> getMisoAncillaryForOprDate(HttpServletResponse response,@PathVariable Optional<String> oprdate){
		LocalDate oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get());
		List<MisoAncillaryMCPDto> list = misoAncillaryMCPHome.getAncillaryMCPListForOprDate(oprDate);
		return list;
	}
	@RequestMapping(value ={ "/ancillary/miso/iso/oprTimestamp/{oprdate}/{oprhour}/{oprminute}"}, method = RequestMethod.GET, produces = "application/json")
	public List<MisoAncillaryMCPDto> getMisoAncillaryForOprTimestamp(HttpServletResponse response,@PathVariable Optional<String> oprdate,@PathVariable Optional<Integer> oprhour,@PathVariable Optional<Integer> oprminute){
		LocalDate oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get());
		LocalDateTime oprTimestamp = oprDate.toLocalDateTime(
				new LocalTime(oprhour.orElse(0), oprminute.orElse(0)) // Default to 00:00 if hour/minute not provided
		);
		List<MisoAncillaryMCPDto> list = misoAncillaryMCPHome.getAncillaryMcpForOprTimestamp(oprTimestamp);
		return list;
	}

	public void setPjmAncillaryHome(PjmAncillaryHome pjmAncillaryHome) {
		this.pjmAncillaryHome = pjmAncillaryHome;
	}
	public void setMisoAncillaryMCPHome(MisoAncillaryMCPHome misoAncillaryMCPHome) {
		this.misoAncillaryMCPHome = misoAncillaryMCPHome;
	}
}
