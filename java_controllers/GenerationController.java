package com.gbe.mimir.controller;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import javax.servlet.http.HttpServletResponse;

import org.joda.time.format.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.gbe.mimir.generation.home.DayOverDayReportDto;
import com.gbe.mimir.generation.home.GenerationHome;
import com.gbe.mimir.generation.home.PjmDayOverDayGenerationFuelMixDto;
import com.gbe.mimir.generation.home.PjmFuelMixDto;
import com.gbe.mimir.generation.home.PjmMapMetaDataDto;
import com.gbe.mimir.generation.home.PjmWindFarmForecastDto;
import com.gbe.mimir.generation.home.PjmZoneHourlyGenerationDto;
import com.gbe.mimir.generation.home.PjmZoneHourlySumGenerationDto;
import com.gbe.mimir.generation.home.PjmZoneRTGenerationDto;
import com.gbe.mimir.generation.home.RegionDTO;
import com.gbe.mimir.generation.home.RegionDTOEnvelope;
import com.gbe.mimir.generation.home.RtGenerationDeltaReportDto;
import com.gbe.mimir.generation.home.WindFarmForecastHome;
import com.gbe.mimir.generation.home.WindGenerationActualDto;
import com.gbe.mimir.generation.home.WindGenerationCurveEnvelope;
import com.gbe.mimir.generation.home.WindGenerationForecastEnvelope;
import com.gbe.mimir.generation.home.YesLpiDataHome;

@RestController
public class GenerationController {
	private GenerationHome generationHome;
	private YesLpiDataHome yesHome;
	private WindFarmForecastHome windForecastHome;

