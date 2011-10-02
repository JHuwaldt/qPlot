
import java.awt.BorderLayout;
import javax.swing.*;
import javax.swing.event.ListSelectionListener;
import javax.swing.event.ListSelectionEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;

import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.plot.XYPlot;

import jahuwaldt.swing.MainApp;
import jahuwaldt.js.datareader.*;


/**
*  An application window that displays a quick plot of
*  the data contained in a DataSet made up of DataCase
*  objects containing the same set of ArrayParam objects
*  and includes a list of pre-defined plots.
*  This allows "overlay" plots of identical parameters from
*  different "runs" or cases.
*
*  <p>  Modified by:  Joseph A. Huwaldt    </p>
*
*  @author    Joseph A. Huwaldt    Date:  September 3, 2011
*  @version   October 2, 2011
**/
@SuppressWarnings("serial")
public class PlotDefPlotWindow extends PlotWindow {

	//	The list of plot definitions from the user.
	private final PlotDefinitionList _plotDefs;
	
	//	Mapping of plot definitions to parameter database index numbers.
	private final Map<String,Integer> _varName2Index = new HashMap<String, Integer>();
	
	//	The JList containing the plot definitions.
	private JList _plotDefsJList = null;
	

	/**
	*  Creates a new instance of a data plot window using the
	*  specified list of data arrays.
	*
	*  @param  title  Title of the window.
	*  @param  app    Reference to the main application object for this program.
	*  @param  data   A DataCase containing the cases to be plotted (all cases must have the
	*                 same set of parameters).
	*  @param  plotDefs A list of plot definitions.
	*  @throws IllegalArgumentException if the input data set can not be plotted.
	**/
	public PlotDefPlotWindow( String title, MainApp app, DataCase data, PlotDefinitionList plotDefs )
						throws NoSuchMethodException, IllegalArgumentException {
		super( title, app, data);
		
		//	Assign class variables.
		_plotDefs = plotDefs;
		
		initialize(data);
	}
	
	/**
	*  Creates a new instance of a data plot window using the
	*  specified list of data arrays.
	*
	*  @param  title  Title of the window.
	*  @param  app    Reference to the main application object for this program.
	*  @param  data   DataSet containing the cases to be plotted (all cases must have the
	*                 same set of parameters).
	*  @param  plotDefs A list of plot definitions.
	*  @throws IllegalArgumentException if the input data set can not be plotted.
	**/
	public PlotDefPlotWindow( String title, MainApp app, DataSet data, PlotDefinitionList plotDefs )
						throws NoSuchMethodException, IllegalArgumentException {
		super( title, app, data);
		
		//	Assign class variables.
		_plotDefs = plotDefs;
		
		initialize(data.get(0));
	}
	
	/**
	*  Used to initialize this plot window.
	**/
	private void initialize(DataCase sampleCase) throws NoSuchMethodException, IllegalArgumentException {
		
		if (_plotDefs.size() > 0) {
			//	Layout the plot window.
			layoutWindow();
			
			//	Map the plot definitions to index numbers in the parameter database.
			int size = _plotDefs.size();
			for (int i = 0; i < size; ++i) {
				String name = _plotDefs.get(i).independentName;;
				int idx = sampleCase.getIndexFromName(name);
				if (idx >= 0)
					_varName2Index.put(name, new Integer(idx));
					
				name = _plotDefs.get(i).dependentName;
				idx = sampleCase.getIndexFromName(name);
				if (idx >= 0)
					_varName2Index.put(name, new Integer(idx));
			}
			
			//	Set the plot to the 1st plot defintiion.
			handlePlotChange(0, false);
		}
	}
	
