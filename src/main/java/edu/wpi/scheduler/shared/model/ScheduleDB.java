package edu.wpi.scheduler.shared.model;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Primary Schedule Class Database
 */
@SuppressWarnings("serial")
public class ScheduleDB implements Serializable {
	
	/** A Schedule is a list of departments */
	public ArrayList<Department> departments = new ArrayList<Department>();
	/** School Year this schedule is for; e.g "2026 - 2027 Academic Year" */
	public String SchoolYear;
	/** Data this DB was generated */
	//public Date generated; // TODO live async schedDB updates
	
	public String generated;
	
	/**
	 * Finds a section in the database by the the Workday section reference ID
	 * @param refID The given course section reference ID
	 * @return the section, or null if the section is not found.
	 */
	public Section getSectionByRefID( long refID ){
		// If the section exists, return it
		for( Department department : this.departments ){
			for( Course course : department.courses ){
				for( Section section : course.sections ){
					if( section.refID == refID )
						return section;
				}
			}
		}
		// Could not find section, return null
		return null;
	}
}
