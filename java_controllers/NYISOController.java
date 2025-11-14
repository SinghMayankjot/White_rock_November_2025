package com.gbe.mimir.controller;

import java.util.Optional;

import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;
import org.joda.time.LocalDate;
import org.joda.time.format.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.gbe.mimir.home.NYISODayAheadLoadForecastHome;

@RestController
public class NYISOController {
	private Logger log = Logger.getLogger(getClass());
	private NYISODayAheadLoadForecastHome nyisoDaLoadForecasthome;
	
	@RequestMapping(value ={ "/nyiso/model/DA-Energy/{oprdate}/csv"}, method = RequestMethod.GET, produces = "application/json")
	public void getNYSIODAEnergyModel(HttpServletResponse response, @PathVariable Optional<String> oprdate){
		LocalDate date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get());
		try {
			response.getWriter().print(String.format("%s\n", nyisoDaLoadForecasthome.getNyisoDaMarketEnergyReport(date)));
		}catch(Exception ex) {
			log.error(ex,ex);
		}
	}
	public void setNyisoDaLoadForecasthome(NYISODayAheadLoadForecastHome nyisoDaLoadForecasthome) {
		this.nyisoDaLoadForecasthome = nyisoDaLoadForecasthome;
	}


}
