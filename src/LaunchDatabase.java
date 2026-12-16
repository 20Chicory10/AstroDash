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

import java.util.ArrayList;
import java.util.Collections;
import java.util.function.Function;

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
	 * The filter value that means "do not filter on this field".
	 */
	public static final String ALL = "All";

	/**
	 * The table column names, in the same order as the columns built by getLaunchesAsArray.
	 */
	public static final String[] COLUMN_NAMES = {"Date", "Org", "Rocket", "Status"};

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
	 * Purpose: Returns the launches that match both the given organization and the
	 * given status. Comparisons are case-insensitive, and passing ALL for either
	 * value turns that filter off, so filter(ALL, ALL) returns every launch.
	 * @param org The organization name to filter by, or ALL for no organization filter.
	 * @param status The launch status to filter by, or ALL for no status filter.
	 * @return A new ArrayList containing the matching Launch objects.
	 */
	public ArrayList<Launch> filter(String org, String status)
	{
//		Build a separate list so the original list is not modified
		ArrayList<Launch> results = new ArrayList<Launch>();

		for (Launch launch : allLaunches)
		{
//			Keep the launch only if it passes both filters
			if (matches(org, launch.getOrg()) && matches(status, launch.getStatus()))
			{
				results.add(launch);
			}
		}
		return results;
	}

	/**
	 * Purpose: Checks one filter value against one field of a launch. This holds the
	 * comparison rule in one place so both filters behave the same way.
	 * @param filterValue The value chosen in the filter, or ALL.
	 * @param launchValue The matching field of the launch being checked.
	 * @return true if the filter is ALL or the two values match (ignoring case).
	 */
	private static boolean matches(String filterValue, String launchValue)
	{
		return filterValue.equalsIgnoreCase(ALL) || filterValue.equalsIgnoreCase(launchValue);
	}

	/**
	 * Purpose: Returns each organization in the database once, sorted alphabetically.
	 * Used to fill the organization dropdown.
	 * @return A new ArrayList of distinct organization names.
	 */
	public ArrayList<String> getDistinctOrgs()
	{
		return getDistinctValues(Launch::getOrg);
	}

	/**
	 * Purpose: Returns each mission status in the database once, sorted alphabetically.
	 * Used to fill the status dropdown.
	 * @return A new ArrayList of distinct status values.
	 */
	public ArrayList<String> getDistinctStatuses()
	{
		return getDistinctValues(Launch::getStatus);
	}

	/**
	 * Purpose: Collects the distinct values of one Launch field, sorted alphabetically.
	 * The field is passed in as a Function (for example Launch::getOrg), so the same
	 * loop serves both getDistinctOrgs and getDistinctStatuses.
	 * @param field The getter that reads the wanted field from a Launch.
	 * @return A new sorted ArrayList with each value appearing once.
	 */
	private ArrayList<String> getDistinctValues(Function<Launch, String> field)
	{
		ArrayList<String> values = new ArrayList<String>();

		for (Launch launch : allLaunches)
		{
			String value = field.apply(launch);
			if (!values.contains(value))
			{
				values.add(value);
			}
		}
		Collections.sort(values);
		return values;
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
	 * in a table. Each row is one launch, and the columns match COLUMN_NAMES:
	 * date, organization, rocket, status.
	 * @param list The Launch objects to convert.
	 * @return a String[][] with one row per launch and four columns.
	 */
	public String[][] getLaunchesAsArray(ArrayList<Launch> list)
	{
//		One row per launch, one column per entry in COLUMN_NAMES
		String[][] data = new String[list.size()][COLUMN_NAMES.length];
		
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
