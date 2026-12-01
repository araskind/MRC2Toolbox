/*******************************************************************************
 *
 * (C) Copyright 2018-2026 MRC2 (http://mrc2.umich.edu).
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * Contributors:
 * Alexander Raskind (araskind@med.umich.edu)
 *
 ******************************************************************************/

package edu.umich.med.mrc2.datoolbox.gui.library.manager;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.KeyEvent;
import java.io.File;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.prefs.Preferences;

import javax.swing.DefaultComboBoxModel;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileFilter;
import javax.swing.filechooser.FileNameExtensionFilter;

import edu.umich.med.mrc2.datoolbox.data.Adduct;
import edu.umich.med.mrc2.datoolbox.data.CompoundLibrary;
import edu.umich.med.mrc2.datoolbox.data.enums.AdductSubset;
import edu.umich.med.mrc2.datoolbox.data.enums.CompoundValidationType;
import edu.umich.med.mrc2.datoolbox.data.enums.Polarity;
import edu.umich.med.mrc2.datoolbox.database.idt.IDTDataCache;
import edu.umich.med.mrc2.datoolbox.gui.adducts.adduct.AdductSelectorPanel;
import edu.umich.med.mrc2.datoolbox.gui.main.MainActionCommands;
import edu.umich.med.mrc2.datoolbox.gui.preferences.BackedByPreferences;
import edu.umich.med.mrc2.datoolbox.gui.utils.GuiUtils;
import edu.umich.med.mrc2.datoolbox.gui.utils.MessageDialog;
import edu.umich.med.mrc2.datoolbox.gui.utils.NativeJFileChooser;
import edu.umich.med.mrc2.datoolbox.main.MRC2ToolBoxCore;
import edu.umich.med.mrc2.datoolbox.main.config.MRC2ToolBoxConfiguration;

public class ExternalLibraryVerificationAndUploadDialog extends JDialog implements ActionListener, BackedByPreferences, ItemListener{

	private static final long serialVersionUID = 1L;
	private static final Icon pcdlLibraryIcon = GuiUtils.getIcon("newPCDLfromBase", 32);
	private static final String BROWSE = "BROWSE";

	private Preferences preferences;
	public static final String BASE_DIRECTORY = "BASE_DIRECTORY";
	public static final String COMPOUND_VALIDATION_TYPE = "COMPOUND_VALIDATION_TYPE";
	public static final String CREATE_DEFAULT_ADDUCTS = "CREATE_DEFAULT_ADDUCTS";
	public static final String DEFAULT_ADDUCTS_POLARITY = "DEFAULT_ADDUCTS_POLARITY";
		
	private File baseDirectory;
	private File inputLibraryFile;
	private CompoundLibrary destinationLibrary;
	
	private JTextField libFileTextField;
	private JCheckBox createDefaultAdductsCheckbox;
	private JComboBox<CompoundValidationType> compoundValidationTypeComboBox;
	private AdductSelectorPanel adductSelectorPanel;
	private LibraryListingTable libraryListingTable;
	private int rowCount;
	private JLabel neutralPolarityWarningLabel;
	private JScrollPane libScroll;
	private JButton btnSave;

