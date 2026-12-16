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
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.GraphicsEnvironment;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Purpose: The responsibility of AppControllerTest is to check that the GUI and the model
 * work together (integration testing): the filters change the table, both filters combine,
 * and selecting a row fills the details panel. The window is built but never shown.
 * These tests are skipped on a computer with no screen (a "headless" environment).
 *
 * AppControllerTest is-a Object
 * AppControllerTest has-a LaunchDatabase, DashboardFrame, and AppController
 */
class AppControllerTest
{
	private LaunchDatabase db;
	private DashboardFrame frame;

	/**
	 * Purpose: Builds a database of three launches, a dashboard window, and a
	 * controller connecting them, before each test.
	 */
	@BeforeEach
	void setUp()
	{
		assumeFalse(GraphicsEnvironment.isHeadless(), "needs a screen to build Swing windows");

		db = new LaunchDatabase();
		db.addLaunch(new Launch("2020-05-30", "SpaceX", "Falcon 9", "Success", "LC-39A, KSC", 50.0, "Crew Dragon Demo-2"));
		db.addLaunch(new Launch("2021-02-02", "SpaceX", "Starship SN9", "Failure", "Boca Chica, TX", 0.0, "Flight Test"));
		db.addLaunch(new Launch("2022-11-16", "NASA", "SLS Block 1", "Success", "LC-39B, KSC", 4100.0, "Artemis I"));

		frame = new DashboardFrame(db.getDistinctOrgs(), db.getDistinctStatuses());
		new AppController(db, frame);
	}

	/**
	 * Purpose: Closes the window after each test.
	 */
	@AfterEach
	void tearDown()
	{
		if (frame != null)
		{
			frame.dispose();
		}
	}

	/**
	 * Purpose: When the dashboard opens, every launch is shown and no details are filled in.
	 */
	@Test
	void startsWithAllLaunchesAndEmptyDetails()
	{
		assertEquals(3, frame.getRowCount());
		assertEquals("-", frame.getDetailText(0));
	}

	/**
	 * Purpose: Choosing an organization shows only that organization's launches,
	 * and choosing "All" again shows everything.
	 */
	@Test
	void orgFilterUpdatesTable()
	{
		frame.selectOrg("SpaceX");
		assertEquals(2, frame.getRowCount());

		frame.selectOrg(LaunchDatabase.ALL);
		assertEquals(3, frame.getRowCount());
	}

	/**
	 * Purpose: The Org and Status filters work together.
	 */
	@Test
	void orgAndStatusFiltersCombine()
	{
		frame.selectOrg("SpaceX");
		frame.selectStatus("Failure");
		assertEquals(1, frame.getRowCount());

		frame.selectOrg("NASA");
		assertEquals(0, frame.getRowCount());
	}

	/**
	 * Purpose: Selecting a row shows that launch's details, matched to the filtered rows.
	 */
	@Test
	void selectingRowShowsDetailsOfFilteredLaunch()
	{
		frame.selectOrg("NASA");
		frame.selectRow(0);

		assertEquals("2022-11-16", frame.getDetailText(0));
		assertEquals("Artemis I", frame.getDetailText(4));
		assertEquals("$4100.00 million", frame.getDetailText(6));
	}

	/**
	 * Purpose: A launch with no cost in the data shows "Not listed" instead of $0.00.
	 */
	@Test
	void zeroCostShowsNotListed()
	{
		frame.selectStatus("Failure");
		frame.selectRow(0);

		assertEquals("Not listed", frame.getDetailText(6));
	}

	/**
	 * Purpose: Changing a filter clears the details of the old selection.
	 */
	@Test
	void changingFilterClearsDetails()
	{
		frame.selectRow(0);
		frame.selectOrg("NASA");

		assertEquals("-", frame.getDetailText(0));
	}
}
