package com.gbe.mimir.controller;

import java.util.List;
import java.util.Optional;

import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gbe.mimir.opsum.home.MisoMomFReportObject;
import com.gbe.mimir.opsum.home.MisoOperatingMarginFrcstGen;
import com.gbe.mimir.opsum.home.MisoOperatingMarginHome;

@RestController
public class MisoMultidayOperatingMarginController {
	private Logger log = Logger.getLogger(getClass());
	private MisoOperatingMarginHome home;
	
	@RequestMapping(value = "/opsum/miso/summary/latest/csv")
	public void getMOMFgenSummaryCSV(HttpServletResponse response) {   
		try {
			List<MisoOperatingMarginFrcstGen> list = home.getLatestSummaryOperatingMarginForecast();
			
			for (MisoOperatingMarginFrcstGen dto : list) {
				response.getWriter().print(dto.toCsvString());
			}
		}catch (Exception e) {
			log.error(e,e);
		}
	}
	@RequestMapping(value = "/opsum/miso/summary/region/latest/{region}/csv")
	public void getMOMFgenRegionSummaryCSV(HttpServletResponse response, @PathVariable Optional<String> region) {   
		try {
			String region2 = region.get();
			List<MisoOperatingMarginFrcstGen> list = home.getLatestSummaryOperatingMarginForecast(region2);
			MisoMomFReportObject report = new MisoMomFReportObject(list);
			response.getWriter().print(report.getColumnHeaders());
			response.getWriter().print(report.getBody());
		}catch (Exception e) {
			log.error(e,e);
		}
	}
	public void setHome(MisoOperatingMarginHome home) {
		this.home = home;
	}
	
}
