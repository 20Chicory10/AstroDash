/**
* Lead Author(s):
* @author Clementine Cota
* 
* References:
* Morelli, R., & Walde, R. (2016).
* Java, Java, Java: Object-Oriented Problem Solving
* https://open.umn.edu/opentextbooks/textbooks/java-java-java-object-oriented-problem-solving
* 
* Version: 2026-12-02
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

class CSVManagerTest
{
	@TempDir
	Path tempDir;

	private LaunchDatabase db;
	private static final String HEADER =
			"Unnamed: 0,Unnamed: 0.1,Company Name,Location,Datum,Detail,Status Rocket,Rocket,Status Mission";

	@BeforeEach
	void setUp()
	{
		db = new LaunchDatabase();
	}

	// Writes the header plus the given rows to a temp CSV and returns its path
	private String writeCSV(String... rows) throws Exception
	{
		ArrayList<String> lines = new ArrayList<String>();
		lines.add(HEADER);
		lines.addAll(Arrays.asList(rows));
		File file = tempDir.resolve("test.csv").toFile();
		Files.write(file.toPath(), lines);
		return file.getPath();
	}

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

	@Test
	void blankCostBecomesZero() throws Exception
	{
		String path = writeCSV("1,1,NASA,\"SLC-41, Florida\",\"Thu Jul 30, 2020 11:50 UTC\","
				+ "Atlas V | Perseverance,StatusActive,,Success");

		CSVManager.loadFromCSV(path, db);

		assertEquals(0.0, db.getAllLaunches().get(0).getCost(), 0.001);
	}

	@Test
	void costWithCommaIsParsed() throws Exception
	{
		String path = writeCSV("2,2,NASA,\"LC-39B, Florida\",\"Wed Nov 16, 2022 06:47 UTC\","
				+ "SLS | Artemis I,StatusActive,\"1,160.0\",Success");

		CSVManager.loadFromCSV(path, db);

		assertEquals(1160.0, db.getAllLaunches().get(0).getCost(), 0.001);
	}

	@Test
	void rowWithoutPayloadSeparatorUsesUnknownPayload() throws Exception
	{
		String path = writeCSV("3,3,ISRO,\"Sriharikota, India\",\"Mon Jan 01, 2023 00:00 UTC\","
				+ "PSLV,StatusActive,30.0,Success");

		CSVManager.loadFromCSV(path, db);

		assertEquals("PSLV", db.getAllLaunches().get(0).getRocket());
		assertEquals("Unknown", db.getAllLaunches().get(0).getPayload());
	}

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

	@Test
	void headerOnlyFileLoadsNothing() throws Exception
	{
		String path = writeCSV();

		CSVManager.loadFromCSV(path, db);

		assertEquals(0, db.getAllLaunches().size());
	}

	@Test
	void missingFileThrowsFileNotFoundException()
	{
		assertThrows(FileNotFoundException.class,
				() -> CSVManager.loadFromCSV("no_such_file.csv", db));
	}
	
	// Builds a small list of launches to export
	private ArrayList<Launch> sampleLaunches()
	{
		ArrayList<Launch> list = new ArrayList<Launch>();
		list.add(new Launch("2020-05-30", "SpaceX", "Falcon 9", "Success",
				"LC-39A, KSC", 50.0, "Crew Dragon Demo-2"));
		list.add(new Launch("2021-02-02", "SpaceX", "Starship SN9", "Failure",
				"Boca Chica, TX", 2.0, "Flight Test"));
		return list;
	}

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

	@Test
	void exportToInvalidPathReturnsFalse()
	{
		// The folder "no_such_folder" does not exist, so the file cannot be created
		String badPath = tempDir.resolve("no_such_folder").resolve("export.txt").toString();

		assertFalse(CSVManager.exportToFile(sampleLaunches(), badPath));
	}

	@Test
	void exportEmptyListCreatesEmptyFile() throws Exception
	{
		String path = tempDir.resolve("empty.txt").toString();

		boolean saved = CSVManager.exportToFile(new ArrayList<Launch>(), path);

		assertTrue(saved);
		assertEquals(0, Files.readAllLines(Path.of(path)).size());
	}

	@Test
	void exportNullListOrFileNameReturnsFalse()
	{
		String path = tempDir.resolve("null.txt").toString();

		assertFalse(CSVManager.exportToFile(null, path));
		assertFalse(CSVManager.exportToFile(sampleLaunches(), null));
	}
}
