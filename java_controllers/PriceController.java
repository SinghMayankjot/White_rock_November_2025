package com.gbe.mimir.controller;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import javax.servlet.http.HttpServletResponse;

import org.joda.time.LocalDate;
import org.joda.time.format.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.gbe.mimir.ercot.home.ErcotPriceHome;
import com.gbe.mimir.lmp.home.FiveMinuteLMP;
import com.gbe.mimir.lmp.home.FiveMinuteLMPEnvelope;
import com.gbe.mimir.lmp.home.RTPRice;
import com.gbe.mimir.price.home.AesoPriceHome;
import com.gbe.mimir.price.home.ContractMarkStrip;
import com.gbe.mimir.price.home.DAPriceDTO;
import com.gbe.mimir.price.home.DatePriceDTOPayload;
import com.gbe.mimir.price.home.HourlyAssumption;
import com.gbe.mimir.price.home.HourlyAssumptionHome;
import com.gbe.mimir.price.home.HourlyPriceEnvelope;
import com.gbe.mimir.price.home.IESOPriceHome;
import com.gbe.mimir.price.home.IceGasPrice;
import com.gbe.mimir.price.home.IceGasPriceHome;
import com.gbe.mimir.price.home.IcePowerPriceHome;
import com.gbe.mimir.price.home.MISOFiveMinuteLMP;
import com.gbe.mimir.price.home.MisoCtsLmpForecast;
import com.gbe.mimir.price.home.MisoFiveMinuteLMPEnvelope;
import com.gbe.mimir.price.home.MisoPriceHome;
import com.gbe.mimir.price.home.MonthlyDartDTO;
import com.gbe.mimir.price.home.NYISOPriceHome;
import com.gbe.mimir.price.home.NepoolPriceHome;
import com.gbe.mimir.price.home.PJMITScedConvergenceModel;
import com.gbe.mimir.price.home.PJMITScedDTO;
import com.gbe.mimir.price.home.PJMITScedDTOEnvelope;
import com.gbe.mimir.price.home.PJMPriceHome;
import com.gbe.mimir.price.home.PriceDTO;
import com.gbe.mimir.price.home.PriceDTOEnvelope;
import com.gbe.mimir.price.home.RTPriceDTO;
import com.gbe.mimir.price.home.SPPPriceHome;
import com.gbe.mimir.price.home.UpdateAssumptionEnvelope;
import com.gbe.mimir.price.home.UserEnteredPriceHome;
import com.gbe.mimir.price.home.UserEnteredRTPrice;
import com.gbe.mimir.price.home.UserEnteredRTPriceEnvelope;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;

@RestController
public class PriceController {
	private PJMPriceHome pjmPriceHome;
	private MisoPriceHome misoPriceHome;
	private NYISOPriceHome nyisoPriceHome;
	private NepoolPriceHome nepoolPriceHome;
	private IESOPriceHome iesoPriceHome;
	private SPPPriceHome sppPriceHome;
	private AesoPriceHome aesoPriceHome;
	private ErcotPriceHome ercotPriceHome;

	private IceGasPriceHome iceGasPriceHome;
	private IcePowerPriceHome icePowerPriceHome;

	private UserEnteredPriceHome pjmUserEnteredPriceHome;
	private UserEnteredPriceHome nyisoUserEnteredPriceHome;
	private UserEnteredPriceHome misoUserEnteredPriceHome;
	private UserEnteredPriceHome nepoolUserEnteredPriceHome;
	private UserEnteredPriceHome iesoUserEnteredPriceHome;
	private UserEnteredPriceHome aesoUserEnteredPriceHome;
	private UserEnteredPriceHome ercotUserEnteredPriceHome;

	private UserEnteredPriceHome pjmUserEnteredAncillaryPriceHome;

	private HourlyAssumptionHome hourlyAssumptionHome;

