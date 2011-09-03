
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.FileDialog;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.*;
import java.awt.print.PrinterJob;
import java.awt.print.PageFormat;
import java.awt.print.PrinterException;
import java.io.IOException;
import java.io.File;
import java.io.FilenameFilter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.*;
import java.net.URL;
import java.text.NumberFormat;
import java.text.DecimalFormat;
import java.awt.datatransfer.DataFlavor;
import java.awt.dnd.DnDConstants;
import java.awt.dnd.DropTarget;
import java.awt.dnd.DropTargetAdapter;
import java.awt.dnd.DropTargetDragEvent;
import java.awt.dnd.DropTargetDropEvent;

import javax.swing.*;
import javax.swing.event.*;
import javax.swing.border.*;
import javax.swing.text.DefaultEditorKit;
import javax.swing.text.Position;

import net.roydesign.app.QuitJMenuItem;
import net.roydesign.app.AboutJMenuItem;

import jahuwaldt.swing.*;
import jahuwaldt.js.datareader.*;
import jahuwaldt.io.ExtFilenameFilter;


/**
*  Main window for the qPlot program.  Most of the program
*  code is based here.
*
*  <p>  Modified by:  Joseph A. Huwaldt   </p>
*
*  @author  Joseph A. Huwaldt   Date: September 3, 2011
*  @version September 3, 2011
**/
public class MainWindow extends JFrame {

	//  Menu items for the File menu.
	private static final int kFileMenu = 0;
	
	//  Menu items for the Edit menu.
	private static final int kEditMenu = 1;
	private static final int kUndoItem = 0;
	private static final int kRedoItem = 1;
	private static final int kCutItem = 3;
	private static final int kCopyItem = 4;
	private static final int kPasteItem = 5;
	
	//  Reference to the main application object for this program.
	private final MainApp app;
	
	/**
	*  A count of the number of instances of the application window that have been opened.
	**/
	private static int instanceCount = 0;
	
	// The list of runs shown in the GUI.
	private JList runList = null;

	// The data model for the runList.
	private DefaultListModel listModel = new DefaultListModel();
	
	//  A database to hold our data.
	private DataSet _data;
	
	//	A list of optional plot definitions.
	private PlotDefinitionList _plotDefs = null;
	
	
	/**
	*  Constructor for our application window.
	*
	*  @param  newData     The data set this window contains.
	*  @param  application A reference to the application that created this window.
	**/
	private MainWindow(DataSet newData, MainApp application) throws NoSuchMethodException {
		super(application.getResourceBundle().getString("appName"));
		
		//  Have the window dispose of itself when it closes.
		this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		
		//  Save a reference to the application instance.
		app = application;
		_data = newData;
		
		// Layout the display of this window.
		layoutDisplay(newData);
		
		//	Set up the menu bar.
		JMenuBar menuBar = createMenuBar();
		this.setJMenuBar(menuBar);

		//	Add this window to the Window menu.
		app.getGUIApplication().addWindow(this);

		//	Register a quit listener so that the user can save unsaved changes before the application quits.
		app.getGUIApplication().addQuitListener(new QuitListener() {
			public boolean quit() {
				return handleQuit();
			}
		});

		//  Size the window.
		this.pack();
		
		//  Position the window so that each new window can be seen.
		AppUtilities.positionWindow( this, getWidth(), getHeight() );
		
		// Increment our instance counter.
		++instanceCount;
	}
	

	//-----------------------------------------------------------------------------------
	/**
	*  Sets the title for this frame to the specified string.  Also notifies the main
	*  application class so that the "Windows" menu gets updated too.
	*
	*  @param  title The title to be displayed in the frame's border.
	*                A null value is treated as an empty string, "".
	**/
	public void setTitle(String title) {
		super.setTitle(title);
		app.getGUIApplication().windowTitleChanged(this);
	}
	
