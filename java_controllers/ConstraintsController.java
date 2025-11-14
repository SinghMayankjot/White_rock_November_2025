package com.gbe.mimir.controller;

import java.util.*;

import com.gbe.mimir.constraints.home.*;
import org.joda.time.DateTime;
import org.joda.time.LocalDateTime;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ConstraintsController {
	private PjmConstraintHome pjmConstraintHome;
	private MisoConstraintHome misoConstraintHome;
	private MisoNorthSouthConstraintHome misoNorthSouthConstraintHome;
	private MisoRsgHome misoRsgHome;

	public ConstraintsController() {
	}

	@RequestMapping(value ={ "/constraints/pjm/iso/interval/{oprdate}/{oprhour}/{oprminute}"}, method = RequestMethod.GET, produces = "application/json")
	public PjmConstraintEnvelope getAllPjmMessagesForInterval(@PathVariable Optional<String> oprdate,@PathVariable Optional<Integer> oprhour,@PathVariable Optional<Integer> oprminute){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<PjmConstraintDTO> list = pjmConstraintHome.getAllMessageFor(oprDate, oprhour.get(), oprminute.get());
		return new PjmConstraintEnvelope(list);
	}
	@RequestMapping(value ={ "/constraints/pjm/iso/current"}, method = RequestMethod.GET, produces = "application/json")
	public PjmConstraintEnvelope getLatestPjmMessages(){
		List<PjmConstraintDTO> list = pjmConstraintHome.getLatestMessages();
		return new PjmConstraintEnvelope(list);
	}
	@RequestMapping(value ={ "/constraints/pjm/iso/latest/csv}"}, method = RequestMethod.GET, produces = "application/json")
	public void getMostRecentPJM(@PathVariable Optional<String> oprdate,@PathVariable Optional<Integer> oprhour,@PathVariable Optional<Integer> oprminute){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		//TODO need to cleanly pull the latest constraint.
	}
	@RequestMapping(value ={ "/constraints/pjm/iso/forhour/{oprdate}/{oprhour}"}, method = RequestMethod.GET, produces = "application/json")
	public PjmConstraintEnvelope getPjmMessagesForLastHour(@PathVariable Optional<String> oprdate,@PathVariable Optional<Integer> oprhour){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<PjmConstraintDTO> list = pjmConstraintHome.getLastHoursMessages(oprDate, oprhour.get());
		return new PjmConstraintEnvelope(list);
	}

	@RequestMapping(value ={ "/constraints/pjm/da/today"}, method = RequestMethod.GET, produces = "application/json")
	public PjmDAConstraintEnvelope getDAPjmConstraintsForToday(){
		List<PjmDAConstraintDTO> list = pjmConstraintHome.getDaConstraintsForToday();
		return new PjmDAConstraintEnvelope(list);
	}

	@RequestMapping(value ={ "/constraints/pjm/da/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public PjmDAConstraintEnvelope getDAPjmConstraintsForDate(@PathVariable Optional<String> oprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<PjmDAConstraintDTO> list = pjmConstraintHome.getDaConstraintsForDate(oprDate);
		return new PjmDAConstraintEnvelope(list);
	}

	@RequestMapping(value ={ "/constraints/pjm/da/interval/{fromdateHour}/{todateHour}"}, method = RequestMethod.GET, produces = "application/json")
	public ResponseEntity<PjmDAConstraintEnvelope> getDAPjmConstraintsForDInterval(@PathVariable Optional<String> fromdateHour, @PathVariable Optional<String> todateHour){
		try {
			DateTimeFormatter formatter = DateTimeFormat.forPattern("MMddyyyyHH");

			DateTime fromDateTime = formatter.parseDateTime(fromdateHour.orElseThrow(IllegalArgumentException::new));
			DateTime toDateTime = formatter.parseDateTime(todateHour.orElseThrow(IllegalArgumentException::new));

			Date fromDate = fromDateTime.toLocalDate().toDate(); // java.util.Date
			int fromHourEnding = fromDateTime.getHourOfDay() + 1;

			Date toDate = toDateTime.toLocalDate().toDate();     // java.util.Date
			int toHourEnding = toDateTime.getHourOfDay() + 1;

			List<PjmDAConstraintDTO> list = pjmConstraintHome.getDaConstraintsForInterval(
					fromDate, fromHourEnding,
					toDate, toHourEnding
			);
			return ResponseEntity.ok(new PjmDAConstraintEnvelope(list));
		}catch (Exception e) {
			return ResponseEntity.status(422)
					.body(new PjmDAConstraintEnvelope(new ArrayList<PjmDAConstraintDTO>()));
		}
	}

	@RequestMapping(value ={ "/constraints/miso/iso/interval/{oprdate}/{oprhour}/{oprminute}"}, method = RequestMethod.GET, produces = "application/json")
	public MisoConstraintEnvelope getAllMisoMessagesForInterval(@PathVariable Optional<String> oprdate,@PathVariable Optional<Integer> oprhour,@PathVariable Optional<Integer> oprminute){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<MisoConstraintDTO> list = misoConstraintHome.getAllMessageFor(oprDate, oprhour.get(), oprminute.get());
		return new MisoConstraintEnvelope(list);
	}
	@RequestMapping(value ={ "/constraints/miso/iso/current"}, method = RequestMethod.GET, produces = "application/json")
	public MisoConstraintEnvelope getAllCurrentMisoConstraints(){
		List<MisoConstraintDTO> list = misoConstraintHome.getSelectAllCurrentConstraints();
		return new MisoConstraintEnvelope(list);
	}
	@RequestMapping(value ={ "/constraints/miso/iso/northsouth/current"}, method = RequestMethod.GET, produces = "application/json")
	public MisoNorthSouthConstraintEnvelope getAllCurrentMisoNorthSouthConstraints(){
		List<MisoNorthSouthConstraint> list = misoNorthSouthConstraintHome.getAllCurrentConstraints();
		return new MisoNorthSouthConstraintEnvelope(list);
	}
	@RequestMapping(value ={ "/constraints/miso/iso/northsouth/interval/{oprdate}/{oprhour}/{oprminute}"}, method = RequestMethod.GET, produces = "application/json")
	public MisoNorthSouthConstraintEnvelope getConstraintForInterval(@PathVariable Optional<String> oprdate,@PathVariable Optional<Integer> oprhour,@PathVariable Optional<Integer> oprminute){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		LocalDateTime newInterval = new LocalDateTime(oprDate.getTime()).withHourOfDay(oprhour.get()).withMinuteOfHour(oprminute.get());
		List<MisoNorthSouthConstraint> list = misoNorthSouthConstraintHome.getConstraintForOprTimestamp(newInterval.toDate());
		return new MisoNorthSouthConstraintEnvelope(list);
	}
	@RequestMapping(value ={ "/constraints/miso/iso/rsg/current"}, method = RequestMethod.GET, produces = "application/json")
	public MisoRsgCommitmentEnvelope getAllCurrentMisoRsg(){
		List<MisoRsgDto> list = misoRsgHome.getSelectAllCurrentConstraints();
		return new MisoRsgCommitmentEnvelope(list);
	}
	@RequestMapping(value ={ "/constraints/miso/iso/rsg/interval/{oprdate}/{oprhour}/{oprminute}"}, method = RequestMethod.GET, produces = "application/json")
	public MisoRsgCommitmentEnvelope getRsgForInterval(@PathVariable Optional<String> oprdate,@PathVariable Optional<Integer> oprhour,@PathVariable Optional<Integer> oprminute){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		LocalDateTime newInterval = new LocalDateTime(oprDate.getTime()).withHourOfDay(oprhour.get()).withMinuteOfHour(oprminute.get());
		List<MisoRsgDto> list = misoRsgHome.getAllMessageFor(newInterval.toDate());
		return new MisoRsgCommitmentEnvelope(list);
	}
	@RequestMapping(value ={ "/constraints/miso/iso/rsg/forday/{oprdate}"}, method = RequestMethod.GET, produces = "application/json")
	public MisoRsgCommitmentEnvelope getRsgForDay(@PathVariable Optional<String> oprdate){
		Date oprDate = DateTimeFormat.forPattern("MMddyyyy").parseLocalDate(oprdate.get()).toDate();
		List<MisoRsgDto> list = misoRsgHome.getAllMessagesForChart(oprDate);
		return new MisoRsgCommitmentEnvelope(list);
	}

	public PjmConstraintHome getPjmConstraintHome() {
		return pjmConstraintHome;
	}
	public void setPjmConstraintHome(PjmConstraintHome pjmConstraintHome) {
		this.pjmConstraintHome = pjmConstraintHome;
	}
	public MisoConstraintHome getMisoConstraintHome() {
		return misoConstraintHome;
	}
	public void setMisoConstraintHome(MisoConstraintHome misoConstraintHome) {
		this.misoConstraintHome = misoConstraintHome;
	}
	public MisoNorthSouthConstraintHome getMisoNorthSouthConstraintHome() {
		return misoNorthSouthConstraintHome;
	}
	public void setMisoNorthSouthConstraintHome(MisoNorthSouthConstraintHome misoNorthSouthConstraintHome) {
		this.misoNorthSouthConstraintHome = misoNorthSouthConstraintHome;
	}
	public MisoRsgHome getMisoRsgHome() {
		return misoRsgHome;
	}
	public void setMisoRsgHome(MisoRsgHome misoRsgHome) {
		this.misoRsgHome = misoRsgHome;
	}
}
