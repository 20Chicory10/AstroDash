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
* Oracle. (n.d.). How to Write a List Selection Listener. The Java Tutorials.
* https://docs.oracle.com/javase/tutorial/uiswing/events/listselectionlistener.html
*
* Version: 2026-12-16
*/

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

/**
 * Purpose: The responsibility of AppController is to respond to the user's actions in
 * the dashboard: changing a filter updates the table, selecting a row fills the details
 * panel, and the export button saves the launches currently shown to a text file.
 *
 * AppController is-a ActionListener and is-a ListSelectionListener (implements two interfaces)
 * AppController has-a LaunchDatabase (the model) and has-a DashboardFrame (the view)
 * AppController is the controller in the MVC design
 */
public class AppController implements ActionListener, ListSelectionListener
{
	/** The model: every loaded launch. */
	private LaunchDatabase db;
	/** The view: the dashboard window. */
	private DashboardFrame frame;

	/**
	 * The launches currently shown in the table, in table order, so a selected row
	 * number can be turned back into its Launch object.
	 */
	private ArrayList<Launch> shownLaunches;

	/**
	 * Purpose: Connects the controller to the model and the view, registers it as the
	 * listener for the view's controls, and fills the table with every launch.
	 * @param db The database of launches to show.
	 * @param frame The dashboard window to control.
	 */
	public AppController(LaunchDatabase db, DashboardFrame frame)
	{
		this.db = db;
		this.frame = frame;
		shownLaunches = new ArrayList<Launch>();

		frame.addActionListener(this);
		frame.addRowSelectionListener(this);
		applyFilters();
	}

	/**
	 * Purpose: Handles the filter dropdowns and the export button.
	 * @param e The event, whose action command says which control sent it.
	 */
	@Override
	public void actionPerformed(ActionEvent e)
	{
		if (DashboardFrame.FILTER_COMMAND.equals(e.getActionCommand()))
		{
			applyFilters();
		}
		else if (DashboardFrame.EXPORT_COMMAND.equals(e.getActionCommand()))
		{
			exportShownLaunches();
		}
	}

	/**
	 * Purpose: Shows the details of the launch in the selected row, or clears the
	 * details panel if no row is selected.
	 * @param e The selection event from the table.
	 */
	@Override
	public void valueChanged(ListSelectionEvent e)
	{
//		Ignore the in-between events while the user is still dragging the selection
		if (e.getValueIsAdjusting())
		{
			return;
		}

		int row = frame.getSelectedRow();
		if (row >= 0 && row < shownLaunches.size())
		{
			frame.showDetails(shownLaunches.get(row));
		}
		else
		{
			frame.clearDetails();
		}
	}

	/**
	 * Purpose: Filters the launches by the two dropdown choices together and shows
	 * the result in the table. The details panel is cleared because the old selection
	 * is gone.
	 */
	private void applyFilters()
	{
		shownLaunches = db.filter(frame.getSelectedOrg(), frame.getSelectedStatus());
		frame.showLaunches(db.getLaunchesAsArray(shownLaunches));
		frame.clearDetails();
	}

	/**
	 * Purpose: Asks the user for a file name and writes the launches currently shown
	 * in the table to it, then tells the user whether the save worked.
	 */
	private void exportShownLaunches()
	{
		if (shownLaunches.isEmpty())
		{
			frame.showMessage("There are no launches to export with the current filters.", true);
			return;
		}

		String path = frame.askForExportFile();
		if (path == null)
		{
			return; // the user cancelled
		}

		if (CSVManager.exportToFile(shownLaunches, path))
		{
			frame.showMessage("Saved " + shownLaunches.size() + " launches to " + path, false);
		}
		else
		{
			frame.showMessage("Could not save to " + path, true);
		}
	}
}
