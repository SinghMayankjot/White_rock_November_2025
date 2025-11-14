package com.gbe.mimir.controller;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;
import org.joda.time.LocalDate;
import org.joda.time.LocalDateTime;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.gbe.mimir.aeso.home.AesoHome;
import com.gbe.mimir.aeso.home.AlbertaDailyOutagesEnvelope;
import com.gbe.mimir.aeso.home.AlbertaMonthlyOutagesEnvelope;
import com.gbe.mimir.aeso.home.CurrentGeneratorSupplyDemandDto;
import com.gbe.mimir.aeso.home.CurrentInterchangeDto;
import com.gbe.mimir.aeso.home.CurrentSupplyDemandTotalDto;
import com.gbe.mimir.aeso.home.DailyOutageChangesDto;
import com.gbe.mimir.aeso.home.GeneratorSupplyDemandDto;
import com.gbe.mimir.aeso.home.HourlyPriceDemandDTO;
import com.gbe.mimir.aeso.home.MonthlyOutageChangesDto;
import com.gbe.mimir.aeso.home.OneDayHourlyAvailableCapacityDTO;
import com.gbe.mimir.aeso.home.OneDayHourlyAvailableCapacityEnvelope;
import com.gbe.mimir.aeso.home.SystemMarginalPriceDTO;
import com.gbe.mimir.home.Load;
import com.gbe.mimir.home.LoadCurve;
import com.gbe.mimir.home.LoadCurveEnvelope;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

@RestController
public class AesoController {
	private Logger log = Logger.getLogger(getClass());
	private DateTimeFormatter mimirDatePattern = DateTimeFormat.forPattern("MMddyyyy");
	private DateTimeFormatter mimirTsPattern = DateTimeFormat.forPattern("MMddyyyyHHmm");
	private AesoHome aesoHome;
	
	@RequestMapping(value ={ "/price/rt/aeso/systemMarginalPrice/{rowcount}/csv"}, method = RequestMethod.GET, produces = "application/json")
	public void getSystemMarginalPrice(HttpServletResponse response,@PathVariable Optional<Integer> rowcount) {
		try{
			Integer rowCount = rowcount.isPresent() ? rowcount.get() : 20;
			List<SystemMarginalPriceDTO> list = aesoHome.getCurrentSystemMarginalPrice(rowCount);
			for (SystemMarginalPriceDTO dto : list) {
				response.getWriter().print(dto.toCsvString());
			}
			}catch (Exception ex) {
				log.error(ex,ex);
			}
	}
// actual/forecast prices and actual/forecast load
	@RequestMapping(value ={ "/price/current/aeso/ActualForecast/csv"}, method = RequestMethod.GET, produces = "application/json")
	public void getSupply(HttpServletResponse response) {
		try{
		List<HourlyPriceDemandDTO> list = aesoHome.getCurrentActualForecastPriceLoad();
		for (HourlyPriceDemandDTO hpdDto : list) {
			response.getWriter().print(hpdDto.toCsvString());
		}
		}catch (Exception ex) {
			log.error(ex,ex);
		}
	}
	
	
	
// actual/forecast prices and actual/forecast load
	@RequestMapping(value ={ "/price/current/aeso/ActualForecastBetween/{oprstart}/{oprend}/csv"}, method = RequestMethod.GET, produces = "application/json")
	public void getActualForecastBetweenDates(HttpServletResponse response,@PathVariable Optional<String> oprstart,@PathVariable Optional<String> oprend) {
		try{
			Date from = mimirDatePattern.parseLocalDate(oprstart.get()).toDate();
			Date to = mimirDatePattern.parseLocalDate(oprend.get()).toDate();
		List<HourlyPriceDemandDTO> list = aesoHome.getActualForecastPriceLoadBetweenDates(from,to);
		for (HourlyPriceDemandDTO hpdDto : list) {
			response.getWriter().print(hpdDto.toCsvString());
		}
		}catch (Exception ex) {
			log.error(ex,ex);
		}
	}

