package com.gbe.mimir.controller;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;
import org.joda.time.LocalDate;
import org.joda.time.format.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.gbe.mimir.aeso.home.AesoHome;
import com.gbe.mimir.aeso.home.DailyOutageReportByFuelDto;
import com.gbe.mimir.aeso.home.MonthlyOutageDto;
import com.gbe.mimir.outages.home.IIRForecastOutageDto;
import com.gbe.mimir.outages.home.IIRGenOutageForecastEnvelope;
import com.gbe.mimir.outages.home.IIROutageHome;
import com.gbe.mimir.outages.home.MisoForecastGenerationOutagePivotDay;
import com.gbe.mimir.outages.home.MisoLTGenOutageForecast;
import com.gbe.mimir.outages.home.MisoLTGenOutageForecastEnvelope;
import com.gbe.mimir.outages.home.MisoLongTermForecastHome;
import com.gbe.mimir.outages.home.MisoSTForecastHome;
import com.gbe.mimir.outages.home.MisoSTGenOutageForecastEnvelope;
import com.gbe.mimir.outages.home.NuclearOutageDto;
import com.gbe.mimir.outages.home.NuclearOutageScheduleHome;
import com.gbe.mimir.outages.home.PjmForecastGenerationOutage;
import com.gbe.mimir.outages.home.PjmForecastHome;
import com.gbe.mimir.outages.home.PjmForecastOutageEnvelope;
import com.gbe.mimir.outages.home.PjmSevenDayOutage;
import com.gbe.mimir.outages.home.PjmSevenDayOutageForecastEnvelope;
import com.gbe.mimir.outages.home.PjmSevenDayOutageHome;
import com.gbe.mimir.outages.home.PlantOutageModel;
import com.gbe.mimir.outages.home.PlantOutageModelEnvelope;

@RestController
public class OutageController {
	private Logger log = Logger.getLogger(getClass());
	private SimpleDateFormat csvSdf = new SimpleDateFormat("yyyy-MM-dd");
	private IIROutageHome iirOutageHome; 
	private MisoSTForecastHome misoSTForecastHome;
	private MisoLongTermForecastHome misoLTForecastOutageHome;
	private PjmSevenDayOutageHome pjmSevenDayOutageHome;
	private PjmForecastHome pjmGenOutagesForecastHome;
	private AesoHome aesoHome;
	private NuclearOutageScheduleHome nuclearOutageScheduleHome;
	