	public ExternalLibraryVerificationAndUploadDialog(
			ActionListener listener, 
			boolean validateCompoundsOnly, 
			CompoundLibrary destinationLibrary) {
		super();
		this.destinationLibrary = destinationLibrary;
		setSize(new Dimension(800, 800));
		setPreferredSize(new Dimension(800, 800));
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		setModalityType(ModalityType.APPLICATION_MODAL);
		getContentPane().setLayout(new BorderLayout(0, 0));

		JPanel panel = new JPanel();
		panel.setBorder(new EmptyBorder(10, 10, 10, 10));
		getContentPane().add(panel, BorderLayout.CENTER);
		GridBagLayout gbl_panel = new GridBagLayout();
		gbl_panel.columnWidths = new int[]{0, 293, 262, 0, 0};
		gbl_panel.rowHeights = new int[]{0, 0, 0, 0, 0, 0, 0, 0};
		gbl_panel.columnWeights = new double[]{1.0, 1.0, 1.0, 1.0, Double.MIN_VALUE};
		gbl_panel.rowWeights = new double[]{0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.0, Double.MIN_VALUE};
		panel.setLayout(gbl_panel);
		
		rowCount = 0;
		
		JLabel idfLabel = new JLabel("Select external library file:");
		GridBagConstraints gbc_idfLabel = new GridBagConstraints();
		gbc_idfLabel.anchor = GridBagConstraints.WEST;
		gbc_idfLabel.gridwidth = 3;
		gbc_idfLabel.insets = new Insets(0, 0, 5, 5);
		gbc_idfLabel.gridx = 0;
		gbc_idfLabel.gridy = rowCount;
		panel.add(idfLabel, gbc_idfLabel);
		
		rowCount++;
		
		libFileTextField = new JTextField();
		libFileTextField.setEditable(false);
		GridBagConstraints gbc_libFileTextField = new GridBagConstraints();
		gbc_libFileTextField.gridwidth = 3;
		gbc_libFileTextField.insets = new Insets(0, 0, 5, 5);
		gbc_libFileTextField.fill = GridBagConstraints.HORIZONTAL;
		gbc_libFileTextField.gridx = 0;
		gbc_libFileTextField.gridy = rowCount;
		panel.add(libFileTextField, gbc_libFileTextField);
		libFileTextField.setColumns(10);
		
		JButton btnBrowse = new JButton("Browse");
		btnBrowse.setActionCommand(BROWSE);
		btnBrowse.addActionListener(this);
		GridBagConstraints gbc_btnNewButton = new GridBagConstraints();
		gbc_btnNewButton.fill = GridBagConstraints.HORIZONTAL;
		gbc_btnNewButton.insets = new Insets(0, 0, 5, 0);
		gbc_btnNewButton.gridx = 3;
		gbc_btnNewButton.gridy = rowCount;
		panel.add(btnBrowse, gbc_btnNewButton);
		
		rowCount++;
		
		JLabel lblNewLabel_1 = new JLabel("Verify library compounds");
		GridBagConstraints gbc_lblNewLabel_1 = new GridBagConstraints();
		gbc_lblNewLabel_1.anchor = GridBagConstraints.EAST;
		gbc_lblNewLabel_1.insets = new Insets(0, 0, 5, 5);
		gbc_lblNewLabel_1.gridx = 0;
		gbc_lblNewLabel_1.gridy = rowCount;
		panel.add(lblNewLabel_1, gbc_lblNewLabel_1);
		
		compoundValidationTypeComboBox = new JComboBox<>(
				new DefaultComboBoxModel<>(CompoundValidationType.values()));
		compoundValidationTypeComboBox.setEditable(false);
		compoundValidationTypeComboBox.addItemListener(this);
		GridBagConstraints gbc_compoundVerificationTypeComboBox = new GridBagConstraints();
		gbc_compoundVerificationTypeComboBox.insets = new Insets(0, 0, 5, 0);
		gbc_compoundVerificationTypeComboBox.fill = GridBagConstraints.HORIZONTAL;
		gbc_compoundVerificationTypeComboBox.gridx = 1;
		gbc_compoundVerificationTypeComboBox.gridy = rowCount;
		panel.add(compoundValidationTypeComboBox, gbc_compoundVerificationTypeComboBox);
		
		rowCount++;
		
		createMasterLibrarySelectionBlock(panel);
		
		if(!validateCompoundsOnly) {
			rowCount++;
			createAdductSelectionBlock(panel);
		}		
		JPanel buttonPanel = new JPanel();
		FlowLayout flowLayout = (FlowLayout) buttonPanel.getLayout();
		flowLayout.setAlignment(FlowLayout.RIGHT);
		getContentPane().add(buttonPanel, BorderLayout.SOUTH);

		JButton btnCancel = new JButton("Cancel");
		buttonPanel.add(btnCancel);
		KeyStroke stroke = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0);
		btnCancel.addActionListener(e -> dispose());
		if(validateCompoundsOnly) {
			btnSave = new JButton(MainActionCommands.VALIDATE_LIBRARY_COMPOUNDS_FOR_IMPORT_COMMAND.getName());
			btnSave.setActionCommand(MainActionCommands.VALIDATE_LIBRARY_COMPOUNDS_FOR_IMPORT_COMMAND.getName());
		}
		else {
			btnSave = new JButton(MainActionCommands.VALIDATE_AND_IMPORT_LIBRARY_COMPOUNDS_COMMAND.getName());
			btnSave.setActionCommand(MainActionCommands.VALIDATE_AND_IMPORT_LIBRARY_COMPOUNDS_COMMAND.getName());
		}
		btnSave.addActionListener(listener);
		buttonPanel.add(btnSave);
		JRootPane rootPane = SwingUtilities.getRootPane(btnSave);
		rootPane.registerKeyboardAction(al -> dispose(), stroke, JComponent.WHEN_IN_FOCUSED_WINDOW);
		rootPane.setDefaultButton(btnSave);
		
