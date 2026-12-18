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

package edu.umich.med.mrc2.datoolbox.dbparse.load.cayman;

public class CaymanRecord {

	private final String itemNumber;
	private String name;
	private String formula;
	private String cas;
	private String smiles;
	private String inchi;
	private String inchiKey;
	
	public CaymanRecord(String itemNumber) {
		super();
		this.itemNumber = itemNumber;
	}

	public CaymanRecord(
			String itemNumber, 
			String name, 
			String formula, 
			String cas, 
			String smiles, 
			String inchi,
			String inchiKey) {
		this(itemNumber);
		this.name = name;
		this.formula = formula;
		this.cas = cas;
		this.smiles = smiles;
		this.inchi = inchi;
		this.inchiKey = inchiKey;
	}

	public String getItemNumber() {
		return itemNumber;
	}

	public String getName() {
		return name;
	}

	public String getFormula() {
		return formula;
	}

	public String getCas() {
		return cas;
	}

	public String getSmiles() {
		return smiles;
	}

	public String getInchi() {
		return inchi;
	}

	public String getInchiKey() {
		return inchiKey;
	}

	public void setName(String name) {
		this.name = name;
	}

	public void setFormula(String formula) {
		this.formula = formula;
	}

	public void setCas(String cas) {
		this.cas = cas;
	}

	public void setSmiles(String smiles) {
		this.smiles = smiles;
	}

	public void setInchi(String inchi) {
		this.inchi = inchi;
	}

	public void setInchiKey(String inchiKey) {
		this.inchiKey = inchiKey;
	}	
}