	@RequestMapping(value ={ "/generation/aeso/current/supply/csv"}, method = RequestMethod.GET, produces = "application/json")
	public void getCurrentSupplyDemand(HttpServletResponse response) {
		try{
		List<CurrentGeneratorSupplyDemandDto> list = aesoHome.getCurrentGeneratorSupplyDemand();
		for (CurrentGeneratorSupplyDemandDto cGSDDto : list) {
			response.getWriter().print(cGSDDto.toCsvString());
		}
		}catch (Exception ex) {
			log.error(ex,ex);
		}
	}	
	@RequestMapping(value ={ "/generation/aeso/current/supplySummaryReport/csv"}, method = RequestMethod.GET, produces = "application/json")
	public void getCurrentSupplySummaryReport(HttpServletResponse response) {
		try{
			List<CurrentGeneratorSupplyDemandDto> list = aesoHome.getCurrentGeneratorSupplySummaryReport();
			for (CurrentGeneratorSupplyDemandDto cGSDDto : list) {
				String csvString = String.format("%s,%s,%s,%s\n",cGSDDto.getFuel(),cGSDDto.getMaxCapacity(),cGSDDto.getTotalGeneration(),cGSDDto.getDispatchedContingencyReserve());
				response.getWriter().print(csvString);
			}
			}catch (Exception ex) {
				log.error(ex,ex);
			}
	}
	@RequestMapping(value ={ "/generation/aeso/current/SummaryReport/csv"}, method = RequestMethod.GET, produces = "application/json")
	public void getCurrentSummaryReport(HttpServletResponse response) {
		try{
			List<CurrentSupplyDemandTotalDto> list = aesoHome.getCurrentSupplyDemandSummaryTotalReport();
			for (CurrentSupplyDemandTotalDto dto : list) {
				String csvString = String.format("%s,%s\n",dto.getSummaryName(),dto.getTotal());
				response.getWriter().print(csvString);
			}
			}catch (Exception ex) {
				log.error(ex,ex);
			}
	}
	//generation and demand
	@RequestMapping(value ={ "/generation/aeso/summarySupplyDemandReportBetween/{oprstart}/{oprend}/csv"}, method = RequestMethod.GET, produces = "application/json")
	public void getGenerationSupplyDemandSummaryReport(HttpServletResponse response,@PathVariable Optional<String> oprstart,@PathVariable Optional<String> oprend) {
		try{
			Date startDate = mimirDatePattern.parseLocalDate(oprstart.get()).toDate();
			Date endDate = mimirDatePattern.parseLocalDate(oprend.get()).toDate();
			List<GeneratorSupplyDemandDto> list = aesoHome.getGeneratorSupplyDemandBetweenDates(startDate, endDate);
			for (GeneratorSupplyDemandDto dto : list) {
				response.getWriter().print(dto.toCsvString());
			}
			}catch (Exception ex) {
				log.error(ex,ex);
			}
	}

