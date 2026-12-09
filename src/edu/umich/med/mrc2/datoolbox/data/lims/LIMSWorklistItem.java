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
import java.util.Date;

import edu.umich.med.mrc2.datoolbox.data.DataFile;
import edu.umich.med.mrc2.datoolbox.data.ExperimentalSample;
import edu.umich.med.mrc2.datoolbox.data.WorklistItem;

public class LIMSWorklistItem extends WorklistItem implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 3966153123806953344L;
	private DataAcquisitionMethod acquisitionMethod;
	private ExperimentalSample sample;
	private LIMSSamplePreparation samplePrep;
	private String prepItemId;
	private double injectionVolume;

	public LIMSWorklistItem(DataFile dataFile) {
		super(dataFile);
	}

	public LIMSWorklistItem(
			DataFile dataFile,
			ExperimentalSample sample,
			DataAcquisitionMethod acquisitionMethod,
			LIMSSamplePreparation samplePrep,
			String prepItemId,
			Date timestamp,
			double injectionVolume) {

		super(dataFile);
		this.sample = sample;
		this.acquisitionMethod = acquisitionMethod;
		this.samplePrep = samplePrep;
		this.prepItemId = prepItemId;
		this.timeStamp = timestamp;
		this.injectionVolume = injectionVolume;
	}

	public LIMSWorklistItem(WorklistItem item) {
		super(item.getDataFile());
		this.timeStamp = item.getTimeStamp();
		this.properties.putAll(item.getProperties());
	}

	public DataAcquisitionMethod getAcquisitionMethod() {
		return acquisitionMethod;
	}

	public ExperimentalSample getSample() {
		return sample;
	}

	public LIMSSamplePreparation getSamplePrep() {
		return samplePrep;
	}

	public String getPrepItemId() {
		return prepItemId;
	}

	public void setAcquisitionMethod(DataAcquisitionMethod acquisitionMethod) {
		this.acquisitionMethod = acquisitionMethod;
	}

	public void setSample(ExperimentalSample sample) {
		this.sample = sample;
	}

	public void setSamplePrep(LIMSSamplePreparation samplePrep) {
		this.samplePrep = samplePrep;
	}

	public void setPrepItemId(String prepItemId) {
		this.prepItemId = prepItemId;
	}

	public double getInjectionVolume() {
		return injectionVolume;
	}

	public void setInjectionVolume(double injectionVolume) {
		this.injectionVolume = injectionVolume;
	}

}