	@RequestMapping(value ={ "/outage/iir/{oprstart}/{oprend}"}, method = RequestMethod.GET, produces = "application/json")
	public PlantOutageModelEnvelope getIIROutageModel(@PathVariable Optional<String> oprstart,@PathVariable Optional<String> oprend){
		Date from = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprstart.get()).toDate();
		Date to = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprend.get()).toDate();
		List<PlantOutageModel> plantOutageModelFor = getIirOutageHome().getPlantOutageModelFor(from, to);
		PlantOutageModelEnvelope re = new PlantOutageModelEnvelope();
		re.setPayload(plantOutageModelFor);
		return re;
	}
	@RequestMapping(value ={ "/outage/nuclear/{oprstart}/{oprend}"}, method = RequestMethod.GET, produces = "application/json")
	public List<NuclearOutageDto> getNuclearOutageModel(@PathVariable Optional<String> oprstart,@PathVariable Optional<String> oprend){
		Date from = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprstart.get()).toDate();
		Date to = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprend.get()).toDate();
		List<NuclearOutageDto> outages = nuclearOutageScheduleHome.getOutagesInRange(from, to);
		return outages;
	}
	@RequestMapping(value={"/outage/forecast/miso/iso/longTerm"},method= RequestMethod.GET, produces = "application/json")
	public MisoLTGenOutageForecastEnvelope getMisoLongTermOutageForecast() {
		List<MisoLTGenOutageForecast> list =  misoLTForecastOutageHome.getForecastGenerationOutages();
		return new MisoLTGenOutageForecastEnvelope(list);
	}
	@RequestMapping(value={"/outage/forecast/miso/iso/latest"},method= RequestMethod.GET, produces = "application/json")
	public MisoSTGenOutageForecastEnvelope getMisoShortTermOutageForecast() {
		List<MisoForecastGenerationOutagePivotDay> list = misoSTForecastHome.getForecastGenerationOutagesAsPivot();
		return new MisoSTGenOutageForecastEnvelope(list);
	}
	@RequestMapping(value ={ "/outage/forecast/iir/pjm/outagesByArea"}, method = RequestMethod.GET, produces = "application/json")
	public IIRGenOutageForecastEnvelope getPjmIIRForecastGenerationOutages () {
		List<IIRForecastOutageDto> list = iirOutageHome.getPjmForecastGenerationOutages();
		return new IIRGenOutageForecastEnvelope(list);
	}
	@RequestMapping(value ={ "/outage/forecast/pjm/sevenDayOutages/latest"}, method = RequestMethod.GET, produces = "application/json")
	public PjmSevenDayOutageForecastEnvelope getSevenDayPjmForecastGenerationOutages () {
		List<PjmSevenDayOutage> list = pjmSevenDayOutageHome.getMostRecentSevenDayOutList();
		return new PjmSevenDayOutageForecastEnvelope(list);
	}
	@RequestMapping(value ={ "/outage/forecast/pjm/sevenDayOutages/todaysAsofYesterday"}, method = RequestMethod.GET, produces = "application/json")
	public PjmSevenDayOutageForecastEnvelope getTodaysPjmForecastYesterdayMorningList() {
		List<PjmSevenDayOutage> list = pjmSevenDayOutageHome.getTodaysForecastYesterdayMorningList();
		return new PjmSevenDayOutageForecastEnvelope(list);
	}
	@RequestMapping(value ={ "/outage/forecast/pjm/sevenDayOutages/todaysForecastForPostingDate/{oprDateString}/{postingDateString}"}, method = RequestMethod.GET, produces = "application/json")
	public PjmSevenDayOutageForecastEnvelope getTodaysForecastForPostingDateList(@PathVariable Optional<String> oprDateString,@PathVariable Optional<String> postingDateString)  {
		LocalDate oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprDateString.get());
		LocalDate postingDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(postingDateString.get());
		List<PjmSevenDayOutage> list = pjmSevenDayOutageHome.getTodaysForecastForPostingDateList(oprDate, postingDate);
		return new PjmSevenDayOutageForecastEnvelope(list);
	}
	@RequestMapping(value ={ "/outage/forecast/pjm/sevenDayOutages/previousThreeDaysForecasts"}, method = RequestMethod.GET, produces = "application/json")
	public PjmSevenDayOutageForecastEnvelope getPreviousThreeDaysForecasts() {
		List<PjmSevenDayOutage> list = pjmSevenDayOutageHome.getPreviousThreeDaysForecasts();
		return new PjmSevenDayOutageForecastEnvelope(list);
	}
	@RequestMapping(value ={ "/outage/forecast/pjm/iso/generation/latest"}, method = RequestMethod.GET, produces = "application/json")
	public PjmForecastOutageEnvelope getLatestForecastGenerationOutages() {
		List<PjmForecastGenerationOutage> list = pjmGenOutagesForecastHome.getForecastGenerationOutages();
		return new PjmForecastOutageEnvelope(list);
	}
	@RequestMapping(value ={ "/outage/forecast/pjm/iso/generation/todays"}, method = RequestMethod.GET, produces = "application/json")
	public PjmForecastOutageEnvelope getTodaysForecastGenerationOutages() {
		List<PjmForecastGenerationOutage> list = pjmGenOutagesForecastHome.getTodaysForecastGenerationOutages();
		return new PjmForecastOutageEnvelope(list);
	}
	@RequestMapping(value ={ "/outage/forecast/pjm/iso/generation/isTodaysForecastAvailable"}, method = RequestMethod.GET, produces = "application/json")
	public Boolean isTodaysForecastAvailable() {
		return pjmGenOutagesForecastHome.isTodaysForecastAvailable();
	}
	@RequestMapping(value ={ "/outage/aeso/current/dailyOutageReport/csv"}, method = RequestMethod.GET, produces = "application/json")
	public void getCurrentSummaryReport(HttpServletResponse response) {
		try{
			List<DailyOutageReportByFuelDto> list = aesoHome.getCurrentDailyOutageReport();
			for (DailyOutageReportByFuelDto dto : list) {
				String csvString = String.format("%s,%s,%s,%s,%s,%s,%s,%s,%s,%s\n",csvSdf.format(dto.getOutageDate()),
						dto.getCoal(),dto.getGas(),dto.getHydro(),dto.getWind(),dto.getBiomassOther(),dto.getLoad(),dto.getDualFuel(),dto.getSolar(),dto.getEnergyStorage());
				response.getWriter().print(csvString);
			}
			}catch (Exception ex) {
				log.error(ex,ex);
			}
	}
	@RequestMapping(value ={ "/outage/aeso/fiveMonth/dailyOutageReport/csv"}, method = RequestMethod.GET, produces = "application/json")
	public void getFiveMonthDailyOutageReport(HttpServletResponse response) {
		try{
			List<DailyOutageReportByFuelDto> list = aesoHome.getFiveMonthDailyOutageReport();
			for (DailyOutageReportByFuelDto dto : list) {
				String csvString = String.format("%s,%s,%s,%s,%s,%s,%s,%s,%s,%s\n",csvSdf.format(dto.getOutageDate()),
						dto.getCoal(),dto.getGas(),dto.getHydro(),dto.getWind(),dto.getBiomassOther(),dto.getLoad(),dto.getDualFuel(),dto.getSolar(),dto.getEnergyStorage());
				response.getWriter().print(csvString);
			}
			}catch (Exception ex) {
				log.error(ex,ex);
			}
	}	
	@RequestMapping(value ={ "/outage/aeso/forecast/monthly/csv"}, method = RequestMethod.GET, produces = "application/json")
	public void getAesoMonthlyOutageReport(HttpServletResponse response) {
		try{
			List<MonthlyOutageDto> list =  aesoHome.getCurrentMonthlyOutageReport();
			for (MonthlyOutageDto dto : list) {
				String yearMonthString = dto.getYearMonth().toString();
				yearMonthString = String.format("%s-%s",yearMonthString.substring(0, 4),yearMonthString.substring(4, 6));
				String csvString = String.format("%s,%s,%s,%s,%s,%s\n", 
						yearMonthString,dto.getCoal(),dto.getGas(),dto.getHydro(),dto.getWind(),dto.getBiomassOther(), dto.getDualFuel(),dto.getSolar(),dto.getEnergyStorage());
				response.getWriter().print(csvString);
			}
		}catch (Exception ex) {
			log.error(ex,ex);
		}
	}

	public IIROutageHome getIirOutageHome() {
		return iirOutageHome;
	}
	public void setIirOutageHome(IIROutageHome iirOutageHome) {
		this.iirOutageHome = iirOutageHome;
	}
	public MisoSTForecastHome getMisoSTForecastHome() {
		return misoSTForecastHome;
	}
	public void setMisoSTForecastHome(MisoSTForecastHome misoSTForecastHome) {
		this.misoSTForecastHome = misoSTForecastHome;
	}
	public MisoLongTermForecastHome getMisoLTForecastOutageHome() {
		return misoLTForecastOutageHome;
	}
	public void setMisoLTForecastOutageHome(MisoLongTermForecastHome misoLTForecastOutage) {
		this.misoLTForecastOutageHome = misoLTForecastOutage;
	}
	public PjmSevenDayOutageHome getPjmSevenDayOutageHome() {
		return pjmSevenDayOutageHome;
	}
	public void setPjmSevenDayOutageHome(PjmSevenDayOutageHome pjmSevenDayOutageHome) {
		this.pjmSevenDayOutageHome = pjmSevenDayOutageHome;
	}
	public PjmForecastHome getPjmGenOutagesForecastHome() {
		return pjmGenOutagesForecastHome;
	}
	public void setPjmGenOutagesForecastHome(PjmForecastHome pjmGenOutagesForecastHome) {
		this.pjmGenOutagesForecastHome = pjmGenOutagesForecastHome;
	}
	public void setAesoHome(AesoHome aHome) {
		this.aesoHome = aHome;
	}
	public NuclearOutageScheduleHome getNuclearOutageScheduleHome() {
		return nuclearOutageScheduleHome;
	}
	public void setNuclearOutageScheduleHome(NuclearOutageScheduleHome nuclearOutageScheduleHome) {
		this.nuclearOutageScheduleHome = nuclearOutageScheduleHome;
	}
}
