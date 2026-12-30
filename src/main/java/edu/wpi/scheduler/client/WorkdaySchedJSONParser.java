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
		
		// Loop through every course section entry in Workday JSON
		int size = document.size();
		for (int i = 0; i < size; i++){
			
			// Establish section JSONObject for this section entry in Workday JSON
			JSONObject section = document.get(i).isObject();

			// Check to ensure section is not canceled. If it is, skip it.
			if(!(section.get("Section_Status").isString().stringValue().equals("Canceled: Preliminary"))){
				
				// Get ScheduleDB object for the academic year this section belongs to
				String sectionYearStr = section.get("Academic_Year").isString().stringValue();
				ScheduleDB scheduleDB = getScheduleDBForAY(sectionYearStr);

				// Check whether this section lists multiple subjects (likely crosslisted)
				// If so, move it to the queue, and then continue to the next section.
				if(section.get("Subject").isString().stringValue().contains(";")){
					queuedSections.add(section);
				}

				// Otherwise, this section has a single subject, and we can proceed
				else {
					// Get department object matching this section's subject.
					Department department = getDepartment(section, scheduleDB);

					// Get course object matching this section's course.
					Course course = getCourse(section, department);

					// Build section and period objects

				}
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

	// Given a JSONObject section and a ScheduleDB object, obtain the Department object or create it
	private Department getDepartment(JSONObject section, ScheduleDB scheduleDB){

		// Get department name from section
		String subject = section.get("Subject").isString().stringValue();

		// Attempt to find existing Department object
		Optional<Department> matchDept = scheduleDB.departments.stream()
															   .filter(department -> subject.equals(department.name))
															   .findFirst();
		// If match is present, return that
		if(matchDept.isPresent()){
			Department foundDept = matchDept.get();
			return foundDept;
		}
		// Otherwise, create a new Department object
		else {
			// Get department abbreviation
			String courseSecString = section.get("Course Section").isString().stringValue();
			String abbreviation = courseSecString.substring(0, courseSecString.indexOf(" "));

			// Create object
			Department newDept = new Department(scheduleDB);
			newDept.name = subject;
			newDept.abbreviation = abbreviation;
			scheduleDB.departments.add(newDept);
			return newDept;
		}
	} 

	// Given a JSONObject section and a Department object, obtain the course object or create it
	private Course getCourse(JSONObject section, Department department){

		// Get course number
		String courseSecString = section.get("Course_Section").isString().stringValue();
		String number = courseSecString.substring(courseSecString.indexOf(" "), courseSecString.indexOf("-"));

		// Attempt to find existing Course object
		Optional<Course> matchCourse = department.courses.stream()
														 .filter(course -> number.equals(course.number))
														 .findFirst();
		// If match is present, return that
		if(matchCourse.isPresent()){
			Course foundCourse = matchCourse.get();
			return foundCourse;
		}
		// Otherwise, create a new Course object
		else {
			// Get course name
			String courseTitleStr = section.get("Course_Title").isString().stringValue();
			String courseName = courseTitleStr.substring(courseTitleStr.indexOf("-") + 2);

			// Get course section name
			String courseSectionName = courseSecString.substring((courseSecString.indexOf("- ") + 2));

			// Get course description
			// If course is a special topics course, use Course_Description
			// Otherwise, use Course_Section_Description (covering for Workday's incompetency)
			// Criteria for spcial topics course: Course Name and Course Section Name do not match
			String description = "";
			if(!(courseName.toLowerCase().equals(courseSectionName.toLowerCase()))){
				description = section.get("Course_Description").isString().stringValue();
			} else {
				description = section.get("Course_Section_Description").isString().stringValue();
			}

			// Create object
			Course newCourse = new Course(department);
			newCourse.number = number;
			newCourse.name = courseName;
			newCourse.description = description;
			department.courses.add(newCourse);
			return newCourse;
		}
	}
	// Given a JSONObject with Workday section data and a Course object, build appropriate Section and Period objects
	private Section buildSection(JSONObject sectionJSON, Course course){
		// Create new Section object
		Section newSection = new Section(course);


		// Ascertain whether this is a special topics section
		// Criteria: Course Name and Course Section Name do not match

		// Get course name
		String courseTitleStr = sectionJSON.get("Course_Title").isString().stringValue();
		String courseName = courseTitleStr.substring(courseTitleStr.indexOf("-") + 2);

		// Get course section name
		String courseSecString = sectionJSON.get("Course_Section").isString().stringValue();
		String courseSectionName = courseSecString.substring((courseSecString.indexOf("- ") + 2));

		Boolean isSpecialtopic = false;
		if(!(courseName.toLowerCase().equals(courseSectionName.toLowerCase()))){
			isSpecialtopic = true;
		}
		newSection.isSpecialTopic = isSpecialtopic;


		// Ascertain whether this is an interest list section
		Boolean isInterestList = false;
		if(courseSecString.contains("Interest List")){
			isInterestList = true;
		}
		newSection.isInterestList = isInterestList;

		// Section reference ID
		String refIDString = sectionJSON.get("cour_sec_def_referenceID").isString().stringValue();
		newSection.refID = Long.parseLong(refIDString.substring(28, 34));

		// Section number
		// If interest list, set to "Interest List"
		// If special topics, use section number to end of string (including name)
		// Otherwise, use just the section number
		if(isInterestList){
			newSection.number = "Interest List";
		} else if(isSpecialtopic){
			newSection.number = courseSecString.substring(courseSecString.indexOf("-") + 1);
		} else {
			newSection.number = courseSecString.substring(courseSecString.indexOf("-") + 1, courseSecString.indexOf(" - "));
		}

		// Type
		newSection.type = sectionJSON.get("Instructional_Format").isString().stringValue();

		// Professor
		if(sectionJSON.get("Instructors") != null){
			newSection.professor = sectionJSON.get("Instructors").isString().stringValue();
		} else if(isInterestList) {
			newSection.professor = "N/A";
		} else {
			newSection.professor = "Not Assigned";
		}

		// Seats
		String enrolledCapacityString = sectionJSON.get("Enrolled_Capacity").isString().stringValue();
		int seats = Integer.parseInt(enrolledCapacityString.substring(enrolledCapacityString.indexOf("/") + 1, enrolledCapacityString.length()));
		newSection.seats = seats;

		// Seats Available
		int enrolled = Integer.parseInt(enrolledCapacityString.substring(0, enrolledCapacityString.indexOf("/")));
		int seatsAvailable = seats - enrolled;
		newSection.seatsAvailable = seatsAvailable;

		// Term(s)
		String termString = sectionJSON.get("Starting_Academic_Period_Type").isString().toString();
		String term = "";
		if (termString.equals("Fall")){
			term = "A Term, B Term";
		} else if (termString.equals("Spring")){
			term = "C Term, D Term";
		} else if (termString.equals("Graduate Studies Spring Late Start")){
			term = "LS Term";
		} else if (termString.equals("Summer")){
			term = "E1 Term, E2 Term";
		} else {
			term = termString;
		}
		newSection.term = term;
	}
}