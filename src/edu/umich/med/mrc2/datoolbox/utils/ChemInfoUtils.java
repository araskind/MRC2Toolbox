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

package edu.umich.med.mrc2.datoolbox.utils;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import org.openscience.cdk.CDKConstants;
import org.openscience.cdk.config.IsotopeFactory;
import org.openscience.cdk.config.Isotopes;
import org.openscience.cdk.exception.CDKException;
import org.openscience.cdk.exception.InvalidSmilesException;
import org.openscience.cdk.formula.MolecularFormulaRange;
import org.openscience.cdk.inchi.InChIGenerator;
import org.openscience.cdk.inchi.InChIGeneratorFactory;
import org.openscience.cdk.inchi.InChIToStructure;
import org.openscience.cdk.interfaces.IAtomContainer;
import org.openscience.cdk.interfaces.IChemObjectBuilder;
import org.openscience.cdk.interfaces.IIsotope;
import org.openscience.cdk.interfaces.IMolecularFormula;
import org.openscience.cdk.silent.SilentChemObjectBuilder;
import org.openscience.cdk.smarts.SmartsPattern;
import org.openscience.cdk.smiles.SmiFlavor;
import org.openscience.cdk.smiles.SmilesGenerator;
import org.openscience.cdk.smiles.SmilesParser;
import org.openscience.cdk.tools.manipulator.MolecularFormulaManipulator;

import edu.umich.med.mrc2.datoolbox.data.enums.InChiKeyCharge;
import edu.umich.med.mrc2.datoolbox.data.enums.MoleculeProperties;
import io.github.dan2097.jnainchi.InchiStatus;

public class ChemInfoUtils {
	
	private static final Logger logger = LogManager.getLogger(ChemInfoUtils.class);

	private ChemInfoUtils() {
		/* This utility class should not be instantiated */
	}
	
	private static final IChemObjectBuilder builder = 
			SilentChemObjectBuilder.getInstance();
	private static final SmilesGenerator smilesGenerator = 
			new SmilesGenerator(SmiFlavor.Isomeric);	
	private static final SmilesParser smilesParser = 
			new SmilesParser(builder);
	
	private static final Pattern inchiKeyPatternOne = Pattern.compile("SA-[KLMNOPR]$");
	private static final Pattern inchiKeyPatternTwo = Pattern.compile("NA-[KLMNOPR]$");
	private static final Pattern completeInchiKeyPattern = Pattern.compile("^[A-Z]{14}-[A-Z]{8}[NS]A-[HIJKLMNOPRSTU]$");
	private static final Pattern inchiKey2DPattern = Pattern.compile("^[A-Z]{14}$");
	
	public static int getChargeFromInChiKey(String inChiKey) {
		
		if(inChiKey == null || inChiKey.isEmpty())
			return 0;
		
		String lastChar = inChiKey.substring(inChiKey.length() - 1);				
		return InChiKeyCharge.getChargeByCode(lastChar);
	}
	
	public static IAtomContainer generateMoleculeFromInchi(String inchi) throws CDKException {

		InChIToStructure intostruct = InChIToStructure.fromInChI(inchi, builder);
		if(intostruct != null) {
			
			InchiStatus ret = intostruct.getStatus();
			if (ret == InchiStatus.WARNING) {
				logger.warn(String.format("InChI warning: %s", intostruct.getMessage()));
			} else if (ret != InchiStatus.SUCCESS) {
				logger.error(String.format("Structure generation failed: %s [ %s ]", 
						ret.toString(), intostruct.getMessage()));
				return null;
			}
			return intostruct.getAtomContainer();
		}
		else
			return null;
	}
	
	public static IAtomContainer generateMoleculeFromSMILES(String smiles) {
		
		IAtomContainer mol = null;
		if (smiles == null || smiles.isEmpty() || smiles.equals("NoSmile")) 
			return null;

		try {
			mol = smilesParser.parseSmiles(smiles);
		} catch (Exception e) {
			logger.error(String.format("Unable to generate molecule from SMILES %s", smiles), e);
		}
		return mol;
	}
	
	public static IAtomContainer generateMoleculeWithInchiFromSMILES(String smiles) throws CDKException {
		
		if (smiles == null)
			return null;

		IAtomContainer mol = null;
		try {
			mol = smilesParser.parseSmiles(smiles);
		}
		catch (Exception e) {
			logger.error(String.format("Unable to generate molecule from SMILES %s", smiles), e);
			return null;
		}
		if(mol != null) {
			InChIGenerator inChIGenerator = InChIGeneratorFactory.getInChIGenerator(mol);
			InchiStatus ret = inChIGenerator.getStatus();
			if (ret == InchiStatus.WARNING || ret == InchiStatus.SUCCESS) {

				mol.setProperty(MoleculeProperties.INCHI.name(), inChIGenerator.getInchi());
				mol.setProperty(MoleculeProperties.INCHIKEY.name(), inChIGenerator.getInchiKey());
				return mol;
			}
		}
		return null;
	}
	
	public static String generateFormulaStringFromSMILES(String smiles) throws CDKException {
		
		IAtomContainer mol = null;
		if (smiles == null || smiles.isEmpty() || smiles.equals("NoSmile")) 
			return null;

		try {
			mol = smilesParser.parseSmiles(smiles);
		} catch (Exception e) {
			logger.error(String.format("Unable to generate molecule from SMILES %s", smiles), e);
		}
		if(mol != null) {
			IMolecularFormula mf = MolecularFormulaManipulator.getMolecularFormula(mol);
			if(mf != null)
				return MolecularFormulaManipulator.getString(mf);
		}
		return null;
	}
	
