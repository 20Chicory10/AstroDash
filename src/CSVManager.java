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

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Purpose: The responsibility of CSVManager is to read launch data from a CSV file
 * into a LaunchDatabase and to write lists of launches out to a text file.
 *
 * CSVManager is-a Object
 * CSVManager is a file I/O utility that uses LaunchDatabase and Launch
 */
public class CSVManager
{
	/**
	 * Purpose: Prevents CSVManager objects from being created. Every method is
	 * static, so the class is used as CSVManager.loadFromCSV(...) instead.
	 */
	private CSVManager()
	{
	}
	
	/**
	 * Purpose: Reads a launch CSV file and adds each valid row to the database.
	 * Rows that are malformed (too few fields or an unreadable cost) are skipped.
	 * @param fileName The path of the CSV file.
	 * @param db The LaunchDatabase to fill.
	 * @throws FileNotFoundException if the file does not exist.
	 */
	public static void loadFromCSV(String fileName, LaunchDatabase db) throws FileNotFoundException
	{
		Scanner fileScanner = new Scanner(new File(fileName));

		try
		{
//			Skip the header row (guarded in case the file is empty)
			if (fileScanner.hasNextLine())
			{
				fileScanner.nextLine(); // skips the header row
			}

//			Read the rest of the file one row at a time
			while (fileScanner.hasNextLine())
			{
				String line = fileScanner.nextLine();
				String[] fields = splitCSVLine(line);

//				Inner try/catch so one bad row is skipped instead of stopping the whole load
				try
				{
//					Pick out the needed columns (indexes 0 and 1 are row numbers and are ignored)
					String org = fields[2].trim();
					String location = fields[3].trim();
					String date = fields[4].trim();
					String detail = fields[5].trim();
					String status = fields[8].trim();

					// The detail column looks like "Falcon 9 Block 5 | Starlink V1 L9"
//					Split it into rocket (before the bar) and payload (after the bar)
					String rocket = detail;
					String payload = "Unknown";
					int bar = detail.indexOf(" | ");
					if (bar != -1)
					{
						rocket = detail.substring(0, bar).trim();
						payload = detail.substring(bar + 3).trim();
					}

					// Cost can be blank or contain commas like "1,160.0"
//					Remove commas before parsing; a blank cost defaults to 0.0
					String costText = fields[7].trim().replace(",", "");
					double cost = 0.0;
					if (!costText.isEmpty())
					{
						cost = Double.parseDouble(costText);
					}

					db.addLaunch(new Launch(date, org, rocket, status, location, cost, payload));
				}
				catch (ArrayIndexOutOfBoundsException | NumberFormatException e)
				{
//					Too few fields or a cost that is not a number
					System.err.println("Skipping bad row: " + line);
				}
			}
		}
		finally
		{
//			Always close the Scanner, even if something goes wrong
			fileScanner.close();
		}
	}
	
	/**
	 * Purpose: Splits one CSV line into fields, ignoring commas inside quotes.
	 * @param line One line of the CSV file.
	 * @return The fields of the line, with the surrounding quotes removed.
	 */
	private static String[] splitCSVLine(String line)
	{
		ArrayList<String> fields = new ArrayList<String>();
		StringBuilder current = new StringBuilder(); // the field being built
		boolean insideQuotes = false; // true while between a pair of quotes

//		Go through the line one character at a time
		for (int i = 0; i < line.length(); i++)
		{
			char c = line.charAt(i);

			if (c == '"')
			{
				insideQuotes = !insideQuotes; // quote itself is not kept
			}
			else if (c == ',' && !insideQuotes) 
			{
				fields.add(current.toString()); // field finished
				current = new StringBuilder();
			}
			else
			{
//				Normal character, or a comma inside quotes: part of the current field
				current.append(c);
			}
		}
		fields.add(current.toString()); // last field has no comma after it

		return fields.toArray(new String[0]);
	}
	
	/**
	 * Purpose: Writes a list of launches to a text file, one launch per line.
	 * If the file already exists, it is overwritten. If the list or file name is
	 * null, or the file cannot be written, nothing is saved and false is returned.
	 * @param list The Launch objects to write.
	 * @param filename The path of the text file to write to.
	 * @return true if the file was written successfully, false otherwise.
	 */
	public static boolean exportToFile(ArrayList<Launch> list, String filename)
	{
//		Nothing to write, or nowhere to write it
		if (list == null || filename == null)
		{
			return false;
		}


//		Declared before the try so the finally block can see it
		PrintWriter outputFileWriter = null;
		try
		{
//			No 'true' in FileWriter, so each export replaces the old file
			outputFileWriter = new PrintWriter(new FileWriter(new File(filename)));	
			for(int i = 0; i < list.size(); i++)
			{
				outputFileWriter.println(list.get(i)); // uses Launch's toString
			}
			return true;
		}
		catch (IOException e)
		{
//			Bad path or unwritable file
			System.err.println("Can't write to file " + e);
			return false;
		}
		finally
		{
//			Close the writer if it was opened, even if an error happened
			if (outputFileWriter != null)
			{
				outputFileWriter.close();				
			}
		}
	}
}