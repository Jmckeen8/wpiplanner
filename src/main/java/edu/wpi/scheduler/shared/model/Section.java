package edu.wpi.scheduler.shared.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * A section has a list of class periods
 */
public class Section implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -8236270010874393110L;
	
	/** Reference to parent course */
	public Course course;
	/** Workday Course Section Reference ID */
	public long refID;
	/** Section number; e.g. A03 */
	public String number;
	/** Section type; e.g. lecture, lab */
	public String type;
	/** Professor of this period */
	public String professor;
	/** Total seats for this section */
	public int seats;
	/** seats - numRegistered = seatsAvailable */
	public int seatsAvailable;
	/** Semester section is apart of; e.g. Fall 2012, Spring 2013 */
	public String semester;
	/** Term(s) section is offered; e.g. A Term, B Term */
	public String term;
	/** Workday section public notes */
	public String note;
	/** List of class periods; lecture, lab, etc */
	public List<Period> periods = new ArrayList<Period>();
	/** Description for individual section */
	public String description;
	/** Number of people on the waitlist */
	public int actualWaitlist;
	/** Total waitlist capacity */
	public int maxWaitlist;
	/** Workday course section cluster */
	public String cluster;
	/** Whether this section is an interest list section */
	public boolean isInterestList;
	/** Whether this section is a special topic section */
	public boolean isSpecialTopic;

	public List<Term> getTerms() {
		ArrayList<Term> terms = new ArrayList<Term>();

		for (String term : this.term.split(",")) {
			terms.add(Term.getTermByName(term.trim()));
		}
		return terms;
	}

	/**
	 * Constructs a section with a reference to the course it is apart of
	 * 
	 * @param course
	 *            course this section belongs to
	 */
	public Section(Course course) {
		this.course = course;
	}

	/**
	 * Default constructor for a section Needed for the GWT RPC to deserialize
	 * properly
	 */
	public Section() {
	}
	
	public boolean hasAvailableSats() {
		if (seatsAvailable > 0) 
			return true;
		
		// if(seatsAvailable == 0 && seats == 0)
		// 	return true;
		
		return false;	
	}
	
	public boolean hasAvailableWaitlist() {
		if (maxWaitlist - actualWaitlist <= 0) {
			return false;
		}
		//number+="<span style=\"color: blue; font-weight: bold;\" title=\"There are no seats left, but there are spots left on the waitlist.\">&#9888;</span>";
		return true;
	}
}
