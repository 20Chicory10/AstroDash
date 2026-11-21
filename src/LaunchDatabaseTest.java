/**
* Lead Author(s):
* @author Clementine Cota
* 
* References:
* Morelli, R., & Walde, R. (2016).
* Java, Java, Java: Object-Oriented Problem Solving
* https://open.umn.edu/opentextbooks/textbooks/java-java-java-object-oriented-problem-solving
* 
* Version: 2026-11-17
*/

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Purpose: The reponsibility of LaunchDatabaseTest is ...
 *
 * LaunchDatabaseTest is-a ...
 * LaunchDatabaseTest is ...
 */
class LaunchDatabaseTest
{
	private LaunchDatabase db;
	
	/**
	 * Purpose: 
	 * @throws java.lang.Exception
	 */
	@BeforeEach
	void setUp() throws Exception
	{
		db = new LaunchDatabase();
		db.addLaunch(new Launch("2020-05-30", "SpaceX", "Falcon 9", "Success", "LC-39A, KSC", 50.0, "Crew Dragon Demo-2"));
		db.addLaunch(new Launch("2021-02-02", "SpaceX", "Starship SN9", "Failure", "Boca Chica, TX", 2.0, "Flight Test"));
		db.addLaunch(new Launch("2022-11-16", "NASA", "SLS Block 1", "Success", "LC-39B, KSC", 4100.0, "Artemis I"));
	}
	
	@Test
	void filterByOrgLowercaseMatches()
	{
		assertEquals(2, db.filterByOrg("spacex").size());
	}

	@Test
	void filterByOrgAll()
	{
		assertEquals(3, db.filterByOrg("ALL").size());
	}

	@Test
	void filterByOrgNoMatches()
	{
		assertEquals(0, db.filterByOrg("Nobody").size());
	}

	@Test
	void filterByStatusMatches()
	{
		assertEquals(1, db.filterByStatus("Failure").size());
		assertEquals(2, db.filterByStatus("Success").size());
	}

	@Test
	void filterByStatusAll()
	{
		assertEquals(3, db.filterByStatus("ALL").size());
	}

	@Test
	void addLaunchIncreasesSize()
	{
		db.addLaunch(new Launch("2023-01-01", "ISRO", "PSLV", "Success", "Sriharikota", 30.0, "Satellite"));
		assertEquals(4, db.getAllLaunches().size());
	}

	@Test
	void getLaunchesAsArrayHasCorrectShapeAndValues()
	{
		String[][] data = db.getLaunchesAsArray(db.getAllLaunches());

		assertEquals(3, data.length);
		assertEquals(4, data[0].length);
		assertEquals("2020-05-30", data[0][0]);
		assertEquals("SpaceX", data[0][1]);
		assertEquals("Falcon 9", data[0][2]);
		assertEquals("Success", data[0][3]);
	}	
}
