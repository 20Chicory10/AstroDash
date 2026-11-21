/**
* Lead Author(s):
* @author Clementine Cota
**
* References:
* Morelli, R., & Walde, R. (2016).
* Java, Java, Java: Object-Oriented Problem Solving
* https://open.umn.edu/opentextbooks/textbooks/java-java-java-object-oriented-problem-solving
**
* Version: 2026-11-20
*/

import java.io.FileNotFoundException;
import java.util.ArrayList;

/**
 * Purpose: The responsibility of Main is to run basic tests of the Launch and
 * LaunchDatabase classes by adding sample launches, filtering them, and printing
 * the results to the console.
 *
 * Main is-a Object
 * Main uses LaunchDatabase and Launch objects (test driver)
 */
public class Main {

	/**
	 * Purpose: Runs the basic tests. Creates a LaunchDatabase, fills it with sample
	 * launches, then prints all launches, the results of each filter, and a check
	 * of the 2D array conversion.
	 * @param args Command-line arguments (not used).
	 */
	public static void main(String[] args) {
//		Create an empty database to test with
		LaunchDatabase db = new LaunchDatabase();

//		Add four sample launches (two SpaceX, two NASA; one failure, three successes)
		db.addLaunch(new Launch("2020-05-30", "SpaceX", "Falcon 9", "Success", "LC-39A, KSC", 50.0, "Crew Dragon Demo-2"));
		db.addLaunch(new Launch("2020-07-30", "NASA", "Atlas V", "Success", "SLC-41, Cape Canaveral", 243.0, "Perseverance Rover"));
		db.addLaunch(new Launch("2021-02-02", "SpaceX", "Starship SN9", "Failure", "Boca Chica, TX", 2.0, "High-Altitude Flight Test"));
		db.addLaunch(new Launch("2022-11-16", "NASA", "SLS Block 1", "Success", "LC-39B, KSC", 4100.0, "Artemis I"));

//		Test 1: print every launch (checks getAllLaunches)
		System.out.println("=== ALL LAUNCHES (" + db.getAllLaunches().size() + ") ===");
		for (Launch l : db.getAllLaunches()) {
			System.out.println(l);
		}

//		Test 2: filter by organization (expects two SpaceX launches)
		System.out.println("\n=== FILTER BY ORG: SpaceX ===");
		ArrayList<Launch> spacex = db.filterByOrg("SpaceX");
		for (Launch l : spacex) {
			System.out.println(l);
		}

//		Test 3: filter by status (expects one failed launch)
		System.out.println("\n=== FILTER BY STATUS: Failure ===");
		ArrayList<Launch> failures = db.filterByStatus("Failure");
		for (Launch l : failures) {
			System.out.println(l);
		}

//		Test 4: convert the SpaceX results to a 2D array and check its size and first row
		System.out.println("\n=== 2D ARRAY CHECK (SpaceX) ===");
		String[][] tableData = db.getLaunchesAsArray(spacex);
		System.out.println("Rows: " + tableData.length + ", Columns: " + tableData[0].length);
		System.out.println("Row 0: " + tableData[0][0] + " | " + tableData[0][1] + " | " + tableData[0][2] + " | " + tableData[0][3]);
		
//		
		System.out.println("\n=== CSV MANAGER CHECK ===");
		try
		{
			CSVManager.loadFromCSV("Space_Corrected.csv", db);
			System.out.println("Loaded: " + db.getAllLaunches().size());
		}
		catch (FileNotFoundException e)
		{
			System.err.println("CSV file not found: " + e);
		}
	}
}