	@RequestMapping(value ={ "/price/da/miso/{hub}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public HourlyPriceEnvelope getMisoDayAheadPrice(@PathVariable Optional<String> hub,@PathVariable Optional<String> oprdate){
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<DAPriceDTO> priceDTOS = misoPriceHome.getPriceDTOS(date, hub.get());
		HourlyPriceEnvelope env = new  HourlyPriceEnvelope();
		env.setPriceType("DA");
		env.setLocation(hub.get());
		env.setOprDate(date);
		env.setPrices(priceDTOS);
		return env;
	}
	@RequestMapping(value ={ "/price/da/pjm/{hub}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public HourlyPriceEnvelope getPjmDayAheadPrice(@PathVariable Optional<String> hub,@PathVariable Optional<String> oprdate){
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<DAPriceDTO> priceDTOS = pjmPriceHome.getDayAheadPricesDTO(date, hub.get());
		HourlyPriceEnvelope env = new  HourlyPriceEnvelope();
		env.setPriceType("DA");
		env.setLocation(hub.get());
		env.setOprDate(date);
		env.setPrices(priceDTOS);
		return env;
	}
	@RequestMapping(value ={ "/price/da/pjm/pnode/{pnodeId}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public HourlyPriceEnvelope getPjmDayAheadPriceWithNodeId(@PathVariable Optional<Long> pnodeId,@PathVariable Optional<String> oprdate){
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<DAPriceDTO> priceDTOS = pjmPriceHome.getDayAheadPricesWithPnodeIdDTO(date, pnodeId.get());
		HourlyPriceEnvelope env = new  HourlyPriceEnvelope();
		env.setPriceType("DA");
		env.setLocation(pnodeId.get().toString());
		env.setOprDate(date);
		env.setPrices(priceDTOS);
		return env;
	}
	@RequestMapping(value ={ "/price/da/isone/{hub}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public HourlyPriceEnvelope getIsoneDayAheadPrice(@PathVariable Optional<String> hub,@PathVariable Optional<String> oprdate){
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<DAPriceDTO> priceDTOS = getNepoolPriceHome().getPriceDTOS(date, hub.get());
		HourlyPriceEnvelope env = new  HourlyPriceEnvelope();
		env.setPriceType("DA");
		env.setLocation(hub.get());
		env.setOprDate(date);
		env.setPrices(priceDTOS);
		return env;
	}
	@RequestMapping(value ={ "/price/da/isone/locationid/{locationid}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public HourlyPriceEnvelope getIsoneDayAheadPriceWithLocationId(@PathVariable Optional<Integer> locationid,@PathVariable Optional<String> oprdate){
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<DAPriceDTO> priceDTOS = getNepoolPriceHome().getPriceDTOS(date, locationid.get());
		HourlyPriceEnvelope env = new  HourlyPriceEnvelope();
		env.setPriceType("DA");
		env.setLocation(locationid.get().toString());
		env.setOprDate(date);
		env.setPrices(priceDTOS);
		return env;
	}
	@RequestMapping(value ={ "/price/da/nyiso/{hub}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public HourlyPriceEnvelope getNyisoDayAheadPrice(@PathVariable Optional<String> hub,@PathVariable Optional<String> oprdate){
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<DAPriceDTO> priceDTOS = getNyisoPriceHome().getPriceDTOS(date, hub.get());
		HourlyPriceEnvelope env = new  HourlyPriceEnvelope();
		env.setPriceType("DA");
		env.setLocation(hub.get());
		env.setOprDate(date);
		env.setPrices(priceDTOS);
		return env;
	}
	@RequestMapping(value ={ "/price/da/nyiso/ptid/{ptid}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public HourlyPriceEnvelope getNyisoDayAheadPriceWithPtid(@PathVariable Optional<Integer> ptid,@PathVariable Optional<String> oprdate){
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<DAPriceDTO> priceDTOS = getNyisoPriceHome().getPriceDTOS(date, ptid.get());
		HourlyPriceEnvelope env = new  HourlyPriceEnvelope();
		env.setPriceType("DA");
		env.setLocation(ptid.get().toString());
		env.setOprDate(date);
		env.setPrices(priceDTOS);
		return env;
	}
	@RequestMapping(value ={ "/price/da/ieso/{hub}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public HourlyPriceEnvelope getIesoDayAheadPrice(@PathVariable Optional<String> hub,@PathVariable Optional<String> oprdate){
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<DAPriceDTO> priceDTOS = getIesoPriceHome().getPriceDTOS(date, hub.get());
		HourlyPriceEnvelope env = new  HourlyPriceEnvelope();
		env.setPriceType("DA");
		env.setLocation(hub.get().toString());
		env.setOprDate(date);
		env.setPrices(priceDTOS);
		return env;
	}
	@RequestMapping(value ={ "/price/da/aeso/{hub}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public HourlyPriceEnvelope getAesoDayAheadPrice(@PathVariable Optional<String> hub,@PathVariable Optional<String> oprdate){
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<DAPriceDTO> priceDTOS = aesoPriceHome.getForecastPriceDtos(date);
		HourlyPriceEnvelope env = new  HourlyPriceEnvelope();
		env.setPriceType("DA");
		env.setLocation(hub.get().toString());
		env.setOprDate(date);
		env.setPrices(priceDTOS);
		return env;
	}
	@RequestMapping(value ={ "/price/da/ercot/{hub}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public HourlyPriceEnvelope getErcotDayAheadPrice(@PathVariable Optional<String> hub,@PathVariable Optional<String> oprdate){
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<DAPriceDTO> priceDTOS = ercotPriceHome.getForecastPriceDtos(date,hub.get());
		HourlyPriceEnvelope env = new  HourlyPriceEnvelope();
		env.setPriceType("DA");
		env.setLocation(hub.get().toString());
		env.setOprDate(date);
		env.setPrices(priceDTOS);
		return env;
	}
	@RequestMapping(value ={ "/price/5min/miso/all"}, method = RequestMethod.GET, produces = "application/json")
	public MisoFiveMinuteLMPEnvelope getMisoFiveMinuteLMP(){
		MisoFiveMinuteLMPEnvelope re = new MisoFiveMinuteLMPEnvelope();
		try{
			List<MISOFiveMinuteLMP> lmps =  getMisoPriceHome().getAllFiveMinuteLMPS();
			re.setLmps(lmps);

		}catch(Exception e){
			e.printStackTrace();
		}
		return re;
	}
	@RequestMapping(value ={ "/price/dart/pjm/current"}, method = RequestMethod.GET, produces = "application/json")
	public PriceDTOEnvelope getCurrentPJMDart(){
		List<PriceDTO> latestDARTPriceForImportantHubs = pjmPriceHome.getLatestDARTPriceForImportantHubs();
		PriceDTOEnvelope re = new PriceDTOEnvelope();
		re.setPayload(latestDARTPriceForImportantHubs);
		return re;
	}
	@RequestMapping(value ={ "/price/dart/miso/current"}, method = RequestMethod.GET, produces = "application/json")
	public PriceDTOEnvelope getCurrentMisoDart(){
		List<PriceDTO> latestDARTPriceForImportantHubs = misoPriceHome.getLatestDARTPriceForImportantHubs();
		PriceDTOEnvelope re = new PriceDTOEnvelope();
		re.setPayload(latestDARTPriceForImportantHubs);
		return re;
	}
	@RequestMapping(value ={ "/price/dart/nyiso/current"}, method = RequestMethod.GET, produces = "application/json")
	public PriceDTOEnvelope getCurrentNyisoDart(){
		List<PriceDTO> latestDARTPriceForImportantHubs = nyisoPriceHome.getLatestDARTPriceForImportantHubs();
		PriceDTOEnvelope re = new PriceDTOEnvelope();
		re.setPayload(latestDARTPriceForImportantHubs);
		return re;
	}
	@RequestMapping(value ={ "/price/dart/isone/current"}, method = RequestMethod.GET, produces = "application/json")
	public PriceDTOEnvelope getCurrentISONEDart(){
		List<PriceDTO> latestDARTPriceForImportantHubs = nepoolPriceHome.getLatestDARTPriceForImportantHubs();
		PriceDTOEnvelope re = new PriceDTOEnvelope();
		re.setPayload(latestDARTPriceForImportantHubs);
		return re;
	}
	@RequestMapping(value ={ "/price/dart/ercot/current"}, method = RequestMethod.GET, produces = "application/json")
	public PriceDTOEnvelope getCurrentErcotDart(){
		List<PriceDTO> latestDARTPriceForImportantHubs = ercotPriceHome.getLatestDARTPriceForImportantHubs();
		PriceDTOEnvelope re = new PriceDTOEnvelope();
		re.setPayload(latestDARTPriceForImportantHubs);
		return re;
	}
	@RequestMapping(value ={ "/price/dart/pjm-ny/current"}, method = RequestMethod.GET, produces = "application/json")
	public PriceDTOEnvelope getCurrentPJMNYISODart(){
		List<PriceDTO> latestDARTPriceForImportantHubs = pjmPriceHome.getNYISOSpread();
		PriceDTOEnvelope re = new PriceDTOEnvelope();
		re.setPayload(latestDARTPriceForImportantHubs);
		return re;
	}
	@RequestMapping(value ={ "/price/dart/pjm-miso/current"}, method = RequestMethod.GET, produces = "application/json")
	public PriceDTOEnvelope getCurrentPJMMISODart(){
		List<PriceDTO> latestDARTPriceForImportantHubs = pjmPriceHome.getMISOSpread();
		PriceDTOEnvelope re = new PriceDTOEnvelope();
		re.setPayload(latestDARTPriceForImportantHubs);
		return re;
	}
	@RequestMapping(value ={ "/price/dart/ieso/current"}, method = RequestMethod.GET, produces = "application/json")
	public PriceDTOEnvelope getCurrentIESODart(){
		List<PriceDTO> latestDARTPriceForImportantHubs = iesoPriceHome.getLatestDARTPriceForImportantHubs();
		PriceDTOEnvelope re = new PriceDTOEnvelope();
		re.setPayload(latestDARTPriceForImportantHubs);
		return re;
	}
	@RequestMapping(value ={ "/price/ham/nyiso/{minutes}"}, method = RequestMethod.GET, produces = "application/json")
	public PriceDTOEnvelope getCurrentIESODart(@PathVariable Optional<Integer> minutes){

		List<PriceDTO> latestDARTPriceForImportantHubs = nyisoPriceHome.getLatestHamPrices(minutes.get());
		PriceDTOEnvelope re = new PriceDTOEnvelope();
		re.setPayload(latestDARTPriceForImportantHubs);
		return re;
	}
	@RequestMapping(value ={ "/price/dart/spp/current"}, method = RequestMethod.GET, produces = "application/json")
	public PriceDTOEnvelope getCurrentSPPDart(){
		List<PriceDTO> latestDARTPriceForImportantHubs = getSppPriceHome().getLatestRealTimePrices();
		PriceDTOEnvelope re = new PriceDTOEnvelope();
		re.setPayload(latestDARTPriceForImportantHubs);
		return re;
	}
	@RequestMapping(value ={ "/price/dart/aeso/current"}, method = RequestMethod.GET, produces = "application/json")
	public PriceDTOEnvelope getCurrentAESODart(){
		List<PriceDTO> latestDARTPriceForImportantHubs = aesoPriceHome.getRTandForecastForOprDate(LocalDate.now().toDate());
		PriceDTOEnvelope re = new PriceDTOEnvelope();
		re.setPayload(latestDARTPriceForImportantHubs);
		return re;
	}

	@RequestMapping(value ={ "/price/itsced/pjm"}, method = RequestMethod.GET, produces = "application/json")
	public PJMITScedDTOEnvelope getPJMItSced(){

		List<PJMITScedDTO> pjmItScedPrices = pjmPriceHome.getPJMItScedPrices();
		PJMITScedDTOEnvelope re = new PJMITScedDTOEnvelope();
		re.setPayload(pjmItScedPrices);
		return re;

	}
	@RequestMapping(value ={ "/price/cts/miso"}, method = RequestMethod.GET, produces = "application/json")
	public MisoCTSEnvelope getMisoCTS(){
		MisoCTSEnvelope re = new MisoCTSEnvelope();
		List<MisoCtsLmpForecast> misoCTS = misoPriceHome.getMisoLookAheads();

		re.setPayload(misoCTS);
		return re;

	}
	@RequestMapping(value ={ "/price/itsced/pjm/{hub}/{range}"}, method = RequestMethod.GET, produces = "application/json")
	public PJMITScedConvergenceModel getConvergenceModel(@PathVariable Optional<String> hub, @PathVariable Optional<String> range){
		PJMITScedConvergenceModel convergenceModel = pjmPriceHome.getConvergenceModel(hub.get(), range.get());
		return convergenceModel;
	}
	@RequestMapping(value = "/price/da/pjm/{hub}/{oprdate}/csv")
	public void getPJMDayAheadCSV(HttpServletResponse response,@PathVariable String hub,@PathVariable Optional<String> oprdate) {
		try {
			response.setContentType("text/plain; charset=utf-8");
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
			List<DAPriceDTO> priceDTOS = pjmPriceHome.getDayAheadPricesDTO(date, hub);

			for (DAPriceDTO daPriceDTO : priceDTOS) {
				response.getWriter().print(String.format("%s\n",daPriceDTO.getPrice()));
			}

		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	@RequestMapping(value ={ "/price/da/pjm/ancillary/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public HourlyPriceEnvelope getPjmAncillaryDayAheadPrice(@PathVariable Optional<String> hub,@PathVariable Optional<String> oprdate){
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<DAPriceDTO> priceDTOS = pjmPriceHome.getAncillaryDaPriceRtoDtos(date,"Primary Reserve");
		HourlyPriceEnvelope env = new  HourlyPriceEnvelope();
		env.setPriceType("DA");
		env.setLocation("PJM RTO");
		env.setOprDate(date);
		env.setPrices(priceDTOS);
		return env;
	}
	@RequestMapping(value ={ "/price/pjm/ancillary/grid/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public FiveMinuteLMPEnvelope getPjmAncillaryRtPrice(@PathVariable Optional<String> hub,@PathVariable Optional<String> oprdate){
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<FiveMinuteLMP> priceDTOS = pjmPriceHome.getAncillaryPricesForGrid(date,"RTORC - RTO Regulation Capability");
		FiveMinuteLMPEnvelope env = new  FiveMinuteLMPEnvelope();
		env.setLmps(priceDTOS);
		return env;
	}
	@RequestMapping(value ={ "/price/pjm/ancillary/hourly/grid/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public com.gbe.mimir.lmp.home.HourlyPriceEnvelope getPjmAncillaryHourlyPriceAvg(@PathVariable Optional<String> hub,@PathVariable Optional<String> oprdate){
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<RTPRice> priceDTOS = pjmPriceHome.getAncillaryHourlyPriceAvgForGrid(date,"RTORC - RTO Regulation Capability");
		com.gbe.mimir.lmp.home.HourlyPriceEnvelope env = new  com.gbe.mimir.lmp.home.HourlyPriceEnvelope();
		env.setPayload(priceDTOS);
		return env;
	}
	@RequestMapping(value = "/price/rt/pjm/{hub}/{oprdate}/csv")
	public void getPJMRealTimeCSV(HttpServletResponse response,@PathVariable String hub,@PathVariable Optional<String> oprdate) {
		try {
			response.setContentType("text/plain; charset=utf-8");
			Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
			List<RTPriceDTO> priceDTOS = pjmPriceHome.getRealTimePricesDTO(date, hub);
			for (RTPriceDTO dto : priceDTOS) {
				response.getWriter().print(String.format("%s\n",dto.getPrice()));
			}

		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	@RequestMapping(value = "/price/dart/nyiso/{oprdate}/csv")
	public void getNYISODartsCSV(HttpServletResponse response,@PathVariable Optional<String> oprdate) {
		try {
			response.setContentType("text/plain; charset=utf-8");
			Date date = new LocalDate().toDate();
			if (oprdate.isPresent()){
				date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
			}
			List<String> hours = nyisoPriceHome.getDailyDartsByHour(date);
			String header = Joiner.on(",").join(Lists.newArrayList("HB","A","B","C","D","E","F","G","H","I","J","K"));
			response.getWriter().print(String.format("%s \n",header));
			for (String hour : hours) {
				response.getWriter().print(String.format("%s\n",hour));
			}

		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	@RequestMapping(value = "/price/ice/mtm/dod/power/{tradedate}/csv")
	public void getDoDMarksReport(HttpServletResponse response,@PathVariable Optional<String> tradedate) {
		try {
			response.setContentType("text/plain; charset=utf-8");
			LocalDate tradeDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(tradedate.get());
			TradingStrip newStrip = new TradingStrip(tradeDate);
			List<String> headerList = Lists.newArrayList();
			headerList.add("Contract");
			headerList.addAll(newStrip.getStripDateStrings());
			String header = Joiner.on(",").join(headerList);
			response.getWriter().print(String.format("%s \n",header));
			List<ContractMarkStrip> contractsByStrip = icePowerPriceHome.getContractsByStrip(tradeDate, newStrip);
			for (ContractMarkStrip contractMarkStrip : contractsByStrip) {
				String row = Joiner.on(",").join(contractMarkStrip.getCSVValues(newStrip.getStripeDates()));
				response.getWriter().print(String.format("%s \n",row));
			}
		} catch (IOException e) {
			e.printStackTrace();
		}

	}
	@RequestMapping(value = "/price/ice/mtm/dod/gas/daily/{tradedate}/{contracts}/csv")
	public void getDoDGasMarksReport(HttpServletResponse response,@PathVariable Optional<String> tradedate, @PathVariable List<String> contracts) {
		try {
			response.setContentType("text/plain; charset=utf-8");
			LocalDate tradeDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(tradedate.get());
			TradingStrip newStrip = new TradingStrip(tradeDate);
			List<String> headerList = Lists.newArrayList();
			headerList.add("Contract");
			headerList.addAll(newStrip.getGasStripDateStrings());
			String header = Joiner.on(",").join(headerList);
			response.getWriter().print(String.format("%s \n",header));
			List<ContractMarkStrip> contractsByStrip = iceGasPriceHome.getContractsByStrip(tradeDate, newStrip, contracts);
			for (ContractMarkStrip contractMarkStrip : contractsByStrip) {
				String row = Joiner.on(",").join(contractMarkStrip.getCSVValues(newStrip.getGasStripeDates()));
				response.getWriter().print(String.format("%s \n",row));
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	@RequestMapping(value = "/price/ice/mtm/dod/gas/term/{tradedate}/{contracts}/csv")
	public void getDoDTermGasMarksReport(HttpServletResponse response,@PathVariable Optional<String> tradedate, @PathVariable List<String> contracts) {
		try {
			response.setContentType("text/plain; charset=utf-8");
			LocalDate tradeDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(tradedate.get());
			List<Date> henryStripDatesFromMarkDate = iceGasPriceHome.getHenryStripDatesFromMarkDate(tradeDate.toDate());
			TradingStrip newStrip = new TermGasTradingStrip(tradeDate, henryStripDatesFromMarkDate);

			List<String> headerList = Lists.newArrayList();
			headerList.add("Contract");
			headerList.addAll(newStrip.getTermGasStripDateString());
			String header = Joiner.on(",").join(headerList);
			response.getWriter().print(String.format("%s \n",header));
			List<ContractMarkStrip> contractsByStrip = iceGasPriceHome.getContractsByStrip(tradeDate, newStrip, contracts);
			for (ContractMarkStrip contractMarkStrip : contractsByStrip) {
				String row = Joiner.on(",").join(contractMarkStrip.getCSVValues(newStrip.getTermGasStripDates()));
				response.getWriter().print(String.format("%s \n",row));
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	@RequestMapping(value = "/price/gas/ice/{hub}/{oprdate}")
	public IceGasPrice getIceGasPrice(HttpServletResponse response,@PathVariable String hub,@PathVariable Optional<String> oprdate) {
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		IceGasPrice iceGasPricesForDate = getIceGasPriceHome().getIceGasPricesForDate(date, hub);
		return iceGasPricesForDate;
	}

	@RequestMapping(value = "/price/gas/platts/{flowStart}/{flowEnd}/{code}")
	public void getPlattsGasPrices(HttpServletResponse response,@PathVariable String code,@PathVariable Optional<String> flowStart,@PathVariable Optional<String> flowEnd) {
		Date start = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(flowStart.get()).toDate();
		Date end = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(flowEnd.get()).toDate();
		List<DatePriceDTOPayload> plattsList = getIceGasPriceHome().getPlattsPhysicalGasPrices(start,end,code);
		for (DatePriceDTOPayload p : plattsList) {
			try {
				response.getWriter().print(String.format("%s \n",p.getCSVRowValue()));
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}

	@RequestMapping(value ={ "/price/user/hourly/a/{uid}/{oprdate}/{trader}"}, method = RequestMethod.GET, produces = "application/json")
	public HourlyAssumptionEnvelope getHourlyAssumptions(@PathVariable String uid,@PathVariable Optional<String> oprdate, @PathVariable String trader){
		HourlyAssumptionEnvelope re = new HourlyAssumptionEnvelope();
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<HourlyAssumption> assumptions = hourlyAssumptionHome.getAssumptions(date, uid.toString(), trader);

		re.setPayload(assumptions);
		return re;
	}
	@RequestMapping(value ={ "/price/user/hourly/a/update"}, method = RequestMethod.POST, produces = "application/json")
	public void updateHourlyAssumption(@RequestBody UpdateAssumptionEnvelope envelope){
		hourlyAssumptionHome.updateAssumption(envelope);
	}
	@RequestMapping(value ={ "/price/user/hourly/a/delete"}, method = RequestMethod.POST, produces = "application/json")
	public void deleteHourlyAssumption(@RequestBody UpdateAssumptionEnvelope envelope){
		hourlyAssumptionHome.deleteAssumption(envelope);
	}

	@RequestMapping(value ={ "/price/user/pjm/m/{uid}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public UserEnteredRTPriceEnvelope getPJMUserEnteredPrice(@PathVariable Long uid,@PathVariable Optional<String> oprdate){
		UserEnteredRTPriceEnvelope re = new UserEnteredRTPriceEnvelope();
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<UserEnteredRTPrice> missingPrices = pjmUserEnteredPriceHome.getMissingPrices(uid, date);
		re.setPayload(missingPrices);
		return re;
	}
	@RequestMapping(value ={ "/price/user/pjm/a/{uid}/{oprdate}/{trader}"}, method = RequestMethod.GET, produces = "application/json")
	public UserEnteredRTPriceEnvelope getPJMUserEnteredPriceAssumption(@PathVariable Long uid,@PathVariable Optional<String> oprdate, @PathVariable Optional<String> trader){
		UserEnteredRTPriceEnvelope re = new UserEnteredRTPriceEnvelope();
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<UserEnteredRTPrice> missingPrices = pjmUserEnteredPriceHome.getAssumptions(uid, date, trader.get());
		re.setPayload(missingPrices);
		return re;
	}
	@RequestMapping(value ={ "/price/user/miso/a/{uid}/{oprdate}/{trader}"}, method = RequestMethod.GET, produces = "application/json")
	public UserEnteredRTPriceEnvelope getMisoUserEnteredPriceAssumption(@PathVariable String uid,@PathVariable Optional<String> oprdate, @PathVariable Optional<String> trader){
		UserEnteredRTPriceEnvelope re = new UserEnteredRTPriceEnvelope();
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<UserEnteredRTPrice> missingPrices = misoUserEnteredPriceHome.getAssumptions(uid, date, trader.get());
		re.setPayload(missingPrices);
		return re;
	}
	@RequestMapping(value ={ "/price/user/nyiso/a/{uid}/{oprdate}/{trader}"}, method = RequestMethod.GET, produces = "application/json")
	public UserEnteredRTPriceEnvelope getNyisoUserEnteredPriceAssumption(@PathVariable Integer uid,@PathVariable Optional<String> oprdate, @PathVariable Optional<String> trader){
		UserEnteredRTPriceEnvelope re = new UserEnteredRTPriceEnvelope();
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<UserEnteredRTPrice> missingPrices = nyisoUserEnteredPriceHome.getAssumptions(uid, date, trader.get());
		re.setPayload(missingPrices);
		return re;
	}
	@RequestMapping(value ={ "/price/user/isone/a/{uid}/{oprdate}/{trader}"}, method = RequestMethod.GET, produces = "application/json")
	public UserEnteredRTPriceEnvelope getIsoneUserEnteredPriceAssumption(@PathVariable Integer uid,@PathVariable Optional<String> oprdate, @PathVariable Optional<String> trader){
		UserEnteredRTPriceEnvelope re = new UserEnteredRTPriceEnvelope();
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<UserEnteredRTPrice> missingPrices = nepoolUserEnteredPriceHome.getAssumptions(uid, date, trader.get());
		re.setPayload(missingPrices);
		return re;
	}
	@RequestMapping(value ={ "/price/user/ieso/a/{uid}/{oprdate}/{trader}"}, method = RequestMethod.GET, produces = "application/json")
	public UserEnteredRTPriceEnvelope getIesoUserEnteredPriceAssumption(@PathVariable String uid,@PathVariable Optional<String> oprdate, @PathVariable Optional<String> trader){
		UserEnteredRTPriceEnvelope re = new UserEnteredRTPriceEnvelope();
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<UserEnteredRTPrice> missingPrices = iesoUserEnteredPriceHome.getAssumptions(uid, date, trader.get());
		re.setPayload(missingPrices);
		return re;
	}
	@RequestMapping(value ={ "/price/user/aeso/a/{uid}/{oprdate}/{trader}"}, method = RequestMethod.GET, produces = "application/json")
	public UserEnteredRTPriceEnvelope getAesoUserEnteredPriceAssumption(@PathVariable String uid,@PathVariable Optional<String> oprdate, @PathVariable Optional<String> trader){
		UserEnteredRTPriceEnvelope re = new UserEnteredRTPriceEnvelope();
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<UserEnteredRTPrice> missingPrices = aesoUserEnteredPriceHome.getAssumptions(uid, date, trader.get());
		re.setPayload(missingPrices);
		return re;
	}
	@RequestMapping(value ={ "/price/user/ercot/a/{uid}/{oprdate}/{trader}"}, method = RequestMethod.GET, produces = "application/json")
	public UserEnteredRTPriceEnvelope getErcotUserEnteredPriceAssumption(@PathVariable String uid,@PathVariable Optional<String> oprdate, @PathVariable Optional<String> trader){
		UserEnteredRTPriceEnvelope re = new UserEnteredRTPriceEnvelope();
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<UserEnteredRTPrice> missingPrices = ercotUserEnteredPriceHome.getAssumptions(uid, date, trader.get());
		re.setPayload(missingPrices);
		return re;
	}
	@RequestMapping(value ={ "/price/user/pjm/create"}, method = RequestMethod.POST, produces = "application/json")
	public void createUserEnteredPrice(@RequestBody UserEnteredRTPrice price){
		pjmUserEnteredPriceHome.insertUserEnteredPrice(price, "A", price.getTrader());
	}
	@RequestMapping(value ={ "/price/user/pjm/delete"}, method = RequestMethod.POST, produces = "application/json")
	public void deleteUserEnteredPrice(@RequestBody UserEnteredRTPrice price){
		pjmUserEnteredPriceHome.deletePrice(price);
	}
	//
	@RequestMapping(value ={ "/price/user/pjm/ancillary/create"}, method = RequestMethod.POST, produces = "application/json")
	public void createUserEnteredAncillaryPrice(@RequestBody UserEnteredRTPrice price){
		pjmUserEnteredAncillaryPriceHome.insertUserEnteredPrice(price, "A", price.getTrader());
	}
	@RequestMapping(value ={ "/price/user/pjm/ancillary/delete"}, method = RequestMethod.POST, produces = "application/json")
	public void deleteUserEnteredAncillaryPrice(@RequestBody UserEnteredRTPrice price){
		pjmUserEnteredAncillaryPriceHome.deleteAncillaryPrice(price);
	}
	@RequestMapping(value ={ "/price/user/pjm/ancillary/m/{uid}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public UserEnteredRTPriceEnvelope getPJMUserEnteredAncillaryPrice(@PathVariable String uid,@PathVariable Optional<String> oprdate){
		UserEnteredRTPriceEnvelope re = new UserEnteredRTPriceEnvelope();
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<UserEnteredRTPrice> missingPrices = pjmUserEnteredAncillaryPriceHome.getMissingPrices(uid, date);
		re.setPayload(missingPrices);
		return re;
	}
	@RequestMapping(value ={ "/price/user/pjm/a/ancillary/{oprdate}/{trader}"}, method = RequestMethod.GET, produces = "application/json")
	public UserEnteredRTPriceEnvelope getPJMUserEnteredAncillaryPriceAssumption(@PathVariable Optional<String> oprdate, @PathVariable Optional<String> trader){
		UserEnteredRTPriceEnvelope re = new UserEnteredRTPriceEnvelope();
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<UserEnteredRTPrice> missingPrices = pjmUserEnteredAncillaryPriceHome.getAssumptions("PJM.Ancillary", date, trader.get());
		re.setPayload(missingPrices);
		return re;
	}
	//
	@RequestMapping(value ={ "/price/user/miso/create"}, method = RequestMethod.POST, produces = "application/json")
	public void createUserEnteredPriceMiso(@RequestBody UserEnteredRTPrice price){
		misoUserEnteredPriceHome.insertUserEnteredPrice(price, "A",price.getTrader());
	}
	@RequestMapping(value ={ "/price/user/miso/delete"}, method = RequestMethod.POST, produces = "application/json")
	public void deleteeUserEnteredPriceMiso(@RequestBody UserEnteredRTPrice price){
		misoUserEnteredPriceHome.deletePrice(price);
	}
	@RequestMapping(value ={ "/price/user/nyiso/create"}, method = RequestMethod.POST, produces = "application/json")
	public void createUserEnteredPriceNyiso(@RequestBody UserEnteredRTPrice price){
		nyisoUserEnteredPriceHome.insertUserEnteredPrice(price, "A",price.getTrader());
	}
	@RequestMapping(value ={ "/price/user/nyiso/delete"}, method = RequestMethod.POST, produces = "application/json")
	public void deleteUserEnteredPriceNyiso(@RequestBody UserEnteredRTPrice price){
		nyisoUserEnteredPriceHome.deletePrice(price);
	}
	@RequestMapping(value ={ "/price/user/ieso/create"}, method = RequestMethod.POST, produces = "application/json")
	public void createUserEnteredPriceIeso(@RequestBody UserEnteredRTPrice price){
		iesoUserEnteredPriceHome.insertUserEnteredPrice(price, "A",price.getTrader());
	}
	@RequestMapping(value ={ "/price/user/ieso/delete"}, method = RequestMethod.POST, produces = "application/json")
	public void deleteUserEnteredPriceIeso(@RequestBody UserEnteredRTPrice price){
		iesoUserEnteredPriceHome.deletePrice(price);
	}
	@RequestMapping(value ={ "/price/user/isone/create"}, method = RequestMethod.POST, produces = "application/json")
	public void createUserEnteredPriceNepool(@RequestBody UserEnteredRTPrice price){
		nepoolUserEnteredPriceHome.insertUserEnteredPrice(price, "A",price.getTrader());
	}
	@RequestMapping(value ={ "/price/user/isone/delete"}, method = RequestMethod.POST, produces = "application/json")
	public void deleteUserEnteredPriceNepool(@RequestBody UserEnteredRTPrice price){
		nepoolUserEnteredPriceHome.insertUserEnteredPrice(price, "A",price.getTrader());
	}
	@RequestMapping(value ={ "/price/user/aeso/create"}, method = RequestMethod.POST, produces = "application/json")
	public void createUserEnteredPriceAeso(@RequestBody UserEnteredRTPrice price){
		aesoUserEnteredPriceHome.insertUserEnteredPrice(price, "A",price.getTrader());
	}
	@RequestMapping(value ={ "/price/user/aeso/delete"}, method = RequestMethod.POST, produces = "application/json")
	public void deleteUserEnteredPriceAeso(@RequestBody UserEnteredRTPrice price){
		aesoUserEnteredPriceHome.deletePrice(price);
	}
	@RequestMapping(value ={ "/price/user/ercot/create"}, method = RequestMethod.POST, produces = "application/json")
	public void createUserEnteredPriceErcot(@RequestBody UserEnteredRTPrice price){
		ercotUserEnteredPriceHome.insertUserEnteredPrice(price, "A",price.getTrader());
	}
	@RequestMapping(value ={ "/price/user/ercot/delete"}, method = RequestMethod.POST, produces = "application/json")
	public void deleteUserEnteredPriceErcot(@RequestBody UserEnteredRTPrice price){
		ercotUserEnteredPriceHome.deletePrice(price);
	}
	//This is the cross tab to bring back prices in a big meaty DTO
	@RequestMapping(value ={ "/price/daily/{id}/{oprstart}/{oprend}"}, method = RequestMethod.GET, produces = "application/json")
	public MonthlyDartDTO getDailySettles(){
		Date oprStart = new Date();
		Date oprEnd = new Date();
		String id = "51288";
		MonthlyDartDTO returnDTO =  pjmPriceHome.getDailySettlesDTOFor(id, oprStart, oprEnd);
		return returnDTO;
	}


	public MisoPriceHome getMisoPriceHome() {
		return misoPriceHome;
	}
	public void setMisoPriceHome(MisoPriceHome misoPriceHome) {
		this.misoPriceHome = misoPriceHome;
	}
	public PJMPriceHome getPjmPriceHome() {
		return pjmPriceHome;
	}
	public void setPjmPriceHome(PJMPriceHome pjmPriceHome) {
		this.pjmPriceHome = pjmPriceHome;
	}
	public NepoolPriceHome getNepoolPriceHome() {
		return nepoolPriceHome;
	}
	public void setNepoolPriceHome(NepoolPriceHome nepoolPriceHome) {
		this.nepoolPriceHome = nepoolPriceHome;
	}
	public NYISOPriceHome getNyisoPriceHome() {
		return nyisoPriceHome;
	}
	public void setNyisoPriceHome(NYISOPriceHome nyisoPriceHome) {
		this.nyisoPriceHome = nyisoPriceHome;
	}
	public IESOPriceHome getIesoPriceHome() {
		return iesoPriceHome;
	}
	public void setIesoPriceHome(IESOPriceHome iesoPriceHome) {
		this.iesoPriceHome = iesoPriceHome;
	}
	public IceGasPriceHome getIceGasPriceHome() {
		return iceGasPriceHome;
	}
	public void setIceGasPriceHome(IceGasPriceHome iceGasPriceHome) {
		this.iceGasPriceHome = iceGasPriceHome;
	}
	public UserEnteredPriceHome getPjmUserEnteredPriceHome() {
		return pjmUserEnteredPriceHome;
	}
	public void setPjmUserEnteredPriceHome(UserEnteredPriceHome pjmUserEnteredPriceHome) {
		this.pjmUserEnteredPriceHome = pjmUserEnteredPriceHome;
	}
	public UserEnteredPriceHome getIesoUserEnteredPriceHome() {
		return iesoUserEnteredPriceHome;
	}
	public void setIesoUserEnteredPriceHome(UserEnteredPriceHome iesoUserEnteredPriceHome) {
		this.iesoUserEnteredPriceHome = iesoUserEnteredPriceHome;
	}
	public UserEnteredPriceHome getNepoolUserEnteredPriceHome() {
		return nepoolUserEnteredPriceHome;
	}
	public void setNepoolUserEnteredPriceHome(UserEnteredPriceHome nepoolUserEnteredPriceHome) {
		this.nepoolUserEnteredPriceHome = nepoolUserEnteredPriceHome;
	}
	public UserEnteredPriceHome getMisoUserEnteredPriceHome() {
		return misoUserEnteredPriceHome;
	}
	public void setMisoUserEnteredPriceHome(UserEnteredPriceHome misoUserEnteredPriceHome) {
		this.misoUserEnteredPriceHome = misoUserEnteredPriceHome;
	}
	public UserEnteredPriceHome getNyisoUserEnteredPriceHome() {
		return nyisoUserEnteredPriceHome;
	}
	public void setNyisoUserEnteredPriceHome(UserEnteredPriceHome nyisoUserEnteredPriceHome) {
		this.nyisoUserEnteredPriceHome = nyisoUserEnteredPriceHome;
	}
	public IcePowerPriceHome getIcePowerPriceHome() {
		return icePowerPriceHome;
	}
	public void setIcePowerPriceHome(IcePowerPriceHome icePowerPriceHome) {
		this.icePowerPriceHome = icePowerPriceHome;
	}
	public SPPPriceHome getSppPriceHome() {
		return sppPriceHome;
	}
	public void setSppPriceHome(SPPPriceHome sppPriceHome) {
		this.sppPriceHome = sppPriceHome;
	}
	public HourlyAssumptionHome getHourlyAssumptionHome() {
		return hourlyAssumptionHome;
	}
	public void setHourlyAssumptionHome(HourlyAssumptionHome hourlyAssumptionHome) {
		this.hourlyAssumptionHome = hourlyAssumptionHome;
	}
	public AesoPriceHome getAesoPriceHome() {
		return aesoPriceHome;
	}
	public void setAesoPriceHome(AesoPriceHome aesoPriceHome) {
		this.aesoPriceHome = aesoPriceHome;
	}
	public UserEnteredPriceHome getAesoUserEnteredPriceHome() {
		return aesoUserEnteredPriceHome;
	}
	public void setAesoUserEnteredPriceHome(UserEnteredPriceHome aesoUserEnteredPriceHome) {
		this.aesoUserEnteredPriceHome = aesoUserEnteredPriceHome;
	}
	public void setErcotUserEnteredPriceHome(UserEnteredPriceHome ercotUserEnteredPriceHome) {
		this.ercotUserEnteredPriceHome = ercotUserEnteredPriceHome;
	}
	public void setErcotPriceHome(ErcotPriceHome ercotPriceHome) {
		this.ercotPriceHome = ercotPriceHome;
	}
	public void setPjmUserEnteredAncillaryPriceHome(UserEnteredPriceHome pjmUserEnteredAncillaryPriceHome) {
		this.pjmUserEnteredAncillaryPriceHome = pjmUserEnteredAncillaryPriceHome;
	}
}
