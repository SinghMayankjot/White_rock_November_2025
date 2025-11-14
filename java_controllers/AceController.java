package com.gbe.mimir.controller;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.joda.time.LocalDate;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.gbe.mimir.ace.home.Ace;
import com.gbe.mimir.ace.home.AceEnvelope;
import com.gbe.mimir.ace.home.AceHome;
import com.gbe.mimir.ace.home.ErcotAceHome;
import com.gbe.mimir.ace.home.ErcotFrequencyDto;
import com.gbe.mimir.ace.home.MisoAceDTO;
import com.gbe.mimir.ace.home.MisoAceEnvelope;
import com.gbe.mimir.ace.home.MisoAceHome;
import com.gbe.mimir.ace.home.SppAceDTO;
import com.gbe.mimir.ace.home.SppAceEnvelope;
import com.gbe.mimir.ace.home.SppAceHome;

@RestController
public class AceController {
	private final DateTimeFormatter mimirDatePattern = DateTimeFormat.forPattern("MMddyyyy");
	private AceHome aceHome;
	private MisoAceHome misoAceHome;
	private SppAceHome sppAceHome;
	private ErcotAceHome ercotAceHome;
	
	public AceController() {

	}
/*
 * PJM	 fe
 */
	@RequestMapping(value ={ "/ace/pjm/forOprDate/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public AceEnvelope getAceForOprDate(@PathVariable Optional<String> oprdate){
		AceEnvelope re = new AceEnvelope();		
		try{
			LocalDate oprDate = mimirDatePattern.parseLocalDate(oprdate.get());
			List<Ace> ace = aceHome.getAceForOprDate(oprDate);
			re.setPayload(ace);
		}catch(Exception e){
			e.printStackTrace();
		}
		return re;
	}
	@RequestMapping(value ={ "/ace/pjm"}, method = RequestMethod.GET, produces = "application/json")
	public AceEnvelope getAce(@PathVariable Optional<String> id){
		AceEnvelope re = new AceEnvelope();		
		try{
			List<Ace> ace = getAceHome().getAce();
			re.setPayload(ace);
		}catch(Exception e){
			e.printStackTrace();
		}
		return re;
	}
	@RequestMapping(value ={ "/ace/pjm/daily-average"}, method = RequestMethod.GET, produces = "application/json")
	public Integer getDailyAverage(@PathVariable Optional<String> id){
		try{
			return aceHome.getDailyAceAverage();
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}
	@RequestMapping(value ={ "/ace/pjm/last-hour-average"}, method = RequestMethod.GET, produces = "application/json")
	public Integer getLastHourAverage(@PathVariable Optional<String> id){
		
		try{
			return aceHome.getLastHourAceAverage();
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}
	@RequestMapping(value ={ "/ace/miso/current/today"}, method = RequestMethod.GET, produces = "application/json")
	public MisoAceEnvelope getMisoAce(){
		MisoAceEnvelope re = new MisoAceEnvelope();		
		try{
			List<MisoAceDTO> ace = misoAceHome.getAce();
			re.setPayload(ace);
		}catch(Exception e){
			e.printStackTrace();
		}
		return re;
	}
	@RequestMapping(value ={ "/ace/miso/current/daily-average"}, method = RequestMethod.GET, produces = "application/json")
	public Integer getMisoDailyAverage(){
		try{
			return misoAceHome.getDailyAceAverage();
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
		
	}
	@RequestMapping(value ={ "/ace/miso/current/last-hour-average"}, method = RequestMethod.GET, produces = "application/json")
	public Integer getMisoLastHourAverage(@PathVariable Optional<String> id){
		
		try{
			return misoAceHome.getLastHourAceAverage();
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}
	@RequestMapping(value ={ "/ace/spp/current/today"}, method = RequestMethod.GET, produces = "application/json")
	public SppAceEnvelope getSppAce(){
		SppAceEnvelope re = new SppAceEnvelope();		
		try{
			List<SppAceDTO> ace = sppAceHome.getAce();
			re.setPayload(ace);
		}catch(Exception e){
			e.printStackTrace();
		}
		return re;
	}
	@RequestMapping(value ={ "/ace/spp/current/daily-average"}, method = RequestMethod.GET, produces = "application/json")
	public Integer getSppDailyAverage(){
		try{
			return sppAceHome.getDailyAceAverage();
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
		
	}
	@RequestMapping(value ={ "/ace/spp/current/last-hour-average"}, method = RequestMethod.GET, produces = "application/json")
	public Integer getSppLastHourAverage(@PathVariable Optional<String> id){
		
		try{
			return sppAceHome.getLastHourAceAverage();
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}
	@RequestMapping(value ={ "/frequency/ercot/current/today"}, method = RequestMethod.GET, produces = "application/json")
	public List<ErcotFrequencyDto> getErcotFrequency(){
		try{
			List<ErcotFrequencyDto> ace = ercotAceHome.getAce();
			return ace;
		}catch(Exception e){
			e.printStackTrace();
		}
		return Collections.emptyList();
	}
	@RequestMapping(value ={ "/frequency/ercot/current/daily-average"}, method = RequestMethod.GET, produces = "application/json")
	public BigDecimal getErcotFrequencyDailyAverage(){
		try{
			return ercotAceHome.getDailyFrequencyAverage();
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
		
	}
	@RequestMapping(value ={ "/frequency/ercot/current/last-hour-average"}, method = RequestMethod.GET, produces = "application/json")
	public BigDecimal getErcotFrequencyLastHourAverage(){
		try{
			return ercotAceHome.getLastHourFrequencyAverage();
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}

/*
 * MISO
 */

	public AceHome getAceHome() {
		return aceHome;
	}
	public void setAceHome(AceHome aceHome) {
		this.aceHome = aceHome;
	}
	public MisoAceHome getMisoAceHome() {
		return misoAceHome;
	}
	public void setMisoAceHome(MisoAceHome misoAceHome) {
		this.misoAceHome = misoAceHome;
	}
	public SppAceHome getSppAceHome() {
		return sppAceHome;
	}
	public void setSppAceHome(SppAceHome sppAceHome) {
		this.sppAceHome = sppAceHome;
	}
	public ErcotAceHome getErcotAceHome() {
		return ercotAceHome;
	}
	public void setErcotAceHome(ErcotAceHome ercotAceHome) {
		this.ercotAceHome = ercotAceHome;
	}

}
