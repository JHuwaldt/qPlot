
import java.awt.Dimension;
import java.awt.Container;
import java.awt.BorderLayout;
import java.awt.FileDialog;
import java.awt.Toolkit;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.Properties;
import java.util.Locale;
import java.util.ResourceBundle;
import java.io.File;
import java.io.IOException;
import java.io.FileNotFoundException;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import javax.swing.JOptionPane;
import javax.swing.Box;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.JLabel;
import javax.swing.JButton;
import javax.swing.JRadioButton;
import javax.swing.BorderFactory;

import net.roydesign.io.SpecialFolder;

import jahuwaldt.swing.AppUtilities;
import jahuwaldt.swing.MainApp;
import jahuwaldt.swing.MDIApplication;
import jahuwaldt.swing.Preferences;
import jahuwaldt.swing.QuitListener;
import jahuwaldt.swing.EscapeJDialog;
import jahuwaldt.swing.JButtonGroup;



/**
*  This class serves as a collection of preferences for this program.
*
*  <p>  Modified by:  Joseph A. Huwaldt  </p>
*
*  @author  Joseph A. Huwaldt   Date:  September 3, 2011
*  @version September 3, 2011
**/
public class AppPreferences implements Preferences {

	//  The preferences for this application are stored as a properties list.
	private static final Properties prefs = new Properties(setDefaultPreferences(new Properties()));
	
	//  The name of the preference file to use.
	private static final String kPrefsFileName = "jahuwaldt.qPlot.props";
	
	//  Flag indicating if the preferences have been changed.
	private boolean prefsChanged = false;
	
	//  A reference to the window containing the applicatin preferences.
//	private PrefsDialog prefsDialog = null;
	
	//	Reference to the main application object for this program.
	private final MainApp app;
	
	
	/**
	*  Construct the preferences object for this application.  This constructor will
	*  locate the preference file and load in any available preferences for the application.
	*
	*  @param app  Reference to the main application.
	**/
	public AppPreferences(MainApp app) {
		this.app = app;
		
		try {
			//  Locate and read in the preference file (if it exists).
			readPreferences();
		
		} catch (IOException e) {
			e.printStackTrace();
			ResourceBundle resBundle = app.getResourceBundle();
			JOptionPane.showMessageDialog( null, resBundle.getString("readPrefsErr"),
								resBundle.getString("prefFileErrTitle"), JOptionPane.ERROR_MESSAGE );
		
		} catch (Exception e) {
			e.printStackTrace();
			ResourceBundle resBundle = app.getResourceBundle();
			AppUtilities.showException(null, resBundle.getString("prefErrTitle"),
								resBundle.getString("unexpectedMsg"), e);
		}
		
		if (app.getGUIApplication() != null) {
			//	Register a quit listener so that we can save the preferences before the application quits.
			app.getGUIApplication().addQuitListener(new QuitListener() {
				public boolean quit() {
					//	Write out the preferences to a file if they have changed.
					try {
						if (prefsChanged) {
							writePreferences();
							prefsChanged = false;
						}
						
					} catch (IOException e) {
						e.printStackTrace();
						ResourceBundle resBundle = AppPreferences.this.app.getResourceBundle();
						JOptionPane.showMessageDialog( null, resBundle.getString("writePrefsErr")
									.replace("<FILE/>", e.getMessage()),
									resBundle.getString("prefFileErrTitle"), JOptionPane.ERROR_MESSAGE );
					}
					
					return false;
				}
			});
		}
	}
	
	
	/**
	*  Returns the file path to the parent of the last referenced file.
	*  Returns null if no last path could be found.
	**/
	public String getLastPath() {
		return prefs.getProperty("lastPath");
	}
	
	/**
	*  Set the last file path referenced by the user.  This is the path
	*  to the last parent of the last referenced file.
	**/
	public void setLastPath(String path) {
		String oldPath = prefs.getProperty("lastPath");
		if ( (path != null && !path.equals(oldPath)) || (path == null && oldPath != null) ) {
			prefsChanged = true;
			prefs.setProperty("lastPath", path);
		}
	}

	/**
	* Return the preference with the specified key String.
	*
	*  @param key  The key String identifying the preference to be retrieved.
	**/
	public String get(String key) {
		return prefs.getProperty(key);
	}
	
	/**
	* Set the preference with the specified key String.
	*
	*  @param key  The key String identifying the preference to be set.
	*  @param value THe String value to store as the preference.
	**/
	public void set(String key, String value) {
		prefs.setProperty(key, value);
	}
	

	/**
	*  Method that displays a dialog that allows the user to change the application preferences.
	*  If the application is running in batch mode, this method does nothing.
	**/
	public void showPreferenceDialog() {
/*		if (app.getGUIApplication() != null) {
			if (prefsDialog != null)
				prefsDialog.setVisible(true);
				
			else {
				prefsDialog = new PrefsDialog();
				AppUtilities.positionWindow( prefsDialog, prefsDialog.getWidth(), prefsDialog.getHeight() );
				prefsDialog.setVisible(true);
			}
		}
*/
	}


	/**
	*  Method that creates a default set of preferences for use in this program.
	**/
	private static Properties setDefaultPreferences(Properties props) {
		
		//	Set the default for showing the console window when running TreeTops.
//		props.setProperty("showConsole", Boolean.toString(false));
		
		return props;
	}

	/**
	*  Method to locate and read in the preference file for this application.
	**/
	private void readPreferences() throws IOException {
		File prefsFile = getPrefsFileReference();
		if (prefsFile.exists()) {
			FileInputStream in = null;
			try {
			
				in = new FileInputStream(prefsFile);
				prefs.load(in);
				
			} finally {
				if (in != null)
					in.close();
			}
		}
	}
	
	/**
	*  Method to locate and write out the preference file for this application.
	**/
	private void writePreferences() throws IOException {
		File prefsFile = getPrefsFileReference();
		FileOutputStream out = null;
		try {
		
			out = new FileOutputStream(prefsFile);
			prefs.store(out, null);
			
		} finally {
			if (out != null)
				out.close();
		}
	}
	
	/**
	*  Method that returns the File reference of the preferences file.
	**/
	private File getPrefsFileReference() {
		File prefsFile = null;
		if (AppUtilities.isMacOS() || AppUtilities.isWindows()) {
			File prefsFolder = null;
			try {
				//	On a Mac, a particular folder will be returned.
				prefsFolder = SpecialFolder.getPreferencesFolder();
				
			} catch (FileNotFoundException e) {
				//	On windows, preference files go in the "user.home" directory.
				prefsFolder = new File(System.getProperty("user.home"));
			}
			prefsFile = new File(prefsFolder, kPrefsFileName);
			
		} else {
			//	On Unix, the prefs go in the root of the user account and start with a ".".
			File prefsFolder = new File(System.getProperty("user.home"));
			prefsFile = new File(prefsFolder, "." + kPrefsFileName);
		}
		
		return prefsFile;
	}
	
}
