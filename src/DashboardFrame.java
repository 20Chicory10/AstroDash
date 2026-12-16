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
* * MadProgrammer. (2013, April 14). Answer to "BorderLayout SOUTHEAST?" [Online forum post].
* Stack Overflow. https://stackoverflow.com/questions/15997099/borderlayout-southeast
*
* Version: 2026-12-09
*/

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;

/**
 * Purpose: The reponsibility of DashboardFrame is ...
 *
 * DashboardFrame is-a ...
 * DashboardFrame is ...
 */
public class DashboardFrame extends JFrame
{
	
	public DashboardFrame(LaunchDatabase db, ArrayList<String> orgs, ArrayList<String> statuses)
	{
		this.setTitle("AstroDash");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setVisible(true);
		
		this.setLayout(new BorderLayout());
		
		
//		North Filters Panel
		
		JPanel filters = new JPanel();
		
		JLabel orgFilterLabel = new JLabel("Org: ", SwingConstants.RIGHT);
		JLabel statusFilterLabel = new JLabel("Status: ", SwingConstants.RIGHT);
		orgs.add(0, "All");
		JComboBox<String> orgComboBox = new JComboBox<>(orgs.toArray(new String[0]));	
		statuses.add(0, "All");
		JComboBox<String> statusComboBox = new JComboBox<>(statuses.toArray(new String[0]));
		
		filters.setLayout(new GridLayout(1, 4));
		filters.add(orgFilterLabel);
		filters.add(orgComboBox);
		filters.add(statusFilterLabel);
		filters.add(statusComboBox);

//		Center Table Panel
		
		String[] columns = {"Date", "Org", "Rocket", "Status"};
		String[][] data = db.getLaunchesAsArray(db.getAllLaunches());
		
		JTable launchTable = new JTable(data, columns);
		JScrollPane table = new JScrollPane(launchTable);
		
//		East Details Panel
		
		JPanel details = new JPanel();
		details.setLayout(new BorderLayout());
		JPanel detailPanel = new JPanel();
		detailPanel.setLayout(new GridLayout(4,2));
		
		JLabel locationValue = new JLabel("-");
		JLabel payloadValue = new JLabel("-");
		JLabel statusValue = new JLabel("-");
		JLabel costValue = new JLabel("-");
		
		detailPanel.add(new JLabel("Location:"));
		detailPanel.add(locationValue);
		detailPanel.add(new JLabel("Payload:"));
		detailPanel.add(payloadValue);
		detailPanel.add(new JLabel("Status:"));
		detailPanel.add(statusValue);
		detailPanel.add(new JLabel("Cost:"));
		detailPanel.add(costValue);
		
		details.add(new JLabel("Details"), BorderLayout.NORTH);
		details.add(detailPanel, BorderLayout.CENTER);
		
//		South East Export Button (Layout approach from MadProgrammer on Stack Overflow (see References))
		
		JPanel export = new JPanel();
		export.setLayout(new BorderLayout());
		JPanel east = new JPanel();
		
		JButton exportButton = new JButton("Export Launch Data");
		
		east.add(exportButton);
		export.add(east, BorderLayout.EAST);
		
//		Assemble Panels Into Main Frame
		
		this.add(filters, BorderLayout.NORTH);
		this.add(table, BorderLayout.CENTER);
		this.add(details, BorderLayout.EAST);
		this.add(export, BorderLayout.SOUTH);
		
		pack();
	}
}
