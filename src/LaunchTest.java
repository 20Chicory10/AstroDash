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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Purpose: The responsibility of LaunchTest is to verify that a Launch stores its
 * values, that its setters change them, and that toString formats it correctly.
 *
 * LaunchTest is-a Object
 * LaunchTest has-a Launch (the object under test)
 */
class LaunchTest
{
	private Launch launch;

	/**
	 * Purpose: Creates a sample SpaceX launch before each test.
	 */
	@BeforeEach
	void setUp()
	{
		launch = new Launch("2020-05-30", "SpaceX", "Falcon 9", "Success",
				"LC-39A, KSC", 50.0, "Crew Dragon Demo-2");
	}

	/**
	 * Purpose: The constructor stores all seven values and each getter returns its value.
	 */
	@Test
	void constructorAndGettersStoreValues()
	{
		assertEquals("2020-05-30", launch.getDate());
		assertEquals("SpaceX", launch.getOrg());
		assertEquals("Falcon 9", launch.getRocket());
		assertEquals("Success", launch.getStatus());
		assertEquals("LC-39A, KSC", launch.getLocation());
		assertEquals(50.0, launch.getCost(), 0.001);
		assertEquals("Crew Dragon Demo-2", launch.getPayload());
	}

	/**
	 * Purpose: Setters replace the stored values.
	 */
	@Test
	void settersChangeValues()
	{
		launch.setOrg("NASA");
		launch.setStatus("Failure");
		launch.setCost(243.5);

		assertEquals("NASA", launch.getOrg());
		assertEquals("Failure", launch.getStatus());
		assertEquals(243.5, launch.getCost(), 0.001);
	}

	/**
	 * Purpose: toString builds the one-line summary used for exports, with cost in millions.
	 */
	@Test
	void toStringFormatsLaunch()
	{
		assertEquals("[2020-05-30] SpaceX - Falcon 9 (Success)"
				+ " | Payload: Crew Dragon Demo-2"
				+ " | Location: LC-39A, KSC"
				+ " | Cost: $50.00M", launch.toString());
	}
}