		loadPreferences();
		pack();
	}
	
	private void createMasterLibrarySelectionBlock(JPanel parent) {
		
		libraryListingTable = new LibraryListingTable();
		libScroll = new JScrollPane(libraryListingTable);		
		GridBagConstraints gbc_scrollPane = new GridBagConstraints();
		gbc_scrollPane.gridwidth = 4;
		gbc_scrollPane.insets = new Insets(0, 0, 5, 0);
		gbc_scrollPane.fill = GridBagConstraints.BOTH;
		gbc_scrollPane.gridx = 0;
		gbc_scrollPane.gridy = rowCount;
		gbc_scrollPane.weighty = 1.0d;
		parent.add(libScroll, gbc_scrollPane);
		
		IDTDataCache.refreshMsRtLibraryList();		
		libraryListingTable.setTableModelFromLibraryCollection(
				IDTDataCache.getMsRtLibraryList(), null);
	}
	
	private void createAdductSelectionBlock(JPanel panel) {
		
		createDefaultAdductsCheckbox = 
				new JCheckBox("Create selected adducts when importing the library:");
		createDefaultAdductsCheckbox.addItemListener(this);
		GridBagConstraints gbc_createDefaultAdductsCheckBox = new GridBagConstraints();
		gbc_createDefaultAdductsCheckBox.anchor = GridBagConstraints.WEST;
		gbc_createDefaultAdductsCheckBox.gridwidth = 2;
		gbc_createDefaultAdductsCheckBox.insets = new Insets(0, 0, 5, 5);
		gbc_createDefaultAdductsCheckBox.gridx = 0;
		gbc_createDefaultAdductsCheckBox.gridy = rowCount;
		panel.add(createDefaultAdductsCheckbox, gbc_createDefaultAdductsCheckBox);	
		
		neutralPolarityWarningLabel = new JLabel("Create template library without spectra");
		neutralPolarityWarningLabel.setForeground(Color.RED);
		neutralPolarityWarningLabel.setFont(new Font("Tahoma", Font.BOLD, 12));
		GridBagConstraints gbc_neutralPolarityWarningLabel = new GridBagConstraints();
		gbc_neutralPolarityWarningLabel.anchor = GridBagConstraints.WEST;
		gbc_neutralPolarityWarningLabel.gridwidth = 2;
		gbc_neutralPolarityWarningLabel.insets = new Insets(0, 0, 5, 0);
		gbc_neutralPolarityWarningLabel.gridx = 2;
		gbc_neutralPolarityWarningLabel.gridy = rowCount;
		panel.add(neutralPolarityWarningLabel, gbc_neutralPolarityWarningLabel);
		neutralPolarityWarningLabel.setVisible(false);

		rowCount++;
		
		adductSelectorPanel = new AdductSelectorPanel(true);
		GridBagConstraints gbc_adductSelectorPanel = new GridBagConstraints();
		gbc_adductSelectorPanel.anchor = GridBagConstraints.WEST;
		gbc_adductSelectorPanel.gridwidth = 4;
		gbc_adductSelectorPanel.insets = new Insets(0, 0, 5, 0);
		gbc_adductSelectorPanel.fill = GridBagConstraints.BOTH;
		gbc_adductSelectorPanel.gridx = 0;
		gbc_adductSelectorPanel.gridy = rowCount;
		gbc_adductSelectorPanel.weighty = 1.0d;
		panel.add(adductSelectorPanel, gbc_adductSelectorPanel);
		adductSelectorPanel.addPolarityListener(this);
	}

	@Override
	public void actionPerformed(ActionEvent e) {

		if(e.getActionCommand().equals(BROWSE))
			selectLibraryFile();
	}
	
	private void selectLibraryFile() {
		
		if(baseDirectory == null || !baseDirectory.exists())
			baseDirectory = new File(MRC2ToolBoxCore.tmpDir);
	
		List<FileFilter>fileFilters = new ArrayList<>();
		fileFilters.add(new FileNameExtensionFilter("TAB-separated text files", "txt", "TXT", "tsv", "TSV"));
		fileFilters.add(new FileNameExtensionFilter("CEF files", "cef", "CEF"));
		fileFilters.add(new FileNameExtensionFilter("Library Editor files", "xml", "XML"));
		NativeJFileChooser fileChooser = new NativeJFileChooser(
				baseDirectory, 
				"Select library file to scan", 
				JFileChooser.FILES_ONLY, 
				false,
				fileFilters,
				false);
		if(fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {

			inputLibraryFile = fileChooser.getSelectedFile();
			if (inputLibraryFile.getName().toLowerCase().endsWith(".txt")
					|| inputLibraryFile.getName().toLowerCase().endsWith(".tsv")) {
				inputLibraryFile = fileChooser.getSelectedFile();
				baseDirectory = inputLibraryFile.getParentFile();
				libFileTextField.setText(inputLibraryFile.getAbsolutePath());
				savePreferences();
			}		
			//	TODO Agilent Library Editor files
			if (inputLibraryFile.getName().toLowerCase().endsWith("mslibrary.xml")) {

				MessageDialog.showWarningMsg(
						"Library Editor files validation under development.", this);
			}
			//	TODO Agilent CEF files
			if (inputLibraryFile.getName().toLowerCase().endsWith(".cef")) {
				MessageDialog.showWarningMsg(
						"CEF library validation under development.", this);
			}	
		}					
	}

	public Polarity getPolarity() {
		return adductSelectorPanel.getPolarity();
	}
	
	public AdductSubset getAdductSubset() {
		return adductSelectorPanel.getAdductSubset();
	}
	
	public Collection<Adduct>getSelectedAdducts(){
		
		if(createDefaultAdductsCheckbox != null 
				&& createDefaultAdductsCheckbox.isSelected())
			return adductSelectorPanel.getSelectedAdducts();
		else 
			return new ArrayList<>();
	}
	
	public boolean createDefaultAdducts() {
		return createDefaultAdductsCheckbox.isSelected();
	}
	
	public File getInputLibraryFile() {
		return inputLibraryFile;
	}
		
	public CompoundValidationType getCompoundValidationType() {
		return (CompoundValidationType)compoundValidationTypeComboBox.getSelectedItem();
	}
	
	public CompoundLibrary getDestinationLibrary() {
		return destinationLibrary;
	}
	
	public CompoundLibrary getMasterLibrary() {
		return libraryListingTable.getSelectedLibrary();
	}

	@Override
	public void itemStateChanged(ItemEvent e) {

		if(e.getSource().equals(createDefaultAdductsCheckbox))			
			toggleAdductSelector(createDefaultAdductsCheckbox.isSelected());
		
		if(e.getStateChange() == ItemEvent.SELECTED) {
			
			if(e.getItem() instanceof Polarity) {
				boolean isNeutral = getPolarity().equals(Polarity.Neutral);
				neutralPolarityWarningLabel.setVisible(isNeutral);
				
				if(isNeutral)
					adductSelectorPanel.clearAdductList();
			}
			if(e.getItem() instanceof CompoundValidationType) {
				
				if(e.getItem().equals(CompoundValidationType.AGAINST_COMPOUND_DATABASE))
					configureForDatabaseValidation();
				
				if(e.getItem().equals(CompoundValidationType.AGAINST_MASTER_LIBRARY))
					configureForMasterLibraryValidation();
			}
		}		
	}
	
	private void toggleAdductSelector(boolean enable) {

		adductSelectorPanel.configureAsActive(enable);
		if(enable && getPolarity().equals(Polarity.Neutral))
			neutralPolarityWarningLabel.setVisible(true);
		if(!enable)
			neutralPolarityWarningLabel.setVisible(false);		
	}

	private void configureForDatabaseValidation() {
		
		libScroll.setVisible(false);
		revalidate();
		repaint();	
	}

	private void configureForMasterLibraryValidation() {
		
		libScroll.setVisible(true);
		revalidate();
		repaint();
	}	
	
	@Override
	public void loadPreferences() {
		loadPreferences(Preferences.userNodeForPackage(this.getClass()));		
	}
	
	@Override
	public void loadPreferences(Preferences preferences) {
		
		this.preferences = preferences;
		baseDirectory = Paths.get(preferences.get(BASE_DIRECTORY, 
				MRC2ToolBoxConfiguration.getDefaultExperimentsDirectory())).toFile();
		CompoundValidationType validationType  = CompoundValidationType.getOptionByName(
				preferences.get(COMPOUND_VALIDATION_TYPE,CompoundValidationType.AGAINST_MASTER_LIBRARY.name()));
		compoundValidationTypeComboBox.setSelectedItem(validationType);
		if(validationType.equals(CompoundValidationType.AGAINST_COMPOUND_DATABASE))
			configureForDatabaseValidation();
		
		if(validationType.equals(CompoundValidationType.AGAINST_MASTER_LIBRARY))
			configureForMasterLibraryValidation();		
		
		if(createDefaultAdductsCheckbox != null) {
			createDefaultAdductsCheckbox.setSelected(preferences.getBoolean(CREATE_DEFAULT_ADDUCTS, false));
			Polarity adductPolarity  = Polarity.getPolarityByCode(
					preferences.get(DEFAULT_ADDUCTS_POLARITY, Polarity.Neutral.getCode()));
			adductSelectorPanel.setPolarity(adductPolarity);
		}
	}	

	@Override
	public void savePreferences() {

		preferences = Preferences.userNodeForPackage(this.getClass());
		if(baseDirectory != null)
			preferences.put(BASE_DIRECTORY, baseDirectory.getAbsolutePath());
		
		preferences.put(COMPOUND_VALIDATION_TYPE, getCompoundValidationType().name());
		
		if(createDefaultAdductsCheckbox != null)
			preferences.putBoolean(CREATE_DEFAULT_ADDUCTS, createDefaultAdducts());
		
		if(adductSelectorPanel != null)
			preferences.put(DEFAULT_ADDUCTS_POLARITY, getPolarity().getCode());
	}

	public Collection<String> validateFormData(boolean validateCompoundsOnly) {
	    Collection<String>errors = new ArrayList<String>();
	    
	    if(getInputLibraryFile() == null || !getInputLibraryFile().exists())
	    	errors.add("Library file for import/verification not selected.");
	    	
	    if(getCompoundValidationType().equals(CompoundValidationType.AGAINST_MASTER_LIBRARY)
	    		&&  getMasterLibrary() == null) {
	    	errors.add("Master library must be selected\n"
	    			+ "when verification against the library is chosen.");
	    }
	    if(createDefaultAdducts() && !getPolarity().equals(Polarity.Neutral)
	    		&& getSelectedAdducts().isEmpty()) {
	    	errors.add("At least one adduct must be selected\n"
	    			+ "when \"Create selected adducts\" checkbox is checked");
	    }	    		    
	    return errors;
	}
}




