package com.gbe.mimir.controller;

import java.math.RoundingMode;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import javax.servlet.http.HttpServletResponse;

import org.joda.time.LocalDate;
import org.joda.time.LocalDateTime;
import org.joda.time.format.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.gbe.mimir.solar.home.ErcotSolar5MinActualDto;
import com.gbe.mimir.solar.home.ErcotSolarForecastActualsDto;
import com.gbe.mimir.solar.home.ErcotSolarHome;
import com.gbe.mimir.solar.home.ForecastDeltaRow;
import com.gbe.mimir.solar.home.MisoSolarActualDto;
import com.gbe.mimir.solar.home.MisoSolarForecastDto;
import com.gbe.mimir.solar.home.MisoSolarHome;
import com.gbe.mimir.solar.home.PjmMeteologicaSolarHome;
import com.gbe.mimir.solar.home.PjmSolarForecastDeltaEnvelope;
import com.gbe.mimir.solar.home.PjmSolarGenDTOEnvelope;
import com.gbe.mimir.solar.home.PjmSolarHome;
import com.gbe.mimir.solar.home.PjmSolarMeasurementDto;
import com.gbe.mimir.wind.home.WindGenStatsDto;

@RestController
public class SolarController {
	private PjmSolarHome solarHome;
	private ErcotSolarHome ercotSolarHome;
	private MisoSolarHome misoSolarHome;
	private PjmMeteologicaSolarHome pjmMetSolarHome;

