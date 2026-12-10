/**
* Lead Author(s):
* @author Clementine Cota
**
* References:
* Morelli, R., & Walde, R. (2016).
* Java, Java, Java: Object-Oriented Problem Solving
* https://open.umn.edu/opentextbooks/textbooks/java-java-java-object-oriented-problem-solving
**
* Version: 2026-12-01
*/

import java.io.FileNotFoundException;
import java.util.ArrayList;

/**
 * Purpose: The responsibility of Main is to run a manual check of the real data:
 * it loads the launch CSV into a LaunchDatabase, prints the number of launches
 * loaded, and prints the distinct mission statuses found in the file.
 *
 * Main is-a Object
 * Main uses CSVManager, LaunchDatabase, and Launch objects (test driver)
 */
public class Main {

	/**
	 * Purpose: Loads the launch CSV into a new LaunchDatabase, prints the launch
	 * count, and prints each distinct status found. Prints an error message if
	 * the CSV file cannot be found.
	 * @param args Command-line arguments (not used).
	 */
	public static void main(String[] args) {
		
		ArrayList<String> statuses = new ArrayList<String>();
		ArrayList<String> orgs = new ArrayList<String>();
		LaunchDatabase db = new LaunchDatabase();
		
		try
		{
			System.out.println("\n=== CSV MANAGER CHECK ===");
			
			CSVManager.loadFromCSV("Space_Corrected.csv", db);
			ArrayList<Launch> all = db.getAllLaunches();
			System.out.println("Launch count " + all.size());			
			
			for(int i = 0; i < all.size(); i++)
			{
				String status = all.get(i).getStatus();
				if(!statuses.contains(status))
				{
					statuses.add(status);
				}
			}
			System.out.println("Statuses: " + statuses);
			
			for(int i = 0; i < all.size(); i++)
			{
				String org = all.get(i).getOrg();
				if(!orgs.contains(org))
				{
					orgs.add(org);
				}
			}

		}
		catch (FileNotFoundException e)
		{
			System.err.println("CSV file not found, " + e);
		}
		
		new DashboardFrame(db, orgs, statuses);
	}
}