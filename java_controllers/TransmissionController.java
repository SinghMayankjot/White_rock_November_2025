package com.gbe.mimir.controller;
	
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletResponse;

import org.joda.time.format.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.gbe.mimir.tieflow.home.GenscapeLineDTO;
import com.gbe.mimir.tieflow.home.GenscapeLineDTOEnvelope;
import com.gbe.mimir.tieflow.home.GenscapeTransmissionDTO;
import com.gbe.mimir.tieflow.home.GenscapeTransmissionHome;
import com.google.common.collect.Maps;

@RestController
public class TransmissionController {
	private GenscapeTransmissionHome genscapeHome;
	
	@RequestMapping(value ={ "/transmission/genscape/get-lines/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public GenscapeLineDTOEnvelope getGenscapeLines(@PathVariable String oprdate){
		GenscapeLineDTOEnvelope env = new GenscapeLineDTOEnvelope();
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
		List<GenscapeLineDTO> genscapeLines = getGenscapeHome().getGenscapeLines(date);
		env.setDto(genscapeLines);
		return env;
	}
	@RequestMapping(value ={ "/transmission/genscape/get-lines/hourly/{lineId}/{oprdate}/csv"}, method = RequestMethod.GET, produces = "application/json")
	public void getGenscapeLine(HttpServletResponse response, @PathVariable String oprdate, @PathVariable String lineId){
//		//1068551090 Cloverdale	Lexington
		//10365 STP RFC1
//		//1068551073 Beddington Black Oak
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
		List<GenscapeTransmissionDTO> data = getGenscapeHome().getHourlyAverageGenscapeLine(date, lineId);
		response.setContentType("text/plain; charset=utf-8");
		Map<Integer,GenscapeTransmissionDTO> mapToProcess =  Maps.uniqueIndex(data, new GenscapeTransmissionDTOOprHourFunction());
		for (int i = 1; i < 25; i++) {
			String loadAsString=null;
			if (mapToProcess.containsKey(i)) {
				loadAsString = String.format("%s\n", mapToProcess.get(i).getMwDelivered());
			}else {
				loadAsString = String.format("%s\n", "");
			}
			try {
				response.getWriter().print(loadAsString);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		
	}
	
	@RequestMapping(value ={ "/transmission/genscape/get-line/{lineId}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public GenscapeLineDTOEnvelope getGenscapeLines(@PathVariable String lineId, @PathVariable String oprdate){
		GenscapeLineDTOEnvelope env = new GenscapeLineDTOEnvelope();
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
		List<GenscapeLineDTO> genscapeLines = getGenscapeHome().getGenscapeLineForOprDate(lineId,date);
		env.setDto(genscapeLines);
		return env;
	}
	
	
	
	public GenscapeTransmissionHome getGenscapeHome() {
		return genscapeHome;
	}

	public void setGenscapeHome(GenscapeTransmissionHome genscapeHome) {
		this.genscapeHome = genscapeHome;
	}
	

}
