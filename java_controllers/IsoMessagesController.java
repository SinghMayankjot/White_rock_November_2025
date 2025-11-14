package com.gbe.mimir.controller;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.joda.time.LocalDateTime;
import org.joda.time.format.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.gbe.mimir.constraints.home.MisoConstraintDTO;
import com.gbe.mimir.constraints.home.MisoConstraintEnvelope;
import com.gbe.mimir.constraints.home.MisoConstraintHome;
import com.gbe.mimir.constraints.home.MisoNorthSouthConstraint;
import com.gbe.mimir.constraints.home.MisoNorthSouthConstraintEnvelope;
import com.gbe.mimir.constraints.home.MisoNorthSouthConstraintHome;
import com.gbe.mimir.constraints.home.MisoRsgCommitmentEnvelope;
import com.gbe.mimir.constraints.home.MisoRsgDto;
import com.gbe.mimir.constraints.home.MisoRsgHome;
import com.gbe.mimir.constraints.home.PjmConstraintDTO;
import com.gbe.mimir.constraints.home.PjmConstraintEnvelope;
import com.gbe.mimir.constraints.home.PjmConstraintHome;
import com.gbe.mimir.isoMessages.home.MisoOperationsNotificationsHome;
import com.gbe.mimir.isoMessages.home.MisoRonDtoMapper;
import com.gbe.mimir.isoMessages.home.MisoRtOperationsNotifications;
import com.gbe.mimir.isoMessages.home.MisoRtOperationsNotificationsEnvelope;
import com.gbe.mimir.isoMessages.home.PJMEmergencyMessageDTO;
import com.gbe.mimir.isoMessages.home.PJMEmergencyMessageEnvelope;
import com.gbe.mimir.isoMessages.home.PjmEmergencyMessageHome;

@RestController
public class IsoMessagesController {
	private PjmEmergencyMessageHome pjmEmergencyMessageHome;
	private MisoOperationsNotificationsHome misoOperationsNotificationsHome;
	
	public IsoMessagesController() {
	}


	@RequestMapping(value ={ "/isomessages/pjm/emergency/range/{startdate}/{enddate}"}, method = RequestMethod.GET, produces = "application/json")
	public PJMEmergencyMessageEnvelope getAllPjmEmergencyMessagesForRange(@PathVariable Optional<String> startdate,@PathVariable Optional<String> enddate){
		Date effectiveFromDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(startdate.get()).toDate();
		Date effectiveToDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(enddate.get()).toDate();
		List<PJMEmergencyMessageDTO> list = pjmEmergencyMessageHome.getAllMessagesFor(effectiveFromDate, effectiveToDate);
		return new PJMEmergencyMessageEnvelope(list);
	}
	@RequestMapping(value ={ "/isomessages/pjm/emergency/current/all"}, method = RequestMethod.GET, produces = "application/json")
	public PJMEmergencyMessageEnvelope getAllPjmCurrenEmergencyMessages(){
		List<PJMEmergencyMessageDTO> list = pjmEmergencyMessageHome.getMostRecentIntervalList();
		return new PJMEmergencyMessageEnvelope(list);
	}
	@RequestMapping(value ={ "/isomessages/pjm/emergency/current/activeonly"}, method = RequestMethod.GET, produces = "application/json")
	public PJMEmergencyMessageEnvelope getAllPjmCurrenEmergencyMessagesActiveOnly(){
		List<PJMEmergencyMessageDTO> list = pjmEmergencyMessageHome.getAllActiveMessages();
		return new PJMEmergencyMessageEnvelope(list);
	}	
	@RequestMapping(value ={ "/isomessages/miso/operations/notifications/current/{messagecountlimit}"}, method = RequestMethod.GET, produces = "application/json")
	public MisoRtOperationsNotificationsEnvelope getLatestMisoOperationNotifcations(@PathVariable Optional<Integer> messagecountlimit){
		List<MisoRtOperationsNotifications> list = misoOperationsNotificationsHome.getCurrentMessagesLimitedByCount(messagecountlimit.get());
		return new MisoRtOperationsNotificationsEnvelope(list);
	}
	@RequestMapping(value ={ "/isomessages/miso/operations/notifications/from/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public MisoRtOperationsNotificationsEnvelope getAllMisoMessageStartingFrom(@PathVariable Optional<String> oprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<MisoRtOperationsNotifications> list = misoOperationsNotificationsHome.getAllMessageStartingFrom(oprDate);
		return new MisoRtOperationsNotificationsEnvelope(list);
	}
	public PjmEmergencyMessageHome getPjmEmergencyMessageHome() {
		return pjmEmergencyMessageHome;
	}
	public void setPjmEmergencyMessageHome(PjmEmergencyMessageHome pjmEmergencyMessageHome) {
		this.pjmEmergencyMessageHome = pjmEmergencyMessageHome;
	}


	public MisoOperationsNotificationsHome getMisoOperationsNotificationsHome() {
		return misoOperationsNotificationsHome;
	}


	public void setMisoOperationsNotificationsHome(MisoOperationsNotificationsHome misoOperationsNotificationsHome) {
		this.misoOperationsNotificationsHome = misoOperationsNotificationsHome;
	}
}
