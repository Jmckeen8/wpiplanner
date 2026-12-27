package edu.wpi.scheduler.client;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import com.google.gwt.json.client.JSONArray;
import com.google.gwt.json.client.JSONNumber;
import com.google.gwt.json.client.JSONObject;

import edu.wpi.scheduler.shared.model.Course;
import edu.wpi.scheduler.shared.model.DayOfWeek;
import edu.wpi.scheduler.shared.model.Department;
import edu.wpi.scheduler.shared.model.Period;
import edu.wpi.scheduler.shared.model.PeriodType;
import edu.wpi.scheduler.shared.model.ScheduleDB;
import edu.wpi.scheduler.shared.model.Section;
import edu.wpi.scheduler.shared.model.Time;

public class WorkdaySchedJSONParser {

	// List that will eventually be returned by the parser. Can contain multiple ScheduleDB objects representing different academic years.
	public List<ScheduleDB> scheduleDBs = new ArrayList<ScheduleDB>();

	// Sections that are queued for processing because they are crosslisted. 
	// Processing for crosslisted sections needs to wait until the end so department structure is already established. 
	private List<JSONObject> queuedSections = new ArrayList<JSONObject>();
	
	public static native void console(String text)
	/*-{
	    console.log(text);
	}-*/;
	
	public WorkdaySchedJSONParser(){
		
	}
	
	public List<ScheduleDB> parse(JSONArray document) {
		return parseDB(document);
	}
	
	private List<ScheduleDB> parseDB(JSONArray document) {
		int size = document.size();
		// Loop through every course section entry in Workday JSON
		for (int i = 0; i < size; i++){
			JSONObject section = document.get(i).isObject();
			// Check to ensure section is not canceled. If it is, skip it.
			if(!(section.get("Section_Status").isString().stringValue().equals("Canceled: Preliminary"))){
				String sectionYearStr = section.get("Academic_Year").isString().stringValue();
				ScheduleDB sectionYearSchDB = this.getScheduleDBForAY(sectionYearStr);
				
			}
		}
	}

	// Given a string input with the academic year, retrieve the corresponding ScheduleDB object for that year.
	// If no ScheduleDB object exists for the given year, create it and add it to scheduleDBs
	private ScheduleDB getScheduleDBForAY(String year){
		// Attempt to find existing schedule DB with matching "SchoolYear" value
		Optional<ScheduleDB> matchSchDB = this.scheduleDBs.stream()
														  .filter(scheduleDB -> year.equals(scheduleDB.SchoolYear))
														  .findFirst();
		// If match is present, return that
		if(matchSchDB.isPresent()){
			ScheduleDB foundSchDB = matchSchDB.get();
			return foundSchDB;
		}
		// Otherwise, create a new ScheduleDB object with the given year
		else {
			ScheduleDB newSchDB = new ScheduleDB();
			newSchDB.SchoolYear = year;
			scheduleDBs.add(newSchDB);
			return newSchDB;
		}
	}
}