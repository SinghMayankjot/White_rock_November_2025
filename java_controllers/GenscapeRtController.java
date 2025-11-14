package com.gbe.mimir.controller;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import javax.servlet.http.HttpServletResponse;

import org.joda.time.LocalDateTime;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.ISODateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.gbe.mimir.genscape.home.PlantUpdate;
import com.gbe.mimir.genscape.home.PlantUpdateDTOEnvelope;
import com.gbe.mimir.genscape.home.FrequencyEvent;
import com.gbe.mimir.genscape.home.FrequencyEventEnvelope;
import com.gbe.mimir.genscape.home.FrequencyEventHome;
import com.gbe.mimir.genscape.home.Plant;
import com.gbe.mimir.genscape.home.PlantInfoDTOEnvelope;
import com.gbe.mimir.genscape.home.PlantInfoHome;
import com.gbe.mimir.genscape.home.PlantUpdateHome;
import com.gbe.mimir.genscape.home.PlantXrefDto;
import com.gbe.mimir.genscape.home.TransmissionHome;
import com.gbe.mimir.genscape.home.TransmissionLineUpdate;
import com.gbe.mimir.genscape.home.TransmissionUpdateDtoEnvelope;

@RestController
public class GenscapeRtController {
	private PlantInfoHome plantInfoHome;
	private PlantUpdateHome plantUpdateHome;
	private TransmissionHome transmissionHome;
	private FrequencyEventHome frequencyEventHome;
	
