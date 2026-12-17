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

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;

import org.apache.commons.lang.StringUtils;
import org.openscience.cdk.config.IsotopeFactory;
import org.openscience.cdk.config.Isotopes;
import org.openscience.cdk.formula.MolecularFormulaGenerator;
import org.openscience.cdk.formula.MolecularFormulaRange;
import org.openscience.cdk.interfaces.IChemObjectBuilder;
import org.openscience.cdk.interfaces.IMolecularFormula;
import org.openscience.cdk.silent.SilentChemObjectBuilder;
import org.openscience.cdk.tools.manipulator.MolecularFormulaManipulator;

import edu.umich.med.mrc2.datoolbox.utils.ChemInfoUtils;
import edu.umich.med.mrc2.datoolbox.utils.DelimitedTextParser;
import edu.umich.med.mrc2.datoolbox.utils.MsUtils;
import edu.umich.med.mrc2.datoolbox.utils.Range;

public class MSMSFragmentFormulaGenerator {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		File inputData = new File("E:\\DataAnalysis\\MSMS\\Oxilipins.txt");
		File outputData = new File("E:\\DataAnalysis\\MSMS\\Oxilipins_with_frag_formulas.txt");
		double massErrorPpm = 20.0d;
		generateFragmentFormulas(inputData, massErrorPpm, outputData);		
	}

	private static void generateFragmentFormulas(
			File inputData, 
			double massErrorPpm,
			File outputData) {
		List<FragmentFormulaGeneratorDataObject>inputObjectList = parseInputFile(inputData);
		generateFragmentFormulas(inputObjectList, massErrorPpm);
		createOutput(inputObjectList, outputData);
	}
	
	private static void createOutput(List<FragmentFormulaGeneratorDataObject> inputObjectList, File outputData) {
		List<String> output = new ArrayList<>();
		List<String>line = new ArrayList<>();
		for(FragmentFormulaGeneratorDataObject  ffo : inputObjectList) {
			
			for(Entry<Double, List<IMolecularFormula>> fragMapEntry : ffo.getFragmentFormulaMap().entrySet()) {
				line.clear();
				line.add(ffo.getCompoundName());
				line.add(ffo.getExtendedName());
				line.add(ffo.getFormula());
				line.add(Double.toString(fragMapEntry.getKey()));
				line.add(getConcatenatedFormulaString(fragMapEntry.getValue()));
				output.add(StringUtils.join(line, DelimitedTextParser.TAB_DELIMITER));
			}
		}
		try {
		    Files.write(outputData.toPath(), 
		    		output,
		            StandardCharsets.UTF_8,
		            StandardOpenOption.CREATE, 
		            StandardOpenOption.TRUNCATE_EXISTING);
		} catch (IOException e) {
		    e.printStackTrace();
		}
	}
	
	private static String getConcatenatedFormulaString(List<IMolecularFormula>formulaList) {
		
		List<String>line = new ArrayList<>();
		for(IMolecularFormula mf : formulaList)
			line.add(MolecularFormulaManipulator.getString(mf));
				
		return StringUtils.join(line, ", ");
	}

	private static void generateFragmentFormulas(
			List<FragmentFormulaGeneratorDataObject>inputObjectList,
			double massErrorPpm){
		
		final IChemObjectBuilder builder = SilentChemObjectBuilder.getInstance();
		IsotopeFactory factory = null;
		try {
			factory = Isotopes.getInstance();
		} catch (IOException e) {
			e.printStackTrace();
		}
		for(FragmentFormulaGeneratorDataObject ffo : inputObjectList) {
			
			IMolecularFormula parentFormula = 
					MolecularFormulaManipulator.getMolecularFormula(ffo.getFormula(), builder);
			ChemInfoUtils.resolveFormulaIsotopes(parentFormula);		    
			MolecularFormulaRange parentElementsRange = 
					ChemInfoUtils.createMolecularFormulaRangeFromFormula(parentFormula);
			for(double fragMass : ffo.getFragmentMasses()) {
				
				Range massRange = MsUtils.createPpmMassRange(fragMass, massErrorPpm);
				MolecularFormulaGenerator mfg = new MolecularFormulaGenerator(
						builder, massRange.getMin(), massRange.getMax(), parentElementsRange);
				for (IMolecularFormula nextFormula = mfg.getNextFormula(); nextFormula != null; nextFormula = mfg.getNextFormula()) {
					
					if(ChemInfoUtils.containsFormula(parentFormula, nextFormula)) {
						
						ffo.getFragmentFormulaMap().computeIfAbsent(fragMass, _-> new ArrayList<>());
						ffo.getFragmentFormulaMap().get(fragMass).add(nextFormula);
					}
				}
			}
		}
	}
	
	private static List<FragmentFormulaGeneratorDataObject>parseInputFile(File inputData){
		
		List<FragmentFormulaGeneratorDataObject>inputObjects = new ArrayList<>();
		String[][]inputDataArray = DelimitedTextParser.parseTextFileWithEncoding(inputData, '\t');
		for(int i=1; i<inputDataArray.length; i++) {
			
			FragmentFormulaGeneratorDataObject ffo = 
					new FragmentFormulaGeneratorDataObject(
							inputDataArray[i][0],
							inputDataArray[i][1],
							inputDataArray[i][2]);
			if(inputDataArray[i][3].contains(",")) {
				String[] fragMasses = inputDataArray[i][3].split(",");
				for(String fm : fragMasses)
					ffo.getFragmentMasses().add(Double.valueOf(fm));
			}
			else {
				if(!inputDataArray[i][3].isBlank())
					ffo.getFragmentMasses().add(Double.valueOf(inputDataArray[i][3]));
			}
			inputObjects.add(ffo);
		}
		return inputObjects;		
	}
}
