/*******************************************************************************
 *
 * (C) Copyright 2018-2020 MRC2 (http://mrc2.umich.edu).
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

package edu.umich.med.mrc2.datoolbox.gui.expsetup.clustlist;

import java.awt.BorderLayout;
import java.io.File;

import javax.swing.Icon;
import javax.swing.JScrollPane;
import javax.swing.event.ListSelectionEvent;

import edu.umich.med.mrc2.datoolbox.data.MsFeatureClusterSet;
import edu.umich.med.mrc2.datoolbox.gui.communication.ExperimentDesignEvent;
import edu.umich.med.mrc2.datoolbox.gui.communication.ExperimentDesignSubsetEvent;
import edu.umich.med.mrc2.datoolbox.gui.communication.FeatureSetEvent;
import edu.umich.med.mrc2.datoolbox.gui.communication.MsFeatureEvent;
import edu.umich.med.mrc2.datoolbox.gui.main.DockableMRC2ToolboxPanel;
import edu.umich.med.mrc2.datoolbox.gui.utils.GuiUtils;
import edu.umich.med.mrc2.datoolbox.main.MRC2ToolBoxCore;
import edu.umich.med.mrc2.datoolbox.project.DataAnalysisProject;
import edu.umich.med.mrc2.datoolbox.taskcontrol.TaskEvent;

public class FeatureClusterSetsPanel extends DockableMRC2ToolboxPanel {

	private MsFeatureClusterSet activeSet;
	private static final Icon componentIcon = GuiUtils.getIcon("clusterFeatureTable", 16);
	private static final File layoutConfigFile = 
			new File(MRC2ToolBoxCore.configDir + "FeatureClusterSetsPanel.layout");
	
	private final MsFeatureClusterSetTable clusterSetTable;
	
	public FeatureClusterSetsPanel() {
	
		super("FeatureClusterSetsPanel.layout", "Feature cluster sets", componentIcon);
		setLayout(new BorderLayout(0, 0));
		
		clusterSetTable = new MsFeatureClusterSetTable();
		add(new JScrollPane(clusterSetTable), BorderLayout.CENTER);
		loadLayout(layoutConfigFile);
		populatePanelsMenu();
	}
	
	@Override
	public void statusChanged(TaskEvent e) {
		// TODO Auto-generated method stub

	}

	@Override
	public void designStatusChanged(ExperimentDesignEvent e) {
		// TODO Auto-generated method stub

	}

	@Override
	public void designSetStatusChanged(ExperimentDesignSubsetEvent e) {
		// TODO Auto-generated method stub

	}

	@Override
	public void msFeatureStatusChanged(MsFeatureEvent e) {
		// TODO Auto-generated method stub

	}

	@Override
	public void featureSetStatusChanged(FeatureSetEvent e) {
		// TODO Auto-generated method stub

	}

	@Override
	public void valueChanged(ListSelectionEvent e) {
		// TODO Auto-generated method stub

	}

	@Override
	public void clearPanel() {
		// TODO Auto-generated method stub
		clusterSetTable.clearTable();
	}

	@Override
	public void reloadDesign() {
		// TODO Auto-generated method stub

	}

	@Override
	protected void executeAdminCommand(String command) {
		// TODO Auto-generated method stub

	}

	@Override
	public File getLayoutFile() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void updateGuiWithRecentData() {
		// TODO Auto-generated method stub

	}
	
	@Override
	public void closeExperiment() {

		super.closeExperiment();
		clearPanel();
	}
	
	public void loadProjectData(DataAnalysisProject currentProject) {
		clusterSetTable.setModelFromProject(currentProject);
	}
}