	@RequestMapping(value = "/generation/genscape/plantinfo/all", method = RequestMethod.GET, produces = "application/json")
	public PlantInfoDTOEnvelope getPlantList(){
		PlantInfoDTOEnvelope envelope = new PlantInfoDTOEnvelope();
		try{
			List<Plant> dtos = plantInfoHome.getPlantList();
			envelope.setPayload(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}
	@RequestMapping(value = "/generation/genscape/plantinfo/xref", method = RequestMethod.GET, produces = "application/json")
	public List<PlantXrefDto> getPlantXrefList(){
		try{
			return plantInfoHome.getXrefList();
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}
	@RequestMapping(value = "/generation/genscape/plantinfo/formarket/{market}", method = RequestMethod.GET, produces = "application/json")
	public PlantInfoDTOEnvelope getPlantListForMarket(HttpServletResponse response,@PathVariable Optional<String> market){
		PlantInfoDTOEnvelope envelope = new PlantInfoDTOEnvelope();
		try{
			List<Plant> dtos = plantInfoHome.getPlantListForMarket(market.get());
			envelope.setPayload(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}
	@RequestMapping(value = "/generation/genscape/plantrt/all/{fromtimestamp}", method = RequestMethod.GET, produces = "application/json")
	public PlantUpdateDTOEnvelope getUniqueMessageTimeFrameList(HttpServletResponse response,@PathVariable Optional<String> fromtimestamp){
		PlantUpdateDTOEnvelope envelope = new PlantUpdateDTOEnvelope();
		try{
			Date oprDate = DateTimeFormat.forPattern("MMddyyyyHHmmss").parseLocalDateTime(fromtimestamp.get()).toDate();
			List<PlantUpdate> dtos = plantUpdateHome.getUniqueMessagePlantForTimeFrameList(oprDate);
			envelope.setPayload(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}
	@RequestMapping(value = "/generation/genscape/plantrt/plant/{fromtimestamp}/{plantid}", method = RequestMethod.GET, produces = "application/json")
	public PlantUpdateDTOEnvelope getUniqueMessagePlantForTimeFrameList(HttpServletResponse response,@PathVariable Optional<String> fromtimestamp,@PathVariable Optional<Long> plantid){
		PlantUpdateDTOEnvelope envelope = new PlantUpdateDTOEnvelope();
		try{
			Date oprDate = DateTimeFormat.forPattern("MMddyyyyHHmmss").parseLocalDate(fromtimestamp.get()).toDate();
			List<PlantUpdate> dtos = plantUpdateHome.getUniqueMessagePlantForTimeFrameList(plantid.get(),oprDate);
			envelope.setPayload(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}
	@RequestMapping(value = "/generation/genscape/plantrt/hourly/from/{oprdate}/{oprhour}", method = RequestMethod.GET, produces = "application/json")
	public PlantUpdateDTOEnvelope getPlantUpdatesByHourForTimeFrameList(HttpServletResponse response,@PathVariable Optional<String> oprdate,@PathVariable Optional<Integer> oprhour){
		PlantUpdateDTOEnvelope envelope = new PlantUpdateDTOEnvelope();
		try{
			Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
			Integer hour = Integer.valueOf(oprhour.get());
			List<PlantUpdate> dtos = plantUpdateHome.getPlantUpdatesByHourForTimeFrameList(oprDate,hour);
			envelope.setPayload(dtos);
		}catch(Exception e){
				e.printStackTrace();
		}
		return envelope;
	}
	@RequestMapping(value = "/generation/genscape/plantrt/daily/{oprdate}/{plantid}", method = RequestMethod.GET, produces = "application/json")
	public PlantUpdateDTOEnvelope XXXgetPlantUpdatesByHourForTimeFrameList(HttpServletResponse response,@PathVariable Optional<String> oprdate,@PathVariable Optional<Integer> plantid){
		PlantUpdateDTOEnvelope envelope = new PlantUpdateDTOEnvelope();
		try{
			Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
			Integer plantId = Integer.valueOf(plantid.get());
			List<PlantUpdate> dtos = plantUpdateHome.getHourlyObservationsForPlant(oprDate,plantId);
			envelope.setPayload(dtos);
		}catch(Exception e){
				e.printStackTrace();
		}
		return envelope;
	}
	@RequestMapping(value = "/generation/genscape/plantrt/lasthourlyobservation", method = RequestMethod.GET, produces = "application/json")
	public String getLastForecastForOprDate(){
		try{
			Date date = plantUpdateHome.getLastHourlyObservationRunTimestamp();
			if (date == null) return null;
			LocalDateTime ldt = new LocalDateTime(date.getTime());// yyyy-MM-dd'T'HH:mm:ssZZ
			return ldt.toString("yyyy-MM-dd'T'HH:mm:ssZZ");
//			return ISODateTimeFormat.dateTimeNoMillis().print(date.getTime());
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}
	@RequestMapping(value = "/transmission/genscape/fromhoursback/{hoursback}", method = RequestMethod.GET, produces = "application/json")
	public TransmissionUpdateDtoEnvelope getLastTransmissionIntervalsFromTimestamp(HttpServletResponse response,@PathVariable Optional<Integer> hoursback){
		TransmissionUpdateDtoEnvelope envelope = new TransmissionUpdateDtoEnvelope();
		try{
			List<TransmissionLineUpdate> dtos = transmissionHome.getLastIntervalsForHoursBack(hoursback.get());
			envelope.setPayload(dtos);
		}catch(Exception e){
				e.printStackTrace();
		}
		return envelope;
	}
	@RequestMapping(value = "/transmission/genscape/lasthourlyobservation/timestamp", method = RequestMethod.GET, produces = "application/json")
	public String getLastHourlyObservationRunTimestamp(){
		try{
			Date date = transmissionHome.getLastHourlyObservationRunTimestamp();
			if (date == null) return null;
			return ISODateTimeFormat.dateTimeNoMillis().print(date.getTime());
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}
	@RequestMapping(value = "/genscape/frequencyevent/lastonehundred", method = RequestMethod.GET, produces = "application/json")
	public FrequencyEventEnvelope getLastOneHundredFrequencyEvents(){
		FrequencyEventEnvelope envelope = new FrequencyEventEnvelope();
		try{
			List<FrequencyEvent> dtos = frequencyEventHome.getFrequenceEventList();
			envelope.setPayload(dtos);
		}catch(Exception e){
				e.printStackTrace();
		}
		return envelope;
	}
/*
 * 
 */
	public PlantInfoHome getPlantInfoHome() {
		return plantInfoHome;
	}
	public void setPlantInfoHome(PlantInfoHome plantInfoHome) {
		this.plantInfoHome = plantInfoHome;
	}
	public PlantUpdateHome getPlantUpdateHome() {
		return plantUpdateHome;
	}
	public void setPlantUpdateHome(PlantUpdateHome plantUpdateHome) {
		this.plantUpdateHome = plantUpdateHome;
	}
	public TransmissionHome getTransmissionHome() {
		return transmissionHome;
	}
	public void setTransmissionHome(TransmissionHome transmissionHome) {
		this.transmissionHome = transmissionHome;
	}
	public FrequencyEventHome getFrequencyEventHome() {
		return frequencyEventHome;
	}
	public void setFrequencyEventHome(FrequencyEventHome frequencyEventHome) {
		this.frequencyEventHome = frequencyEventHome;
	}

}