	/**
	*  Layouts the contents of this main application window.
	*
	*  @param  theData  The time line data being plotted.
	**/
	private void layoutDisplay(DataSet theData) throws NoSuchMethodException {
		ResourceBundle resBundle = qPlot.RESBUNDLE;
		
		// Layout the main application window's user interface.
		JLabel selectLabel = new JLabel("Select run:", JLabel.LEFT);
		selectLabel.setAlignmentX(JLabel.LEFT_ALIGNMENT);

		// Set up buttons.
		JButton removeButton = new JButton( "Remove" );
		removeButton.addActionListener( AppUtilities.getActionListenerForMethod(this, "handleRemove") );
		removeButton.setCursor( Cursor.getPredefinedCursor( Cursor.HAND_CURSOR ) );
		removeButton.setToolTipText( "Removes selected runs" );
		
		JButton addButton = new JButton( "Add" );
		addButton.addActionListener( AppUtilities.getActionListenerForMethod(this, "handleAdd") );
		addButton.setCursor( Cursor.getPredefinedCursor( Cursor.HAND_CURSOR ) );
		addButton.setToolTipText( "Adds new runs from selected file" );
		
		JPanel addRemoveBtnPanel = new JPanel( new GridLayout( 2, 1, 15, 15 ) );
		addRemoveBtnPanel.setBorder( new EmptyBorder( 20, 10, 20, 10 ) );
		addRemoveBtnPanel.add( addButton );
		addRemoveBtnPanel.add( removeButton );

		JButton plotButton = new JButton( "Plot" );
		plotButton.addActionListener( AppUtilities.getActionListenerForMethod(this, "handlePlot") );
		plotButton.setCursor( Cursor.getPredefinedCursor( Cursor.HAND_CURSOR ) );
		plotButton.setToolTipText( "Create a plot of the selected run" );
		
		JPanel plotBtnPanel = new JPanel( new FlowLayout( FlowLayout.CENTER, 10, 5 ) );
		plotBtnPanel.add( plotButton );
		
		// Set up the run list.
		Box listBox = Box.createVerticalBox();
		listBox.setBorder(BorderFactory.createEmptyBorder(5,20,0,0));
		listBox.add(selectLabel);
		for (DataCase aCase : theData ) {
			listModel.addElement(aCase);
		}
		
		runList = new JList( listModel );
		runList.setPrototypeCellValue( "A Typical Run Name Entry Size" );
		runList.setSelectionMode( ListSelectionModel.MULTIPLE_INTERVAL_SELECTION );
		JScrollPane scrollPane = new JScrollPane( runList );
		scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
		scrollPane.setAlignmentX(JScrollPane.LEFT_ALIGNMENT);
		listBox.add(scrollPane);
		
		// Set up application information.
		Box appInfoPanel = Box.createHorizontalBox();
		appInfoPanel.setBorder( new EmptyBorder( 5, 20, 0, 10 ) );
		JLabel appName = new JLabel( resBundle.getString("appName") );
		Font font = appName.getFont().deriveFont(Font.BOLD);
		font = font.deriveFont(font.getSize2D()*1.2F);
		appName.setFont(font);
		JLabel version = new JLabel( "Version " + resBundle.getString("appVersion") );
		Box vbox = Box.createVerticalBox();
		vbox.add( appName );
		vbox.add( version );
		appInfoPanel.add(vbox);		
		
		// Layout this window's content pane.
		Container cp = this.getContentPane();
		cp.add( "North", appInfoPanel );
		cp.add( "East", addRemoveBtnPanel );
		cp.add( "South", plotBtnPanel );
		cp.add( "Center", listBox );
		
		
		//  Add support for drag and drop to the run list.
		new DropTarget(runList, DnDConstants.ACTION_COPY, new FileDTListener(), true);
	}
	
	/**
	*  A class that listens for Drag & Drop events that contain files.  When a drop event is recieved,
	*  this class reads in any files that were dropped.
	**/
	private class FileDTListener extends DropTargetAdapter {
		
		/**
		*  Called when a drag operation is ongoing, while the mouse pointer is still
		*  over the operable part of the drop site for the <code>DropTarget</code>
		*  registered with this listener.
		*  This implementation will accept only COPY drop actions for javaFileListFlavor flavors.
		**/
		public void dragOver(DropTargetDragEvent ev)  {
			dropTargetDrag(ev);
		}
		
		/**
		*  Called if the user has modified the current drop gesture.
		*  This implementation will accept only COPY drop actions for javaFileListFlavor flavors.
		**/
		public void dropActionChanged(DropTargetDragEvent ev) {
			dropTargetDrag(ev);
		}
		
		private void dropTargetDrag(DropTargetDragEvent ev) {
			//	Accept only file list compatible data.
			if (ev.isDataFlavorSupported(DataFlavor.javaFileListFlavor))
				ev.acceptDrag(DnDConstants.ACTION_COPY);	//	Accept only a COPY type of transfer.
			else
				ev.rejectDrag();
		}
		
