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

package edu.umich.med.mrc2.datoolbox.dmutils;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import org.openscience.cdk.interfaces.IMolecularFormula;

public class FragmentFormulaGeneratorDataObject {

	private final String compoundName;
	private final String extendedName;
	private final String formula;
	private final Set<Double>fragmentMasses;
	private final Map<Double, List<IMolecularFormula>>fragmentFormulaMap;
	
	public FragmentFormulaGeneratorDataObject(
			String compoundName, 
			String extendedName, 
			String formula) {
		super();
		this.compoundName = compoundName;
		this.extendedName = extendedName;
		this.formula = formula.replaceAll("D", "[2H]");;
		
		fragmentMasses = new TreeSet<>();
		fragmentFormulaMap = new TreeMap<>();
	}

	public String getCompoundName() {
		return compoundName;
	}

	public String getExtendedName() {
		return extendedName;
	}

	public String getFormula() {
		return formula;
	}

	public Set<Double> getFragmentMasses() {
		return fragmentMasses;
	}

	public Map<Double, List<IMolecularFormula>> getFragmentFormulaMap() {
		return fragmentFormulaMap;
	}
	
	
}