	public static String generateIsomericSmilesForMolecule(IAtomContainer molecule) {
		
		String smiles = null;
		try {
			smiles = smilesGenerator.create(molecule);
		} catch (NullPointerException | CDKException e) {
			logger.error(String.format("Unable to generate SMILES for molecule %s", 
					molecule.getProperty(CDKConstants.TITLE)), e);
			return null;
		}
		return smiles;
	}
	
	public static String generateInchiForMolecule(IAtomContainer molecule) throws CDKException {
		
		InChIGenerator inChIGenerator = InChIGeneratorFactory.getInChIGenerator(molecule);
		InchiStatus ret = inChIGenerator.getStatus();
		if (ret == InchiStatus.SUCCESS || ret == InchiStatus.WARNING)
			return inChIGenerator.getInchi();
		else
			return null;
	}
	
	public static String switchInchiKeyVersion(String inchiKey) {
		
		String newKey = null;
		Matcher regexMatcher = inchiKeyPatternOne.matcher(inchiKey);
		if(regexMatcher.find() && regexMatcher.group(0) != null) {
	
			String suffix = regexMatcher.group(0);
			newKey = inchiKey.replaceFirst(suffix + "$", "NA-" + suffix.charAt(suffix.length()-1));
		}
		if(newKey == null) {
			
			regexMatcher = inchiKeyPatternTwo.matcher(inchiKey);
			if(regexMatcher.find() && regexMatcher.group(0) != null) {
	
				String suffix = regexMatcher.group(0);
				newKey = inchiKey.replaceFirst(suffix + "$", "SA-" + suffix.charAt(suffix.length()-1));
			}
		}
		return newKey;
	}
	
	public static boolean isInchiKeyValid(String inchiKey) {
		
		Matcher regexMatcher = completeInchiKeyPattern.matcher(inchiKey);
		return(regexMatcher.find() && regexMatcher.group(0) != null);
	}
	
	public static boolean isInchiKey2DValid(String inchiKey2D) {
		
		Matcher regexMatcher = inchiKey2DPattern.matcher(inchiKey2D);
		return(regexMatcher.find() && regexMatcher.group(0) != null);
	}
	
	public static boolean isSMARTSstringValid(String smartsString) {
		
		SmartsPattern pattern = null;
		try {
			pattern = SmartsPattern.create(smartsString, builder);
		} catch (Exception e) {
			logger.error(String.format("Unable to validate SMARTS string %s", smartsString), e);
		}
		return(pattern != null);
	}
	
	public static boolean doSMILESmatchSMATRSpattern(String smilesString, String smartsString) {

		IAtomContainer atomContainer = null;
		try {
			atomContainer = smilesParser.parseSmiles(smilesString);
		} catch (InvalidSmilesException e) {
			logger.error(String.format("Unable to generate molecule from SMILES %s", smilesString), e);
		}
		if(atomContainer == null)
			return false;
		
		SmartsPattern pattern = null;
		try {
			pattern = SmartsPattern.create(smartsString, builder);
		} catch (Exception e) {
			logger.error(String.format("Unable parse SMARTS %s", smartsString), e);
		}
		if(pattern == null)
			return false;
				
		return pattern.matches(atomContainer);
	}
	
	public static boolean containsFormula(String parent, String sub) {
		
	    if (parent == null || sub == null || parent.isBlank() || sub.isBlank())
	        return false;
	    
		IMolecularFormula parentFormula = 
				MolecularFormulaManipulator.getMolecularFormula(parent, builder);
		IMolecularFormula subFormula = 
				MolecularFormulaManipulator.getMolecularFormula(parent, builder);	
		return containsFormula(parentFormula, subFormula);
	}

	public static boolean containsFormula(IMolecularFormula parent, IMolecularFormula sub) {
		
	    if (parent == null || sub == null)
	        return false;
	    
	    for (IIsotope isotope : sub.isotopes()) {
	        int requiredCount = sub.getIsotopeCount(isotope);
	        int availableCount = parent.getIsotopeCount(isotope);
	        if (availableCount < requiredCount) {
	            return false;
	        }
	    }
	    return true;
	}
	
	public static MolecularFormulaRange createMolecularFormulaRangeFromFormula(IMolecularFormula ref) {
		
		if(ref == null)
			return null;
		
		MolecularFormulaRange limits = new MolecularFormulaRange();
		for (IIsotope iso : ref.isotopes()) {
		    limits.addIsotope(iso, 0, ref.getIsotopeCount(iso));
		}
		return limits;
	}
	
	public static void resolveFormulaIsotopes(IMolecularFormula formula) {
		
		IsotopeFactory factory = null;
		try {
			factory = Isotopes.getInstance();
		} catch (IOException e) {
			logger.error("Failed to get Isotopes instance", e);
		}
		for (IIsotope iso : formula.isotopes()) {
		    if (iso.getExactMass() == null) {
		        IIsotope ref = (iso.getMassNumber() != null)
		                ? factory.getIsotope(iso.getSymbol(), iso.getMassNumber())
		                : factory.getMajorIsotope(iso.getSymbol());
		        if (ref != null) {
		            iso.setExactMass(ref.getExactMass());
		            iso.setNaturalAbundance(ref.getNaturalAbundance());
		        }
		    }
		}
	}
}



