package com.gbe.mimir.controller;

import java.util.List;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.gbe.mimir.ramp.home.MisoRamp;
import com.gbe.mimir.ramp.home.MisoRampHome;
import com.gbe.mimir.ramp.home.PJMRamp;
import com.gbe.mimir.ramp.home.PJMRampEnvelope;
import com.gbe.mimir.ramp.home.MisoRampDtoEnvelope;
import com.gbe.mimir.ramp.home.RampHome;

@RestController
public class RampController {
	private RampHome rampHome;
	private MisoRampHome misoRampHome;
	
//from now forward
	@RequestMapping(value ={ "/ramp/pjm"}, method = RequestMethod.GET, produces = "application/json")
	public PJMRampEnvelope getPJMRampEnvelope(){
		List<PJMRamp> ramps = rampHome.getRamps("PJM");
		PJMRampEnvelope re = new PJMRampEnvelope();
		re.setRamps(ramps);
		return re;
	}
	@RequestMapping(value ={ "/ramp/pjm/today"}, method = RequestMethod.GET, produces = "application/json")
	public PJMRampEnvelope getPJMRampForToday(){
		List<PJMRamp> ramps = rampHome.getRampsForToday("PJM");
		PJMRampEnvelope re = new PJMRampEnvelope();
		re.setRamps(ramps);
		return re;
	}
//from now forward	
	@RequestMapping(value ={ "/ramp/nyis"}, method = RequestMethod.GET, produces = "application/json")
	public PJMRampEnvelope getNYISRampEnvelope(){
		List<PJMRamp> ramps = rampHome.getRamps("NYIS");
		PJMRampEnvelope re = new PJMRampEnvelope();
		re.setRamps(ramps);
		return re;
	}
	@RequestMapping(value ={ "/ramp/nyis/today"}, method = RequestMethod.GET, produces = "application/json")
	public PJMRampEnvelope getNYISRampForToday(){
		List<PJMRamp> ramps = rampHome.getRampsForToday("NYIS");
		PJMRampEnvelope re = new PJMRampEnvelope();
		re.setRamps(ramps);
		return re;
	}
	@RequestMapping(value ={ "/ramp/miso/{view}"}, method = RequestMethod.GET, produces = "application/json")
	public MisoRampDtoEnvelope getMisoRampEnvelope(@PathVariable String view ){
		List<MisoRamp> ramps = misoRampHome.getRamps(view);
		MisoRampDtoEnvelope re = new MisoRampDtoEnvelope();
		re.setPayload(ramps);
		return re;
	}
	
	public RampHome getRampHome() {
		return rampHome;
	}

	public void setRampHome(RampHome rampHome) {
		this.rampHome = rampHome;
	}
	public MisoRampHome getMisoRampHome() {
		return misoRampHome;
	}
	public void setMisoRampHome(MisoRampHome misoRampHome) {
		this.misoRampHome = misoRampHome;
	}

}
