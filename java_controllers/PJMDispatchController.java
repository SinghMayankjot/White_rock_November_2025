package com.gbe.mimir.controller;

import java.util.List;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.gbe.mimir.price.home.PJMDispatchDTO;
import com.gbe.mimir.price.home.PJMDispatchHome;

@RestController
public class PJMDispatchController {
	private PJMDispatchHome dispatchHome;
	
	@RequestMapping(value = "/dispatches/pjm/today", method = RequestMethod.GET, produces = "application/json")
	public PJMDispatchDTOEnvelope getDispatches(){
		PJMDispatchDTOEnvelope envelope = new PJMDispatchDTOEnvelope();
		try{
			List<PJMDispatchDTO> todaysDispatches = dispatchHome.getTodaysDispatches();
			envelope.setPayload(todaysDispatches);
		}catch(Exception e){
			e.printStackTrace();
		}
		return envelope;
	}

	public PJMDispatchHome getDispatchHome() {
		return dispatchHome;
	}

	public void setDispatchHome(PJMDispatchHome dispatchHome) {
		this.dispatchHome = dispatchHome;
	}
}
