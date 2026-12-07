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

package edu.umich.med.mrc2.datoolbox.gui.expsetup.clustlist;

import java.util.ArrayList;
import java.util.List;

import edu.umich.med.mrc2.datoolbox.data.MsFeatureClusterSet;
import edu.umich.med.mrc2.datoolbox.gui.tables.BasicTableModel;
import edu.umich.med.mrc2.datoolbox.gui.tables.ColumnContext;
import edu.umich.med.mrc2.datoolbox.project.DataAnalysisProject;

public class MsFeatureClusterSetTableModel extends BasicTableModel {

	/**
	 *
	 */
	private static final long serialVersionUID = 4967712824728182990L;

	public static final String ACTIVE_COLUMN = "Active";
	public static final String FEATURE_CLUSTER_SET_COLUMN = "Feature cluster set";
	public static final String NUM_CLUSTERS_COLUMN = "##";

	public MsFeatureClusterSetTableModel() {
		super();
		columnArray = new ColumnContext[] {
			new ColumnContext(ACTIVE_COLUMN, ACTIVE_COLUMN, Boolean.class, false),
			new ColumnContext(FEATURE_CLUSTER_SET_COLUMN, FEATURE_CLUSTER_SET_COLUMN, MsFeatureClusterSet.class, false),
			new ColumnContext(NUM_CLUSTERS_COLUMN, "Number of features in the subset", Integer.class, false)
		};
	}

	public void setModelFromProject(DataAnalysisProject currentProject) {

		setRowCount(0);
		if (currentProject == null)
			return;

		List<Object[]>rowData = new ArrayList<Object[]>();
		for (MsFeatureClusterSet cfs : currentProject.getFeatureClusterSets()) {

			Object[] obj = {
				cfs.isActive(),
				cfs,
				cfs.getClusters().size()
			};
			rowData.add(obj);
		}
		if(!rowData.isEmpty())
			addRows(rowData);
	}
}
















