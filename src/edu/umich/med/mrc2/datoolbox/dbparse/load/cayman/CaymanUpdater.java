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

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import org.apache.commons.lang.StringUtils;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import org.openscience.cdk.CDKConstants;
import org.openscience.cdk.DefaultChemObjectBuilder;
import org.openscience.cdk.interfaces.IAtomContainer;
import org.openscience.cdk.io.iterator.IteratingSDFReader;

import edu.umich.med.mrc2.datoolbox.database.ConnectionManager;
import edu.umich.med.mrc2.datoolbox.main.MRC2ToolBoxCore;
import edu.umich.med.mrc2.datoolbox.main.config.FilePreferencesFactory;
import edu.umich.med.mrc2.datoolbox.main.config.MRC2ToolBoxConfiguration;
import edu.umich.med.mrc2.datoolbox.utils.DelimitedTextParser;

public class CaymanUpdater {
	
	private static final Logger logger = LogManager.getLogger(CaymanUpdater.class);

	
	public static void main() {

		System.setProperty("java.util.prefs.PreferencesFactory", 
				FilePreferencesFactory.class.getName());
		System.setProperty(FilePreferencesFactory.SYSTEM_PROPERTY_FILE, 
				MRC2ToolBoxCore.configDir + "MRC2ToolBoxPrefs.txt");
		MRC2ToolBoxConfiguration.initConfiguration();
		
		//	File caymanSdfFile = new File("E:\\DataAnalysis\\Databases\\Cayman\\CaymanStructureDefinitions.sdf");
		//	parseAndUploadCaymanData(caymanSdfFile);
		double massWindowMda = 10.0;
		extractMajorFragmentsAndFormulas(massWindowMda);
	}

	private static void parseAndUploadCaymanData(File caymanSdfFile) {

		Collection<CaymanRecord>cRecords = parseFileToRecords(caymanSdfFile);
		System.out.println("\n********************\n");
		System.out.println(cRecords.size() + " records processed, starting upload..");
		System.out.println("\n********************\n");
		try {
			uploadRecordsToDatabase(cRecords);
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}		
	}
	
	private static void uploadRecordsToDatabase(Collection<CaymanRecord> cRecords) throws SQLException{

		Connection conn = ConnectionManager.getConnection();
		String query = "INSERT INTO COMPOUNDDB.CAYMAN_COMPOUND_DATA "
				+ "(ITEM_NUMBER, NAME, MOL_FORMULA, CAS_NUMBER, INCHI, INCHI_KEY, SMILES) "
				+ "VALUES(?, ?, ?, ?, ?, ?, ?)";
		try(PreparedStatement ps = conn.prepareStatement(query)){

			for(CaymanRecord cr : cRecords) {
				
				if(cr.getItemNumber() != null) {			
					ps.setString(1, cr.getItemNumber());
					ps.setString(2, cr.getName());
					ps.setString(3, cr.getFormula());
					ps.setString(4, cr.getCas());
					ps.setString(5, cr.getInchi());
					ps.setString(6, cr.getInchiKey());
					ps.setString(7, cr.getSmiles());				
					ps.executeUpdate();
				}
				else {
					String name = cr.getName();
					if(name == null || name.isBlank())
						name = "UNKNOWN";
					
					logger.error(String.format("Missing item number %s", name));
				}
			}			 
		}	
		ConnectionManager.releaseConnection(conn);
	}

	private static Collection<CaymanRecord> parseFileToRecords(File sdfInputFile) {

		Collection<CaymanRecord>records = new ArrayList<CaymanRecord>();
		try(IteratingSDFReader reader = new IteratingSDFReader(
				new FileInputStream(sdfInputFile), DefaultChemObjectBuilder.getInstance())){
			int count = 0;
			while (reader.hasNext()) {
				IAtomContainer molecule = reader.next();
				CaymanRecord cRecord  = CaymanParser.parseMoleculeToCaymanRecord(molecule);
				if(cRecord != null)
					records.add(cRecord);
				else {
					logger.error(String.format("Unable to parse molecule %s", 
							molecule.getProperty(CDKConstants.TITLE)));
				}		
				count++;
				if(count % 100 == 0)
					System.out.print(".");
				
				if(count % 10000 == 0)
					System.out.println("\n" + count + " records processed");
			}
		}
		catch (Exception e) {
			logger.error(String.format("Failed to parse SDF file %s", sdfInputFile.getAbsolutePath()), e);
		}
		return records;
	}
	
	private static void extractMajorFragmentsAndFormulas(double massWindowMda) {
		
		List<NISTmsmsFragmentCollection>fragCollectionList = new ArrayList<>();
		Connection conn = ConnectionManager.getConnection();
		Map<String, Set<Integer>>compoundNistMap = getCompoundToNistMap(conn);
		String fragQuery = "SELECT MZ, INTENSITY, ADDUCT " +
				"FROM COMPOUNDDB.NIST_LIBRARY_PEAK " +
				"WHERE NIST_ID = ? " +
				"AND ADDUCT IS NOT NULL " +
				"AND IS_PARENT IS NULL  " +
				"AND INTENSITY < 999 " +
				"ORDER BY INTENSITY DESC " +
				"FETCH FIRST 3 ROWS ONLY";
		try(PreparedStatement ps = conn.prepareStatement(fragQuery)){
			
			for(Entry<String, Set<Integer>> me : compoundNistMap.entrySet()) {
				
				NISTmsmsFragmentCollection fragCollection = 
						new NISTmsmsFragmentCollection(me.getKey(), massWindowMda);		
				Set<Integer> nistIds = me.getValue();
				for(Integer nistId : nistIds) {
					List<NISTfragment>fragmentsForId = getFragmentsForNistId(nistId, ps);
					fragmentsForId.forEach(fragCollection::addNewNISTfragment);
				}
				if(fragCollection.getFragmentMap().isEmpty()) {
					System.out.println("No fragments with adduct assignment found for Item ID " + me.getKey());
				}
				else {
					fragCollectionList.add(fragCollection);
					NISTfragment bf = fragCollection.getMostCommonNISTfragment();
//					System.out.println(
//							Double.toString(bf.getMz()) 
//							+ "\t" + Double.toString(bf.getIntensity())
//							+ "\t" + bf.getAdduct());
				}
			}
		} catch (SQLException e) {
			logger.error("Failed to retrieve fragment data", e);
		}
		addCaymanRecords(fragCollectionList, conn);
		ConnectionManager.releaseConnection(conn);
		System.out.println("***");
		
		File outputFile = new File("");
		saveResults(fragCollectionList, outputFile); 
	}
	
