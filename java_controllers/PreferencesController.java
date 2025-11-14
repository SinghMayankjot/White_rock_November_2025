package com.gbe.mimir.controller;

import java.util.Date;
import java.util.List;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.gbe.mimir.prefs.home.GBEAppPrefs;
import com.gbe.mimir.prefs.home.GBEAppPrefsEnvelope;
import com.gbe.mimir.prefs.home.PreferencesHome;
import com.gbe.mimir.prefs.home.VersionEnvelope;
import com.gbe.mimir.prefs.home.VersionTimestamp;

@RestController
public class PreferencesController {
	private PreferencesHome preferencesHome;

	
	@RequestMapping(value ={ "/prefs/save"}, method = RequestMethod.POST, produces = "application/json")
	public GBEAppPrefs savePrefs(@RequestBody GBEAppPrefs prefs){
		GBEAppPrefs savePreference = preferencesHome.savePreference(prefs);
		return savePreference;
	}
	@RequestMapping(value ={ "/prefs/get"}, method = RequestMethod.POST, produces = "application/json")
	public GBEAppPrefs getPrefsPrefs(@RequestBody GBEAppPrefs prefs){
		GBEAppPrefs savePreference = preferencesHome.getPreferences(prefs);
		return savePreference;
	}
	@RequestMapping(value ={ "/prefs/get/all"}, method = RequestMethod.POST, produces = "application/json")
	public GBEAppPrefsEnvelope getPrefsAllPrefs(@RequestBody GBEAppPrefs prefs){
		List<GBEAppPrefs> payloadToSend = preferencesHome.getAllPrefs(prefs);
		GBEAppPrefsEnvelope re = new GBEAppPrefsEnvelope();
		re.setPayload(payloadToSend);
		return re;
	}
	@RequestMapping(value ={ "/prefs/layouts/all"}, method = RequestMethod.POST, produces = "application/json")
	public GBELayoutEnvelope getAllLayouts(@RequestBody GBEAppPrefs prefs){
		List<String> payloadToSend = preferencesHome.getAllLayouts(prefs);
		GBELayoutEnvelope re = new GBELayoutEnvelope();
		re.setLayouts(payloadToSend);
		return re;
	}
	@RequestMapping(value ={ "/prefs/reset-state"}, method = RequestMethod.POST, produces = "application/json")
	public Boolean resetState(@RequestBody GBEAppPrefs prefs){
		Boolean payloadToSend = preferencesHome.resetState(prefs);
		
		return payloadToSend;
	}
	@RequestMapping(value ={ "/prefs/backups/versions"}, method = RequestMethod.POST, produces = "application/json")
	public VersionEnvelope getVersionsTimestamps(@RequestBody GBEAppPrefs prefs){
		List<VersionTimestamp> list = preferencesHome.getListOfPreferencesVersionTimestamps(prefs);
		VersionEnvelope envelope = new VersionEnvelope();
		envelope.setPayload(list);
		return envelope;
	}

	public PreferencesHome getPreferencesHome() {
		return preferencesHome;
	}


	public void setPreferencesHome(PreferencesHome preferencesHome) {
		this.preferencesHome = preferencesHome;
	}
	

}
