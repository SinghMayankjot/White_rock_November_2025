package com.gbe.mimir.controller;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;
import org.joda.time.LocalDate;
import org.joda.time.format.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gbe.mimir.opsum.home.PJMOpSumHome;
import com.gbe.mimir.opsum.home.PJMOpSumReportObject;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;

@RestController
public class PJMOpSumController {
	private Logger log = Logger.getLogger(getClass());
	private PJMOpSumHome opsumHome;
	
	@RequestMapping(value = "/opsum/pjm/all/csv")
	public void getPJMRealTimeCSV(HttpServletResponse response) {   
		try {
			response.setContentType("text/plain; charset=utf-8");
			List<String> header = Lists.newArrayList("opr_Date","Peak Hour","ISC-PJM","LF_PJM","ISC-MidA","LF-MidA", "ISC-AP", "LF-AP", "ISC-ComEd","LF-ComEd","ISC-AEP","LF-AEP","ISC-Day","LF-Day", "ISC-Duq", "LF-Duq", "ISC-Dom", "LF-Dom","ISC-ATSI", "LF-ATSI", "ISC-DEOK", "LF-DEOK","ISC-EKPC","LF-EKPC");
			String join = Joiner.on(",").join(header);
			response.getWriter().print(String.format("%s\n",join));			
			List<String> csvFromDB = getOpsumHome().getAllOpsum();
			for (String string : csvFromDB) {
				response.getWriter().print(String.format("%s\n",string));
			}
			
		} catch (Exception e) {
			log.error(e,e);
		}
	}
	@RequestMapping(value = "/opsum/pjm/hist/365/csv")
	public void getPJMHistorical365CSV(HttpServletResponse response) {   
		try {
			response.setContentType("text/plain; charset=utf-8");
			List<String> csvFromDB = getOpsumHome().getHistoricalOpsum365DaysBack();
			for (String string : csvFromDB) {
				response.getWriter().print(String.format("%s\n",string));
			}
			
		} catch (Exception e) {
			log.error(e,e);
		}
	}
	@RequestMapping(value = "/opsum/pjm/hist/730/csv")
	public void getPJMHistorical730CSV(HttpServletResponse response) {   
		try {
			response.setContentType("text/plain; charset=utf-8");
			List<String> csvFromDB = getOpsumHome().getHistoricalOpsum730DaysBack();
			for (String string : csvFromDB) {
				response.getWriter().print(String.format("%s\n",string));
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	@RequestMapping(value = "/opsum/pjm/hist/season/{season}/{yearParam}/csv")
	public void getPJMHistoricalDaysCSV(HttpServletResponse response, @PathVariable Optional<String> season, @PathVariable Optional<Integer> yearParam ) {   
		try {
			int year = yearParam.get();
			LocalDate now = LocalDate.now();
			if (year > now.getYear()) return; // no future data.
			LocalDate histDate = new LocalDate(year,1,1);
			LocalDate start = null;
			LocalDate end = null;
			
			switch (season.get().toUpperCase()) {
			case "WINTER":
				if (year == now.getYear()) return; //winter starts yx Dec21 and ends the next year
				start = new LocalDate(year,12,21);
				end = new LocalDate(year+1,3,20);
				if (now.isBefore(end)) return;
				break;
			case "SUMMER":
				start = new LocalDate(year,6,21);
				end = new LocalDate(year,9,20);
				if (now.getYear() == year && now.isBefore(end)) return; // have to be after end of summer;
				break;
			case "FALL":
				start = new LocalDate(year,9,21);
				end = new LocalDate(year,12,20);
				if (now.getYear() == year && now.isBefore(end)) return;
				break;
			case "SPRING":
				start = new LocalDate(year,3,21);
				end = new LocalDate(year,6,20);
				if (now.getYear() == year && now.isBefore(end)) return;
				break;
			default:
				log.error(String.format("/opsum/pjm/hist/season/{season}/{year}/csv: Can't process %s. Only 'SUMMER' or 'WINTER allowed' ", season.get()));
				return;
			}
			response.setContentType("text/plain; charset=utf-8");
			
			List<String> csvFromDB = getOpsumHome().getHistoricalOpsumBetweenDates(start.toDate(), end.toDate());
			for (String string : csvFromDB) {
				response.getWriter().print(String.format("%s\n",string));
			}
			
		} catch (Exception e) {
			log.error(e,e);
		}
	}
	@RequestMapping(value = "/opsum/pjm/{oprdate}")
	public PJMOpSumReportObject getPJMRealTimeCSV(HttpServletResponse response,@PathVariable Optional<String> oprdate) {   
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		PJMOpSumReportObject reportObjectForDate = opsumHome.getReportObjectForDate(oprDate);
		return reportObjectForDate;
	}

	public PJMOpSumHome getOpsumHome() {
		return opsumHome;
	}

	public void setOpsumHome(PJMOpSumHome opsumHome) {
		this.opsumHome = opsumHome;
	}

}
