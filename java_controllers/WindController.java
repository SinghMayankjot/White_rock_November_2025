package com.gbe.mimir.controller;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import javax.servlet.http.HttpServletResponse;

import org.joda.time.LocalDate;
import org.joda.time.LocalDateTime;
import org.joda.time.LocalTime;
import org.joda.time.format.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.gbe.mimir.solar.home.ForecastDeltaRow;
import com.gbe.mimir.solar.home.PjmSolarForecastDeltaEnvelope;
import com.gbe.mimir.wind.home.BasePjmWindForecastDto;
import com.gbe.mimir.wind.home.BasePjmWindGenerationEnvelope;
import com.gbe.mimir.wind.home.ErcotRenewablesHome;
import com.gbe.mimir.wind.home.ErcotWindFiveMinuteActualDto;
import com.gbe.mimir.wind.home.ErcotWindForecastActualsDto;
import com.gbe.mimir.wind.home.MisoFuelMixDTO;
import com.gbe.mimir.wind.home.MisoFuelMixEnvelope;
import com.gbe.mimir.wind.home.MisoFuelMixHome;
import com.gbe.mimir.wind.home.MisoWindForecastDto;
import com.gbe.mimir.wind.home.MisoWindForecastEnvelope;
import com.gbe.mimir.wind.home.MisoWindForecastHome;
import com.gbe.mimir.wind.home.PjmWindForecastDto;
import com.gbe.mimir.wind.home.PjmWindForecastEnvelope;
import com.gbe.mimir.wind.home.PjmWindForecastHome;
import com.gbe.mimir.wind.home.PjmWindGenerationDto;
import com.gbe.mimir.wind.home.PjmWindGenerationEnvelope;
import com.gbe.mimir.wind.home.PjmWindGenerationHome;
import com.gbe.mimir.wind.home.SPPRenewablesForecastActualsDto;
import com.gbe.mimir.wind.home.SppRenewablesEnvelope;
import com.gbe.mimir.wind.home.SppRenewablesHome;
import com.gbe.mimir.wind.home.WSIWindForecastDto;
import com.gbe.mimir.wind.home.WSIWindForecastEnvelope;
import com.gbe.mimir.wind.home.WindDTO;
import com.gbe.mimir.wind.home.WindGenStatsDto;
import com.gbe.mimir.wind.home.WindGenerationEnvelope;
import com.gbe.mimir.wind.home.WindHome;
import com.gbe.mimir.wind.home.WsiWindForecastHome;

@RestController
public class WindController {
	private WindHome windHome;
	private MisoFuelMixHome misoFuelMixHome;
	private MisoWindForecastHome misoWindForecastHome;
	private WsiWindForecastHome wsiWindForecastHome;
	private PjmWindGenerationHome pjmWindGenerationHome;
	private PjmWindForecastHome pjmWindForecastHome;
	private SppRenewablesHome sppRenewablesHome;
	private ErcotRenewablesHome ercotRenewablesHome;

