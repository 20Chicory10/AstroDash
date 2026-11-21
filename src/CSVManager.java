/**
* Lead Author(s):
* @author Clem; student ID
* @author Full name; student ID
* <<Add additional lead authors here>>
*
* Other Contributors:
* Full name; student ID or contact information if not in class
* <<Add additional contributors (mentors, tutors, friends) here, with contact information>>
*
* References:
* Morelli, R., & Walde, R. (2016).
* Java, Java, Java: Object-Oriented Problem Solving
* https://open.umn.edu/opentextbooks/textbooks/java-java-java-object-oriented-problem-solving
*
* <<Add more references here>>
*
* Version: 2026-11-17
*/

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Purpose: The reponsibility of CSVManager is ...
 *
 * CSVManager is-a ...
 * CSVManager is ...
 */
public class CSVManager
{
	public CSVManager()
	{
	}
	
	/**
	 * Purpose: Reads a launch CSV file and adds each valid row to the database.
	 * @param fileName The path of the CSV file.
	 * @param db The LaunchDatabase to fill.
	 * @throws FileNotFoundException if the file does not exist.
	 */
	public static void loadFromCSV(String fileName, LaunchDatabase db) throws FileNotFoundException
	{
		Scanner fileScanner = new Scanner(new File(fileName));

		try
		{
			if (fileScanner.hasNextLine())
			{
				fileScanner.nextLine(); // skips the header row
			}

			while (fileScanner.hasNextLine())
			{
				String line = fileScanner.nextLine();
				String[] fields = splitCSVLine(line);

				try
				{
					String org = fields[2].trim();
					String location = fields[3].trim();
					String date = fields[4].trim();
					String detail = fields[5].trim();
					String status = fields[8].trim();

					// The detail column looks like "Falcon 9 Block 5 | Starlink V1 L9"
					String rocket = detail;
					String payload = "Unknown";
					int bar = detail.indexOf(" | ");
					if (bar != -1)
					{
						rocket = detail.substring(0, bar).trim();
						payload = detail.substring(bar + 3).trim();
					}

					// Cost can be blank or contain commas like "1,160.0"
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
					System.err.println("Skipping bad row: " + line);
				}
			}
		}
		finally
		{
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
		StringBuilder current = new StringBuilder();
		boolean insideQuotes = false;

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
				current.append(c);
			}
		}
		fields.add(current.toString()); // last field has no comma after it

		return fields.toArray(new String[0]);
	}
	
	public void exportToFile(ArrayList<Launch> list, String filename)
	{
		try
		{
			PrintWriter outputFileWriter = new PrintWriter(new FileWriter(new File(filename), true));	
			outputFileWriter.println(list);
			outputFileWriter.close();
		}
		catch (IOException | NullPointerException e)
		{
			System.err.println("Can't write to file " + e);
		}
	}
}
