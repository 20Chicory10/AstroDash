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

import java.io.File;
import java.io.FileNotFoundException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Purpose: The responsibility of CSVManagerTest is to verify that CSVManager reads launch
 * CSV files correctly (quoted commas, blank or comma-formatted costs, bad rows, empty and
 * missing files) and writes launches to text files (one per line, overwriting, bad paths).
 * Each test uses temporary files that JUnit deletes afterwards.
 *
 * CSVManagerTest is-a Object
 * CSVManagerTest has-a LaunchDatabase that CSVManager fills during each test
 */
class CSVManagerTest
{
	@TempDir
	Path tempDir;

	private LaunchDatabase db;
	private static final String HEADER =
			"Unnamed: 0,Unnamed: 0.1,Company Name,Location,Datum,Detail,Status Rocket,Rocket,Status Mission";

	/**
	 * Purpose: Creates an empty database before each test.
	 */
	@BeforeEach
	void setUp()
	{
		db = new LaunchDatabase();
	}

	/**
	 * Purpose: Writes the header plus the given rows to a temporary CSV file.
	 * @param rows The data rows to write after the header.
	 * @return The path of the new file.
	 * @throws Exception if the file cannot be written.
	 */
	private String writeCSV(String... rows) throws Exception
	{
		ArrayList<String> lines = new ArrayList<String>();
		lines.add(HEADER);
		lines.addAll(Arrays.asList(rows));
		File file = tempDir.resolve("test.csv").toFile();
		Files.write(file.toPath(), lines);
		return file.getPath();
	}

	/**
	 * Purpose: A valid row with commas inside quotes is split into the right fields, and the detail column is split into rocket and payload.
	 */
	@Test
	void loadsValidRowAndSplitsFieldsCorrectly() throws Exception
	{
		String path = writeCSV("0,0,SpaceX,\"LC-39A, Kennedy Space Center, Florida, USA\","
				+ "\"Fri Aug 07, 2020 05:12 UTC\",Falcon 9 Block 5 | Starlink V1 L9,StatusActive,50.0 ,Success");

		CSVManager.loadFromCSV(path, db);

		assertEquals(1, db.getAllLaunches().size());
		Launch l = db.getAllLaunches().get(0);
		assertEquals("SpaceX", l.getOrg());
		assertEquals("LC-39A, Kennedy Space Center, Florida, USA", l.getLocation());
		assertEquals("Fri Aug 07, 2020 05:12 UTC", l.getDate());
		assertEquals("Falcon 9 Block 5", l.getRocket());
		assertEquals("Starlink V1 L9", l.getPayload());
		assertEquals(50.0, l.getCost(), 0.001);
		assertEquals("Success", l.getStatus());
	}

	/**
	 * Purpose: A blank cost is stored as 0.0.
	 */
	@Test
	void blankCostBecomesZero() throws Exception
	{
		String path = writeCSV("1,1,NASA,\"SLC-41, Florida\",\"Thu Jul 30, 2020 11:50 UTC\","
				+ "Atlas V | Perseverance,StatusActive,,Success");

		CSVManager.loadFromCSV(path, db);

		assertEquals(0.0, db.getAllLaunches().get(0).getCost(), 0.001);
	}

	/**
	 * Purpose: A cost written with a comma, like "1,160.0", is read as 1160.0.
	 */
	@Test
	void costWithCommaIsParsed() throws Exception
	{
		String path = writeCSV("2,2,NASA,\"LC-39B, Florida\",\"Wed Nov 16, 2022 06:47 UTC\","
				+ "SLS | Artemis I,StatusActive,\"1,160.0\",Success");

		CSVManager.loadFromCSV(path, db);

		assertEquals(1160.0, db.getAllLaunches().get(0).getCost(), 0.001);
	}

	/**
	 * Purpose: A detail column with no " | " becomes the rocket name, and the payload is "Unknown".
	 */
	@Test
	void rowWithoutPayloadSeparatorUsesUnknownPayload() throws Exception
	{
		String path = writeCSV("3,3,ISRO,\"Sriharikota, India\",\"Mon Jan 01, 2023 00:00 UTC\","
				+ "PSLV,StatusActive,30.0,Success");

		CSVManager.loadFromCSV(path, db);

		assertEquals("PSLV", db.getAllLaunches().get(0).getRocket());
		assertEquals("Unknown", db.getAllLaunches().get(0).getPayload());
	}

