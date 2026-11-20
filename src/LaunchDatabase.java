/**
* Lead Author(s):
* @author Clementine Cota
**
* References:
* Morelli, R., & Walde, R. (2016).
* Java, Java, Java: Object-Oriented Problem Solving
* https://open.umn.edu/opentextbooks/textbooks/java-java-java-object-oriented-problem-solving
**
* Version: 2026-11-14
*/

import java.util.ArrayList;

/**
 * Purpose: The responsibility of LaunchDatabase is to store, manage, and filter a collection of 
 * Launch objects and format them for table display.
 *
 * LaunchDatabase is-a Object
 * LaunchDatabase has-a ArrayList of Launch objects (aggregation)
 */
public class LaunchDatabase
{
	/**
	 * LaunchDatabase has-many launch objects (stored in allLaunches). 
	 */
	private ArrayList<Launch> allLaunches;
	
	/**
	 * Purpose: Constructs an empty LaunchDatabase.
	 */
	public LaunchDatabase()
	{
		allLaunches = new ArrayList<Launch>();
	}
	
	/**
	 * Purpose: Returns all launches run by the given organization.
	 * The comparison is case-insensitive. Passing "ALL" returns every launch.
	 * @param org The organization name to filter by, or "ALL" for no filtering.
	 * @return A new ArrayList containing the matching Launch objects.
	 */
	public ArrayList<Launch> filterByOrg(String org)
	{
//		Build a separate list so the original list is not modified
		ArrayList<Launch> results = new ArrayList<Launch>();
		
		for(int i = 0; i < allLaunches.size(); i++)
		{
//			Keep the launch if the filter is "ALL" or the organization matches
			if (org.equalsIgnoreCase("ALL") || allLaunches.get(i).getOrg().equalsIgnoreCase(org))
			{
				results.add(allLaunches.get(i));
			}
		}
		return results;
	}
	
	/**
	 * Purpose: Returns all launches with the given status (like success or failure).
	 * The comparison is case-insensitive. Passing "ALL" returns every launch.
	 * @param status The Launch status to filter by, or "ALL" for no filtering.
	 * @return A new ArrayList containing the matching Launch objects.
	 */
	public ArrayList<Launch> filterByStatus(String status)
	{
//		Build a separate list so the original list is not modified
		ArrayList<Launch> results = new ArrayList<Launch>();
		
		for(int i = 0; i < allLaunches.size(); i++)
		{
//			Keep the launch if the filter is "ALL" or the status matches
			if (status.equalsIgnoreCase("ALL") || allLaunches.get(i).getStatus().equalsIgnoreCase(status))
			{
				results.add(allLaunches.get(i));
			}
		}
		return results;
	}
	
	/**
	 * Purpose: Adds a new launch to the database.
	 * @param newLaunch The Launch object to add.
	 */
	public void addLaunch(Launch newLaunch)
	{
		allLaunches.add(newLaunch);
	}
	
	/**
	 * Purpose: Returns every launch in the database.
	 * @return A new ArrayList of all Launch objects (a copy made of the original ArrayList for privacy).
	 */
	public ArrayList<Launch> getAllLaunches()
	{
		return new ArrayList<Launch>(allLaunches);
	}
	
	/**
	 * Purpose: Converts a list of launches into a 2D String array suitable for display
	 * in a table. Each row is one launch, and the columns are, in order: date, organization,
	 * rocket, status.
	 * @param list The Launch objects to convert.
	 * @return a String[][] with one row per launch and four columns.
	 */
	public String[][] getLaunchesAsArray(ArrayList<Launch> list)
	{
//		One row per launch, four columns (date, org, rocket, status)
		String[][] data = new String[list.size()][4];
		
		for (int i = 0; i < list.size(); i++)
		{
			Launch current = list.get(i);
			data[i][0] = current.getDate();
			data[i][1] = current.getOrg();
			data[i][2] = current.getRocket();
			data[i][3] = current.getStatus();
		}
		return data;
	}
}