	@RequestMapping(value = "/wind/generation/pjm/{oprdate}/{comparedate}", method = RequestMethod.GET, produces = "application/json")
	public WindGenerationEnvelope getPJMWindGeneration(@PathVariable String oprdate, @PathVariable String comparedate){
		WindGenerationEnvelope re = new WindGenerationEnvelope();
		try{
			Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Date compareDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(comparedate).toDate();
			List<WindDTO> dtos = windHome.getPJMWindDTOs(oprDate, compareDate);
			re.setWindGeneration(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return re;
	}
	@RequestMapping(value = "/wind/generation/miso/{oprdate}/{comparedate}", method = RequestMethod.GET, produces = "application/json")
	public WindGenerationEnvelope getMISOWindGeneration(@PathVariable String oprdate, @PathVariable String comparedate){
		WindGenerationEnvelope re = new WindGenerationEnvelope();
		try{
			Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			Date compareDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(comparedate).toDate();
			List<WindDTO> dtos = windHome.getMISOWindDTOs(oprDate, compareDate);
			re.setWindGeneration(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return re;
	}
	@RequestMapping(value = "/wind/generation/pjm/iso/9/{oprdate}/csv", method = RequestMethod.GET, produces = "application/json")
	public void getPJMPreviousDayNineWindGenerationForecast(HttpServletResponse response,@PathVariable Optional<String> oprdate){
		try{
			Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
			List<Integer> forecast = windHome.getPJMPreviousNineForecast(oprDate);
			for (Integer integer : forecast) {
				response.getWriter().print(String.format("%s\n",integer));
			}
		}catch(Exception e){
			e.printStackTrace();
		}
	}
	@RequestMapping(value = "/wind/generation/pjm/iso/15/{oprdate}/csv", method = RequestMethod.GET, produces = "application/json")
	public void getPJMPreviousDayFifteenWindGeneration(HttpServletResponse response,@PathVariable Optional<String> oprdate){
		try{
			Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
			List<Integer> forecast = windHome.getPJMPreviousFifteenForecast(oprDate);
			for (Integer integer : forecast) {
				response.getWriter().print(String.format("%s\n",integer));
			}

		}catch(Exception e){
			e.printStackTrace();
		}
	}
	@RequestMapping(value = "/wind/generation/pjm/iso/current/{oprdate}/csv", method = RequestMethod.GET, produces = "application/json")
	public void getPJMCurrentWindGenerationForecast(HttpServletResponse response,@PathVariable Optional<String> oprdate){
		try{
			Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
			List<Integer> forecast = windHome.getPJMCurrentGenerationForecast(oprDate);
			for (Integer integer : forecast) {
				response.getWriter().print(String.format("%s\n",integer));
			}
		}catch(Exception e){
			e.printStackTrace();
		}
	}
	@RequestMapping(value = "/wind/generation/pjm/wsi/current/{oprdate}/csv", method = RequestMethod.GET, produces = "application/json")
	public void getWSICurrentWindGenerationForecast(HttpServletResponse response,@PathVariable Optional<String> oprdate){
		try{
			Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
			List<Integer> forecast = windHome.getWSICurrentPJMWindGenerationForecast(oprDate);
			for (Integer integer : forecast) {
				response.getWriter().print(String.format("%s\n",integer));
			}
		}catch(Exception e){
			e.printStackTrace();
		}
	}

	@RequestMapping(value = "/wind/forecast/miso/iso/today", method = RequestMethod.GET, produces = "application/json")
	public MisoWindForecastEnvelope getMISOWindGenForecastForToday(){
		List<MisoWindForecastDto> list =  misoWindForecastHome.getWindGenListForToday();
		return new MisoWindForecastEnvelope(list);
	}
	@RequestMapping(value = "/wind/forecast/miso/iso/fordate/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public MisoWindForecastEnvelope getMisoWindGenListForAnOprDay(@PathVariable Optional<String> oprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<MisoWindForecastDto> list =  misoWindForecastHome.getWindGenListForAnOprDay(oprDate);
		return new MisoWindForecastEnvelope(list);
	}
	@RequestMapping(value = "/wind/forecast/miso/iso/fordate/{oprdate}/{oprhour}", method = RequestMethod.GET, produces = "application/json")
	public MisoWindForecastDto getMisoWindGenForecastForNow(@PathVariable Optional<String> oprdate, @PathVariable Optional<String> oprhour ){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		Integer oprHour = Integer.parseInt(oprhour.get());
		MisoWindForecastDto dto =  misoWindForecastHome.getWindGenForecastForNow(oprDate,oprHour);
		return dto;
	}
	@RequestMapping(value = "/wind/forecast/miso/iso/stats/today", method = RequestMethod.GET, produces = "application/json")
	public WindGenStatsDto getWindGenForecastStatsForToday(){
		WindGenStatsDto dto =  misoWindForecastHome.getStatsForToday();
		return dto;
	}
	@RequestMapping(value = "/wind/forecast/miso/iso/stats/forDate/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public WindGenStatsDto getWindGenForecastStatsForDate(@PathVariable Optional<String> oprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		WindGenStatsDto dto =  misoWindForecastHome.getStatsFor(oprDate);
		return dto;
	}
	@RequestMapping(value = "/wind/generation/miso/iso/previous/{daysback}", method = RequestMethod.GET, produces = "application/json")
	public MisoFuelMixEnvelope getMisoWindGenCurrent(@PathVariable Optional<Integer> daysback ){
		Integer daysBack = daysback.get();
		List<MisoFuelMixDTO> list =  misoFuelMixHome.getWindGenForADay(daysBack);
		return new MisoFuelMixEnvelope(list);
	}
	@RequestMapping(value = "/wind/generation/miso/iso/current/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public MisoFuelMixEnvelope getMisoWindGenForOprDate(@PathVariable Optional<String> oprdate ){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<MisoFuelMixDTO> list =  misoFuelMixHome.getWindGenForOprDate(oprDate);
		return new MisoFuelMixEnvelope(list);
	}
	@RequestMapping(value = "/wind/generation/miso/iso/current/today", method = RequestMethod.GET, produces = "application/json")
	public MisoFuelMixEnvelope getMisoWindGenForToday(){
		List<MisoFuelMixDTO> list =  misoFuelMixHome.getWindGenListForToday();
		return new MisoFuelMixEnvelope(list);
	}
	@RequestMapping(value = "/wind/generation/miso/iso/current/today/stats", method = RequestMethod.GET, produces = "application/json")
	public  WindGenStatsDto getMisoWindGenStatsForToday(){
		WindGenStatsDto dto = misoFuelMixHome.getWindGenStatsForToday();
		return dto;
	}
	@RequestMapping(value = "/wind/forecast/miso/wsi/fordate/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public WSIWindForecastEnvelope getMisoWsiWindGenListForAnOprDay(@PathVariable Optional<String> oprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<WSIWindForecastDto> list =  wsiWindForecastHome.getMisoWindGenListForAnOprDay(oprDate);
		return new WSIWindForecastEnvelope(list);
	}
	@RequestMapping(value = "/wind/forecast/miso/wsi/yesterdaymorning/today", method = RequestMethod.GET, produces = "application/json")
	public WSIWindForecastEnvelope getMisoWsiBestMorningForecastForYesterday(){
		List<WSIWindForecastDto> list =  wsiWindForecastHome.getMisoBestMorningForecastForYesterday();
		return new WSIWindForecastEnvelope(list);
	}
	@RequestMapping(value = "/wind/forecast/miso/wsi/yesterdayafternoon/today", method = RequestMethod.GET, produces = "application/json")
	public WSIWindForecastEnvelope getMisoWsiBestAfternoonForecastForYesterday(){
		List<WSIWindForecastDto> list =  wsiWindForecastHome.getMisoBestAfternoonForecastForYesterday();
		return new WSIWindForecastEnvelope(list);
	}
	@RequestMapping(value = "/wind/generation/miso/wsi/current/today/stats", method = RequestMethod.GET, produces = "application/json")
	public  WindGenStatsDto getMisoWsiWindForecastStatsForToday(){
		WindGenStatsDto dto = wsiWindForecastHome.getMisoStatsForToday();
		return dto;
	}
	@RequestMapping(value = "/wind/generation/miso/wsi/current/yesterdaymorning/stats", method = RequestMethod.GET, produces = "application/json")
	public  WindGenStatsDto getMisoWsiWindStatsForYesterdayMorningForecast(){
		WindGenStatsDto dto = wsiWindForecastHome.getMsoStatsForYesterdayMorningForecast();
		return dto;
	}
	@RequestMapping(value = "/wind/generation/miso/wsi/current/yesterdayafternoon/stats", method = RequestMethod.GET, produces = "application/json")
	public  WindGenStatsDto getMisoWsiWindStatsForYesterdayAfternoonForecast(){
		WindGenStatsDto dto = wsiWindForecastHome.getMisoStatsForYesterdayAfternoonForecast();
		return dto;
	}
	/*
	 * PJM
	 */

	@RequestMapping(value = "/wind/generation/pjm/iso/current/today", method = RequestMethod.GET, produces = "application/json")
	public PjmWindGenerationEnvelope getWindGenerationForToday(){
		List<PjmWindGenerationDto> list =  pjmWindGenerationHome.getWindGenListForToday();
		return new PjmWindGenerationEnvelope(list);
	}
	@RequestMapping(value = "/wind/generation/pjm/iso/hourly/{oprdate}/csv", method = RequestMethod.GET, produces = "application/json")
	public void getHourlyWindGenerationFor(HttpServletResponse response,@PathVariable String oprdate){

		try{
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
			List<Integer> list =  pjmWindGenerationHome.getHourlyWindGeneration(date);
			for (Integer integer : list) {
				response.getWriter().print(String.format("%s\n",integer));
			}
		}catch(Exception e){
			e.printStackTrace();
		}
	}
	@RequestMapping(value = "/wind/generation/pjm/iso/fordate/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public PjmWindGenerationEnvelope getWindGenerationForOprDates(@PathVariable Optional<String> oprdate){
		Date startOprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<PjmWindGenerationDto> list =  pjmWindGenerationHome.getWindGenListForAnOprDay(startOprDate);
		return new PjmWindGenerationEnvelope(list);
	}
	@RequestMapping(value = "/wind/generation/pjm/iso/fordate/fiveminutes/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public PjmWindGenerationEnvelope getWindGenerationForOprDatesFiveMinutes(@PathVariable Optional<String> oprdate){
		Date startOprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<PjmWindGenerationDto> list =  pjmWindGenerationHome.getWindGenListForAnOprDayFiveMinutes(startOprDate);
		return new PjmWindGenerationEnvelope(list);
	}
	@RequestMapping(value = "/wind/generation/pjm/iso/current/today/stats", method = RequestMethod.GET, produces = "application/json")
	public  WindGenStatsDto getPjmGenerationStatsForToday(){
		WindGenStatsDto dto = pjmWindGenerationHome.getStatsForToday();
		return dto;
	}

	@RequestMapping(value = "/wind/forecast/pjm/iso/5min/today", method = RequestMethod.GET, produces = "application/json")
	public PjmWindForecastEnvelope getPjmWind5MinForecastForToday(){
		List<PjmWindForecastDto> list =  pjmWindForecastHome.getLatestWindFiveMinuteForecast();
		return  new PjmWindForecastEnvelope(list);
	}

	@RequestMapping(value = "/wind/forecast/pjm/iso/betweendates/{startoprdate}/{endoprdate}", method = RequestMethod.GET, produces = "application/json")
	public PjmWindForecastEnvelope getWindForecastBetweenOprDates(@PathVariable Optional<String> startoprdate, @PathVariable Optional<String> endoprdate ){
		Date startOprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(startoprdate.get()).toDate();
		Date endOprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(endoprdate.get()).toDate();
		List<PjmWindForecastDto> list =  pjmWindForecastHome.getWindGenListBetweenOprDates(startOprDate, endOprDate);
		return new PjmWindForecastEnvelope(list);
	}
	@RequestMapping(value = "/wind/forecast/pjm/iso/yesterdaymorning/today", method = RequestMethod.GET, produces = "application/json")
	public PjmWindForecastEnvelope getBestMorningForecastForYesterday(){
		List<PjmWindForecastDto> list =  pjmWindForecastHome.getBestMorningForecastForYesterday();
		return new PjmWindForecastEnvelope(list);
	}
	@RequestMapping(value = "/wind/forecast/pjm/iso/yesterdaymorning/percentage/{percent}", method = RequestMethod.GET, produces = "application/json")
	public PjmWindForecastEnvelope getPercentOfBestMorningForecastForYesterday(@PathVariable Optional<Integer> percent){

		Double percentageOfFcst = new Double(percent.get());
		percentageOfFcst = percentageOfFcst.doubleValue()/100.00;
		List<PjmWindForecastDto> list =  pjmWindForecastHome.getPercentBestMorningForecastForYesterday(percentageOfFcst);
		return new PjmWindForecastEnvelope(list);
	}
	@RequestMapping(value = "/wind/forecast/pjm/iso/yesterdayafternoon/today", method = RequestMethod.GET, produces = "application/json")
	public PjmWindForecastEnvelope getBestAfternoonForecastForYesterday(){
		List<PjmWindForecastDto> list =  pjmWindForecastHome.getBestAfternoonForecastForYesterday();
		return new PjmWindForecastEnvelope(list);
	}
	@RequestMapping(value = "/wind/forecast/pjm/iso/current/today/stats", method = RequestMethod.GET, produces = "application/json")
	public  WindGenStatsDto getPjmWindGenStatsForToday(){
		WindGenStatsDto dto = pjmWindForecastHome.getStatsForToday();
		return dto;
	}
	@RequestMapping(value = "/wind/forecast/pjm/iso/current/yesterdaymorning/stats", method = RequestMethod.GET, produces = "application/json")
	public  WindGenStatsDto  getStatsForYesterdayMorningForecast(){
		WindGenStatsDto dto = pjmWindForecastHome. getStatsForYesterdayMorningForecast();
		return dto;
	}
	@RequestMapping(value = "/wind/forecast/pjm/iso/current/yesterdayafternoon/stats", method = RequestMethod.GET, produces = "application/json")
	public  WindGenStatsDto  getStatsForYesterdayAfternoonForecast(){
		WindGenStatsDto dto = pjmWindForecastHome. getStatsForYesterdayAfternoonForecast();
		return dto;
	}

	@RequestMapping(value = "/wind/forecast/pjm/iso/latest/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public  BasePjmWindGenerationEnvelope  getLatestPJMWindForecastFor(@PathVariable Optional<String> oprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<BasePjmWindForecastDto> dto = pjmWindForecastHome.getLatestPJMWindGenerationForecastFor(oprDate);
		return new BasePjmWindGenerationEnvelope(dto);
	}

	/*
	 * PJM WSI
	 */
	@RequestMapping(value = "/wind/forecast/pjm/wsi/betweendates/{startoprdate}/{endoprdate}", method = RequestMethod.GET, produces = "application/json")
	public WSIWindForecastEnvelope getPjmWindGenListBetweenOprDates(@PathVariable Optional<String> startoprdate,@PathVariable Optional<String> endoprdate){
		Date startOprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(startoprdate.get()).toDate();
		Date endOprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(endoprdate.get()).toDate();
		List<WSIWindForecastDto> list =  wsiWindForecastHome.getPjmWindGenListBetweenOprDates(startOprDate,endOprDate);
		return new WSIWindForecastEnvelope(list);
	}
	@RequestMapping(value = "/wind/forecast/pjm/wsi/yesterdaymorning/today", method = RequestMethod.GET, produces = "application/json")
	public WSIWindForecastEnvelope getPjmBestMorningForecastForYesterday(){
		List<WSIWindForecastDto> list =  wsiWindForecastHome.getPjmBestMorningForecastForYesterday();
		return new WSIWindForecastEnvelope(list);
	}
	@RequestMapping(value = "/wind/forecast/pjm/wsi/yesterdayafternoon/today", method = RequestMethod.GET, produces = "application/json")
	public WSIWindForecastEnvelope getPjmBestAfternoonForecastForYesterday(){
		List<WSIWindForecastDto> list =  wsiWindForecastHome.getPjmBestAfternoonForecastForYesterday();
		return new WSIWindForecastEnvelope(list);
	}
	@RequestMapping(value = "/wind/generation/pjm/wsi/current/today/stats", method = RequestMethod.GET, produces = "application/json")
	public  WindGenStatsDto getPjmWsiWindForecastStatsForToday(){
		WindGenStatsDto dto = wsiWindForecastHome.getPjmStatsForToday();
		return dto;
	}
	@RequestMapping(value = "/wind/generation/pjm/wsi/current/yesterdaymorning/stats", method = RequestMethod.GET, produces = "application/json")
	public  WindGenStatsDto getPjmWsiWindStatsForYesterdayMorningForecast(){
		WindGenStatsDto dto = wsiWindForecastHome.getPjmStatsForYesterdayMorningForecast();
		return dto;
	}
	@RequestMapping(value = "/wind/generation/pjm/wsi/current/yesterdayafternoon/stats", method = RequestMethod.GET, produces = "application/json")
	public  WindGenStatsDto getPjmWsiWindStatsForYesterdayAfternoonForecast(){
		WindGenStatsDto dto = wsiWindForecastHome.getPjmStatsForYesterdayAfternoonForecast();
		return dto;
	}

	/*
	 * PJM Meteologica
	 */
	@RequestMapping(value = "/wind/forecast/pjm/meteologica/today", method = RequestMethod.GET, produces = "application/json")
	public WSIWindForecastEnvelope getPjmWindMeteologicaForecastToday(){
		List<WSIWindForecastDto> list =  pjmWindForecastHome.getPjmCurrentMeteologicalWindForecast();
		return new WSIWindForecastEnvelope(list);
	}
	@RequestMapping(value = "/wind/forecast/pjm/meteologica/comparedate/{startoprdate}/1030", method = RequestMethod.GET, produces = "application/json")
	public WSIWindForecastEnvelope getPjmMeteoWindGenListForCompareDateMorning(@PathVariable Optional<String> startoprdate,@PathVariable Optional<String> endoprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(startoprdate.get()).toDate();
		LocalDateTime startForecastTimestamp = new LocalDate(oprDate).toLocalDateTime(new LocalTime(8,0,0));
		List<WSIWindForecastDto> list =  pjmWindForecastHome.getMeteologicaBestForecastForDate(oprDate,startForecastTimestamp.toDate(),10,30);
		return new WSIWindForecastEnvelope(list);
	}
	@RequestMapping(value = "/wind/forecast/pjm/meteologica/comparedate/{startoprdate}/1830", method = RequestMethod.GET, produces = "application/json")
	public WSIWindForecastEnvelope getPjmMeteoWindGenListForCompareDateAfternoon(@PathVariable Optional<String> startoprdate,@PathVariable Optional<String> endoprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(startoprdate.get()).toDate();
		LocalDateTime startForecastTimestamp = new LocalDate(oprDate).toLocalDateTime(new LocalTime(16,0,0));
		List<WSIWindForecastDto> list =  pjmWindForecastHome.getMeteologicaBestForecastForDate(oprDate,startForecastTimestamp.toDate(),18,35);
		return new WSIWindForecastEnvelope(list);
	}
	@RequestMapping(value = "/wind/forecast/pjm/meteologica/yesterdaymorning/today", method = RequestMethod.GET, produces = "application/json")
	public WSIWindForecastEnvelope getPjmMeteoBestMorningForecastForYesterday(){
		LocalDate oprDate = LocalDate.now();
		LocalDateTime startForecastTimestamp = oprDate.toLocalDateTime(new LocalTime(8,0,0)).minusDays(1);
		List<WSIWindForecastDto> list =  pjmWindForecastHome.getMeteologicaBestForecastForDate(oprDate.toDate(),startForecastTimestamp.toDate(),10,30);
		return new WSIWindForecastEnvelope(list);
	}
	@RequestMapping(value = "/wind/forecast/pjm/meteologica/yesterdayafternoon/today", method = RequestMethod.GET, produces = "application/json")
	public WSIWindForecastEnvelope getPjmMeteoBestAfternoonForecastForYesterday(){
		LocalDate oprDate = LocalDate.now();
		LocalDateTime startForecastTimestamp = oprDate.toLocalDateTime(new LocalTime(16,0,0)).minusDays(1);
		List<WSIWindForecastDto> list =  pjmWindForecastHome.getMeteologicaBestForecastForDate(oprDate.toDate(),startForecastTimestamp.toDate(),18,35);
		return new WSIWindForecastEnvelope(list);
	}
	@RequestMapping(value = "/wind/forecast/pjm/meteologica/latest/rto/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public PjmWindForecastEnvelope getLatestPjmMeteoForOprDate_RTO(@PathVariable Optional<String> oprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<PjmWindForecastDto> list =  pjmWindForecastHome.getMeteologicaBestForecastForDate(oprDate, "PJM RTO Total");
		return new PjmWindForecastEnvelope(list);
	}

	@RequestMapping(value = "/wind/forecast/pjm/meteologica/latest/west/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public PjmWindForecastEnvelope getLatestPjmMeteoForOprDate_WEST(@PathVariable Optional<String> oprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<PjmWindForecastDto> list =  pjmWindForecastHome.getMeteologicaBestForecastForDate(oprDate, "Western Region");
		return new PjmWindForecastEnvelope(list);
	}
	@RequestMapping(value = "/wind/forecast/pjm/meteologica/latest/mida/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public PjmWindForecastEnvelope getLatestPjmMeteoForOprDate_MIDA(@PathVariable Optional<String> oprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<PjmWindForecastDto> list =  pjmWindForecastHome.getMeteologicaBestForecastForDate(oprDate, "Mid-Atlantic Region");
		return new PjmWindForecastEnvelope(list);
	}
	@RequestMapping(value = "/wind/forecast/pjm/meteologica/latest/south/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public PjmWindForecastEnvelope getLatestPjmMeteoForOprDate_SOUTH(@PathVariable Optional<String> oprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<PjmWindForecastDto> list =  pjmWindForecastHome.getMeteologicaBestForecastForDate(oprDate, "Southern Region");
		return new PjmWindForecastEnvelope(list);
	}

	/*
	 * SPP Wind
	 */
	@RequestMapping(value = "/wind/forecast/spp/iso/current/today", method = RequestMethod.GET, produces = "application/json")
	public SppRenewablesEnvelope getSppWindActualsForToday(){
		List<SPPRenewablesForecastActualsDto> list = sppRenewablesHome.getWindActualsForToday();
		SppRenewablesEnvelope envelope = new SppRenewablesEnvelope();
		envelope.setPayload(list);
		return envelope;
	}
	@RequestMapping(value = "/wind/forecast/spp/iso/fordate/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public SppRenewablesEnvelope getWindActualsForOprDate(@PathVariable Optional<String> oprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<SPPRenewablesForecastActualsDto> list = sppRenewablesHome.getWindActualsForOprDate(oprDate);
		SppRenewablesEnvelope envelope = new SppRenewablesEnvelope();
		envelope.setPayload(list);
		return envelope;
	}
	@RequestMapping(value = "/wind/forecast/spp/iso/stforecast/today", method = RequestMethod.GET, produces = "application/json")
	public SppRenewablesEnvelope getSppWindStForecastForToday(){
		List<SPPRenewablesForecastActualsDto> list = sppRenewablesHome.getWindShortTermForecastForToday();
		SppRenewablesEnvelope envelope = new SppRenewablesEnvelope();
		envelope.setPayload(list);
		return envelope;
	}
	@RequestMapping(value = "/wind/forecast/spp/iso/stforecast/fordate/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public SppRenewablesEnvelope getWindStForecastForDate(@PathVariable Optional<String> oprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<SPPRenewablesForecastActualsDto> list = sppRenewablesHome.getWindStForecastForDate(oprDate);
		SppRenewablesEnvelope envelope = new SppRenewablesEnvelope();
		envelope.setPayload(list);
		return envelope;
	}
	@RequestMapping(value = "/wind/forecast/spp/iso/mtforecast/today", method = RequestMethod.GET, produces = "application/json")
	public SppRenewablesEnvelope getSppWindMtForecastForToday(){
		List<SPPRenewablesForecastActualsDto> list = sppRenewablesHome.getWindMtForecastForToday();
		SppRenewablesEnvelope envelope = new SppRenewablesEnvelope();
		envelope.setPayload(list);
		return envelope;
	}
	@RequestMapping(value = "/wind/forecast/spp/iso/mtforecast/fordate/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public SppRenewablesEnvelope getWindMtForecastForDate(@PathVariable Optional<String> oprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<SPPRenewablesForecastActualsDto> list = sppRenewablesHome.getWindMtForecastForDate(oprDate);
		SppRenewablesEnvelope envelope = new SppRenewablesEnvelope();
		envelope.setPayload(list);
		return envelope;
	}
	@RequestMapping(value = "/wind/forecast/spp/iso/mtforecast/yesterday/fortoday", method = RequestMethod.GET, produces = "application/json")
	public SppRenewablesEnvelope getSppWindYesterdaysMtForecastForToday(){
		List<SPPRenewablesForecastActualsDto> list = sppRenewablesHome.getWindYesterdaysMtForecastForDate();
		SppRenewablesEnvelope envelope = new SppRenewablesEnvelope();
		envelope.setPayload(list);
		return envelope;
	}
	@RequestMapping(value = "/wind/forecast/spp/iso/current/stats/actuals/today", method = RequestMethod.GET, produces = "application/json")
	public WindGenStatsDto getSppWindGenStatsForActualsToday(){
		WindGenStatsDto dto = sppRenewablesHome.getWindGenActualsStatsForToday();
		return dto;
	}
	@RequestMapping(value = "/wind/forecast/spp/iso/current/stats/stforecast/today", method = RequestMethod.GET, produces = "application/json")
	public WindGenStatsDto getSppWindGenStatsForShortTermForecastToday(){
		WindGenStatsDto dto = sppRenewablesHome.getWindGenStfStatsForToday();
		return dto;
	}
	@RequestMapping(value = "/wind/forecast/spp/iso/current/stats/mtforecast/today", method = RequestMethod.GET, produces = "application/json")
	public WindGenStatsDto getSppWindGenStatsForMidTermForecastToday(){
		WindGenStatsDto dto = sppRenewablesHome.getWindGenMtfStatsForToday();
		return dto;
	}
	/*
	 * ERCOT
	 */
	@RequestMapping(value = "/wind/generation/ercot/iso/current/today", method = RequestMethod.GET, produces = "application/json")
	public List<ErcotWindFiveMinuteActualDto> getErcotWindActualsForToday(){
		List<ErcotWindFiveMinuteActualDto> list = ercotRenewablesHome.getWindActualsForToday();
		return list;
	}
	@RequestMapping(value = "/wind/generation/ercot/iso/forDate/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public List<ErcotWindFiveMinuteActualDto> getErcotWindActualsForDate(@PathVariable Optional<String> oprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<ErcotWindFiveMinuteActualDto> list = ercotRenewablesHome.getWindActualsForOprDate(oprDate);
		return list;
	}
	@RequestMapping(value = "/wind/generation/ercot/iso/current/stats/actuals/today", method = RequestMethod.GET, produces = "application/json")
	public WindGenStatsDto getErcotWindGenStatsForActualsToday(){
		WindGenStatsDto dto = ercotRenewablesHome.getWindGenActualsStatsForToday();
		return dto;
	}
	@RequestMapping(value = "/wind/generation/ercot/iso/current/stats/actuals/forDate/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public WindGenStatsDto getErcotWindGenStatsForActualsForDate(@PathVariable Optional<String> oprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		WindGenStatsDto dto = ercotRenewablesHome.getWindGenActualsStatsForOprDate(oprDate);
		return dto;
	}
	@RequestMapping(value = "/wind/forecast/ercot/iso/current/today", method = RequestMethod.GET, produces = "application/json")
	public List<ErcotWindForecastActualsDto> getErcotWindForecastForToday(){
		List<ErcotWindForecastActualsDto> list = ercotRenewablesHome.getWindMostRecentForecastActuals() ;
		return list;
	}
	@RequestMapping(value = "/wind/forecast/ercot/iso/yesterdaymorning/fortoday", method = RequestMethod.GET, produces = "application/json")
	public List<ErcotWindForecastActualsDto> getErcotWindYesterdayMorningsForecastForToday(){
		List<ErcotWindForecastActualsDto> list = ercotRenewablesHome.getWindBestMorningForecastForOprDate(LocalDate.now().toDate());
		return list;
	}
	@RequestMapping(value = "/wind/forecast/ercot/iso/yesterdaymorning/fordate/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public List<ErcotWindForecastActualsDto> getErcotWindYesterdayMorningsForecastForDate(@PathVariable Optional<String> oprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<ErcotWindForecastActualsDto> list = ercotRenewablesHome.getWindBestMorningForecastForOprDate(oprDate);
		return list;
	}
	@RequestMapping(value = "/wind/forecast/ercot/iso/Reliability/fortoday", method = RequestMethod.GET, produces = "application/json")
	public List<ErcotWindForecastActualsDto> getErcotWindYesterdaysForecastForToday(){
		List<ErcotWindForecastActualsDto> list = ercotRenewablesHome.getWindReliabilityForecastForOprDate(LocalDate.now().toDate());
		return list;
	}
	@RequestMapping(value = "/wind/forecast/ercot/iso/Reliability/fordate/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public List<ErcotWindForecastActualsDto> getErcotWindYesterdaysForecastForDate(@PathVariable Optional<String> oprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<ErcotWindForecastActualsDto> list = ercotRenewablesHome.getWindReliabilityForecastForOprDate(oprDate);
		return list;
	}
	@RequestMapping(value = "/wind/forecast/ercot/iso/stats/actuals/today", method = RequestMethod.GET, produces = "application/json")
	public WindGenStatsDto getErcotWindForecastStatsForToday(){
		WindGenStatsDto dto = ercotRenewablesHome.getWindForecastStatsForToday();
		return dto;
	}
	@RequestMapping(value = "/wind/forecast/ercot/iso/Reliability/stats/fortoday", method = RequestMethod.GET, produces = "application/json")
	public WindGenStatsDto getReliabilityForecastStatsForToday(){
		WindGenStatsDto dto = ercotRenewablesHome.getWindForecastStatsForReliabilityOprDate(LocalDate.now().toDate());
		return dto;
	}
	@RequestMapping(value = "/wind/forecast/ercot/iso/Reliability/stats/fordate/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public WindGenStatsDto getYesterdaysForecastStatsForDate(@PathVariable Optional<String> oprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		WindGenStatsDto dto = ercotRenewablesHome.getWindForecastStatsForReliabilityOprDate(oprDate);
		return dto;
	}
	@RequestMapping(value = "/wind/forecast/ercot/iso/bestmorning/stats/fordate/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public WindGenStatsDto getYesterdaysBestMorningForecastStatsForDate(@PathVariable Optional<String> oprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		WindGenStatsDto dto = ercotRenewablesHome.getWindBestMorningForecastStatsForOprDate(oprDate);
		return dto;
	}
	@RequestMapping(value = "/wind/forecast/ercot/iso/bestmorning/stats/fortoday", method = RequestMethod.GET, produces = "application/json")
	public WindGenStatsDto getBestMorningForecastStatsForDate(){
		WindGenStatsDto dto = ercotRenewablesHome.getWindBestMorningForecastStatsForOprDate(LocalDate.now().toDate());
		return dto;
	}
	@RequestMapping(value = "/wind/forecast/ercot/forecast/deltas", method = RequestMethod.GET, produces = "application/json")
	public PjmSolarForecastDeltaEnvelope getErcotWindForecastDeltas(){
		PjmSolarForecastDeltaEnvelope envelope = new PjmSolarForecastDeltaEnvelope();
		try{
			List<ForecastDeltaRow> dtos = ercotRenewablesHome.getForecastDeltas();
			envelope.setPayload(dtos);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}
	@RequestMapping(value = "/wind/forecast/miso/meteologica/fordate/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public WSIWindForecastEnvelope getMisoMeteoWindForecastForOprDate(@PathVariable Optional<String> oprdate) {
		Date date = org.joda.time.format.DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<WSIWindForecastDto> list = misoWindForecastHome.getMeteologicaWindForecastForOprDate(date);
		return new WSIWindForecastEnvelope(list);
	}
	@RequestMapping(value = "/wind/forecast/miso/meteologica/bestmorning/fordate/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public WSIWindForecastEnvelope getMisoMeteoBestMorningForecastForOprDate(@PathVariable String oprdate) {
		LocalDate oprDate = org.joda.time.format.DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).plusDays(1);
		LocalDateTime startForecastTimestamp = oprDate.minusDays(1).toLocalDateTime(new LocalTime(8, 0, 0));
		List<WSIWindForecastDto> list = misoWindForecastHome.getMeteologicaBestForecastForDate(
				oprDate.toDate(), startForecastTimestamp.toDate(), 10, 30);
		return new WSIWindForecastEnvelope(list);
	}

	@RequestMapping(value = "/wind/forecast/miso/meteologica/bestafternoon/fordate/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public WSIWindForecastEnvelope getMisoMeteoBestAfternoonForecastForOprDate(@PathVariable String oprdate) {
		LocalDate oprDate = org.joda.time.format.DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).plusDays(1);

		LocalDateTime startForecastTimestamp = oprDate.minusDays(1).toLocalDateTime(new LocalTime(16, 0, 0));
		List<WSIWindForecastDto> list = misoWindForecastHome.getMeteologicaBestForecastForDate(
				oprDate.toDate(), startForecastTimestamp.toDate(), 18, 35);
		return new WSIWindForecastEnvelope(list);
	}

	@RequestMapping(value = "/wind/forecast/miso/wsi/yesterdaymorning/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public WSIWindForecastEnvelope getMisoWsiBestMorningForecastForYesterday(@PathVariable String oprdate) {
		Date date = org.joda.time.format.DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
		List<WSIWindForecastDto> list = wsiWindForecastHome.getMisoBestMorningForecastForOprDate(date);
		return new WSIWindForecastEnvelope(list);
	}
	@RequestMapping(value = "/wind/forecast/miso/wsi/yesterdayafternoon/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public WSIWindForecastEnvelope getMisoWsiBestAfternoonForecastForYesterday(@PathVariable String oprdate) {
		Date date = org.joda.time.format.DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
		List<WSIWindForecastDto> list = wsiWindForecastHome.getMisoBestAfternoonForecastForOprDate(date);
		return new WSIWindForecastEnvelope(list);
	}

	/*
	 *
	 */
	public WindHome getWindHome() {
		return windHome;
	}
	public void setWindHome(WindHome windHome) {
		this.windHome = windHome;
	}
	public MisoFuelMixHome getMisoFuelMixHome() {
		return misoFuelMixHome;
	}
	public void setMisoFuelMixHome(MisoFuelMixHome misoFuelMixHome) {
		this.misoFuelMixHome = misoFuelMixHome;
	}
	public MisoWindForecastHome getMisoWindForecastHome() {
		return misoWindForecastHome;
	}
	public void setMisoWindForecastHome(MisoWindForecastHome misoWindForecastHome) {
		this.misoWindForecastHome = misoWindForecastHome;
	}
	public WsiWindForecastHome getWsiWindForecastHome() {
		return wsiWindForecastHome;
	}
	public void setWsiWindForecastHome(WsiWindForecastHome wsiWindForecastHome) {
		this.wsiWindForecastHome = wsiWindForecastHome;
	}
	public PjmWindGenerationHome getPjmWindGenerationHome() {
		return pjmWindGenerationHome;
	}
	public void setPjmWindGenerationHome(PjmWindGenerationHome pjmWindGenHome) {
		this.pjmWindGenerationHome = pjmWindGenHome;
	}
	public PjmWindForecastHome getPjmWindForecastHome() {
		return pjmWindForecastHome;
	}
	public void setPjmWindForecastHome(PjmWindForecastHome pjmWindForecastHome) {
		this.pjmWindForecastHome = pjmWindForecastHome;
	}
	public SppRenewablesHome getSppRenewablesHome() {
		return sppRenewablesHome;
	}
	public void setSppRenewablesHome(SppRenewablesHome sppRenewablesHome) {
		this.sppRenewablesHome = sppRenewablesHome;
	}
	public ErcotRenewablesHome getErcotRenewablesHome() {
		return ercotRenewablesHome;
	}
	public void setErcotRenewablesHome(ErcotRenewablesHome ercotRenewablesHome) {
		this.ercotRenewablesHome = ercotRenewablesHome;
	}
}