	/**
	*  Method that lays out the contents of this window.
	**/
	private void layoutWindow() throws NoSuchMethodException {
	
		//	Create a list from the plot definitions.
		int size = _plotDefs.size();
		String[] labels = new String[size];
		for (int i=0; i < size; ++i)
			labels[i] = _plotDefs.get(i).getListLabel();
		
		_plotDefsJList = new JList(labels);
		_plotDefsJList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		_plotDefsJList.setVisibleRowCount(1);
		_plotDefsJList.setLayoutOrientation(JList.HORIZONTAL_WRAP);
		_plotDefsJList.setPrototypeCellValue("<html><center>Longish Name<br>vs.<br>Longish Name</center></html>");
		_plotDefsJList.setSelectedIndex(0);
		_plotDefsJList.addListSelectionListener(new ListSelectionListener() {
			public void valueChanged(ListSelectionEvent e) {
				if (e.getValueIsAdjusting() == false) {
					JList list = (JList)e.getSource();
					int idx = list.getSelectedIndex();
					if (idx >= 0) {
						//	Change plot to the selected parameters.
						handlePlotChange(list.getSelectedIndex(), true);
					}
				}
			}
		});
		
		//	Put the list in a scroll pane.
		JScrollPane listScroller = new JScrollPane(_plotDefsJList);
		listScroller.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
		listScroller.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
		
		//	Create a panel to contain the plot definition list.
		Box listPanel = Box.createHorizontalBox();
		listPanel.setAlignmentX(Box.LEFT_ALIGNMENT);
		listPanel.setBorder(BorderFactory.createEmptyBorder(4,15,4,15));
		ResourceBundle resBundle = _app.getResourceBundle();
		JLabel label = new JLabel(resBundle.getString("plotDefListLabel"), JLabel.RIGHT);
		listPanel.add(label);
		listPanel.add(listScroller);
		
		//	Add the list panel to the top of the center panel (so it is above the plot).
		listPanel.add(Box.createGlue());
		_centerPanel.add(listPanel, BorderLayout.NORTH);
		
	}
	
	//	Used to hold a single index being passed to the setDependents() method.
	private final int[] _indicies = new int[1];
	
	/**
	*  Method that deals with the user changing which plot definition is being plotted.
	*
	*  @param plotDefIndex  The index into the list of plot definitions.
	*  @param reportErrors  Set to <code>true</code> to report errors to the user or
	*                       <code>false</code> to silently ignore errors.
	**/
	private void handlePlotChange(int plotDefIndex, boolean reportErrors) {
		
		//	Get the index to the independent variable.
		String name = _plotDefs.get(plotDefIndex).independentName;
		Integer i = _varName2Index.get(name);
		if (i == null)	{
			if (reportErrors)
				JOptionPane.showMessageDialog( this,
								"The independent parameter for this plot, \"" + name + "\", does not exist!",
								"Missing Independent Data",
								JOptionPane.ERROR_MESSAGE );
			_plotDefsJList.clearSelection();
			return;
		}
		int indepIndex = i.intValue();
		
		//	Get the index to the dependent variable.
		name = _plotDefs.get(plotDefIndex).dependentName;
		i = _varName2Index.get(name);
		if (i == null)	{
			if (reportErrors)
				JOptionPane.showMessageDialog( this,
								"The dependent parameter for this plot, \"" + name + "\", does not exist!",
								"Missing Dependent Data",
								JOptionPane.ERROR_MESSAGE );
			_plotDefsJList.clearSelection();
			return;
		}
		_indicies[0] = i.intValue();
		
		//	Change the plotted data.
		setIndependent(indepIndex);
		setDependents(_indicies);
		regeneratePlot();
		
		//	Change the chart title.
		ChartPanel chartPanel = getChartPanel();
		JFreeChart chart = chartPanel.getChart();
		chart.setTitle(_plotDefs.get(plotDefIndex).title);
		
		//	Change the axis labels.
		XYPlot xyplot = chart.getXYPlot();
		ValueAxis axis = xyplot.getDomainAxis();
		axis.setLabel(_plotDefs.get(plotDefIndex).independentDesc);
		axis = xyplot.getRangeAxis();
		axis.setLabel(_plotDefs.get(plotDefIndex).dependentDesc);
		
	}
	
	/**
	*  Method called whenever the user changes the selection of plotted parameters.
	*  This implementation clears any selection in the plot definitions list.
	**/
	protected void notifySelectionChanged() {
		if (_plotDefsJList != null) {
			_plotDefsJList.clearSelection();
			getChartPanel().getChart().setTitle((String)null);
		}
	}

}

