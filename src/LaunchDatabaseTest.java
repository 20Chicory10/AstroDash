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

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Purpose: The responsibility of LaunchDatabaseTest is to verify that LaunchDatabase
 * stores launches, filters them by organization and status (separately and together),
 * lists the distinct organizations and statuses, and converts launches to a 2D array.
 *
 * LaunchDatabaseTest is-a Object
 * LaunchDatabaseTest has-a LaunchDatabase (the object under test)
 */
class LaunchDatabaseTest
{
	private LaunchDatabase db;

	/**
	 * Purpose: Creates a fresh database with three sample launches before each test:
	 * two SpaceX launches (one Success, one Failure) and one NASA Success.
	 */
	@BeforeEach
	void setUp()
	{
		db = new LaunchDatabase();
		db.addLaunch(new Launch("2020-05-30", "SpaceX", "Falcon 9", "Success", "LC-39A, KSC", 50.0, "Crew Dragon Demo-2"));
		db.addLaunch(new Launch("2021-02-02", "SpaceX", "Starship SN9", "Failure", "Boca Chica, TX", 2.0, "Flight Test"));
		db.addLaunch(new Launch("2022-11-16", "NASA", "SLS Block 1", "Success", "LC-39B, KSC", 4100.0, "Artemis I"));
	}

	/**
	 * Purpose: Filtering by organization ignores case.
	 */
	@Test
	void filterByOrgLowercaseMatches()
	{
		assertEquals(2, db.filter("spacex", LaunchDatabase.ALL).size());
	}

	/**
	 * Purpose: ALL for both filters returns every launch, in any letter case.
	 */
	@Test
	void filterAllReturnsEverything()
	{
		assertEquals(3, db.filter(LaunchDatabase.ALL, LaunchDatabase.ALL).size());
		assertEquals(3, db.filter("ALL", "all").size());
	}

	/**
	 * Purpose: An organization that does not exist returns an empty list.
	 */
	@Test
	void filterByOrgNoMatches()
	{
		assertEquals(0, db.filter("Nobody", LaunchDatabase.ALL).size());
	}

	/**
	 * Purpose: Filtering by status alone returns the right number of launches.
	 */
	@Test
	void filterByStatusMatches()
	{
		assertEquals(1, db.filter(LaunchDatabase.ALL, "Failure").size());
		assertEquals(2, db.filter(LaunchDatabase.ALL, "Success").size());
	}

	/**
	 * Purpose: Both filters together keep only launches that pass both.
	 */
	@Test
	void filterByOrgAndStatusTogether()
	{
		ArrayList<Launch> result = db.filter("SpaceX", "Success");

		assertEquals(1, result.size());
		assertEquals("Falcon 9", result.get(0).getRocket());
		assertEquals(0, db.filter("NASA", "Failure").size());
	}

	/**
	 * Purpose: Filtering returns a new list, so changing it does not change the database.
	 */
	@Test
	void filterDoesNotChangeDatabase()
	{
		db.filter("SpaceX", LaunchDatabase.ALL).clear();
		assertEquals(3, db.getAllLaunches().size());
	}

	/**
	 * Purpose: Adding a launch increases the number of launches stored.
	 */
	@Test
	void addLaunchIncreasesSize()
	{
		db.addLaunch(new Launch("2023-01-01", "ISRO", "PSLV", "Success", "Sriharikota", 30.0, "Satellite"));
		assertEquals(4, db.getAllLaunches().size());
	}

	/**
	 * Purpose: Distinct organizations appear once each, sorted alphabetically.
	 */
	@Test
	void getDistinctOrgsListsEachOrgOnceSorted()
	{
		assertEquals(Arrays.asList("NASA", "SpaceX"), db.getDistinctOrgs());
	}

	/**
	 * Purpose: Distinct statuses appear once each, sorted alphabetically.
	 */
	@Test
	void getDistinctStatusesListsEachStatusOnceSorted()
	{
		assertEquals(Arrays.asList("Failure", "Success"), db.getDistinctStatuses());
	}

	/**
	 * Purpose: An empty database has no distinct values.
	 */
	@Test
	void distinctListsAreEmptyForEmptyDatabase()
	{
		LaunchDatabase empty = new LaunchDatabase();
		assertTrue(empty.getDistinctOrgs().isEmpty());
		assertTrue(empty.getDistinctStatuses().isEmpty());
	}

	/**
	 * Purpose: The 2D array has one row per launch, one column per column name,
	 * and the values are in the order of COLUMN_NAMES.
	 */
	@Test
	void getLaunchesAsArrayHasCorrectShapeAndValues()
	{
		String[][] data = db.getLaunchesAsArray(db.getAllLaunches());

		assertEquals(3, data.length);
		assertEquals(LaunchDatabase.COLUMN_NAMES.length, data[0].length);
		assertEquals("2020-05-30", data[0][0]);
		assertEquals("SpaceX", data[0][1]);
		assertEquals("Falcon 9", data[0][2]);
		assertEquals("Success", data[0][3]);
	}
}
