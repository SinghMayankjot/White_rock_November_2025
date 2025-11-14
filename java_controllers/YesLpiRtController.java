package com.gbe.mimir.controller;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.gbe.mimir.yes.lpi.home.GbeLpiTransmissionLineDto;
import com.gbe.mimir.yes.lpi.home.GbeLpiTransmissionLinesEnvelope;
import com.gbe.mimir.yes.lpi.home.LatestTickDto;
import com.gbe.mimir.yes.lpi.home.LatestTickEnvelope;
import com.gbe.mimir.yes.lpi.home.YesDailyMeasurementDto;
import com.gbe.mimir.yes.lpi.home.YesLpiDailyMeasurementEnvelope;
import com.gbe.mimir.yes.lpi.home.YesLpiFiveMinuteEnvelope;
import com.gbe.mimir.yes.lpi.home.YesLpiFiveMinuteInterval;
import com.gbe.mimir.yes.lpi.home.YesLpiFiveMinuteIntervalHome;
import com.gbe.mimir.yes.lpi.home.YesLpiHourlyMeasurementHome;
import com.gbe.mimir.yes.lpi.home.YesLpiMeasurementPointEnvelope;
import com.gbe.mimir.yes.lpi.home.YesLpiMeasurementPointHome;
import com.gbe.mimir.yes.lpi.home.YesMeasurementPointDto;

@RestController
public class YesLpiRtController {
	private Logger log = Logger.getLogger(getClass());
	private YesLpiFiveMinuteIntervalHome ylFiveMinuteHome;
	private YesLpiHourlyMeasurementHome ylHourlyMeasurementHome;
	private YesLpiMeasurementPointHome ylMeasurementPointHome;
	private DateTimeFormatter mimirDatePattern = DateTimeFormat.forPattern("MMddyyyy");
	private DateTimeFormatter mimirTimestampPattern = DateTimeFormat.forPattern("yyyyMMddHHmm");

