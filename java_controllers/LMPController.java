package com.gbe.mimir.controller;

import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.servlet.http.HttpServletResponse;

import com.gbe.mimir.price.home.*;
import org.joda.time.format.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.gbe.mimir.ercot.home.ErcotFiveMinuteLmp;
import com.gbe.mimir.ercot.home.ErcotPriceHome;
import com.gbe.mimir.lmp.home.BubblyHubModel;
import com.gbe.mimir.lmp.home.FiveMinuteLMP;
import com.gbe.mimir.lmp.home.FiveMinuteLMPEnvelope;
import com.gbe.mimir.lmp.home.HourlyPriceEnvelope;
import com.gbe.mimir.lmp.home.RTPRice;
import com.gbe.mimir.lmp.home.RTPriceHome;

@RestController
public class LMPController {
	private MisoPriceHome misoPriceHome;
	private PJMPriceHome priceHome;
	private Map<String, Integer> mapOfPnodesForFives = new HashMap<>();
	private RTPriceHome pjmRTPriceHome;
	private RTPriceHome misoRTPriceHome;
	private RTPriceHome nyisoRTPriceHome;
	private RTPriceHome iesoRTPriceHome;
	private RTPriceHome nepoolPriceHome;
	private AesoPriceHome aesoPriceHome;
	private ErcotPriceHome ercotPriceHome;

	private ExanteHome exanteHome;
	public LMPController() {
		mapOfPnodesForFives.put("wh", 51288);
		mapOfPnodesForFives.put("ad", 34497127);
		mapOfPnodesForFives.put("pjm", 1);
		mapOfPnodesForFives.put("ni", 33092315);
		mapOfPnodesForFives.put("pep", 51298);
		mapOfPnodesForFives.put("atsi", 116013753);
	}


