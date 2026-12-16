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
* MadProgrammer. (2013, April 14). Answer to "BorderLayout SOUTHEAST?" [Online forum post].
* Stack Overflow. https://stackoverflow.com/questions/15997099/borderlayout-southeast
*
* Oracle. (n.d.). How to Use File Choosers. The Java Tutorials.
* https://docs.oracle.com/javase/tutorial/uiswing/components/filechooser.html
*
* Version: 2026-12-16
*/

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.ListSelectionListener;

/**
 * Purpose: The responsibility of DashboardFrame is to display the AstroDash window:
 * the organization and status filters (north), the launch table (center), the
 * mission details panel (east), and the export button with a launch count (south).
 * It only displays data and reports user actions; AppController decides what happens.
 *
 * DashboardFrame is-a JFrame (inheritance)
 * DashboardFrame has-a LaunchTableModel, JTable, two JComboBoxes, and a JButton (composition)
 * DashboardFrame is the view in the MVC design and is controlled by AppController
 */
public class DashboardFrame extends JFrame
{
	/** Version number for serialization (required for JFrame subclasses). */
	private static final long serialVersionUID = 1L;

	/**
	 * Action command sent by both filter dropdowns when the user changes a choice.
	 */
	public static final String FILTER_COMMAND = "filter";

	/**
	 * Action command sent by the export button.
	 */
	public static final String EXPORT_COMMAND = "export";

	/**
	 * Titles of the rows in the details panel, in the order showDetails fills them.
	 */
	private static final String[] DETAIL_TITLES =
		{"Date", "Organization", "Rocket", "Location", "Payload", "Status", "Cost"};

	/**
	 * Text shown in the details panel when no launch is selected.
	 */
	private static final String NO_VALUE = "-";

	/** The Org dropdown. */
	private JComboBox<String> orgFilter;
	/** The Status dropdown. */
	private JComboBox<String> statusFilter;
	/** The read-only model holding the table rows. */
	private LaunchTableModel tableModel;
	/** The table of launches. */
	private JTable launchTable;
	/** One value area in the details panel per entry in DETAIL_TITLES. */
	private JTextArea[] detailValues;
	/** Shows how many launches the table is showing. */
	private JLabel countLabel;
	/** The Export Launch Data button. */
	private JButton exportButton;

	/**
	 * Purpose: Builds the dashboard window. The dropdowns list "All" followed by the
	 * given organizations and statuses; the lists passed in are not changed.
	 * The table starts empty until AppController fills it, and the window is not
	 * shown until setVisible(true) is called.
	 * @param orgs The organizations to offer in the Org dropdown.
	 * @param statuses The statuses to offer in the Status dropdown.
	 */
	public DashboardFrame(ArrayList<String> orgs, ArrayList<String> statuses)
	{
		super("AstroDash");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLayout(new BorderLayout());

		add(buildFilterPanel(orgs, statuses), BorderLayout.NORTH);
		add(buildTablePanel(), BorderLayout.CENTER);
		add(buildDetailsPanel(), BorderLayout.EAST);
		add(buildBottomPanel(), BorderLayout.SOUTH);

		setPreferredSize(new Dimension(1000, 600));
		pack();
		setLocationRelativeTo(null); // center the window on the screen
	}

	/**
	 * Purpose: Builds the north panel with the Org and Status dropdowns.
	 * @param orgs The organizations for the Org dropdown.
	 * @param statuses The statuses for the Status dropdown.
	 * @return The finished filter panel.
	 */
	private JPanel buildFilterPanel(ArrayList<String> orgs, ArrayList<String> statuses)
	{
		orgFilter = createFilterBox(orgs);
		statusFilter = createFilterBox(statuses);

		JPanel filters = new JPanel(new GridLayout(1, 4, 8, 0));
		filters.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
		filters.add(new JLabel("Org: ", SwingConstants.RIGHT));
		filters.add(orgFilter);
		filters.add(new JLabel("Status: ", SwingConstants.RIGHT));
		filters.add(statusFilter);
		return filters;
	}

	/**
	 * Purpose: Creates one filter dropdown with "All" first, followed by the given values.
	 * The given list is copied, so the caller's list is not changed.
	 * @param values The values to list after "All".
	 * @return The new dropdown, with "All" selected.
	 */
	private JComboBox<String> createFilterBox(ArrayList<String> values)
	{
		ArrayList<String> choices = new ArrayList<String>(values);
		choices.add(0, LaunchDatabase.ALL);

		JComboBox<String> box = new JComboBox<String>(choices.toArray(new String[0]));
		box.setActionCommand(FILTER_COMMAND);
		return box;
	}

