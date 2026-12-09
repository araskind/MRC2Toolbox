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

package edu.umich.med.mrc2.datoolbox.data.lims;

import java.io.Serializable;

import edu.umich.med.mrc2.datoolbox.data.IDTExperimentalSample;

public class IDTMsSummary implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 7541385357499297744L;
	private String dataBundleId;
	private LIMSExperiment experiment;
	private IDTExperimentalSample sample;
	private DataAcquisitionMethod acquisitionMethod;
	private DataExtractionMethod dataExtractionMethod;
	private int featureCount;
	private double collisionEnergy;

	public IDTMsSummary(String dataBundleId, int featureCount) {
		super();
		this.dataBundleId = dataBundleId;
		this.featureCount = featureCount;
	}

	public IDTMsSummary(int featureCount) {
		super();
		this.featureCount = featureCount;
	}

	public String getDataBundleId() {
		return dataBundleId;
	}

	public LIMSExperiment getExperiment() {
		return experiment;
	}

	public IDTExperimentalSample getSample() {
		return sample;
	}

	public DataAcquisitionMethod getAcquisitionMethod() {
		return acquisitionMethod;
	}

	public DataExtractionMethod getDataExtractionMethod() {
		return dataExtractionMethod;
	}

	public int getFeatureCount() {
		return featureCount;
	}

	public void setDataBundleId(String dataBundleId) {
		this.dataBundleId = dataBundleId;
	}

	public void setExperiment(LIMSExperiment experiment) {
		this.experiment = experiment;
	}

	public void setSample(IDTExperimentalSample sample) {
		this.sample = sample;
	}

	public void setAcquisitionMethod(DataAcquisitionMethod acquisitionMethod) {
		this.acquisitionMethod = acquisitionMethod;
	}

	public void setDataExtractionMethod(DataExtractionMethod dataExtractionMethod) {
		this.dataExtractionMethod = dataExtractionMethod;
	}

	public void setFeatureCount(int featureCount) {
		this.featureCount = featureCount;
	}

	public double getCollisionEnergy() {
		return collisionEnergy;
	}

	public void setCollisionEnergy(double collisionEnergy) {
		this.collisionEnergy = collisionEnergy;
	}



}
