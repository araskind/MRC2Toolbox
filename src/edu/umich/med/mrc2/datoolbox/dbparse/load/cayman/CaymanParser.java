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

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import org.openscience.cdk.exception.CDKException;
import org.openscience.cdk.inchi.InChIGenerator;
import org.openscience.cdk.inchi.InChIGeneratorFactory;
import org.openscience.cdk.interfaces.IAtomContainer;

import edu.umich.med.mrc2.datoolbox.data.enums.MoleculeProperties;
import edu.umich.med.mrc2.datoolbox.utils.ChemInfoUtils;
import io.github.dan2097.jnainchi.InchiStatus;

public class CaymanParser {
	
	private CaymanParser() {
		/* This utility class should not be instantiated */
	}
	
	private static final Logger logger = LogManager.getLogger(CaymanParser.class);


	public static CaymanRecord parseMoleculeToCaymanRecord(IAtomContainer molecule) {

		try {
			generateMoleculeProperties(molecule);
		} catch (CDKException e) {
			logger.error("*** Failed to generate properties for molecule ***", e);
		}	
		String itemNumber = 
				(String) molecule.getProperties().get(CaymanFields.ITEM_NUMBER.getName());
		CaymanRecord cRecord = new CaymanRecord(itemNumber);
		cRecord.setName((String) molecule.getProperties().get(CaymanFields.ITEM_NAME.getName()));
		cRecord.setFormula((String) molecule.getProperties().get(CaymanFields.FORMULA.getName()));
		cRecord.setCas((String) molecule.getProperties().get(CaymanFields.CAS_NUMBER.getName()));
		cRecord.setInchi((String) molecule.getProperties().get(MoleculeProperties.INCHI.name()));
		cRecord.setInchiKey((String) molecule.getProperties().get(MoleculeProperties.INCHIKEY.name()));
		cRecord.setSmiles((String) molecule.getProperties().get(MoleculeProperties.SMILES_ISOMERIC.name()));
		return cRecord;
	}
	
	private static void generateMoleculeProperties(IAtomContainer molecule) throws CDKException {
		
		InChIGenerator inChIGenerator = InChIGeneratorFactory.getInChIGenerator(molecule);
		InchiStatus ret = inChIGenerator.getStatus();
		if (ret == InchiStatus.SUCCESS || ret == InchiStatus.WARNING) {
			molecule.setProperty(MoleculeProperties.INCHI.name(), inChIGenerator.getInchi());
			molecule.setProperty(MoleculeProperties.INCHIKEY.name(), inChIGenerator.getInchiKey());
		}
		String smiles = ChemInfoUtils.generateIsomericSmilesForMolecule(molecule);
		molecule.setProperty(MoleculeProperties.SMILES_ISOMERIC.name(), smiles);
	}
}