	private static void saveResults(
			List<NISTmsmsFragmentCollection>fragCollectionList, 
			File outputFile ) {
		List<String> reportData = new ArrayList<>();
		List<String> line = new ArrayList<>();
		for(NISTmsmsFragmentCollection mfc : fragCollectionList) {
			
			line.clear();
			
			
			
			reportData.add(StringUtils.join(line, DelimitedTextParser.TAB_DELIMITER));
		}
		try {
		    Files.write(outputFile.toPath(), 
		    		reportData,
		            StandardCharsets.UTF_8,
		            StandardOpenOption.CREATE, 
		            StandardOpenOption.TRUNCATE_EXISTING);
		} catch (IOException e) {
		    e.printStackTrace();
		}
	}

	private static List<NISTfragment>getFragmentsForNistId(
			Integer nistId, PreparedStatement ps) throws SQLException{
		
		List<NISTfragment>fragments = new ArrayList<>();
		ps.setInt(1, nistId);
		try(ResultSet rs = ps.executeQuery()){
			
			while (rs.next()) {
				NISTfragment frag = new NISTfragment(
						rs.getDouble(1), rs.getDouble(2), rs.getString(3));
				fragments.add(frag);
			}
		}
		return fragments;
		
	}
	
	private static Map<String, Set<Integer>>getCompoundToNistMap(Connection conn){
		
		Map<String, Set<Integer>>compoundNistMap = new TreeMap<>();
		String query = "SELECT DISTINCT C.ITEM_NUMBER, N.NIST_ID  " +
				"FROM COMPOUNDDB.NIST_COMPOUND_DATA N, " +
				"COMPOUNDDB.CAYMAN_COMPOUND_DATA C " +
				"WHERE (N.INCHI_KEY = C.INCHI_KEY OR N.INCHI_KEY2D = C.INCHI_KEY2D) " +
				"AND  C.ITEM_NUMBER IN (" + 
				"'10007237','13010','10007202','12610','14990','12990','10007912','18500','10210','11210','14530', " +
				"'10008840','90030','10011305','10004384','10007251','34550','34360','34210','18570','10007168', " +
				"'10007164','20310','20410','10007279','10012554','51511','51211','51351','20110','50351','50651', " +
				"'50211','50511','34580','34730','34250','53400','10009832','38610','52450','38410','52400', " +
				"'38420','38620','90150','90210','32700','32340','32540','32200','34400','32500','32400','20110', " +
				"'14010','20410','20310','10009994','10009993','10006413','10007978','10010606','10007793', " +
				"'10006410','318570','10009984','10009532','320110','10006199','10007858','11182','11184', " +
				"'313010','310210','311210','10009998','10007975','338420','338620','10009995','10009996', " +
				"'10005056','10005057','9000433','312010','314010','338410','338610','390150','334230', " +
				"'334570','334720','390030','334250','10008643','315210') " +
				"ORDER BY 1,2";
		try(PreparedStatement ps = conn.prepareStatement(query)){

			try(ResultSet rs = ps.executeQuery()){
				
				while (rs.next()) {
					compoundNistMap.computeIfAbsent(rs.getString(1), _ -> new TreeSet<>());
					compoundNistMap.get(rs.getString(1)).add(rs.getInt(2));
				}
			}
		} catch (SQLException e) {
			logger.error("Failed to create compound / NIST id map", e);
		}		
		return compoundNistMap;
	}
	
	private static void addCaymanRecords(
			Collection<NISTmsmsFragmentCollection>fragCollectionList, 
			Connection conn) {
		String fragQuery = "SELECT NAME, MOL_FORMULA, CAS_NUMBER, INCHI_KEY, SMILES " +
				"FROM CAYMAN_COMPOUND_DATA WHERE ITEM_NUMBER = ?";
		try(PreparedStatement ps = conn.prepareStatement(fragQuery)){
			
			for(NISTmsmsFragmentCollection frag : fragCollectionList) {
				
				CaymanRecord rec = new CaymanRecord(frag.getParentId());
				ps.setString(1, frag.getParentId());
				try(ResultSet rs = ps.executeQuery()){
					
					while (rs.next()) {
						
						rec.setName(rs.getString(1));
						rec.setFormula(rs.getString(2));
						rec.setCas(rs.getString(3));
						rec.setInchiKey(rs.getString(4));
						rec.setSmiles(rs.getString(5));
					}
				}
				frag.setCaymanRecord(rec);
			}		
		} catch (SQLException e) {
			logger.error("Failed to add Cayman compound data", e);
		}
	}
}

