	/**
	 * Purpose: Builds the scrollable launch table in the center of the window.
	 * @return A scroll pane holding the table.
	 */
	private JScrollPane buildTablePanel()
	{
		tableModel = new LaunchTableModel();
		launchTable = new JTable(tableModel);
		launchTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		launchTable.getTableHeader().setReorderingAllowed(false);

//		Keep the column widths set below when setRows replaces the data
		launchTable.setAutoCreateColumnsFromModel(false);

//		Widths for Date, Org, Rocket, Status; the date column needs the most room
		int[] widths = {200, 110, 170, 120};
		for (int i = 0; i < widths.length; i++)
		{
			launchTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
		}
		return new JScrollPane(launchTable);
	}

	/**
	 * Purpose: Builds the east details panel: a title and one labeled, word-wrapped
	 * value for each entry in DETAIL_TITLES.
	 * @return The finished details panel.
	 */
	private JPanel buildDetailsPanel()
	{
		JPanel rows = new JPanel();
		rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));

		JLabel heading = new JLabel("Details");
		heading.setFont(heading.getFont().deriveFont(Font.BOLD, 16f));
		heading.setAlignmentX(Component.LEFT_ALIGNMENT);
		rows.add(heading);
		rows.add(Box.createVerticalStrut(8));

		detailValues = new JTextArea[DETAIL_TITLES.length];
		for (int i = 0; i < DETAIL_TITLES.length; i++)
		{
			detailValues[i] = addDetailRow(rows, DETAIL_TITLES[i]);
		}

