

import java.util.*;
import javax.swing.*;
import javax.swing.event.*;
import java.awt.*;
import java.net.URL;
import java.awt.event.*;
import java.io.*;

import com.centerkey.utils.BareBonesBrowserLaunch;

import net.roydesign.app.QuitJMenuItem;
import net.roydesign.app.AboutJMenuItem;
import net.roydesign.app.PreferencesJMenuItem;
import net.roydesign.ui.StandardMacAboutFrame;

import jahuwaldt.io.ExtFilenameFilter;
import jahuwaldt.swing.MDIApplication;
import jahuwaldt.swing.MainApp;
import jahuwaldt.swing.AppUtilities;
import jahuwaldt.js.datareader.DataReader;
import jahuwaldt.js.datareader.DataReaderFactory;


/**
*  This class represents a multi-document interface GUI application.
*
*  <p>  Modified by:  Joseph A. Huwaldt   </p>
*
*  @author  Joseph A. Huwaldt   Date: September 3, 2011
*  @version September 3, 2011
**/
public class AppGUI extends MDIApplication {

	//	Reference to the main application object for this program.
	private final MainApp app;
	

	/**
	*  Constructor for our application that displays the GUI.
	**/
	public AppGUI(ResourceBundle resBundle, MainApp application) throws Exception {
		
		this.app = application;
		
		// Set the system look and feel to hide that hideous Java LAF.
		AppUtilities.setSystemLAF();

		//	Store the resource bundle.
		setResourceBundle(resBundle);
		
		//	Set the application title.
		setName(getResourceBundle().getString("appName"));
		
		//  Get the list of data readers that are available.
		DataReader[] allReaders = DataReaderFactory.getAllReaders();
		
		// Set up the file name filter.
		ExtFilenameFilter fnFilter = new ExtFilenameFilter();
		if (allReaders != null) {
			int numReaders = allReaders.length;
			for (int i=0; i < numReaders; ++i)
				fnFilter.addExtension( allReaders[i].getExtension() );
				
			//  Add any other extensions that might be encountered that we might be able to read.
			fnFilter.addExtension( "dat" );
			fnFilter.addExtension( "csv" );
			fnFilter.addExtension( "tab" );
			fnFilter.addExtension( "plot" );
			fnFilter.addFilename("profil");
		}
		this.setFilenameFilter(fnFilter);
		
		//  Create the menu bar.
		JMenuBar menuBar = createMenuBar();
	    
		// Add the menu bar to this application.
		//  Cause the application to stay open when the last window is closed under MacOS.
		//  When the last window is closed, a menu bar will remain for the application with no
		//  window open.  This is standard MacOS behavior and will do nothing on other platforms.
		setFramelessJMenuBar( menuBar );
	}
	
	//-----------------------------------------------------------------------------------
	/**
	*  Handle the user choosing the "New..." from the File
	*  menu.  Creates and returns a reference to a new document window.
	**/
	public Frame handleNew( ActionEvent event ) {
		Frame window = null;
		
		try {
			// Create an instance of an application window to get the program rolling.
			window = MainWindow.newAppWindow(null, app);
			window.setVisible(true);
			this.addWindow(window);
			
		} catch (Exception e) {
			AppUtilities.showException(null, getResourceBundle().getString("unexpectedTitle"), 
							getResourceBundle().getString("unexpectedMsg"), e);
			e.printStackTrace();
		}
		    
		return window;
	}


	/**
	*  Handles the user choosing "Open" from the File menu.
	*  Allows the user to choose an image file to open.
	**/
	public void handleOpen( ActionEvent event ) {
	
		try {
			String dir = app.getPreferences().getLastPath();
			File theFile = MainWindow.selectFile(null, FileDialog.LOAD, getFilenameFilter(), dir,
										getResourceBundle().getString("fileDialogLoad"));
			if (theFile == null)	return;		//	User canceled.
			
			ArrayList<File> fileList = new ArrayList();
			fileList.add(theFile);
			MainWindow.newWindowFromDataFile(app, null, fileList, false, null);
			
		} catch (Exception e) {
			AppUtilities.showException(null, getResourceBundle().getString("unexpectedTitle"), 
								getResourceBundle().getString("unexpectedMsg"), e);
			e.printStackTrace();
		}

	}
	

