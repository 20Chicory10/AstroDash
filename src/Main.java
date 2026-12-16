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
* Oracle. (n.d.). Initial Threads. The Java Tutorials.
* https://docs.oracle.com/javase/tutorial/uiswing/concurrency/initial.html
*
* Version: 2026-12-16
*/

import java.io.FileNotFoundException;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Purpose: The responsibility of Main is to start AstroDash: it loads the launch CSV
 * into a LaunchDatabase, then builds the dashboard window and its controller.
 *
 * Main is-a Object
 * Main uses CSVManager, LaunchDatabase, DashboardFrame, and AppController (program entry point)
 */
public class Main
{
	/**
	 * Purpose: Prevents Main objects from being created; Main only holds the main method.
	 */
	private Main()
	{
	}

	/**
	 * The launch dataset, read from the project folder.
	 */
	private static final String DATA_FILE = "Space_Corrected.csv";

	/**
	 * Purpose: Loads the launch data and opens the dashboard. If the CSV file cannot be
	 * found, an error message is shown and the program ends.
	 * @param args Command-line arguments (not used).
	 */
	public static void main(String[] args)
	{
		LaunchDatabase db = new LaunchDatabase();

		try
		{
			CSVManager.loadFromCSV(DATA_FILE, db);
		}
		catch (FileNotFoundException e)
		{
			JOptionPane.showMessageDialog(null,
					"Could not find the launch data file " + DATA_FILE
					+ ".\nMake sure it is in the project folder.",
					"AstroDash", JOptionPane.ERROR_MESSAGE);
			return;
		}

//		Swing components should be created on the Event Dispatch Thread
		SwingUtilities.invokeLater(() ->
		{
			DashboardFrame frame = new DashboardFrame(db.getDistinctOrgs(), db.getDistinctStatuses());
			new AppController(db, frame);
			frame.setVisible(true);
		});
	}
}
