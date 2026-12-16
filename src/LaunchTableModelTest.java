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

import org.junit.jupiter.api.Test;

/**
 * Purpose: The responsibility of LaunchTableModelTest is to verify that the table model
 * uses the shared column names, replaces its rows, and never allows a cell to be edited.
 *
 * LaunchTableModelTest is-a Object
 * LaunchTableModelTest uses LaunchTableModel (the object under test)
 */
class LaunchTableModelTest
{
	/**
	 * Purpose: A new model has the four columns from LaunchDatabase and no rows.
	 */
	@Test
	void newModelHasColumnsAndNoRows()
	{
		LaunchTableModel model = new LaunchTableModel();

		assertEquals(LaunchDatabase.COLUMN_NAMES.length, model.getColumnCount());
		assertEquals("Date", model.getColumnName(0));
		assertEquals(0, model.getRowCount());
	}

	/**
	 * Purpose: setRows replaces the old rows instead of adding to them.
	 */
	@Test
	void setRowsReplacesRows()
	{
		LaunchTableModel model = new LaunchTableModel();
		model.setRows(new String[][] {{"d1", "o1", "r1", "s1"}, {"d2", "o2", "r2", "s2"}});
		model.setRows(new String[][] {{"d3", "o3", "r3", "s3"}});

		assertEquals(1, model.getRowCount());
		assertEquals("r3", model.getValueAt(0, 2));
		assertEquals(LaunchDatabase.COLUMN_NAMES.length, model.getColumnCount());
	}

	/**
	 * Purpose: No cell in the table can be edited.
	 */
	@Test
	void cellsAreNotEditable()
	{
		LaunchTableModel model = new LaunchTableModel();
		model.setRows(new String[][] {{"d1", "o1", "r1", "s1"}});

		for (int col = 0; col < model.getColumnCount(); col++)
		{
			assertFalse(model.isCellEditable(0, col));
		}
	}
}