	/**
	 * Purpose: Rows with too few fields or a non-number cost are skipped, and the good row still loads.
	 */
	@Test
	void badRowsAreSkippedAndGoodRowsStillLoad() throws Exception
	{
		String path = writeCSV(
				"only,three,fields",
				"4,4,SpaceX,\"Boca Chica, TX\",\"Tue Feb 02, 2021 00:00 UTC\","
						+ "Starship SN9 | Flight Test,StatusActive,abc,Failure",
				"5,5,SpaceX,\"LC-39A, Florida\",\"Sat May 30, 2020 19:22 UTC\","
						+ "Falcon 9 | Demo-2,StatusActive,50.0,Success");

		CSVManager.loadFromCSV(path, db);

		assertEquals(1, db.getAllLaunches().size());
		assertEquals("Success", db.getAllLaunches().get(0).getStatus());
	}

	/**
	 * Purpose: A file with only the header row adds no launches.
	 */
	@Test
	void headerOnlyFileLoadsNothing() throws Exception
	{
		String path = writeCSV();

		CSVManager.loadFromCSV(path, db);

		assertEquals(0, db.getAllLaunches().size());
	}

	/**
	 * Purpose: Loading a file that does not exist throws FileNotFoundException.
	 */
	@Test
	void missingFileThrowsFileNotFoundException()
	{
		assertThrows(FileNotFoundException.class,
				() -> CSVManager.loadFromCSV("no_such_file.csv", db));
	}
	
	/**
	 * Purpose: Builds a small list of two launches to export.
	 * @return A new list of sample launches.
	 */
	private ArrayList<Launch> sampleLaunches()
	{
		ArrayList<Launch> list = new ArrayList<Launch>();
		list.add(new Launch("2020-05-30", "SpaceX", "Falcon 9", "Success",
				"LC-39A, KSC", 50.0, "Crew Dragon Demo-2"));
		list.add(new Launch("2021-02-02", "SpaceX", "Starship SN9", "Failure",
				"Boca Chica, TX", 2.0, "Flight Test"));
		return list;
	}

	/**
	 * Purpose: Exporting writes each launch on its own line using toString.
	 */
	@Test
	void exportWritesOneLinePerLaunch() throws Exception
	{
		ArrayList<Launch> list = sampleLaunches();
		String path = tempDir.resolve("export.txt").toString();

		boolean saved = CSVManager.exportToFile(list, path);

		assertTrue(saved);
		List<String> lines = Files.readAllLines(Path.of(path));
		assertEquals(2, lines.size());
		assertEquals(list.get(0).toString(), lines.get(0));
		assertEquals(list.get(1).toString(), lines.get(1));
	}

	/**
	 * Purpose: Exporting to the same file twice replaces the old contents.
	 */
	@Test
	void exportTwiceOverwritesInsteadOfAppending() throws Exception
	{
		String path = tempDir.resolve("export.txt").toString();

		// First export: two launches
		CSVManager.exportToFile(sampleLaunches(), path);

		// Second export: just one launch
		ArrayList<Launch> smaller = new ArrayList<Launch>();
		smaller.add(sampleLaunches().get(1));
		CSVManager.exportToFile(smaller, path);

		// File should hold only the second export
		List<String> lines = Files.readAllLines(Path.of(path));
		assertEquals(1, lines.size());
		assertEquals(smaller.get(0).toString(), lines.get(0));
	}

	/**
	 * Purpose: Exporting into a folder that does not exist returns false.
	 */
	@Test
	void exportToInvalidPathReturnsFalse()
	{
		// The folder "no_such_folder" does not exist, so the file cannot be created
		String badPath = tempDir.resolve("no_such_folder").resolve("export.txt").toString();

		assertFalse(CSVManager.exportToFile(sampleLaunches(), badPath));
	}

	/**
	 * Purpose: Exporting an empty list still succeeds and creates an empty file.
	 */
	@Test
	void exportEmptyListCreatesEmptyFile() throws Exception
	{
		String path = tempDir.resolve("empty.txt").toString();

		boolean saved = CSVManager.exportToFile(new ArrayList<Launch>(), path);

		assertTrue(saved);
		assertEquals(0, Files.readAllLines(Path.of(path)).size());
	}

	/**
	 * Purpose: A null list or a null file name returns false instead of crashing.
	 */
	@Test
	void exportNullListOrFileNameReturnsFalse()
	{
		String path = tempDir.resolve("null.txt").toString();

		assertFalse(CSVManager.exportToFile(null, path));
		assertFalse(CSVManager.exportToFile(sampleLaunches(), null));
	}
}
