package com.gbe.mimir.controller;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.joda.time.format.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.gbe.mimir.sheets.home.MISOBalDayModelDTO;
import com.gbe.mimir.sheets.home.SheetsDTOHome;
import com.gbe.mimir.tieflow.home.TieFlowHome;

@RestController
public class SheetsController {
	private SheetsDTOHome home;



	@RequestMapping(value ={ "/sheets/miso/balday/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public MISOBalDayModelDTO getMisoBalDayModel(@PathVariable String oprdate ){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
		MISOBalDayModelDTO misoBalDayModel = getHome().getMisoBalDayModel(oprDate);
		return misoBalDayModel;

	}
	@RequestMapping(value ={ "/sheets/miso/balday/{oprdate}/json"}, method = RequestMethod.GET, produces = "application/json")
	public String getMisoBalDayModelJSON(@PathVariable String oprdate ){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
		String misoBalDayModel = getHome().getMisoBalDayModelAsJSON(oprDate);
		if (misoBalDayModel !=null) {
			return misoBalDayModel;
		}else {
			return "{}";

		}

	}
	@RequestMapping(value ={ "/sheets/pjm/balday/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public PJMBalDayDTOEnvelope getPJMBalDay55(@PathVariable String oprdate ){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
		PJMBalDayDTOEnvelope returnDTO  = home.getPJMBalDayModelFor(oprDate);
		return returnDTO;
	}
	@RequestMapping(value ={ "/sheets/pjm/balday/{oprdate}/json"}, method = RequestMethod.GET, produces = "application/json")
	public String getPJMBalDay55JSON(@PathVariable String oprdate ){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
		String returnDTO  = home.getPJMBalDayModelForJSON(oprDate);
		if (returnDTO !=null){
			return returnDTO;
		}else {
			return "{}";
		}
	}
	@RequestMapping(value ={ "/sheets/pjm/dasettles/{startdate}/{enddate}/{pnodeid}/json"}, method = RequestMethod.GET, produces = "application/json")
	public String getPJMDaSettlesJSON(@PathVariable String startdate,@PathVariable String enddate, @PathVariable String pnodeid ){
		Date startDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(startdate).toDate();
		Date endDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(enddate).toDate();
		Long pnodeId = Long.valueOf(pnodeid);
		String returnDTO  = home.getPjmDaSettlesInARange(startDate, endDate, pnodeId);
		if (returnDTO !=null){
			return returnDTO;
		}else {
			return "{}";
		}
	}

	public SheetsDTOHome getHome() {
		return home;
	}


	public void setHome(SheetsDTOHome home) {
		this.home = home;
	}


}
