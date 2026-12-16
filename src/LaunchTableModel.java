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
* Oracle. (n.d.). How to Use Tables. The Java Tutorials.
* https://docs.oracle.com/javase/tutorial/uiswing/components/table.html
*
* Version: 2026-12-16
*/

import javax.swing.table.DefaultTableModel;

/**
 * Purpose: The responsibility of LaunchTableModel is to hold the rows shown in the
 * launch table and to make every cell read-only, so the user can select rows but
 * cannot type over the launch data.
 *
 * LaunchTableModel is-a DefaultTableModel (inheritance: it overrides isCellEditable)
 * LaunchTableModel is used by DashboardFrame as the model of its JTable
 */
public class LaunchTableModel extends DefaultTableModel
{
	/** Version number for serialization (required for DefaultTableModel subclasses). */
	private static final long serialVersionUID = 1L;

	/**
	 * Purpose: Constructs an empty table model with the columns from
	 * LaunchDatabase.COLUMN_NAMES.
	 */
	public LaunchTableModel()
	{
		super(LaunchDatabase.COLUMN_NAMES, 0);
	}

	/**
	 * Purpose: Replaces every row in the table with the given rows.
	 * @param rows The new table rows, one String[] per launch (from getLaunchesAsArray).
	 */
	public void setRows(String[][] rows)
	{
		setDataVector(rows, LaunchDatabase.COLUMN_NAMES);
	}

	/**
	 * Purpose: Overrides DefaultTableModel so that no cell can be edited.
	 * @param row The row of the cell.
	 * @param column The column of the cell.
	 * @return false, always.
	 */
	@Override
	public boolean isCellEditable(int row, int column)
	{
		return false;
	}
}