//		BorderLayout.NORTH keeps the rows at the top instead of spreading them out
		JPanel details = new JPanel(new BorderLayout());
		details.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
		details.setPreferredSize(new Dimension(260, 0));
		details.add(rows, BorderLayout.NORTH);
		return details;
	}

	/**
	 * Purpose: Adds one detail row (a bold title above a value) to the details panel.
	 * The value is a read-only JTextArea so long payload names wrap onto more lines.
	 * @param panel The panel to add the row to.
	 * @param title The title of the row, for example "Payload".
	 * @return The value area, so it can be filled in later.
	 */
	private JTextArea addDetailRow(JPanel panel, String title)
	{
		JLabel titleLabel = new JLabel(title + ":");
		titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD));
		titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

		JTextArea value = new JTextArea(NO_VALUE);
		value.setEditable(false);
		value.setLineWrap(true);
		value.setWrapStyleWord(true);
		value.setOpaque(false);
		value.setFont(titleLabel.getFont().deriveFont(Font.PLAIN));
		value.setAlignmentX(Component.LEFT_ALIGNMENT);

		panel.add(titleLabel);
		panel.add(value);
		panel.add(Box.createVerticalStrut(8));
		return value;
	}

	/**
	 * Purpose: Builds the south panel: the launch count on the left and the export
	 * button in the bottom-right corner (layout approach from MadProgrammer, see References).
	 * @return The finished bottom panel.
	 */
	private JPanel buildBottomPanel()
	{
		countLabel = new JLabel(" ");
		exportButton = new JButton("Export Launch Data");
		exportButton.setActionCommand(EXPORT_COMMAND);

		JPanel bottom = new JPanel(new BorderLayout());
		bottom.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));
		bottom.add(countLabel, BorderLayout.WEST);
		bottom.add(exportButton, BorderLayout.EAST);
		return bottom;
	}

	/**
	 * Purpose: Registers a listener for both filter dropdowns and the export button.
	 * The listener can tell them apart with FILTER_COMMAND and EXPORT_COMMAND.
	 * @param listener The listener to notify (AppController).
	 */
	public void addActionListener(ActionListener listener)
	{
		orgFilter.addActionListener(listener);
		statusFilter.addActionListener(listener);
		exportButton.addActionListener(listener);
	}

	/**
	 * Purpose: Registers a listener that is notified when the selected table row changes.
	 * @param listener The listener to notify (AppController).
	 */
	public void addRowSelectionListener(ListSelectionListener listener)
	{
		launchTable.getSelectionModel().addListSelectionListener(listener);
	}

	/**
	 * Purpose: Returns the organization chosen in the Org dropdown.
	 * @return The chosen organization, or LaunchDatabase.ALL.
	 */
	public String getSelectedOrg()
	{
		return (String) orgFilter.getSelectedItem();
	}

	/**
	 * Purpose: Returns the status chosen in the Status dropdown.
	 * @return The chosen status, or LaunchDatabase.ALL.
	 */
	public String getSelectedStatus()
	{
		return (String) statusFilter.getSelectedItem();
	}

	/**
	 * Purpose: Returns the index of the selected table row.
	 * @return The selected row index, or -1 if no row is selected.
	 */
	public int getSelectedRow()
	{
		return launchTable.getSelectedRow();
	}

	/**
	 * Purpose: Replaces the rows in the table and updates the launch count.
	 * @param rows The rows to show, one per launch (from getLaunchesAsArray).
	 */
	public void showLaunches(String[][] rows)
	{
		tableModel.setRows(rows);
		countLabel.setText("Showing " + rows.length + " launches");
	}

	/**
	 * Purpose: Fills the details panel with every field of the given launch.
	 * A cost of 0 means the dataset had no cost listed for that launch.
	 * @param launch The launch to describe.
	 */
	public void showDetails(Launch launch)
	{
		String cost = "Not listed";
		if (launch.getCost() > 0)
		{
			cost = "$" + String.format("%.2f", launch.getCost()) + " million";
		}

//		Same order as DETAIL_TITLES
		String[] values = {launch.getDate(), launch.getOrg(), launch.getRocket(),
				launch.getLocation(), launch.getPayload(), launch.getStatus(), cost};
		for (int i = 0; i < values.length; i++)
		{
			detailValues[i].setText(values[i]);
		}
	}

	/**
	 * Purpose: Resets every value in the details panel to "-".
	 */
	public void clearDetails()
	{
		for (JTextArea value : detailValues)
		{
			value.setText(NO_VALUE);
		}
	}

	/**
	 * Purpose: Asks the user where to save the export, starting with launch_export.txt.
	 * @return The chosen file path, or null if the user cancelled.
	 */
	public String askForExportFile()
	{
		JFileChooser chooser = new JFileChooser();
		chooser.setDialogTitle("Export Launch Data");
		chooser.setSelectedFile(new File("launch_export.txt"));

		if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION)
		{
			return chooser.getSelectedFile().getPath();
		}
		return null;
	}

	/**
	 * Purpose: Shows a pop-up message to the user.
	 * @param message The text to show.
	 * @param isError true to show it as an error, false as information.
	 */
	public void showMessage(String message, boolean isError)
	{
		int type = JOptionPane.INFORMATION_MESSAGE;
		if (isError)
		{
			type = JOptionPane.ERROR_MESSAGE;
		}
		JOptionPane.showMessageDialog(this, message, "AstroDash", type);
	}

	/**
	 * Purpose: Selects a value in the Org dropdown, as if the user picked it.
	 * Used by AppControllerTest to drive the GUI.
	 * @param org The organization to select.
	 */
	void selectOrg(String org)
	{
		orgFilter.setSelectedItem(org);
	}

	/**
	 * Purpose: Selects a value in the Status dropdown, as if the user picked it.
	 * Used by AppControllerTest to drive the GUI.
	 * @param status The status to select.
	 */
	void selectStatus(String status)
	{
		statusFilter.setSelectedItem(status);
	}

	/**
	 * Purpose: Selects a table row, as if the user clicked it.
	 * Used by AppControllerTest to drive the GUI.
	 * @param row The index of the row to select.
	 */
	void selectRow(int row)
	{
		launchTable.setRowSelectionInterval(row, row);
	}

	/**
	 * Purpose: Returns the number of rows the table is showing.
	 * Used by AppControllerTest.
	 * @return The row count.
	 */
	int getRowCount()
	{
		return tableModel.getRowCount();
	}

	/**
	 * Purpose: Returns the text of one row of the details panel.
	 * Used by AppControllerTest.
	 * @param index The index into DETAIL_TITLES (0 = Date, 4 = Payload, 6 = Cost).
	 * @return The text currently shown for that detail.
	 */
	String getDetailText(int index)
	{
		return detailValues[index].getText();
	}
}
