/**
* Lead Author(s):
* @author Clementine Cota
*
* Other Contributors:
* Claude (AI coding assistant by Anthropic): code audit, refactoring, and
* documentation help during Week 6. See AI_LOG.md for the prompts used.
*
* References:
* Morelli, R., & Walde, R. (2016).
* Java, Java, Java: Object-Oriented Problem Solving
* https://open.umn.edu/opentextbooks/textbooks/java-java-java-object-oriented-problem-solving
*
* Version: 2026-12-16
*/

/**
 * Purpose: The responsibility of Launch is to represent a single space launch mission and
 * encapsulate its core attributes (date, organization, rocket, status, location, cost, 
 * and payload).
 *
 * Launch is-a Object
 * Launch is a data model entity used by LaunchDatabase
 */
public class Launch
{
	/** The date and time of the launch, as written in the dataset. */
	private String date;
	/** The organization (company or agency) that ran the launch. */
	private String org;
	/** The name of the rocket used. */
	private String rocket;
	/** The mission outcome, such as Success or Failure. */
	private String status;
	/** The launch site. */
	private String location;
	/** The cost of the launch in millions of US dollars (0.0 if not listed). */
	private double cost;
	/** What the rocket carried, or "Unknown". */
	private String payload;
	
	/**
	 * Purpose: Constructs a Launch object with the given attributes.
	 * @param newDate The date of the launch.
	 * @param newOrg The organization that ran the launch.
	 * @param newRocket The name of the rocket used.
	 * @param newStatus The outcome of the launch.
	 * @param newLocation The location of the launch.
	 * @param newCost The cost of the launch.
	 * @param newPayload The payload carried by the rocket.
	 */
	public Launch (String newDate, String newOrg, String newRocket, String newStatus, 
			String newLocation, double newCost, String newPayload)
	{
		date = newDate;
		org = newOrg;
		rocket = newRocket;
		status = newStatus;
		location = newLocation;
		cost = newCost;
		payload = newPayload;
	}
	
	/**
	 * Purpose: Returns the date of the launch.
	 * @return The launch date.
	 */
	public String getDate()
	{
		return date;
	}
	
	/**
	 * Purpose: Returns the organization name that ran the launch.
	 * @return The organization name.
	 */
	public String getOrg()
	{
		return org;
	}
	
	/**
	 * Purpose: Returns the name of the rocket used for the launch.
	 * @return The rocket name. 
	 */
	public String getRocket()
	{
		return rocket;
	}
	
	/**
	 * Purpose: Returns the status of the launch.
	 * @return The launch status.
	 */
	public String getStatus()
	{
		return status;
	}
	
	/**
	 * Purpose: Returns the location of the launch.
	 * @return The launch location.
	 */
	public String getLocation()
	{
		return location;
	}
	
	/**
	 * Purpose: Returns the cost of the launch.
	 * @return The cost.
	 */
	public double getCost()
	{
		return cost;
	}
	
	/**
	 * Purpose: Returns the payload carried by the rocket.
	 * @return The payload description.
	 */
	public String getPayload()
	{
		return payload;
	}
	
	/**
	 * Purpose: Changes the date of the launch.
	 * @param newDate The new launch date.
	 */
	public void setDate(String newDate)
	{
		date = newDate;
	}
	
	/**
	 * Purpose: Changes the organization that ran the launch.
	 * @param newOrg The new organization name.
	 */
	public void setOrg(String newOrg)
	{
		org = newOrg;
	}
	
	/**
	 * Purpose: Changes the rocket used for the launch.
	 * @param newRocket The new rocket name.
	 */
	public void setRocket(String newRocket)
	{
		rocket = newRocket;
	}
	
	/**
	 * Purpose: Changes the status of the launch.
	 * @param newStatus The new launch status.
	 */
	public void setStatus(String newStatus)
	{
		status = newStatus;
	}
	
	/**
	 * Purpose: Changes the location of the launch.
	 * @param newLocation The new launch location.
	 */
	public void setLocation(String newLocation)
	{
		location = newLocation;
	}
	
	/**
	 * Purpose: Changes the cost of a launch.
	 * @param newCost The new launch cost.
	 */
	public void setCost(double newCost)
	{
		cost = newCost;
	}
	
	/**
	 * Purpose: Changes the payload carried by the rocket.
	 * @param newPayload The new payload description.
	 */
	public void setPayload(String newPayload)
	{
		payload = newPayload;
	}
	
	/**
	 * Purpose: Returns a one line text summary of the launch, including the date,
	 * organization, rocket, status, payload, location, and cost.
	 * @return A formatted String describing this Launch.
	 */
	@Override
	public String toString()
	{
//		Cost is formatted to two decimal places and shown in millions.
		return "[" + date + "] " + org + " - " + rocket + " (" + status + ")"
				+ " | Payload: " + payload
				+ " | Location: " + location
				+ " | Cost: " + "$" + String.format("%.2f",  cost) + "M";
	}
}