	@RequestMapping(value = "/generation/yeslpi/plantinfo/all", method = RequestMethod.GET, produces = "application/json")
	public YesLpiMeasurementPointEnvelope getPlantList(){
		YesLpiMeasurementPointEnvelope envelope = new YesLpiMeasurementPointEnvelope();
		try{
			List<YesMeasurementPointDto> dtos = ylMeasurementPointHome.getAllMeasurementPoints();
			envelope.setPayload(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}
	@RequestMapping(value = "/generation/yesLpi/fiveminute/lastHoursintervals", method = RequestMethod.GET, produces = "application/json")
	public YesLpiFiveMinuteEnvelope getLasthoursIntervalSet(){
		YesLpiFiveMinuteEnvelope envelope = new YesLpiFiveMinuteEnvelope();
		try{
			List<YesLpiFiveMinuteInterval> dtos = ylFiveMinuteHome.getLastHoursIntervalSet();
			envelope.setPayload(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}
	@RequestMapping(value = "/generation/yesLpi/fiveminute/allintervals/{objectid}/{startdate}/{enddate}", method = RequestMethod.GET, produces = "application/json")
	public YesLpiFiveMinuteEnvelope getIntervalsForOprDate(HttpServletResponse response,
														   @PathVariable Optional<Long> objectid,
														   @PathVariable Optional<String> startdate,@PathVariable Optional<String> enddate){

		Date startDate = mimirDatePattern.parseLocalDate(startdate.get()).toDate();
		Date endDate = mimirDatePattern.parseLocalDate(enddate.get()).toDate();
		YesLpiFiveMinuteEnvelope envelope = new YesLpiFiveMinuteEnvelope();
		try{
			List<YesLpiFiveMinuteInterval> dtos = ylFiveMinuteHome.getAllIntervalsBetween(objectid.get(),startDate,endDate);
			envelope.setPayload(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}
	@RequestMapping(value = "/generation/yesLpi/plant/oneMinute/allintervalsBetween/{startTimestamp}/{endTimestamp}", method = RequestMethod.GET, produces = "application/json")
	public LatestTickEnvelope getAllOneMinutePlantIntervalsBetween(HttpServletResponse response,@PathVariable Optional<String> startTimestamp, @PathVariable Optional<String> endTimestamp){
		LatestTickEnvelope envelope = new LatestTickEnvelope();
		try{
			Date start =  mimirTimestampPattern.parseLocalDateTime(startTimestamp.get()).toDate();
			Date end =  mimirTimestampPattern.parseLocalDateTime(endTimestamp.get()).toDate();
			List<LatestTickDto> dtos = ylFiveMinuteHome.getAllOneMinutePlantIntervalsBetween(start,end);
			envelope.setPayload(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}
	@RequestMapping(value = "/generation/yesLpi/hourly/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public YesLpiDailyMeasurementEnvelope getAllMeasurementsFor(HttpServletResponse response,@PathVariable Optional<String> oprdate){
		Date oprDate = mimirDatePattern.parseLocalDate(oprdate.get()).toDate();
		YesLpiDailyMeasurementEnvelope envelope = new YesLpiDailyMeasurementEnvelope();
		try{
			List<YesDailyMeasurementDto> dtos = ylHourlyMeasurementHome.getAllMeasurementsFor(oprDate);
			envelope.setPayload(dtos);
		}catch(Exception e){
			log.error(String.format("/generation/yesLpi/hourly/%s",oprdate.get()));
			log.error(e,e);
		}
		return envelope;
	}
	@RequestMapping(value = "/generation/yesLpi/hourly/{oprdate}/{yesObjectId}", method = RequestMethod.GET, produces = "application/json")
	public YesLpiDailyMeasurementEnvelope getUniqueMessageTimeFrameList(HttpServletResponse response,@PathVariable Optional<String> oprdate,@PathVariable Optional<Long> yesObjectId){
		YesLpiDailyMeasurementEnvelope envelope = new YesLpiDailyMeasurementEnvelope();
		try{
			Date oprDate = mimirDatePattern.parseLocalDate(oprdate.get()).toDate();
			List<YesDailyMeasurementDto> dtos = ylHourlyMeasurementHome.getMeasurementPointForDay(oprDate, yesObjectId.get());
			envelope.setPayload(dtos);
		}catch(Exception e){
			log.error(String.format("/generation/yesLpi/hourly/%s/%s",oprdate.get(),yesObjectId.get()));
			log.error(e,e);
		}
		return envelope;
	}
	@RequestMapping(value = "/generation/yesLpi/transmissionLine", method = RequestMethod.GET, produces = "application/json")
	public GbeLpiTransmissionLinesEnvelope getGbeLpiTransmissionLines(){
		GbeLpiTransmissionLinesEnvelope envelope = new GbeLpiTransmissionLinesEnvelope();
		try{

			List<GbeLpiTransmissionLineDto> dtos = ylMeasurementPointHome.getGbeLpiTransmissionLines();
			envelope.setPayload(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}
	@RequestMapping(value = "/generation/yesLpi/transmission/oneMinute/intervalsBetween/{startTimestamp}/{endTimestamp}", method = RequestMethod.GET, produces = "application/json")
	public LatestTickEnvelope getGbeLpiTransmissionLinesLastIntervals(HttpServletResponse response,@PathVariable Optional<String> startTimestamp, @PathVariable Optional<String> endTimestamp){
		LatestTickEnvelope envelope = new LatestTickEnvelope();
		try{
			Date start =  mimirTimestampPattern.parseLocalDateTime(startTimestamp.get()).toDate();
			Date end =  mimirTimestampPattern.parseLocalDateTime(endTimestamp.get()).toDate();
			List<LatestTickDto> dtos = ylFiveMinuteHome.getOneMinuteGbeTxIntervalsBetween(start,end);
			envelope.setPayload(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}
	@RequestMapping(value = "/generation/yesLpi/transmission/oneMinute/intervalsBetween/{objectid}/{startTimestamp}/{endTimestamp}", method = RequestMethod.GET, produces = "application/json")
	public LatestTickEnvelope getGbeLpiTransmissionLineIntervalsBetween(HttpServletResponse response,
																		@PathVariable Optional<Long> objectid,
																		@PathVariable Optional<String> startTimestamp, @PathVariable Optional<String> endTimestamp){
		LatestTickEnvelope envelope = new LatestTickEnvelope();
		try{
			Long id = objectid.get();
			Date start =  mimirTimestampPattern.parseLocalDateTime(startTimestamp.get()).toDate();
			Date end =  mimirTimestampPattern.parseLocalDateTime(endTimestamp.get()).toDate();
			List<LatestTickDto> dtos = ylFiveMinuteHome.getOneMinuteTxLineIntervalsBetween(id,start,end);
			envelope.setPayload(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}

	//intention is for Bath County but can be used with any LPI object ID
	@RequestMapping(value="/generation/yesLpi/hourly/{objectid}/{oprDate}/csv", method = RequestMethod.GET)
	public void getHourlyGenerationFromLMPCSV(HttpServletResponse response, @PathVariable Optional<Long> objectid, @PathVariable Optional<String> oprDate) {
		Date oprdate = mimirDatePattern.parseLocalDate(oprDate.get()).toDate();
		Long id = objectid.get();

		List<String> returnList = ylHourlyMeasurementHome.getCSVGenerationPayload(oprdate, id);
		for (String s : returnList) {
			try {
				response.getWriter().print(String.format("%s\n",s));
			} catch (IOException e) {
				e.printStackTrace();
			}
		}

	}

	/*
	 *
	 */
	public YesLpiFiveMinuteIntervalHome getYlFiveMinuteHome() {
		return ylFiveMinuteHome;
	}
	public void setYlFiveMinuteHome(YesLpiFiveMinuteIntervalHome ylFiveMinuteHome) {
		this.ylFiveMinuteHome = ylFiveMinuteHome;
	}
	public YesLpiHourlyMeasurementHome getYlHourlyMeasurementHome() {
		return ylHourlyMeasurementHome;
	}
	public void setYlHourlyMeasurementHome(YesLpiHourlyMeasurementHome ylHourlyMeasurementHome) {
		this.ylHourlyMeasurementHome = ylHourlyMeasurementHome;
	}
	public YesLpiMeasurementPointHome getYlMeasurementPointHome() {
		return ylMeasurementPointHome;
	}
	public void setYlMeasurementPointHome(YesLpiMeasurementPointHome ylMeasurementPointHome) {
		this.ylMeasurementPointHome = ylMeasurementPointHome;
	}
}