	@RequestMapping(value ={ "/lmp/miso/exante/{hub}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public BubblyHubModel getBubblyExante(@PathVariable Optional<String> hub,@PathVariable Optional<String> oprdate){
		BubblyHubModel re = null;
		try{

			re= getMisoPriceHome().getBubblyHubModel(hub.get());

		}catch(Exception e){
			e.printStackTrace();
		}
		return re;
	}
	@RequestMapping(value ={ "/lmp/5min/pjm/{hub}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public FiveMinuteLMPEnvelope getPJMFiveMinuteLMP(@PathVariable Optional<Long> hub,@PathVariable Optional<String> oprdate){
		FiveMinuteLMPEnvelope env = new FiveMinuteLMPEnvelope();
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<FiveMinuteLMP> fiveMinutePrices = pjmRTPriceHome.getFiveMinutePrices(hub.get(), date);
		env.setLmps(fiveMinutePrices);
		return env;
	}
	@RequestMapping(value ={ "/lmp/5min/miso/{hub}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public FiveMinuteLMPEnvelope getMISOFiveMinuteLMP(@PathVariable Optional<String> hub,@PathVariable Optional<String> oprdate){
		FiveMinuteLMPEnvelope env = new FiveMinuteLMPEnvelope();
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<FiveMinuteLMP> fiveMinutePrices = getMisoRTPriceHome().getFiveMinutePrices(hub.get(), date);
		env.setLmps(fiveMinutePrices);
		return env;
	}

	@RequestMapping(value ={ "/lmp/5min/miso/exante/{hub}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public FiveMinuteLMPEnvelope getMISOFiveMinuteLMPExante(@PathVariable Optional<String> hub,@PathVariable Optional<String> oprdate){
		FiveMinuteLMPEnvelope env = new FiveMinuteLMPEnvelope();
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<FiveMinuteLMP> fiveMinutePrices = getExanteHome().getFiveMinutePrices(hub.get(), date);
		env.setLmps(fiveMinutePrices);
		return env;
	}
	@RequestMapping(value ={ "/lmp/5min/nyiso/{ptid}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public FiveMinuteLMPEnvelope getNYISOFiveMinuteLMP(@PathVariable Optional<Integer> ptid,@PathVariable Optional<String> oprdate){
		FiveMinuteLMPEnvelope env = new FiveMinuteLMPEnvelope();
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<FiveMinuteLMP> fiveMinutePrices = getNyisoRTPriceHome().getFiveMinutePrices(ptid.get(), date);
		env.setLmps(fiveMinutePrices);
		return env;
	}
	@RequestMapping(value ={ "/lmp/5min/ieso/{hub}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public FiveMinuteLMPEnvelope getIESOFiveMinuteLMP(@PathVariable Optional<String> hub,@PathVariable Optional<String> oprdate){
		FiveMinuteLMPEnvelope env = new FiveMinuteLMPEnvelope();
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<FiveMinuteLMP> fiveMinutePrices = getIesoRTPriceHome().getFiveMinutePrices(hub.get(), date);
		env.setLmps(fiveMinutePrices);
		return env;
	}
	@RequestMapping(value ={ "/lmp/5min/aeso/{hub}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public FiveMinuteLMPEnvelope getAESOFiveMinuteLMP(@PathVariable Optional<String> hub,@PathVariable Optional<String> oprdate){
		FiveMinuteLMPEnvelope env = new FiveMinuteLMPEnvelope();
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<FiveMinuteLMP> fiveMinutePrices = aesoPriceHome.getFiveMinutePrices(date);
		env.setLmps(fiveMinutePrices);
		return env;
	}
	@RequestMapping(value ={ "/lmp/5min/ercot/{hub}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public FiveMinuteLMPEnvelope getErcotFiveMinuteLMP(@PathVariable Optional<String> hub,@PathVariable Optional<String> oprdate){
		FiveMinuteLMPEnvelope env = new FiveMinuteLMPEnvelope();
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<FiveMinuteLMP> fiveMinutePrices = ercotPriceHome.getFiveMinutePrices(date, hub.get());
		env.setLmps(fiveMinutePrices);
		return env;
	}
	@RequestMapping(value ={ "/lmp/5min/ercot/latest/indicative/{hub}"}, method = RequestMethod.GET, produces = "application/json")
	public List<ErcotFiveMinuteLmp> getErcotLatestFiveMinuteIndicativeLmps(@PathVariable Optional<String> hub){
		FiveMinuteLMPEnvelope env = new FiveMinuteLMPEnvelope();
		List<ErcotFiveMinuteLmp> fiveMinutePrices = ercotPriceHome.getLatestFiveMinuteIndicativePrices(hub.get());
		return fiveMinutePrices;
	}
	@RequestMapping(value ={ "/lmp/5min/isone/{locationid}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public FiveMinuteLMPEnvelope getISONEFiveMinuteLMP(@PathVariable Optional<Integer> locationid,@PathVariable Optional<String> oprdate){
		FiveMinuteLMPEnvelope env = new FiveMinuteLMPEnvelope();
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<FiveMinuteLMP> fiveMinutePrices = getNepoolPriceHome().getFiveMinutePrices(locationid.get(), date);
		env.setLmps(fiveMinutePrices);
		return env;
	}
	@RequestMapping(value ={ "/lmp/rt/pjm/{hub}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public HourlyPriceEnvelope getPJMHourlyLMP(@PathVariable Optional<Long> hub,@PathVariable Optional<String> oprdate){
		HourlyPriceEnvelope env = new HourlyPriceEnvelope();
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<RTPRice> hourlyPriceAverages = pjmRTPriceHome.getHourlyPriceAverages(hub.get(), date);
		env.setPayload(hourlyPriceAverages);

		return env;
	}
	@RequestMapping(value ={ "/lmp/rt/miso/{hub}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public HourlyPriceEnvelope getMISOHourlyLMP(@PathVariable Optional<String> hub,@PathVariable Optional<String> oprdate){
		HourlyPriceEnvelope env = new HourlyPriceEnvelope();
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<RTPRice> hourlyPriceAverages = misoRTPriceHome.getHourlyPriceAverages(hub.get(), date);
		env.setPayload(hourlyPriceAverages);
		return env;
	}
	@RequestMapping(value ={ "/lmp/rt/nyiso/{ptid}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public HourlyPriceEnvelope getNYISOHourlyLMP(@PathVariable Optional<Integer> ptid,@PathVariable Optional<String> oprdate){
		HourlyPriceEnvelope env = new HourlyPriceEnvelope();
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<RTPRice> hourlyPriceAverages = nyisoRTPriceHome.getHourlyPriceAverages(ptid.get(), date);
		env.setPayload(hourlyPriceAverages);
		return env;
	}
	@RequestMapping(value ={ "/lmp/rt/ieso/{hub}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public HourlyPriceEnvelope getIESOHourlyLMP(@PathVariable Optional<String> hub,@PathVariable Optional<String> oprdate){
		HourlyPriceEnvelope env = new HourlyPriceEnvelope();
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<RTPRice> hourlyPriceAverages = iesoRTPriceHome.getHourlyPriceAverages(hub.get(), date);
		env.setPayload(hourlyPriceAverages);
		return env;
	}
	@RequestMapping(value ={ "/price/predispatch/ieso/{hub}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public HourlyPriceEnvelope getIesoPredispatchPrice(@PathVariable Optional<String> hub, @PathVariable Optional<String> oprdate){
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<RTPRice> priceDTOS = iesoRTPriceHome.getPredispatchPriceDTOS(date, hub.get());
		HourlyPriceEnvelope env = new HourlyPriceEnvelope();
		env.setPayload(priceDTOS);
		return env;
	}
	@RequestMapping(value ={ "/lmp/rt/aeso/{hub}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public HourlyPriceEnvelope getAesoHourlyLMP(@PathVariable Optional<String> hub,@PathVariable Optional<String> oprdate){
		HourlyPriceEnvelope env = new HourlyPriceEnvelope();
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<RTPRice> hourlyPrices = aesoPriceHome.getHourlyPriceDtos(date);
		env.setPayload(hourlyPrices);
		return env;
	}
	//HB_HOUSTON
	@RequestMapping(value ={ "/lmp/rt/ercot/{hub}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public HourlyPriceEnvelope getErcotHourlyLMP(@PathVariable Optional<String> hub,@PathVariable Optional<String> oprdate){
		HourlyPriceEnvelope env = new HourlyPriceEnvelope();
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<RTPRice> hourlyPrices = ercotPriceHome.getHourlyPriceDtos(date, hub.get());
		env.setPayload(hourlyPrices);
		return env;
	}
	@RequestMapping(value ={ "/lmp/rt/isone/{locationid}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public HourlyPriceEnvelope getISONEHourlyLMP(@PathVariable Optional<Integer> locationid,@PathVariable Optional<String> oprdate){
		HourlyPriceEnvelope env = new HourlyPriceEnvelope();
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<RTPRice> hourlyPriceAverages = nepoolPriceHome.getHourlyPriceAverages(locationid.get(), date);
		env.setPayload(hourlyPriceAverages);
		return env;
	}
	@RequestMapping(value ={ "/ilmp/rt/miso/{hub}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public HourlyPriceEnvelope getMISOHourlyILMP(@PathVariable Optional<String> hub,@PathVariable Optional<String> oprdate){
		HourlyPriceEnvelope env = new HourlyPriceEnvelope();
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<RTPRice> hourlyPriceAverages = misoRTPriceHome.getHourlyIntegratedLMPs(hub.get(), date);
		env.setPayload(hourlyPriceAverages);
		return env;
	}
	@RequestMapping(value ={ "/ilmp/rt/nyiso/{ptid}/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public HourlyPriceEnvelope getNYISOHourlyILMP(@PathVariable Optional<Integer> ptid,@PathVariable Optional<String> oprdate){
		HourlyPriceEnvelope env = new HourlyPriceEnvelope();
		Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<RTPRice> hourlyPriceAverages = nyisoRTPriceHome.getHourlyIntegratedLMPs(ptid.get(), date);
		env.setPayload(hourlyPriceAverages);
		return env;
	}
	@RequestMapping(value = "/lmp/5min/pjm/{node}/{oprdate}/csv")
	public void getPJM5MinLMPForRegionDate(HttpServletResponse response,@PathVariable String node,@PathVariable String oprdate) {
		//List<String> intervals = Lists.newArrayList("HE","0","5","10","15","20","25","30","35","40","45","50","55");
		if (mapOfPnodesForFives.containsKey(node)){
			Integer pnodeId = mapOfPnodesForFives.get(node);
			try {
				response.setContentType("text/plain; charset=utf-8");
				Date date = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate).toDate();
				List<FiveMinuteHourlyLMPDTO> dtos = priceHome.getFiveMinuteLMPDtos(pnodeId, date);
				for (FiveMinuteHourlyLMPDTO fiveMinuteHourlyLMPDTO : dtos) {
					response.getWriter().print(String.format("%s\n",fiveMinuteHourlyLMPDTO.toCsv()));
				}

			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}




	public MisoPriceHome getMisoPriceHome() {
		return misoPriceHome;
	}



	public void setMisoPriceHome(MisoPriceHome misoPriceHome) {
		this.misoPriceHome = misoPriceHome;
	}
	public PJMPriceHome getPriceHome() {
		return priceHome;
	}
	public void setPriceHome(PJMPriceHome priceHome) {
		this.priceHome = priceHome;
	}


	public RTPriceHome getPjmRTPriceHome() {
		return pjmRTPriceHome;
	}


	public void setPjmRTPriceHome(RTPriceHome pjmRTPriceHome) {
		this.pjmRTPriceHome = pjmRTPriceHome;
	}


	public RTPriceHome getMisoRTPriceHome() {
		return misoRTPriceHome;
	}


	public void setMisoRTPriceHome(RTPriceHome misoRTPriceHome) {
		this.misoRTPriceHome = misoRTPriceHome;
	}


	public RTPriceHome getNyisoRTPriceHome() {
		return nyisoRTPriceHome;
	}


	public void setNyisoRTPriceHome(RTPriceHome nyisoRTPriceHome) {
		this.nyisoRTPriceHome = nyisoRTPriceHome;
	}


	public RTPriceHome getIesoRTPriceHome() {
		return iesoRTPriceHome;
	}


	public void setIesoRTPriceHome(RTPriceHome iesoRTPriceHome) {
		this.iesoRTPriceHome = iesoRTPriceHome;
	}


	public RTPriceHome getNepoolPriceHome() {
		return nepoolPriceHome;
	}


	public void setNepoolPriceHome(RTPriceHome nepoolPriceHome) {
		this.nepoolPriceHome = nepoolPriceHome;
	}


	public ExanteHome getExanteHome() {
		return exanteHome;
	}


	public void setExanteHome(ExanteHome exanteHome) {
		this.exanteHome = exanteHome;
	}
	public void setAesoPriceHome(AesoPriceHome aesoPriceHome) {
		this.aesoPriceHome = aesoPriceHome;
	}
	public void setErcotPriceHome(ErcotPriceHome ercotPriceHome) {
		this.ercotPriceHome = ercotPriceHome;
	}
}