	@RequestMapping(value ={ "/generation/aeso/sevenDayCapabilityReport/csv"}, method = RequestMethod.GET, produces = "application/json")
	public void getSevenDayCapabilityReport(HttpServletResponse response) {
		try{
			List<OneDayHourlyAvailableCapacityDTO> list = aesoHome.getCurrentSevenDayAvailabiltyReport();
			for (OneDayHourlyAvailableCapacityDTO dto : list) {
				response.getWriter().print(dto.toCsvString());
			}
			}catch (Exception ex) {
				log.error(ex,ex);
			}
	}
	//generation
	@RequestMapping(value ={ "/generation/aeso/multiDayCapabilityReport/{numberOfDays}/csv"}, method = RequestMethod.GET, produces = "application/json")
	public void getMultiDayHistoricalCapabilityReport(HttpServletResponse response,@PathVariable Optional<Integer> numberOfDays) {
		try{
			Integer days = numberOfDays.get();
			LocalDate startDate = LocalDate.now().minusDays(days);
			LocalDate endDate = LocalDate.now().minusDays(1);
			List<OneDayHourlyAvailableCapacityDTO> list = aesoHome.getHistoricalSevenDayAvailabiltyReport(startDate.toDate(),endDate.toDate());
			for (OneDayHourlyAvailableCapacityDTO dto : list) {
				response.getWriter().print(dto.toCsvString());
			}
			}catch (Exception ex) {
				log.error(ex,ex);
			}
	}
	@RequestMapping(value ={ "/tieflows/aeso/current/InterchangeReport/csv"}, method = RequestMethod.GET, produces = "application/json")
	public void getCurrentInterchange(HttpServletResponse response) {
		try{
			List<CurrentInterchangeDto> list = aesoHome.getCurrentInterchangeReport();
			for (CurrentInterchangeDto dto : list) {
				String csvString = String.format("%s,%s\n",dto.getPath(),dto.getActualFlow());
				response.getWriter().print(csvString);
			}
			}catch (Exception ex) {
				log.error(ex,ex);
			}
	}
	//tieflow
	@RequestMapping(value ={ "/tieflows/aeso/hourlyInterchangeBetween/{oprstart}/{oprend}/csv"}, method = RequestMethod.GET, produces = "application/json")
	public void getHourlyInterchangeBetweenDates(HttpServletResponse response,@PathVariable Optional<String> oprstart,@PathVariable Optional<String> oprend) {
		try{
			Date startDate = mimirDatePattern.parseLocalDate(oprstart.get()).toDate();
			Date endDate = mimirDatePattern.parseLocalDate(oprend.get()).toDate();
			List<GeneratorSupplyDemandDto> list = aesoHome.getHourlyInterchangeBetweenDates(startDate, endDate);
			for (GeneratorSupplyDemandDto dto : list) {
				response.getWriter().print(dto.toCsvString());
			}
			}catch (Exception ex) {
				log.error(ex,ex);
			}
	}
	@RequestMapping(value ={ "/load/aeso/forecast/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getLoadForecast(HttpServletResponse response, @PathVariable Optional<String> oprdate) {
		LoadCurveEnvelope returnEnvelope = new LoadCurveEnvelope();
		
		try{
			DateTimeFormatter datePattern = DateTimeFormat.forPattern("MMddyyyy");
			Date startDate = datePattern.parseLocalDate(oprdate.get()).toDate();
			List<Load> loadsToAdd = Lists.newArrayList();
			List<HourlyPriceDemandDTO> payload = aesoHome.getActualForecastPriceLoad(startDate);
			for (HourlyPriceDemandDTO hourlyPriceDemandDTO : payload) {
				Load load = new Load();
				load.setOprDate(hourlyPriceDemandDTO.getOprDate());
				load.setHourEnding(hourlyPriceDemandDTO.getHourEnding()-1);
				load.setLoadLevel(new Double(hourlyPriceDemandDTO.getDaForecastAIL()));
				load.setMinute(0);
				load.setRegionZone("Alberta");
				loadsToAdd.add(load);
			}
			LoadCurve curve = new LoadCurve();
			curve.setLoads(loadsToAdd);
			Map<String, LoadCurve> curves = Maps.newHashMap();
			returnEnvelope.setLoadCurves(curves);
			returnEnvelope.getLoadCurves().put("Alberta", curve);
			return returnEnvelope;
		}catch (Exception ex) {
			log.error(ex,ex);
		}
		return returnEnvelope;
	}
	@RequestMapping(value ={ "/load/aeso/actual/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public LoadCurveEnvelope getActualLoad(HttpServletResponse response, @PathVariable Optional<String> oprdate) {
		LoadCurveEnvelope returnEnvelope = new LoadCurveEnvelope();
		
		try{
			DateTimeFormatter datePattern = DateTimeFormat.forPattern("MMddyyyy");
			Date startDate = datePattern.parseLocalDate(oprdate.get()).toDate();
			List<Load> loadsToAdd = Lists.newArrayList();
			List<HourlyPriceDemandDTO> payload = aesoHome.getActualForecastPriceLoad(startDate);
			for (HourlyPriceDemandDTO hourlyPriceDemandDTO : payload) {
				Load load = new Load();
				load.setOprDate(hourlyPriceDemandDTO.getOprDate());
				load.setHourEnding(hourlyPriceDemandDTO.getHourEnding()-1);
				if (hourlyPriceDemandDTO.getActualAIL()!=null) {
					load.setLoadLevel(new Double(hourlyPriceDemandDTO.getActualAIL()));
				}
				load.setMinute(30);
				load.setRegionZone("Alberta");
				loadsToAdd.add(load);
			}
			LoadCurve curve = new LoadCurve();
			curve.setLoads(loadsToAdd);
			Map<String, LoadCurve> curves = Maps.newHashMap();
			returnEnvelope.setLoadCurves(curves);
			returnEnvelope.getLoadCurves().put("Alberta", curve);
			return returnEnvelope;
		}catch (Exception ex) {
			log.error(ex,ex);
		}
		return returnEnvelope;
	}
	@RequestMapping(value ={ "/generation/outages/aeso/daily"}, method = RequestMethod.GET, produces = "application/json")
	public AlbertaDailyOutagesEnvelope getDailyOutages(HttpServletResponse response) {
		AlbertaDailyOutagesEnvelope env = aesoHome.getDailyOutages();
		return env;
	}
	@RequestMapping(value ={ "/generation/outages/aeso/monthly"}, method = RequestMethod.GET, produces = "application/json")
	public AlbertaMonthlyOutagesEnvelope getMonthlyOutages(HttpServletResponse response) {
		AlbertaMonthlyOutagesEnvelope env = aesoHome.getMonthlyOutages();
		return env;
	}
	@RequestMapping(value ={ "/generation/availability/aeso/seven-day"}, method = RequestMethod.GET, produces = "application/json")
	public OneDayHourlyAvailableCapacityEnvelope getSevenDayAvailability(HttpServletResponse response) {
		List<OneDayHourlyAvailableCapacityDTO> currentSevenDayAvailabiltyReport = aesoHome.getCurrentSevenDayAvailabiltyReport();
		OneDayHourlyAvailableCapacityEnvelope env = new OneDayHourlyAvailableCapacityEnvelope();
		env.setPayload(currentSevenDayAvailabiltyReport);
		return env;
	}
	@RequestMapping(value ={ "/generation/outages/aeso/monthly-changes/{fromtimestamp}"}, method = RequestMethod.GET, produces = "application/json")
	public List<MonthlyOutageChangesDto> getMonthlyOutageChangesReport(HttpServletResponse response,@PathVariable Optional<String> fromtimestamp) {
		LocalDateTime fromTimestamp = mimirTsPattern.parseLocalDateTime(fromtimestamp.get());
		List<MonthlyOutageChangesDto> list = aesoHome.getMonthlyOutagesChangesReport(fromTimestamp.toDate());
		return list;
	}
	//MMddyyyyHHmm
	@RequestMapping(value ={ "/generation/outages/aeso/daily-changes/{fromtimestamp}"}, method = RequestMethod.GET, produces = "application/json")
	public List<DailyOutageChangesDto> getDailyOutageChangesReport(HttpServletResponse response,@PathVariable Optional<String> fromtimestamp) {
		LocalDateTime fromTimestamp = mimirTsPattern.parseLocalDateTime(fromtimestamp.get());
		 List<DailyOutageChangesDto> list = aesoHome.getDailyOutagesChangesReport(fromTimestamp);
		return list;
	}
/**
 * 
 * @param aesoHome
 */
	public void setAesoHome(AesoHome albertaHome) {
		this.aesoHome = albertaHome;
	}
}
