package com.gbe.mimir.controller;

import java.util.Date;
import java.util.List;

import org.joda.time.format.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.gbe.mimir.miso.home.MisoExpandedDAHour;
import com.gbe.mimir.miso.home.MisoExpandedDayAheadEnvelope;
import com.gbe.mimir.miso.home.MisoExpandedDayAheadHome;

@RestController
public class MISOExpandedDayAheadController {
	private MisoExpandedDayAheadHome home;
	
	
	@RequestMapping(value = "/report/miso/expanded-da/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public MisoExpandedDayAheadEnvelope getMisoExpandedDayAhead(@PathVariable String oprdate) {
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
		List<MisoExpandedDAHour> expandedDAHoursFor = home.getExpandedDAHoursFor(oprDate);
		MisoExpandedDayAheadEnvelope envelope = new MisoExpandedDayAheadEnvelope();
		envelope.setDaHours(expandedDAHoursFor);
		return envelope;
	}


	public MisoExpandedDayAheadHome getHome() {
		return home;
	}


	public void setHome(MisoExpandedDayAheadHome home) {
		this.home = home;
	}
}
