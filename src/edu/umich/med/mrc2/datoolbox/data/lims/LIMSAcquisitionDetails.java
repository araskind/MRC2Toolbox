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

public class LIMSAcquisitionDetails implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 13350866688921077L;
	
	private final String polarity;
	private final String methodName;
	private final String ionizationType;
	private final String massAnalyzer;
	private final String msType;
	private final String columnName;
	private final String columnChemistry;
	private final String instrument;

	public LIMSAcquisitionDetails(
			String polarity,
			String methodName,
			String ionizationType,
			String massAnalyzer,
			String msType,
			String columnName,
			String columnChemistry,
			String instrument) {
		super();
		this.polarity = polarity;
		this.methodName = methodName;
		this.ionizationType = ionizationType;
		this.massAnalyzer = massAnalyzer;
		this.msType = msType;
		this.columnName = columnName;
		this.columnChemistry = columnChemistry;
		this.instrument = instrument;
	}

	public String getPolarity() {
		return polarity;
	}

	public String getMethodName() {
		return methodName;
	}

	public String getIonizationType() {
		return ionizationType;
	}

	public String getMassAnalyzer() {
		return massAnalyzer;
	}

	public String getMsType() {
		return msType;
	}

	public String getColumnName() {
		return columnName;
	}

	public String getColumnChemistry() {
		return columnChemistry;
	}

	public String getInstrument() {
		return instrument;
	}
}
