/**
* Lead Author(s):
* @author Clementine Cota
* 
* References:
* Morelli, R., & Walde, R. (2016).
* Java, Java, Java: Object-Oriented Problem Solving
* https://open.umn.edu/opentextbooks/textbooks/java-java-java-object-oriented-problem-solving
* 
* Version: 2026-11-16
*/

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LaunchTest
{
	private Launch launch;

	@BeforeEach
	void setUp()
	{
		launch = new Launch("2020-05-30", "SpaceX", "Falcon 9", "Success",
				"LC-39A, KSC", 50.0, "Crew Dragon Demo-2");
	}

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

	@Test
	void toStringFormatsLaunch()
	{
		assertEquals("[2020-05-30] SpaceX - Falcon 9 (Success)"
				+ " | Payload: Crew Dragon Demo-2"
				+ " | Location: LC-39A, KSC"
				+ " | Cost: $50.00M", launch.toString());
	}
}