	/**
	*  Create an about menu item for use in this application.
	**/
	public AboutJMenuItem createAboutMenuItem() {
	
		AboutJMenuItem about = this.getAboutJMenuItem();
		about.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				ResourceBundle resBundle = getResourceBundle();
				
				//  Load in the application's icon image.
				Icon appIcon = null;
				
				try {
					URL imgURL = AppGUI.class.getResource( resBundle.getString("applicationIconURL") );
					appIcon = new ImageIcon(imgURL);
				} catch (Exception ex) {ex.printStackTrace();}
				
				if (appIcon == null)
					//  Use a generic icon since this app can't read it's custom icon.
					appIcon = UIManager.getIcon("OptionPane.informationIcon");
				
				//  Read in the about box text information.
				String credits = readAboutText(resBundle.getString("aboutTextURLStr"));
				
				String aName = resBundle.getString("appName");
				String aVersion = resBundle.getString("appVersion");
				String aModDate = resBundle.getString("appModDate");
				String copyright = resBundle.getString("copyright");
				StandardMacAboutFrame f = new StandardMacAboutFrame(aName, aVersion + " - " + aModDate);
				f.setApplicationIcon(appIcon);
				f.setCopyright(copyright);
				f.setCredits(credits, "text/html");
				f.setHyperlinkListener(new HyperlinkListener() {
					public void hyperlinkUpdate(HyperlinkEvent e) {
						if (e.getEventType() == HyperlinkEvent.EventType.ACTIVATED) {
							//  Display the selected URL in the default browser for this platform.
							BareBonesBrowserLaunch.openURL(e.getURL().toString());
						}
					}
				});
				f.setVisible(true);
			}
		});
		
		return about;
	}
	
	
	/**
	*  Method that handles reading in the contents of the text region of the about box from a text file.
	**/
	private String readAboutText(String urlStr) {
		String text = null;
		try {
		
			URL url = AppGUI.class.getResource( urlStr);
			
			InputStreamReader reader = new InputStreamReader( url.openStream() );
			StringWriter writer = new StringWriter();
			int character = reader.read();
			while (character != -1) {
				writer.write(character);
				character = reader.read();
			}
			text = writer.toString();
			
		} catch (IOException e) {
			e.printStackTrace();
			
			//  Create a standard set of credits if we didn't find the text file.
			text = "<html><body><b>Author:</b><br>Joseph A. Huwaldt<br>";
			text += "<a href=\"mailto:jhuwaldt@mac.com\">jhuwaldt@mac.com</a><br>";
			text += "<P ALIGN=CENTER><BR>" + getResourceBundle().getString("appName") + " comes with ABSOLUTELY NO WARRANTY;";
			text += "</body></html>";
		}
		
		return text;
	}
	

	/**
	*  Initializes and displays the menus associated with this application.
	**/
	private JMenuBar createMenuBar() throws NoSuchMethodException {
		ResourceBundle resBundle = getResourceBundle();
		
		//  Create a menu bar.
		JMenuBar menuBar = new JMenuBar();
	
		// Set up the file menu.
		int row=0;
		String[][] menuStrings = new String[6][3];
		menuStrings[row][0] = resBundle.getString("newItemText");
		menuStrings[row][1] = resBundle.getString("newItemKey");
		menuStrings[row][2] = "handleNew";
		++row;
		menuStrings[row][0] = resBundle.getString("openItemText");
		menuStrings[row][1] = resBundle.getString("openItemKey");
		menuStrings[row][2] = "handleOpen";
		++row;
		++row;	//	Blank line
		menuStrings[row][0] = resBundle.getString("closeItemText");
		menuStrings[row][1] = resBundle.getString("closeItemKey");
		menuStrings[row][2] = "handleClose";
		++row;
		menuStrings[row][0] = resBundle.getString("saveItemText");
		menuStrings[row][1] = resBundle.getString("saveItemKey");
		menuStrings[row][2] = null;
		++row;
		menuStrings[row][0] = resBundle.getString("saveAsItemText");
		menuStrings[row][1] = null;
		menuStrings[row][2] = null;
		
		JMenu menu = AppUtilities.buildMenu( this, resBundle.getString("fileMenuText"), menuStrings );
		menuBar.add( menu );
		
		//  Add a Quit menu item.
		QuitJMenuItem quit = this.getQuitJMenuItem();
		quit.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				handleQuit(e);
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
		
		//  Add a Preferencves menu item.
/*		PreferencesJMenuItem preferences = this.getPreferencesJMenuItem();
		preferences.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				app.getPreferences().showPreferenceDialog();
			}
		});
		if (!preferences.isAutomaticallyPresent()) {
			menu.addSeparator();
			menu.add(preferences);
		}
*/
		//	Create an about menu item.
		AboutJMenuItem about = createAboutMenuItem();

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
		
}