	@RequestMapping(value = "/solar/generation/pjm/actual/today", method = RequestMethod.GET, produces = "application/json")
	public PjmSolarGenDTOEnvelope getTodaysSolarGeneration(){
		PjmSolarGenDTOEnvelope envelope = new PjmSolarGenDTOEnvelope();
		try{
			List<PjmSolarMeasurementDto> dtos = solarHome.getTodaysSolarGeneration();
			envelope.setPayload(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}
	@RequestMapping(value = "/solar/generation/pjm/actual/latestinterval", method = RequestMethod.GET, produces = "application/json")
	public PjmSolarGenDTOEnvelope getLatestSolarGeneration(){
		PjmSolarGenDTOEnvelope envelope = new PjmSolarGenDTOEnvelope();
		try{
			List<PjmSolarMeasurementDto> dtos = solarHome.getLatestSolarGeneration();
			envelope.setPayload(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}
	@RequestMapping(value = "/solar/generation/pjm/actual/date/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public PjmSolarGenDTOEnvelope getSolarGenerationForDate(HttpServletResponse response,@PathVariable Optional<String> oprdate){
		PjmSolarGenDTOEnvelope envelope = new PjmSolarGenDTOEnvelope();
		try{
			Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
			List<PjmSolarMeasurementDto> dtos = solarHome.getSolarGenerationForDate(oprDate);
			envelope.setPayload(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}

	@RequestMapping(value = "/solar/generation/pjm/forecast/today", method = RequestMethod.GET, produces = "application/json")
	public PjmSolarGenDTOEnvelope getMostSolarRecentForecast(){
		PjmSolarGenDTOEnvelope envelope = new PjmSolarGenDTOEnvelope();
		try{
			List<PjmSolarMeasurementDto> dtos = solarHome.getMostRecentForecast();
			envelope.setPayload(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}
	@RequestMapping(value = "/solar/generation/pjm/hourly/btm/forecast/current", method = RequestMethod.GET, produces = "application/json")
	public PjmSolarGenDTOEnvelope getMostRecentHourlySolarBtm(){
		PjmSolarGenDTOEnvelope envelope = new PjmSolarGenDTOEnvelope();
		try{
			List<PjmSolarMeasurementDto> dtos = solarHome.getMostRecentHourlySolarBtm();
			envelope.setPayload(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}
	@RequestMapping(value = "/solar/generation/pjm/hourly/rto/forecast/current", method = RequestMethod.GET, produces = "application/json")
	public PjmSolarGenDTOEnvelope getMostRecentHourlySolarForecast(){
		PjmSolarGenDTOEnvelope envelope = new PjmSolarGenDTOEnvelope();
		try{
			List<PjmSolarMeasurementDto> dtos = solarHome.getMostRecentHourlyForecast();
			envelope.setPayload(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}
	@RequestMapping(value = "/solar/generation/pjm/hourly/forecast/met/current", method = RequestMethod.GET, produces = "application/json")
	public PjmSolarGenDTOEnvelope getMostRecentMetHourlySolarForecast(){
		PjmSolarGenDTOEnvelope envelope = new PjmSolarGenDTOEnvelope();
		try{
			List<PjmSolarMeasurementDto> dtos = pjmMetSolarHome.getMostRecentHourlyForecast();
			envelope.setPayload(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}
	@RequestMapping(value = "/solar/generation/pjm/forecast/oprdate/oprhour/avg/{oprdate}/{oprhour}", method = RequestMethod.GET, produces = "application/json")
	public PjmSolarGenDTOEnvelope getForecastAvgForDateHour(HttpServletResponse response,@PathVariable Optional<String> oprdate,@PathVariable Optional<String> oprhour){
		PjmSolarGenDTOEnvelope envelope = new PjmSolarGenDTOEnvelope();
		try{
			Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
			Integer hour = Integer.valueOf(oprhour.get());
			List<PjmSolarMeasurementDto> dtos = solarHome.getForecastAvgForDateHour(oprDate,hour);
			envelope.setPayload(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}
	@RequestMapping(value = "/solar/generation/pjm/forecast/last/oprdate/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public PjmSolarGenDTOEnvelope getLastForecastForOprDate(HttpServletResponse response,@PathVariable Optional<String> oprdate){
		PjmSolarGenDTOEnvelope envelope = new PjmSolarGenDTOEnvelope();
		try{
			Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
			List<PjmSolarMeasurementDto> dtos = solarHome.getSolarForecastForDate(oprDate);
			envelope.setPayload(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}
	@RequestMapping(value = "/solar/generation/pjm/forecast/met/last/oprdate/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public PjmSolarGenDTOEnvelope getMetLastForecastForOprDate(HttpServletResponse response,@PathVariable Optional<String> oprdate){
		PjmSolarGenDTOEnvelope envelope = new PjmSolarGenDTOEnvelope();
		try{
			Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
			List<PjmSolarMeasurementDto> dtos = pjmMetSolarHome.getSolarForecastForDate(oprDate);
			envelope.setPayload(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}
	@RequestMapping(value = "/solar/generation/pjm/forecast/met/last/oprdate/{oprdate}/csv", method = RequestMethod.GET)
	public void getMetLastForecastForOprDateCSV(HttpServletResponse response,@PathVariable Optional<String> oprdate){
		response.setContentType("text/plain; charset=utf-8");
		try{
			Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
			List<PjmSolarMeasurementDto> dtos = pjmMetSolarHome.getSolarForecastForDate(oprDate);
			for (PjmSolarMeasurementDto d : dtos) {
				response.getWriter().print(String.format("%s\n",d.getValue()));
			}
		}catch(Exception e){
			e.printStackTrace();
		}

	}
	@RequestMapping(value = "/solar/generation/pjm/forecast/gbe/last/oprdate/{oprdate}/csv", method = RequestMethod.GET)
	public void getGBELastForecastForOprDateCSV(HttpServletResponse response,@PathVariable Optional<String> oprdate){
		response.setContentType("text/plain; charset=utf-8");
		try{
			Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
			List<String> dtos = solarHome.getGBESolarForecastForDate(oprDate);
			for (String d : dtos) {
				response.getWriter().print(String.format("%s\n",d));
			}
		}catch(Exception e){
			e.printStackTrace();
		}

	}

	//Jerry's PJM Load Sheet
	@RequestMapping(value = "/solar/generation/pjm/actual/5min/{oprdate}/csv", method = RequestMethod.GET, produces = "application/json")
	public void getPJMActualForOprDateCSV(HttpServletResponse response,@PathVariable Optional<String> oprdate){
		response.setContentType("text/plain; charset=utf-8");
		try{
			Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
			List<String> csvsFromDataBase = solarHome.getPJMActualSolarGrid(oprDate);
			try{
				for (String string : csvsFromDataBase) {
					response.getWriter().print(String.format("%s\n",string));
				}
			}catch (Exception e){
				e.printStackTrace();
			}
		}catch(Exception e){
			e.printStackTrace();
		}
	}
	//Jerry's PJM Load Sheet
	@RequestMapping(value = "/solar/generation/pjm/forecast/5min/{oprdate}/csv", method = RequestMethod.GET, produces = "application/json")
	public void getPJMLastForecastForOprDateCSV(HttpServletResponse response,@PathVariable Optional<String> oprdate){
		response.setContentType("text/plain; charset=utf-8");
		try{
			Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
			List<String> csvsFromDataBase = solarHome.getPJMForecastSolarGrid(oprDate);
			try{
				for (String string : csvsFromDataBase) {
					response.getWriter().print(String.format("%s\n",string));
				}
			}catch (Exception e){
				e.printStackTrace();
			}
		}catch(Exception e){
			e.printStackTrace();
		}
	}

	//Graham Hourly
	@RequestMapping(value = "/solar/generation/pjm/actual/hourly/{oprdate}/csv", method = RequestMethod.GET, produces = "application/json")
	public void getPJMActualForOprDateHourlyCSV(HttpServletResponse response,@PathVariable Optional<String> oprdate){
		response.setContentType("text/plain; charset=utf-8");
		try{
			Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
			List<String> csvsFromDataBase = solarHome.getPJMActualSolarHourly(oprDate);
			try{
				for (String string : csvsFromDataBase) {
					response.getWriter().print(String.format("%s\n",string));
				}
			}catch (Exception e){
				e.printStackTrace();
			}
		}catch(Exception e){
			e.printStackTrace();
		}
	}

	//Graham Hourly
	@RequestMapping(value = "/solar/generation/pjm/forecast/hourly/{oprdate}/{offset}/csv", method = RequestMethod.GET, produces = "application/json")
	public void getPJMLastForecastForOprDateWithOffsetCSV(HttpServletResponse response,@PathVariable Optional<String> oprdate, @PathVariable Integer offset){
		response.setContentType("text/plain; charset=utf-8");
		try{
			Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
			List<String> csvsFromDataBase = solarHome.getPJMForecastSolarHourlyAsOf(oprDate, offset);
			try{
				for (String string : csvsFromDataBase) {
					response.getWriter().print(String.format("%s\n",string));
				}
			}catch (Exception e){
				e.printStackTrace();
			}
		}catch(Exception e){
			e.printStackTrace();
		}
	}
	//Graham Hourly
	@RequestMapping(value = "/solar/generation/pjm/forecast/hourly/{oprdate}/csv", method = RequestMethod.GET, produces = "application/json")
	public void getPJMLastForecastForOprDateLatestCSV(HttpServletResponse response,@PathVariable Optional<String> oprdate){
		response.setContentType("text/plain; charset=utf-8");
		try{
			Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
			List<String> csvsFromDataBase = solarHome.getPJMForecastSolarHourlyCurrent(oprDate);
			try{
				for (String string : csvsFromDataBase) {
					response.getWriter().print(String.format("%s\n",string));
				}
			}catch (Exception e){
				e.printStackTrace();
			}
		}catch(Exception e){
			e.printStackTrace();
		}
	}

	@RequestMapping(value = "/solar/generation/pjm/forecast/publishedon/forecastdate/oprdate/{forecastdate}/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public PjmSolarGenDTOEnvelope getYesterdaysForecastForOprDate(HttpServletResponse response,@PathVariable Optional<String> forecastdate,
																  @PathVariable Optional<String> oprdate){
		PjmSolarGenDTOEnvelope envelope = new PjmSolarGenDTOEnvelope();
		try{
			LocalDateTime startPublishedTimestamp = DateTimeFormat.forPattern("MMddyyyyHHmm").parseLocalDateTime(forecastdate.get());
			LocalDateTime endPublishedTimestamp  = startPublishedTimestamp.plusHours(1);
			Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
			List<PjmSolarMeasurementDto> dtos = solarHome.getForecastPublishedOnForOprDate(startPublishedTimestamp.toDate(),endPublishedTimestamp.toDate(),oprDate);
			envelope.setPayload(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}
	@RequestMapping(value = "/solar/generation/pjm/forecast/met/publishedon/forecastdate/oprdate/{forecastdate}/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public PjmSolarGenDTOEnvelope getYesterdaysMeteologicaForecastForOprDate(HttpServletResponse response,@PathVariable Optional<String> forecastdate,
																			 @PathVariable Optional<String> oprdate){
		PjmSolarGenDTOEnvelope envelope = new PjmSolarGenDTOEnvelope();
		try{
			LocalDateTime startPublishedTimestamp = DateTimeFormat.forPattern("MMddyyyyHHmm").parseLocalDateTime(forecastdate.get());
			LocalDateTime endPublishedTimestamp  = startPublishedTimestamp.plusHours(1);
			Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
			List<PjmSolarMeasurementDto> dtos = pjmMetSolarHome.getForecastPublishedOnForOprDate(startPublishedTimestamp.toDate(),endPublishedTimestamp.toDate(),oprDate);
			envelope.setPayload(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}
	@RequestMapping(value = "/solar/generation/pjm/btm/today", method = RequestMethod.GET, produces = "application/json")
	public PjmSolarGenDTOEnvelope getMostSolarRecentBtm(){
		PjmSolarGenDTOEnvelope envelope = new PjmSolarGenDTOEnvelope();
		try{
			List<PjmSolarMeasurementDto> dtos = solarHome.getMostRecentBTM();
			envelope.setPayload(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}
	@RequestMapping(value = "/solar/generation/pjm/btm/oprdate/oprhour/avg/{oprdate}/{oprhour}", method = RequestMethod.GET, produces = "application/json")
	public PjmSolarGenDTOEnvelope getBtmAvgForDateHour(HttpServletResponse response,@PathVariable Optional<String> oprdate,@PathVariable Optional<String> oprhour){
		PjmSolarGenDTOEnvelope envelope = new PjmSolarGenDTOEnvelope();
		try{
			Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
			Integer hour = Integer.valueOf(oprhour.get());
			List<PjmSolarMeasurementDto> dtos = solarHome.getBTMAvgForDateHour(oprDate,hour);
			envelope.setPayload(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}
	@RequestMapping(value = "/solar/generation/pjm/btm/last/oprdate/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public PjmSolarGenDTOEnvelope getSolarBtmForDate(HttpServletResponse response,@PathVariable Optional<String> oprdate){
		PjmSolarGenDTOEnvelope envelope = new PjmSolarGenDTOEnvelope();
		try{
			Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
			List<PjmSolarMeasurementDto> dtos = solarHome.getSolarBtmForDate(oprDate);
			envelope.setPayload(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}
	@RequestMapping(value = "/solar/generation/pjm/btm/publishedon/forecastdate/oprdate/{forecastdate}/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public PjmSolarGenDTOEnvelope getYesterdaysBtmForOprDate(HttpServletResponse response,@PathVariable Optional<String> forecastdate,
															 @PathVariable Optional<String> oprdate){
		PjmSolarGenDTOEnvelope envelope = new PjmSolarGenDTOEnvelope();
		try{
			LocalDateTime startPublishedTimestamp = DateTimeFormat.forPattern("MMddyyyyHHmm").parseLocalDateTime(forecastdate.get());
			LocalDateTime endPublishedTimestamp  = startPublishedTimestamp.plusHours(1);
			Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
			List<PjmSolarMeasurementDto> dtos = solarHome.getYesterdaysBtmForOprDate(startPublishedTimestamp.toDate(),endPublishedTimestamp.toDate(),oprDate);
			envelope.setPayload(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}
	@RequestMapping(value = "/solar/generation/pjm/forecast/deltas", method = RequestMethod.GET, produces = "application/json")
	public PjmSolarForecastDeltaEnvelope getForecastDeltas(){
		PjmSolarForecastDeltaEnvelope envelope = new PjmSolarForecastDeltaEnvelope();
		try{
			List<ForecastDeltaRow> dtos = solarHome.getForecastDeltas();
			envelope.setPayload(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}
	@RequestMapping(value = "/solar/generation/pjm/btm/deltas", method = RequestMethod.GET, produces = "application/json")
	public PjmSolarForecastDeltaEnvelope getBehindTheMeterDeltas(){
		PjmSolarForecastDeltaEnvelope envelope = new PjmSolarForecastDeltaEnvelope();
		try{
			List<ForecastDeltaRow> dtos = solarHome.getBehindTheMeterDeltas();
			envelope.setPayload(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}
	@RequestMapping(value = "/solar/generation/pjm/today/stats", method = RequestMethod.GET, produces = "application/json")
	public  WindGenStatsDto getSolarRtoStatisticsForToday(){
		WindGenStatsDto dto = solarHome.getTodaysSolarGenStats();
		return dto;
	}
	@RequestMapping(value = "/solar/forecast/pjm/today/stats", method = RequestMethod.GET, produces = "application/json")
	public  WindGenStatsDto getSolarForecastStatisticsForToday(){
		WindGenStatsDto dto = pjmMetSolarHome.getSolarForecastStats();
		return dto;
	}
	@RequestMapping(value = "/solar/btm/pjm/today/stats", method = RequestMethod.GET, produces = "application/json")
	public  WindGenStatsDto getSolarBtmStatisticsForToday(){
		WindGenStatsDto dto = solarHome.getSolarBtmStats();
		return dto;
	}
	@RequestMapping(value = "/solar/generation/pjm/max/hourly/{startdate}/{enddate}", method = RequestMethod.GET, produces = "application/json")
	public PjmSolarGenDTOEnvelope getSolarMaxCurveBetweenDates(HttpServletResponse response,@PathVariable Optional<String> startdate,@PathVariable Optional<String> enddate){
		PjmSolarGenDTOEnvelope envelope = new PjmSolarGenDTOEnvelope();
		try{
			Date startDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(startdate.get()).toDate();
			Date endDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(enddate.get()).toDate();
			List<PjmSolarMeasurementDto> dtos = solarHome.getSolarMaxCurveBetweenDates(startDate,endDate);
			envelope.setPayload(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}
	/*
	 * MISO
	 */

	@RequestMapping(value = "/solar/generation/miso/today", method = RequestMethod.GET, produces = "application/json")
	public List<MisoSolarActualDto> getMisoSolarGenToday(){
		try{
			List<MisoSolarActualDto> dtos = misoSolarHome.getMisoTodaysHourlyActuals();
			return dtos;
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}
	@RequestMapping(value = "/solar/generation/miso/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public List<MisoSolarActualDto> getMisoSolarGenForDate(@PathVariable Optional<String> oprdate){
		try{
			Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
			List<MisoSolarActualDto> dtos = misoSolarHome.getMisoHourlActualsForDate(oprDate);
			return dtos;
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}
	@RequestMapping(value = "/solar/generation/miso/{oprdate}/csv", method = RequestMethod.GET, produces = "application/json")
	public void getMisoSolarGenForDateCSV(HttpServletResponse response,@PathVariable Optional<String> oprdate){
		response.setContentType("text/plain; charset=utf-8");
		try{
			Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
			List<MisoSolarActualDto> dtos = misoSolarHome.getMisoHourlActualsForDate(oprDate);
			try {
				for (MisoSolarActualDto dto : dtos) {
					response.getWriter().print(String.format("%s\n",dto.getValue().setScale(0, RoundingMode.HALF_UP)));
				}
			}catch(Exception e) {
				e.printStackTrace();
			}
		}catch(Exception e){
			e.printStackTrace();
		}
	}
	@RequestMapping(value = "/solar/forecast/miso/da/today", method = RequestMethod.GET, produces = "application/json")
	public List<MisoSolarForecastDto> getMisoSolarForecastToday(){
		try{
			List<MisoSolarForecastDto> dtos = misoSolarHome.getMisoTodaysDaSolarForecast();
			return dtos;
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}
	@RequestMapping(value = "/solar/forecast/miso/da/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public List<MisoSolarForecastDto> getMisoSolarForecastForOprDate(@PathVariable Optional<String> oprdate){
		try{
			Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
			List<MisoSolarForecastDto> dtos = misoSolarHome.getMisoSolarDaForecastforOprDate(oprDate);
			return dtos;
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}
	@RequestMapping(value = "/solar/forecast/miso/da/{oprdate}/csv", method = RequestMethod.GET, produces = "application/json")
	public void getMisoSolarForecastForDateCSV(HttpServletResponse response,@PathVariable Optional<String> oprdate){
		response.setContentType("text/plain; charset=utf-8");
		try{
			Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
			List<MisoSolarForecastDto> dtos = misoSolarHome.getMisoSolarDaForecastforOprDate(oprDate);
			try {
				for (MisoSolarForecastDto dto : dtos) {
					response.getWriter().print(String.format("%s\n",dto.getValue().setScale(0, RoundingMode.HALF_UP)));
				}
			}catch(Exception e) {
				e.printStackTrace();
			}
		}catch(Exception e){
			e.printStackTrace();
		}
	}
	/*
	 * ERCOT
	 */
	@RequestMapping(value = "/solar/generation/ercot/actual/today", method = RequestMethod.GET, produces = "application/json")
	public List<ErcotSolar5MinActualDto> getTodaysErcotSolarGeneration(){
		try{
			List<ErcotSolar5MinActualDto> dtos = ercotSolarHome.getTodaysSolarGeneration();
			return dtos;
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}
	@RequestMapping(value = "/solar/generation/ercot/actual/fordate/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public List<ErcotSolar5MinActualDto> getSolarGenerationActualsForDate(@PathVariable Optional<String> oprdate){
		try{
			Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
			List<ErcotSolar5MinActualDto> dtos = ercotSolarHome.getSolarGenerationForDate(oprDate);
			return dtos;
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}
	// ---- smooth line points set at 30 minute mark
	@RequestMapping(value = "/solar/generation/ercot/hourly/fordate/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public List<ErcotSolar5MinActualDto> getSolarGenerationHourlyForDate(@PathVariable Optional<String> oprdate){
		try{
			Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
			List<ErcotSolar5MinActualDto> dtos = ercotSolarHome.getHourlySolarGenerationForDate(oprDate);
			return dtos;
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}
	@RequestMapping(value = "/solar/generation/ercot/forecast/today", method = RequestMethod.GET, produces = "application/json")
	public List<ErcotSolarForecastActualsDto> getErcotMostSolarRecentForecast(){
		try{
			List<ErcotSolarForecastActualsDto> dtos = ercotSolarHome.getMostRecentForecast();
			return dtos;
		}catch(Exception e){
			e.printStackTrace();
		}
		return Collections.emptyList();
	}
	@RequestMapping(value = "/solar/forecast/ercot/forecast/reliability/today", method = RequestMethod.GET, produces = "application/json")
	public List<ErcotSolarForecastActualsDto> getErcotReliabilitySolarForecast(){
		try{
			LocalDate today = LocalDate.now();
			LocalDateTime fromForecastTimestamp = new LocalDateTime(today.toDate()).minusDays(1).withHourOfDay(14);
			LocalDateTime toForecastTimestamp = new LocalDateTime(today.toDate()).minusDays(1).withHourOfDay(15);
			List<ErcotSolarForecastActualsDto> dtos = ercotSolarHome.getReliabilityForecastFor(fromForecastTimestamp.toDate(),toForecastTimestamp.toDate(),today.toDate());
			return dtos;
		}catch(Exception e){
			e.printStackTrace();
		}
		return Collections.emptyList();
	}
	@RequestMapping(value = "/solar/forecast/ercot/forecast/deltas", method = RequestMethod.GET, produces = "application/json")
	public PjmSolarForecastDeltaEnvelope getErcotForecastDeltas(){
		PjmSolarForecastDeltaEnvelope envelope = new PjmSolarForecastDeltaEnvelope();
		try{
			List<ForecastDeltaRow> dtos = ercotSolarHome.getForecastDeltas();
			envelope.setPayload(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}
	@RequestMapping(value = "/solar/generation/ercot/today/stats", method = RequestMethod.GET, produces = "application/json")
	public  WindGenStatsDto getErcotSolarRtoStatisticsForToday(){
		WindGenStatsDto dto = ercotSolarHome.getTodaysSolarGenStats();
		dto.setRtValue(dto.getCurrentMw());
		return dto;
	}
	@RequestMapping(value = "/solar/forecast/ercot/today/stats", method = RequestMethod.GET, produces = "application/json")
	public  WindGenStatsDto getErcotSolarForecastStatisticsForToday(){
		WindGenStatsDto dto = ercotSolarHome.getSolarForecastStats();
		return dto;
	}
	@RequestMapping(value = "/solar/ercot/forecast/reliability/stats", method = RequestMethod.GET, produces = "application/json")
	public WindGenStatsDto getErcotReliabilitySolarForecastStats(){
		try{
			LocalDate today = LocalDate.now();
			LocalDateTime fromForecastTimestamp = new LocalDateTime(today.toDate()).minusDays(1).withHourOfDay(14);
			LocalDateTime toForecastTimestamp = new LocalDateTime(today.toDate()).minusDays(1).withHourOfDay(15);
			WindGenStatsDto dto = ercotSolarHome.getSolarForecastStatsFor(fromForecastTimestamp.toDate(),toForecastTimestamp.toDate(),today.toDate());
			return dto;
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}
	@RequestMapping(value = "/solar/generation/miso/hourly/forecast/met/fordate/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public PjmSolarGenDTOEnvelope getMisoMetHourlySolarForecastForOprDate(@PathVariable Optional<String> oprdate) {
		PjmSolarGenDTOEnvelope envelope = new PjmSolarGenDTOEnvelope();
		try {
			Date date = org.joda.time.format.DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
			List<PjmSolarMeasurementDto> dtos = misoSolarHome.getMeteoHourlyForecastForOprDate(date);
			envelope.setPayload(dtos);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return envelope;
	}

	/*
	 *
	 */
	public PjmSolarHome getSolarHome() {
		return solarHome;
	}
	public void setSolarHome(PjmSolarHome solarHome) {
		this.solarHome = solarHome;
	}
	public ErcotSolarHome getErcotSolarHome() {
		return ercotSolarHome;
	}
	public void setErcotSolarHome(ErcotSolarHome ercotSolarHome) {
		this.ercotSolarHome = ercotSolarHome;
	}
	public void setMisoSolarHome(MisoSolarHome misoSolarHome) {
		this.misoSolarHome = misoSolarHome;
	}
	public void setPjmMetSolarHome(PjmMeteologicaSolarHome pjmMetSolarHome) {
		this.pjmMetSolarHome = pjmMetSolarHome;
	}

}