		/**
		* Called when the drag operation has terminated with a drop on the
		* operable part of the drop site for the <code>DropTarget</code> registered
		* with this listener.
		* This implementation will process the drop event, extract the file list
		* and load each file in the list.
		**/
		public void drop(DropTargetDropEvent ev) {
			
			//	Accept only COPY drops.
			ev.acceptDrop(DnDConstants.ACTION_COPY);

			try {
				//	Get information about this drop.
				DropTarget target = (DropTarget)ev.getSource();
				List<File> files = (List<File>)ev.getTransferable().getTransferData(DataFlavor.javaFileListFlavor);
				
				//	Process the files, one at a time.
				int oldSize = _data.size();
				int addedCount = 0;
				for (File theFile : files) {
					
					//	Is the file a real file (and not a directory)?
					if (theFile.isFile()) {
						//	Try to read in this file.
						DataSet newData = readData(MainWindow.this, theFile, true);
						
						if (newData != null) {
							//	Add the data from the file to the list in this window.
							for (DataCase aCase : newData ) {
								_data.add(aCase);
								listModel.addElement(aCase);
								++addedCount;
							}
							_data.setName(newData.getName());
						}
					}
				}
				
				//	Select the runs that were added.
				if (addedCount > 0)
					runList.setSelectionInterval(oldSize, oldSize+addedCount-1);
				
			} catch (Exception ex) {
				ex.printStackTrace();
			}
			
			ev.dropComplete(true);
		}
	}
	
	
	/**
	*  Initializes the menus associated with this window.
	**/
	private JMenuBar createMenuBar() throws NoSuchMethodException {
		ResourceBundle resBundle = qPlot.RESBUNDLE;
		
		JMenuBar menuBar = new JMenuBar();
		
		// Set up the file menu.
		int row=0;
		String[][] menuStrings = new String[10][3];
		menuStrings[row][0] = resBundle.getString("newItemText");
		menuStrings[row][1] = resBundle.getString("newItemKey");
		menuStrings[row][2] = "handleNew";
		++row;
		menuStrings[row][0] = resBundle.getString("openItemText");
		menuStrings[row][1] = resBundle.getString("openItemKey");
		menuStrings[row][2] = "handleOpen";
		++row;
		menuStrings[row][0] = resBundle.getString("openPlotDefsItemText");
		menuStrings[row][1] = null;
		menuStrings[row][2] = "handleOpenPlotDefs";
		++row;
		++row;	//	Blank line
		menuStrings[row][0] = resBundle.getString("closeItemText");
		menuStrings[row][1] = resBundle.getString("closeItemKey");
		menuStrings[row][2] = "handleClose";
		++row;
		menuStrings[row][0] = resBundle.getString("exportAsItemText");
		menuStrings[row][1] = null;
		menuStrings[row][2] = null;
		int exportAsItem = row;			//	Store the iten index of the Export menu for later use.
		++row;
		++row;	//	Blank line
		menuStrings[row][0] = resBundle.getString("pageSetupItemText");
		menuStrings[row][1] = null;
		menuStrings[row][2] = null;
		++row;
		menuStrings[row][0] = resBundle.getString("printItemText");
		menuStrings[row][1] = resBundle.getString("printItemKey");
		menuStrings[row][2] = null;
		JMenu menu = AppUtilities.buildMenu( this, resBundle.getString("fileMenuText"), menuStrings );
		menuBar.add( menu );

		//	Add the Export As sub-menu.
		JMenu exportMenu = buildExportMenu(menu.getItem(exportAsItem).getText());
		if (exportMenu != null) {
			menu.remove(exportAsItem);
			menu.add(exportMenu, exportAsItem);
		}

		//  Add a Quit menu item.
		MDIApplication guiApp = app.getGUIApplication();
		QuitJMenuItem quit = guiApp.getQuitJMenuItem();
		quit.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				app.getGUIApplication().handleQuit(e);
			}
		});
		if (!quit.isAutomaticallyPresent()) {
			menu.addSeparator();
			menu.add(quit);
		}

		// Set up the edit menu.
		row=0;
		menuStrings = new String[6][3];
		menuStrings[row][0] = resBundle.getString("undoItemText");
		menuStrings[row][1] = resBundle.getString("undoItemKey");
		menuStrings[row][2] = null;
		++row;
		menuStrings[row][0] = resBundle.getString("redoItemText");
		menuStrings[row][1] = null;
		menuStrings[row][2] = null;
		++row;
		++row;	//	Blank line.
		menuStrings[row][0] = resBundle.getString("cutItemText");
		menuStrings[row][1] = resBundle.getString("cutItemKey");
		menuStrings[row][2] = null;
		++row;
		menuStrings[row][0] = resBundle.getString("copyItemText");
		menuStrings[row][1] = resBundle.getString("copyItemKey");
		menuStrings[row][2] = null;
		++row;
		menuStrings[row][0] = resBundle.getString("pasteItemText");
		menuStrings[row][1] = resBundle.getString("pasteItemKey");
		menuStrings[row][2] = null;
		menu = AppUtilities.buildMenu( this, resBundle.getString("editMenuText"), menuStrings );
		
		menuBar.add( menu );

		//  Create a Window's menu.
		menu = guiApp.newWindowsMenu(resBundle.getString("windowsMenuText"));
		menuBar.add(menu);
		
		//	Create an about menu item.
		AboutJMenuItem about = guiApp.createAboutMenuItem();
		
		//	Create a "Help" menu for non-MacOS platforms.
		if (!about.isAutomaticallyPresent()) {
			//	Create Help menu.
			menu = new JMenu(resBundle.getString("helpMenuText"));
			menuBar.add(menu);
			
			//	Add the "About" item to the Help menu.
			menu.add(about);
		}
		
		return menuBar;
	}

	/**
	*  Method that will build an "Export" menu containing a list of all the ModelWriter objects that
	*  are available.
	*
	*  @param  title	The title for the menu that is created.
	*  @returns A JMenu instance containing a list of all ModelWriter objects that can write to
	*           files in various formats.
	**/
	private JMenu buildExportMenu(String title) throws NoSuchMethodException {
		
		//  Get the list of data readers that are available.
		DataReader[] allReaders = DataReaderFactory.getAllReaders();
		if (allReaders == null || allReaders.length < 1)
			return null;

		//	Create the menu
		JMenu menu = new JMenu(title);
		
		//  Loop over all the readers.
		boolean noneFound = true;
		int numReaders = allReaders.length;
		for (DataReader reader : allReaders) {
			
			if (reader.canWriteData()) {
				//  Found a "writer".
				noneFound = false;
				
				//  Create a menu item for it.
				JMenuItem menuItem = new JMenuItem(reader.toString() + "...");
				menuItem.addActionListener( new ExportAsMenuListener(reader) );
				menuItem.setActionCommand( reader.toString() );
				menuItem.setEnabled( true );
				
				//  Add the menu item to the menu.
				menu.add(menuItem);
			}
		}
		
		if (noneFound)  menu = null;
		
		return menu;
	}
	
	/**
	*  Defines an action listener for our Export menu items.
	**/
	private class ExportAsMenuListener implements ActionListener {
		//  Keep a reference to the reader used by this menu.
		private final DataReader reader;
		
		public ExportAsMenuListener(DataReader reader) {
			this.reader = reader;
		}
		
		public void actionPerformed( ActionEvent evt ) {
				handleSaveAs();
		}

		/**
		*  Handles saving the data using this menu item's DataReader instance.
		**/
		private void handleSaveAs() {
			if (_data.size() < 1)	return;
			
			//	Set up the file name filter.
			String extension = reader.getExtension();
			ExtFilenameFilter filter = new ExtFilenameFilter(extension, reader.toString() + " File");

			//	Build the directory and filename to prompt the user with.
			String dir = app.getPreferences().getLastPath();
			String fileName = "Untitled." + extension;
			
			//	Replace any ":" characters with "_".
			fileName = fileName.replace(':', '_');
			
			//	Replace any "_ " with " ".
			fileName = fileName.replaceAll("_ ", " ");
			
			int idx = fileName.lastIndexOf(".");
			if (idx > 0)
				fileName = fileName.substring(0, idx);
			fileName += "." + extension;
			
			//	Ask the user to select a file for saving.
			ResourceBundle resBundle = qPlot.RESBUNDLE;
			File chosenFile = AppUtilities.selectFile4Save(MainWindow.this,
									resBundle.getString("fileSaveDialog1") + " " +
									reader.toString() + " " + resBundle.getString("fileSaveDialog2"),
									dir, fileName, filter, extension,
									resBundle.getString("fileExists1"), resBundle.getString("fileExists2") );
			if (chosenFile != null) {
				if (chosenFile.exists() && !chosenFile.canWrite()) {
					JOptionPane.showMessageDialog( MainWindow.this,
								resBundle.getString("canNotWrite2File"),
								resBundle.getString("ioErrorTitle"), JOptionPane.ERROR_MESSAGE );
					return;
				}

				//	Export the data.
				exportData(reader, chosenFile);
				
				//	Store off the path reference for later use.
				app.getPreferences().setLastPath(chosenFile.getParent());
			}
		}


		/**
		*  Method that exports the specified data to the specified file using
		*  the specified writer.
		*
		*  @param writer     The DataReader to use to write out the data.
		*  @param outFile    Reference to the file path where the file should be written.
		**/
		private void exportData(DataReader writer, File outFile) {
			
			OutputStream output = null;
			try {
				//	Create a List of DataSet objects as required by the writer.
				List list = new ArrayList();
				list.add(_data);
				
				// Write out the selected tables using the specified writer.
				output = new FileOutputStream(outFile);
				writer.write( output, list );
				
			} catch( IOException e ) {
				outFile.delete();
				JOptionPane.showMessageDialog( MainWindow.this, e.getMessage(), qPlot.RESBUNDLE.getString("ioErrorTitle"),
							JOptionPane.ERROR_MESSAGE );
			} catch( ArrayIndexOutOfBoundsException e ) {
				outFile.delete();
				JOptionPane.showMessageDialog( MainWindow.this, e.getMessage(), qPlot.RESBUNDLE.getString("ioErrorTitle"),
							JOptionPane.ERROR_MESSAGE );
			} finally {
				//  Make sure an close the file when we are done.
				if (output != null) {
					try { output.close(); } catch (IOException ignore) {}
				}
			}
		}
		
	}   //  end class ExportAsMenuListener
	
	
	/**
	*  Method that sets the specified action to a menu item while preserving the existing,
	*  item's text, accelerator key and mnemonic.
	**/
	private void setMenuItemAction(JMenuItem item, TransferActionListener transferActionListener, Action action, String actionCommand) {
		String text = item.getText();
		KeyStroke accel = item.getAccelerator();
		int mnemonic = item.getMnemonic();
		item.setAction(action);
		item.setText(text);
		item.setAccelerator(accel);
		item.setMnemonic(mnemonic);
		item.setActionCommand(actionCommand);
		
		item.addActionListener(transferActionListener);
	}
	
	
	/**
	*  Handle the user choosing the "New..." from the File
	*  menu.  Creates a new, blank, document window.
	**/
	public MainWindow handleNew( ActionEvent event ) {
		return (MainWindow)(app.getGUIApplication().handleNew(event));
	}

	/**
	*  Handle the user choosing "Close" from the File menu.  This implementation
	*  dispatches a "Window Closing" event to this window.
	**/
	public void handleClose( ActionEvent event ) {
		this.dispatchEvent( new WindowEvent( this, WindowEvent.WINDOW_CLOSING ) );
	}

	/**
	*  Handle the user clicking on the "Add" button.
	*  Reads in a data file selected by the user and adds
	*  those runs to the ones already in memory (if any).
	**/
	public void handleAdd( ActionEvent event ) {
		handleOpen( event );
	}
	
	/**
	*  Handle the user clicking on the "Remove" button.  Removes
	*  the selected runs from the list of currently open runs.
	**/
	public void handleRemove( ActionEvent event ) {
	
		if ( ! runList.isSelectionEmpty() ) {
		
			// Get a list of the items the user has selected.
			Object[] selection = runList.getSelectedValues();
			int length = selection.length;

			// Create a message to display to the user.
			StringBuffer buffer = new StringBuffer( "Are you sure you want to remove these runs?\n    " );
			for ( int i = 0; i < length; ++i ) {
				buffer.append( selection[i].toString() );
				if ( i < length - 1 )
					buffer.append( ", " );
			}

			// Ask the user for confirmation.
			int result = JOptionPane.showConfirmDialog( this, buffer.toString(), "Warning",
			JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE );
			if ( result == JOptionPane.YES_OPTION ) {

				// The user has confirmed, so remove the selected runs from database and list.
				for ( Object item : selection ) {
					_data.remove( _data.indexOf(item) );
					listModel.removeElement(item);
				}
				
				runList.clearSelection();

				// Update the display.
				this.repaint();
			}
		}
		
	}
	
	/**
	*  Handle the user clicking on the "Plot" button.  Opens a
	*  plot window and displays the currently selected run's data.
	**/
	public void handlePlot( ActionEvent event ) {
		try {
		
			//	If only 1 case is loaded, select it automatically.
			if (listModel.size() == 1)
				runList.setSelectedIndex(0);
			
			if ( !runList.isSelectionEmpty() ) {
				
				// Get a list of the items the user has selected.
				Object[] selection = runList.getSelectedValues();
				
				//	Create a temporary data set from the selected items.
				DataSet tempSet = DataSet.newInstance("Temporary");
				for ( Object item : selection ) {
					DataCase theData = _data.get( _data.indexOf(item) );
					tempSet.add(theData);
				}
				
				//	Is this data set compatible with a multi-case plot window?
				if (tempSet.size() > 1 && PlotWindow.checkForMultiCaseCompatibility(tempSet) == 0) {
					//	Plot multitple selections in a single window.
					PlotWindow plot = null;
					if (_plotDefs == null)
						plot = new PlotWindow(_data.getName() + " Plot", app, tempSet);
					else
						plot = new PlotDefPlotWindow(_data.getName() + " Plot", app, tempSet, _plotDefs);
					plot.setVisible(true);
				
				} else {
					//	Plot multiple selections in separate windows.
					for ( DataCase theData : tempSet ) {
						// Create an instance of a plot window for each selected run.
						PlotWindow plot = null;
						if (_plotDefs == null)
							plot = new PlotWindow( theData.getName() + " Plot", app, theData );
						else
							plot = new PlotDefPlotWindow(theData.getName() + " Plot", app, theData, _plotDefs);
						plot.setVisible(true);
					}
				}
			}
			
        } catch (NoSuchMethodException e) {
			e.printStackTrace();
			AppUtilities.showException(null, "No Such Method Error",
								"Copy the following message and e-mail it to the author:", e);
		}
	}
	
	/**
	*  Handle the user choosing "Open..." from the File menu.
	*  Lets the user choose a data file and open it.
	**/
	public void handleOpen( ActionEvent event ) {
		
		try {
			String dir = app.getPreferences().getLastPath();
			File theFile = selectFile(this, FileDialog.LOAD, app.getGUIApplication().getFilenameFilter(), dir,
										qPlot.RESBUNDLE.getString("fileDialogLoad"));
			if (theFile == null)	return;
			
			//	Read the file and add it to the current window.
			DataSet newData = readData(this, theFile, false);
		
			if (newData != null) {
				for (DataCase aCase : newData ) {
					_data.add(aCase);
					listModel.addElement(aCase);
				}
				_data.setName(newData.getName());
				
				//	Store off the path reference for later use.
				app.getPreferences().setLastPath(theFile.getParent());
			}
			
		} catch (Exception e) {
			AppUtilities.showException(null, qPlot.RESBUNDLE.getString("unexpectedTitle"),
								qPlot.RESBUNDLE.getString("unexpectedMsg"), e);
			e.printStackTrace();
		}
	    
	}

	/**
	*  Method that brings up a file chooser and allows the user to select a file.
	*
	*  @param parentFrame     The owner of the dialog
	*  @param mode            Either FileDialog.LOAD or FileDialog.SAVE.
	*  @param fileNameFilter  The specified filter on files that are allowed.
	*  @param directory       Optional directory to start the file dialog up in.
	*  @param msg             The message to display to the user.
	*  @return The file selected by the user, or null if no file was selected or the selected
	*          file had the wrong extension.
	**/
	public static File selectFile(Frame parentFrame, int mode, FilenameFilter fileNameFilter, 
						String directory, String msg) {
		
		if (parentFrame == null)
			parentFrame = new Frame();

		// Bring up a file chooser.
		FileDialog fd = new FileDialog( parentFrame, msg, mode );
		
		if ( directory != null )
			// Prompt the user with the existing directory path.
			fd.setDirectory( directory );
		
		fd.setFilenameFilter( fileNameFilter );
		fd.setVisible(true);
		String fileName = fd.getFile();
		
		if ( fileName != null ) {

			// The user has chosen a file.
			File theFile = new File( fd.getDirectory(), fileName );
			
			return theFile;
		}
		
		return null;
	}
	
	/**
	*  Method that reads in the specified file and creates a new window for displaying
	*  it's contents.
	*
	*  @param  app      A reference to the application that created this window.
	*  @param  parent   Parent frame for dialogs (null is fine).
	*  @param  theFiles  The list of files to be loaded and displayed.  If null is passed, this
	*                   method will simply create an empty window.
	*  @param autoPlot  Automatically plot the data if true, don't if false.
	*  @param defsFile  Reference to a plot defintiions file or null for none.
	**/
	public static void newWindowFromDataFile(MainApp app, Frame parent, List<File> theFiles,
								boolean autoPlot, File defsFile)
										throws NoSuchMethodException {
		
		if (theFiles == null)	theFiles = new ArrayList();
		if (theFiles.size() == 0)	theFiles.add(null);
		
		//	Read in the data from the input file.
		DataSet newData = readData(parent, theFiles.get(0), false);
		
		// Create an instance of an application window to get the program rolling.
		MainWindow window = newAppWindow(newData, app);
		
		//	Add any other files that are to be plotted.
		for (int i=1; i < theFiles.size(); ++i) {
			
			//	Read the file and add it to the current window.
			DataSet data = readData(window, theFiles.get(i), false);
		
			if (data != null) {
				for (DataCase aCase : data ) {
					window._data.add(aCase);
					window.listModel.addElement(aCase);
				}
				window._data.setName(data.getName());
			}
		}
		window.setVisible(true);
		
		if (newData != null) {
			//	Read the plot definitions (if there are any).
			if (defsFile != null)
				window.readPlotDefinitions(defsFile);
			
			//	Plot data if asked to.
			if (autoPlot) {
				selectAll(window.runList);
				window.handlePlot(null);
			}
		}
			
	}
	
	/**
	*  Method that selects all the items in the specified list.
	**/
	private static void selectAll(JList list) {
		int size = list.getModel().getSize();
		list.setSelectionInterval(0,size-1);
	}
	
	/**
	*  Method that reads in a data file and return the resulting model data structure.
	*
	*  @param parent    The parent frame for dialogs (null is fine).
	*  @param theFile   The file to be read in.  If null is passed, this
	*                   method will do nothing.
	*  @param skipUnknown If <code>true</code>, then files with unknown types will be silently ignored.
	*                     If <code>false</code>, then files with unknown types are reported to the user.
	**/
	private static DataSet readData(Frame parent, File theFile, boolean skipUnkown) {
		DataSet data = null;
		
		if (theFile != null) {
			
			FileInputStream is = null;
			try {
				if (!theFile.exists())
					throw new IOException("The file \"" + theFile.getName() + "\" doesn't exist!");
				
				//	Get a reader for the specified file.
				DataReader reader = null;
				try {
					reader = DataReaderFactory.getReader(theFile);
				} catch (IOException e) {
					if (skipUnkown)	return null;	//	Silently cancel reading the file.
					throw e;						//	Re-throw the exception (which will be reported to the user below).
				}
				
				//	Create an input stream to the file.
				is = new FileInputStream(theFile);
				
				//	Read in the data (and keep only the 1st data set if there are more than one).
				List<DataSet> allData = reader.read(theFile.getPath(), is);
				if (allData != null)	data = allData.get(0);
				
			} catch( IOException e ) {
				String msg = e.getMessage();
				if (msg == null && e.getCause() != null)
					msg = e.getCause().getMessage();
				
				JOptionPane.showMessageDialog( parent, msg, qPlot.RESBUNDLE.getString("ioErrorTitle"),
								JOptionPane.ERROR_MESSAGE );
				e.printStackTrace();
				
			} catch ( IllegalArgumentException e) {
				JOptionPane.showMessageDialog( parent, e.getMessage(), qPlot.RESBUNDLE.getString("errorTitle"),
								JOptionPane.ERROR_MESSAGE );
				e.printStackTrace();
			
			} catch (Exception e) {
				AppUtilities.showException(null, qPlot.RESBUNDLE.getString("unexpectedTitle"),
								qPlot.RESBUNDLE.getString("unexpectedMsg"), e);
				e.printStackTrace();
				
			} finally {
				//	Make sure and close the input stream, no matter what happens.
				try {
					if (is != null)	is.close();
				} catch (IOException e) {}
			}
		}
		
		return data;
	}
	
	/**
	*  Creates, and initializes, a new application window with the specified content.
	*  Effectively creates a new instance of this program.
	*
	*  @param  newData     The data set this window contains.  If null is passed, an empty/default/new data set is created.
	*  @param  application A reference to the application that created this window.
	**/
	public static MainWindow newAppWindow(DataSet newData, MainApp application)
							throws NoSuchMethodException {
	
		//	If the document data wasn't provided, create a default set of data.
		if (newData == null)	newData = DataSet.newInstance("Untitled");
		
		// Create an instance of this window.
		MainWindow appFrame = new MainWindow(newData, application);
		
		return appFrame;
	}
	
	
	/**
	*  Method called by the quit listener when the application has been asked to quit.
	*  Returns true if the quit should be cancled, or false if continuing with
	*  quitting the application is fine.
	**/
	private boolean handleQuit() {
		ResourceBundle resBundle = qPlot.RESBUNDLE;
	
/*		//	If there are unsaved changes, ask the user what to do.
		if (unsavedChanges()) {
			String msg = resBundle.getString("saveChangesMsg1") + this.getTitle() + resBundle.getString("saveChangesMsg2");
			String[] options = {resBundle.getString("saveChangesSave"), resBundle.getString("cancel"),
								resBundle.getString("dontSaveChanges")};
			JOptionPane pane = new JOptionPane(msg, JOptionPane.QUESTION_MESSAGE, JOptionPane.YES_NO_CANCEL_OPTION,
								null, options, options[0]);
			JDialog dialog = pane.createDialog(this, "");
			dialog.setVisible(true);
			
			Object selectedValue = pane.getValue();
			if (selectedValue == null || selectedValue.equals(options[1]))
				return true;	//	Quit was canceled, but user doesn't want to "Save...".
			
			if (selectedValue.equals(options[2]))	return false;	//	Quit without saving.
			
			//	User wants to save changes and then quit.
			try {
				//	Go off and actually do the save.  Catch exceptions here.
				return doSave();
				
			} catch( IOException e ) {
				msg = e.getMessage();
				if (msg == null) {
					Throwable cause = e.getCause();
					if (cause != null)
						msg = cause.getMessage();
				}
				JOptionPane.showMessageDialog( this, msg, resBundle.getString("ioErrorTitle"), JOptionPane.ERROR_MESSAGE );
				return true;	//	Cancel the quit.
				
			} catch (Exception e) {
				AppUtilities.showException(this, resBundle.getString("unexpectedTitle"), resBundle.getString("unexpectedMsg"), e);
				e.printStackTrace();
				return true;	//	Cancel the quit.
			}
		}
*/			
		return false;
	}
	
	/**
	*  Handle the user choosing "Open Plot Definition..." from the File menu.
	*  Lets the user choose a data file and open it.
	**/
	public void handleOpenPlotDefs( ActionEvent event ) {
		
		String dir = app.getPreferences().getLastPath();
		ExtFilenameFilter filter = new ExtFilenameFilter("dat");
		File theFile = selectFile(this, FileDialog.LOAD, filter, dir, qPlot.RESBUNDLE.getString("fileDialogLoad"));
		if (theFile == null)	return;
		
		//	Read and parse file.
		readPlotDefinitions(theFile);
	}


	/**
	*  Method that reads in the specified plot definitions file and stores it in this window.
	*  All exceptions are handled here.
	*
	*  @param theFile  Reference to the plot definitions file.
	**/
	private void readPlotDefinitions(File theFile) {
		if (theFile == null)	return;
		
		FileInputStream is = null;
		try {
			//	Read and parse file.
			is = new FileInputStream(theFile);
			_plotDefs = new PlotDefinitionList(is);
		
		} catch( IOException e ) {
			String msg = e.getMessage();
			if (msg == null && e.getCause() != null)
				msg = e.getCause().getMessage();
			
			JOptionPane.showMessageDialog( this, msg, qPlot.RESBUNDLE.getString("ioErrorTitle"), JOptionPane.ERROR_MESSAGE );
			e.printStackTrace();
			
		} finally {
			//	Make sure and close the input stream, no matter what happens.
			try {
				if (is != null)	is.close();
			} catch (IOException e) {}
		}
	    
	}
}