	@RequestMapping(value ={ "/generation/daily/genscape/pjm/{oprdate}/{compdate}"}, method = RequestMethod.GET, produces = "application/json")
	public RegionDTOEnvelope getDailyGenscapePJMGenerationSnapshot(@PathVariable Optional<String> oprdate,@PathVariable Optional<String> compdate){
		Date orpDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		Date compDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(compdate.get()).toDate();
		List<RegionDTO> masterSet = generationHome.getMasterPjmDataSet(orpDate, compDate);
		RegionDTOEnvelope re = new RegionDTOEnvelope();
		re.setPayload(masterSet);
		return re;
	}
	@RequestMapping(value ={ "/generation/daily/genscape/miso/{oprdate}/{compdate}"}, method = RequestMethod.GET, produces = "application/json")
	public RegionDTOEnvelope getDailyGenscapeMisoGenerationSnapshot(@PathVariable Optional<String> oprdate,@PathVariable Optional<String> compdate){
		Date orpDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		Date compDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(compdate.get()).toDate();
		List<RegionDTO> masterSet = generationHome.getMasterMisoDataSet(orpDate, compDate);
		RegionDTOEnvelope re = new RegionDTOEnvelope();
		re.setPayload(masterSet);
		return re;
	}
	@RequestMapping(value ={ "/generation/daily/genscape/nyiso/{oprdate}/{compdate}"}, method = RequestMethod.GET, produces = "application/json")
	public RegionDTOEnvelope getDailyGenscapeNyisoGenerationSnapshot(@PathVariable Optional<String> oprdate,@PathVariable Optional<String> compdate){
		Date orpDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		Date compDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(compdate.get()).toDate();
		List<RegionDTO> masterSet = generationHome.getMasterNyisoDataSet(orpDate, compDate);
		RegionDTOEnvelope re = new RegionDTOEnvelope();
		re.setPayload(masterSet);
		return re;
	}
	@RequestMapping(value ={ "/generation/daily/genscape/isone/{oprdate}/{compdate}"}, method = RequestMethod.GET, produces = "application/json")
	public RegionDTOEnvelope getDailyGenscapeisoNeGenerationSnapshot(@PathVariable Optional<String> oprdate,@PathVariable Optional<String> compdate){
		Date orpDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		Date compDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(compdate.get()).toDate();
		List<RegionDTO> masterSet = generationHome.getMasterIsoneDataSet(orpDate, compDate);
		RegionDTOEnvelope re = new RegionDTOEnvelope();
		re.setPayload(masterSet);
		return re;
	}
	@RequestMapping(value ={ "/generation/daily/yes/pjm/{oprdate}/{compdate}"}, method = RequestMethod.GET, produces = "application/json")
	public RegionDTOEnvelope getDailyYesPJMGenerationSnapshot(@PathVariable Optional<String> oprdate,@PathVariable Optional<String> compdate){
		Date orpDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		Date compDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(compdate.get()).toDate();
		List<RegionDTO> masterSet = yesHome.getMasterRegionDataSet(orpDate, compDate);
		RegionDTOEnvelope re = new RegionDTOEnvelope();
		re.setPayload(masterSet);
		return re;
	}
	@RequestMapping(value ={ "/generation/daily/yes/lines/{oprdate}/{compdate}"}, method = RequestMethod.GET, produces = "application/json")
	public RegionDTOEnvelope getDailyYesTransmissionLinesSnapshot(@PathVariable Optional<String> oprdate,@PathVariable Optional<String> compdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		Date compDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(compdate.get()).toDate();
		RegionDTO lines = yesHome.getLpiLines(oprDate, compDate);
		RegionDTOEnvelope envelope = new RegionDTOEnvelope();
		List<RegionDTO> payload = new ArrayList<RegionDTO>();
		payload.add(lines);
		envelope.setPayload(payload);
		return envelope;
	}
	@RequestMapping(value ={ "/generation/daily/genscape/today/rtcurve"}, method = RequestMethod.GET, produces = "application/json")
	public WindGenerationCurveEnvelope getTodaysPjmWindGenAsCurve(){
		List<WindGenerationActualDto> payload = generationHome.getPjmWindGenAsCurve();
		WindGenerationCurveEnvelope envelope = new WindGenerationCurveEnvelope();
		envelope.setPayload(payload);
		return envelope;
	}
	@RequestMapping(value ={ "/generation/daily/genscape/actualscurve/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public WindGenerationCurveEnvelope getTodaysPjmWindGenAsCurve(@PathVariable Optional<String> oprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<WindGenerationActualDto> payload = generationHome.getPjmWindGenForOprDateAsCurve(oprDate);
		WindGenerationCurveEnvelope envelope = new WindGenerationCurveEnvelope();
		envelope.setPayload(payload);
		return envelope;
	}
	@RequestMapping(value ={ "/generation/daily/wsiFarmsForecast/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public WindGenerationForecastEnvelope getPjmWindForecastToday(@PathVariable Optional<String> oprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<PjmWindFarmForecastDto> payload = windForecastHome.getPjmWindForecastToday(oprDate);
		WindGenerationForecastEnvelope envelope = new WindGenerationForecastEnvelope();
		envelope.setPayload(payload);
		return envelope;
	}
	@RequestMapping(value ={ "/generation/rt/deltareport/now/{greaterthan}/{lessthan}"}, method = RequestMethod.GET, produces = "application/json")
	public List<RtGenerationDeltaReportDto> getRtDeltaReportNow(@PathVariable Optional<Integer> greaterthan,@PathVariable Optional<Integer> lessthan){
		List<RtGenerationDeltaReportDto> payload = generationHome.getRtDeltaReportNow(greaterthan.get(),lessthan.get());
		return payload;
	}
	@RequestMapping(value ={ "/generation/rt/dayodayreport/{odate}/{cdate}"}, method = RequestMethod.GET, produces = "application/json")
	public List<DayOverDayReportDto> getDayOverDayReport(@PathVariable Optional<String> odate,@PathVariable Optional<String> cdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(odate.get()).toDate();
		Date compareDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(cdate.get()).toDate();
		List<DayOverDayReportDto> payload = generationHome.getDayOverDayReport(oprDate,compareDate);
		return payload;
	}

	@RequestMapping(value = "/generation/hourly/pjm/fuelmix/{oprdate}/csv", method = RequestMethod.GET, produces = "application/json")
	public void getPJMHourlyFuelMixForDayCSV(HttpServletResponse response,@PathVariable Optional<String> oprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		generationHome.getPJMGenerationFuelMixForDay(oprDate,response);

	}
	@RequestMapping(value = "/generation/hourly/pjm/fuelmix/{oprdate}/{compdate}/csv", method = RequestMethod.GET, produces = "application/json")
	public void getPJMHourlyFuelMixForTwoDates(HttpServletResponse response,@PathVariable Optional<String> oprdate,@PathVariable Optional<String> compdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		Date compDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(compdate.get()).toDate();
		generationHome.getPJMGenerationFuelMixForTwoDates(oprDate,compDate,response);

	}
	@RequestMapping(value = "/generation/hourly/pjm/fuelmix/{oprdate}/{compdate}/deltas/csv", method = RequestMethod.GET, produces = "application/json")
	public void getPJMHourlyFuelMixForTwoDatesWithDeltasCSV(HttpServletResponse response,@PathVariable Optional<String> oprdate,@PathVariable Optional<String> compdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		Date compDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(compdate.get()).toDate();
		generationHome.getPJMGenerationFuelMixForTwoDatesWithDeltas(oprDate,compDate,response);

	}
	@RequestMapping(value = "/generation/hourly/pjm/fuelmix/{oprdate}/{compdate}/deltas", method = RequestMethod.GET, produces = "application/json")
	public List<PjmDayOverDayGenerationFuelMixDto> getPJMHourlyFuelMixForTwoDatesWithDeltas(HttpServletResponse response,@PathVariable Optional<String> oprdate,@PathVariable Optional<String> compdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		Date compDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(compdate.get()).toDate();
		return generationHome.getPJMGenerationFuelMixForTwoDatesWithDeltas(oprDate,compDate);
	}
	@RequestMapping(value = "/generation/hourly/pjm/fuelmix/curve/{startdate}/{enddate}", method = RequestMethod.GET, produces = "application/json")
	public List<PjmFuelMixDto> getPJMHourlyFuelMixCurve(HttpServletResponse response,@PathVariable Optional<String> startdate,@PathVariable Optional<String> enddate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(startdate.get()).toDate();
		Date compDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(enddate.get()).toDate();
		return generationHome.getPjmGenFuelMixCurveForDates(oprDate,compDate);
	}
	@RequestMapping(value = "/generation/hourly/pjm/fuelmix/{oprdate}", method = RequestMethod.GET, produces = "application/json")
	public List<PjmFuelMixDto> getPJMHourlyFuelMixForDay(HttpServletResponse response,@PathVariable Optional<String> oprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		return generationHome.getPJMGenerationFuelMixForDay(oprDate);
	}
	@RequestMapping(value ={ "/generation/pjm/map/metadata"}, method = RequestMethod.GET, produces = "application/json")
	public List<PjmMapMetaDataDto> getGenerationMetaData(){
		List<PjmMapMetaDataDto> payload = generationHome.getPjmMapMetaData();
		return payload;
	}
	@RequestMapping(value ={ "/generation/pjm/hourly/zone/{oprdate}/{zone}"}, method = RequestMethod.GET, produces = "application/json")
	public List<PjmZoneHourlyGenerationDto> getPjmZoneHourlyGeneration(@PathVariable Optional<String> oprdate,@PathVariable Optional<String> zone){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<PjmZoneHourlyGenerationDto> payload = generationHome.getPjmZoneHourlyGeneration(oprDate,zone.get());
		return payload;
	}
	@RequestMapping(value ={ "/generation/pjm/hourly/zone/sum/{oprdate}/{zone}"}, method = RequestMethod.GET, produces = "application/json")
	public List<PjmZoneHourlySumGenerationDto> getPjmZoneHourlyGenerationSum(@PathVariable Optional<String> oprdate,@PathVariable Optional<String> zone){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<PjmZoneHourlySumGenerationDto> payload = generationHome.getPjmZoneHourlyGenerationSum(oprDate,zone.get());
		return payload;
	}
	@RequestMapping(value ={ "/generation/pjm/rt/zone/{oprdate}/{zone}"}, method = RequestMethod.GET, produces = "application/json")
	public List<PjmZoneRTGenerationDto> getPjmZoneRTGeneration(@PathVariable Optional<String> oprdate,@PathVariable Optional<String> zone){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<PjmZoneRTGenerationDto> payload = generationHome.getPjmZoneRTGeneration(oprDate,zone.get());
		return payload;
	}
	public YesLpiDataHome getYesHome() {
		return yesHome;
	}
	public void setYesHome(YesLpiDataHome yesHome) {
		this.yesHome = yesHome;
	}
	public GenerationHome getGenerationHome() {
		return generationHome;
	}
	public void setGenerationHome(GenerationHome generationHome) {
		this.generationHome = generationHome;
	}
	public WindFarmForecastHome getWindForecastHome() {
		return windForecastHome;
	}
	public void setWindForecastHome(WindFarmForecastHome windForecastHome) {
		this.windForecastHome = windForecastHome;
	}



}
