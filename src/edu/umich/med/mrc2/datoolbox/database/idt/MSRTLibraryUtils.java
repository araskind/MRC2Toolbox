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

package edu.umich.med.mrc2.datoolbox.database.idt;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

import edu.umich.med.mrc2.datoolbox.data.Adduct;
import edu.umich.med.mrc2.datoolbox.data.CompositeAdduct;
import edu.umich.med.mrc2.datoolbox.data.CompoundIdentity;
import edu.umich.med.mrc2.datoolbox.data.CompoundLibrary;
import edu.umich.med.mrc2.datoolbox.data.LibraryMsFeature;
import edu.umich.med.mrc2.datoolbox.data.LibraryMsFeatureDbBundle;
import edu.umich.med.mrc2.datoolbox.data.MassSpectrum;
import edu.umich.med.mrc2.datoolbox.data.MsFeatureIdentity;
import edu.umich.med.mrc2.datoolbox.data.MsPoint;
import edu.umich.med.mrc2.datoolbox.data.MsRtLibraryMatch;
import edu.umich.med.mrc2.datoolbox.data.SimpleAdduct;
import edu.umich.med.mrc2.datoolbox.data.TandemMassSpectrum;
import edu.umich.med.mrc2.datoolbox.data.compare.AdductComparator;
import edu.umich.med.mrc2.datoolbox.data.compare.SortProperty;
import edu.umich.med.mrc2.datoolbox.data.enums.AnnotatedObjectType;
import edu.umich.med.mrc2.datoolbox.data.enums.CompoundDatabaseEnum;
import edu.umich.med.mrc2.datoolbox.data.enums.CompoundIdSource;
import edu.umich.med.mrc2.datoolbox.data.enums.CompoundIdentificationConfidence;
import edu.umich.med.mrc2.datoolbox.data.enums.DataPrefix;
import edu.umich.med.mrc2.datoolbox.data.enums.Polarity;
import edu.umich.med.mrc2.datoolbox.data.lims.ObjectAnnotation;
import edu.umich.med.mrc2.datoolbox.database.ConnectionManager;
import edu.umich.med.mrc2.datoolbox.main.AdductManager;
import edu.umich.med.mrc2.datoolbox.utils.MsUtils;
import edu.umich.med.mrc2.datoolbox.utils.Range;
import edu.umich.med.mrc2.datoolbox.utils.SQLUtils;

public class MSRTLibraryUtils {
	
	private static final Logger logger = LogManager.getLogger(MSRTLibraryUtils.class);

	private MSRTLibraryUtils() {
		/* This utility class should not be instantiated */
	}

	/**
	 * Create new library in the database
	 *
	 * @param libraryName
	 * @param libraryDescription
	 * @return
	 */
	public static String createNewLibrary(CompoundLibrary newLibrary) {
		
		Connection conn = ConnectionManager.getConnection();
		String libId = SQLUtils.getNextIdFromSequence(conn, 
				"MS_RT_LIBRARY_SEQ",
				DataPrefix.MS_LIBRARY,
				"0",
				5);	
		if(libId == null) {
			logger.error("Failed to create new library");
			return null;
		}	
		String query =
			"INSERT INTO MS_LIBRARY " +
			"(LIBRARY_ID, LIBRARY_NAME, DESCRIPTION, ENABLED, "
			+ "DATE_CREATED, LAST_EDITED, POLARITY) " +
			"VALUES (?, ?, ?, ?, ?, ?, ?)";		
		try(PreparedStatement ps = conn.prepareStatement(query)){	
			java.sql.Date sqlCreated = new java.sql.Date((new Date()).getTime());
			ps.setString(1, libId);
			ps.setString(2, newLibrary.getLibraryName());
			ps.setString(3, newLibrary.getLibraryDescription());
			ps.setString(4, "Y");
			ps.setDate(5, sqlCreated);
			ps.setDate(6, sqlCreated);
			ps.setString(7, newLibrary.getPolarity().getCode());
			ps.executeUpdate();
			newLibrary.setLibraryId(libId);
		} catch (SQLException e) {
			logger.error("Failed to create new library", e);
			newLibrary.setLibraryId(null);
		}
		ConnectionManager.releaseConnection(conn);		
		return newLibrary.getLibraryId();		
	}

	public static boolean libraryNameExists(String libraryName){

		Connection conn = ConnectionManager.getConnection();
		boolean isInDatabase = false;
		String query = "SELECT C.LIBRARY_ID FROM MS_LIBRARY C WHERE C.LIBRARY_NAME = ?";
		try(PreparedStatement ps = conn.prepareStatement(query)){
			ps.setString(1, libraryName);
			try(ResultSet rs = ps.executeQuery()){
				if (rs.next())
					isInDatabase = true;
			}
		} catch (SQLException e) {
			logger.error("Failed to check if library name exists", e);
		}
		ConnectionManager.releaseConnection(conn);
		return isInDatabase;
	}

	/**
	 * Delete selected library and all associated MS targets and MSMS data from the database
	 *
	 * @param selected
	 * @throws Exception
	 */
	public static void deleteLibrary(CompoundLibrary selected) {
		
		Connection conn = ConnectionManager.getConnection();
		String query = "DELETE FROM MS_LIBRARY L WHERE L.LIBRARY_ID = ?";
		try(PreparedStatement ps = conn.prepareStatement(query)){
			ps.setString(1, selected.getLibraryId());
			ps.executeUpdate();
		} catch (SQLException e) {
			logger.error(String.format(
					"Failed delete library \"%s\"", selected.getNameMap()), e);
		}
		ConnectionManager.releaseConnection(conn);
	}

	public static void updateLibraryInfo(CompoundLibrary selected) {
		Connection conn = ConnectionManager.getConnection();
		String query =
			"UPDATE MS_LIBRARY L SET L.LIBRARY_NAME = ?, L.DESCRIPTION = ?, " +
			"L.DATE_CREATED = ?, L.LAST_EDITED = ?, ENABLED = ?, POLARITY = ? " +
			"WHERE L.LIBRARY_ID = ?";
		try(PreparedStatement ps = conn.prepareStatement(query)){
			ps.setString(1, selected.getLibraryName());
			ps.setString(2, selected.getLibraryDescription());
			ps.setDate(3, new java.sql.Date(selected.getDateCreated().getTime()));
			ps.setDate(4, new java.sql.Date(selected.getLastModified().getTime()));
			String enabled = null;
			if(selected.isEnabled())
				enabled = "Y";

			ps.setString(5, enabled);
			ps.setString(6, selected.getPolarity().getCode());
			ps.setString(7, selected.getLibraryId());
			ps.executeUpdate();
		} catch (SQLException e) {
			logger.error(String.format(
					"Failed to update library information for library \"%s\"", selected.getNameMap()), e);
		}
		ConnectionManager.releaseConnection(conn);
	}

	public static void deleteLibraryFeature(LibraryMsFeature selected) {

		Connection conn = ConnectionManager.getConnection();
		String query = "DELETE FROM MS_LIBRARY_COMPONENT L WHERE L.TARGET_ID = ?";
		try(PreparedStatement ps = conn.prepareStatement(query)){
			ps.setString(1, selected.getId());
			ps.executeUpdate();
		}	catch (SQLException e) {
			logger.error(String.format("Failed to delete library feature  %s", selected.getId()), e);
		}	 
		ConnectionManager.releaseConnection(conn);
	}

	public static void deleteLibraryFeatures(Collection<LibraryMsFeature> features) {
		Connection conn = ConnectionManager.getConnection();
		String query = "DELETE FROM MS_LIBRARY_COMPONENT L WHERE L.TARGET_ID = ?";
		try(PreparedStatement ps = conn.prepareStatement(query)){
			int counter = 0;
			for(LibraryMsFeature f : features) {
				ps.setString(1, f.getId());
				ps.addBatch();
				if(++counter % 100 == 0)
					ps.executeBatch();
			}
			ps.executeBatch();
		} catch (SQLException e) {
			logger.error("Failed to delete multiple features from library", e);
		}
		ConnectionManager.releaseConnection(conn);
	}
	
	public static Collection<CompoundLibrary>getAllLibraries() {
		Connection conn = ConnectionManager.getConnection();
		String query =
			"SELECT LIBRARY_ID, LIBRARY_NAME, DESCRIPTION, " +
			"ENABLED, DATE_CREATED, LAST_EDITED, POLARITY FROM MS_LIBRARY";
		Collection<CompoundLibrary> allLibs = new TreeSet<CompoundLibrary>();
		try(PreparedStatement ps = conn.prepareStatement(query)){
			try(ResultSet rs = ps.executeQuery()){
				while(rs.next()){
					boolean enabled = true;
					if(rs.getString("ENABLED") == null)
						enabled = false;
					
					Polarity pol = null;
					if(rs.getString("POLARITY") != null)
						pol = Polarity.getPolarityByCode(rs.getString("POLARITY"));

					CompoundLibrary newLib = new CompoundLibrary(
							rs.getString("LIBRARY_ID"),
							rs.getString("LIBRARY_NAME"),
							rs.getString("DESCRIPTION"),
							null,
							new Date(rs.getDate("DATE_CREATED").getTime()),
							new Date(rs.getDate("LAST_EDITED").getTime()),
							enabled,
							pol);

					allLibs.add(newLib);
				}
			} 
		} catch (SQLException e) {
			logger.error("Failed to get library list", e);
		}
		ConnectionManager.releaseConnection(conn);
		return allLibs;
	}

	public static Map<String, Integer>getLibraryEntryCount() {
		Connection conn = ConnectionManager.getConnection();		
		String query =
			"SELECT LIBRARY_ID, COUNT(TARGET_ID) AS NUM_TARGETS "+
			"FROM MS_LIBRARY_COMPONENT GROUP BY LIBRARY_ID ORDER BY LIBRARY_ID";
		Map<String, Integer>counts = new HashMap<String, Integer>();
		try(PreparedStatement ps = conn.prepareStatement(query)){
			try(ResultSet rs = ps.executeQuery()){
				while(rs.next())
					counts.put(rs.getString("LIBRARY_ID"), rs.getInt("NUM_TARGETS"));
			}
		} catch (SQLException e) {
			logger.error("Failed to get entry count by library", e);
		}		 
		ConnectionManager.releaseConnection(conn);
		return counts;
	}

	public static CompoundLibrary getLibraryForTarget(String targetId) {
		Connection conn = ConnectionManager.getConnection();	
		String query =
			"SELECT L.LIBRARY_ID, L.LIBRARY_NAME, L.DESCRIPTION, " +
			"L.ENABLED, L.DATE_CREATED, L.LAST_EDITED, L.POLARITY "
			+ "FROM MS_LIBRARY L, MS_LIBRARY_COMPONENT C "
			+ "WHERE C.LIBRARY_ID = L.LIBRARY_ID  AND C.TARGET_ID = ?";
		CompoundLibrary newLib = null;
		try(PreparedStatement ps = conn.prepareStatement(query)){
			ps.setString(1, targetId);
			try(ResultSet rs = ps.executeQuery()){
				while(rs.next()){		
					boolean enabled = true;
					if(rs.getString("ENABLED").equals("N"))
						enabled = false;
					
					Polarity pol = null;
					if(rs.getString("POLARITY") != null)
						pol = Polarity.getPolarityByCode(rs.getString("POLARITY"));
		
					newLib = new CompoundLibrary(
							rs.getString("LIBRARY_ID"),
							rs.getString("LIBRARY_NAME"),
							rs.getString("DESCRIPTION"),
							null,
							new Date(rs.getDate("DATE_CREATED").getTime()),
							new Date(rs.getDate("LAST_EDITED").getTime()),
							enabled,
							pol);
				}
			}
		} catch (SQLException e) {
			logger.error(String.format("Failed to get library for target ID  %s", targetId), e);
		}			
		ConnectionManager.releaseConnection(conn);
		return newLib;
	}

	public  static Collection<CompoundLibrary> getLibrariesForTargets(Collection<String> targetIds) {
		
		Connection conn = ConnectionManager.getConnection();	
		String query = "SELECT LIBRARY_ID FROM MS_LIBRARY_COMPONENT WHERE TARGET_ID = ?";
		Collection<String>libIds = new TreeSet<String>();		
		Collection<CompoundLibrary>libraries = new HashSet<CompoundLibrary>();
		try(PreparedStatement ps = conn.prepareStatement(query)){
			for(String targetId : targetIds) {
				ps.setString(1, targetId);
				try(ResultSet rs = ps.executeQuery()){
					while(rs.next())
						libIds.add(rs.getString("LIBRARY_ID"));
				}
			}
		} catch (SQLException e) {
			logger.error("Failed to get libraries for multiple target IDs", e);
		}
		for(String libraryId : libIds)
			libraries.add(getLibrary(libraryId, conn));			
		
		ConnectionManager.releaseConnection(conn);
		return libraries;
	}

	public static CompoundLibrary getLibrary(String libraryId) {

		CompoundLibrary library = null;
		Connection conn = ConnectionManager.getConnection();
		library = getLibrary(libraryId, conn);
		ConnectionManager.releaseConnection(conn);
		return library;
	}

	public static CompoundLibrary getLibrary(String libraryId, Connection conn) {
		String query =
				"SELECT LIBRARY_ID, LIBRARY_NAME, DESCRIPTION, "
				+ "ENABLED, DATE_CREATED, LAST_EDITED, POLARITY "+
				"FROM MS_LIBRARY WHERE LIBRARY_ID = ?";
		CompoundLibrary library = null;

		try(PreparedStatement ps = conn.prepareStatement(query)){
			ps.setString(1, libraryId);
			try(ResultSet rs = ps.executeQuery()){
				while(rs.next()) {		
					boolean enabled = true;
					if(rs.getString("ENABLED") == null)
						enabled = false;
					
					Polarity pol = null;
					if(rs.getString("POLARITY") != null)
						pol = Polarity.getPolarityByCode(rs.getString("POLARITY"));
		
					library = new CompoundLibrary(
						rs.getString("LIBRARY_ID"),
						rs.getString("LIBRARY_NAME"),
						rs.getString("DESCRIPTION"),
						null,
						new Date(rs.getDate("DATE_CREATED").getTime()),
						new Date(rs.getDate("LAST_EDITED").getTime()),
						enabled,
						pol);
				}
			}
		} catch (SQLException e) {
			logger.error(String.format("Failed to get library for ID %s", libraryId));
		}
		return library;
	}

	private static void insertNewLibraryEntry(LibraryMsFeature lt, Connection conn) {

		String newId = SQLUtils.getNextIdFromSequence(conn, 
				"MS_RT_LIBRARY_TARGET_SEQ",
				DataPrefix.MS_LIBRARY_TARGET,
				"0",
				7);
		if(newId == null) {
			logger.error("Failed to insert new library entry");
			return;
		}
		lt.setId(newId);	
		String query =
			"INSERT INTO MS_LIBRARY_COMPONENT " +
			"(TARGET_ID, ACCESSION, DATE_LOADED, LAST_MODIFIED, " +
			"RETENTION_TIME, RT_MIN, RT_MAX, NAME, ID_CONFIDENCE, LIBRARY_ID, ENABLED) " +
			"VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
		try(PreparedStatement ps = conn.prepareStatement(query)){
			java.sql.Date sqlCreated = new java.sql.Date(lt.getDateCreated().getTime());
			java.sql.Date sqlModified = new java.sql.Date(lt.getLastModified().getTime());
			
			ps.setString(1, newId);
			ps.setString(2, lt.getPrimaryIdentity().getCompoundIdentity().getPrimaryDatabaseId());
			ps.setDate(3, sqlCreated);
			ps.setDate(4, sqlModified);
			ps.setDouble(5, lt.getRetentionTime());
			double rtMin = lt.getRetentionTime();
			double rtMax = lt.getRetentionTime();
			if(lt.getRtRange() != null) {	
				rtMin = lt.getRtRange().getMin();
				rtMax = lt.getRetentionTime();
			}
			ps.setDouble(6, rtMin);
			ps.setDouble(7, rtMax);
			ps.setString(8, lt.getName());
			ps.setString(9, lt.getPrimaryIdentity().getConfidenceLevel().getLevelId());
			ps.setString(10, lt.getLibraryId());
			ps.setString(11, "Y");	//	Enable by default
			
			ps.executeUpdate();
		} catch (SQLException e) {
			logger.error("Failed to insert new library entry", e);
		}
	}

	public static void updateLibraryEntry(LibraryMsFeature lt) {

		Connection conn = ConnectionManager.getConnection();

		//	Update spectra
		String query = "DELETE FROM MS_LIBRARY_COMPONENT_ADDUCT WHERE TARGET_ID = ?";
		try(PreparedStatement ps = conn.prepareStatement(query)){
			ps.setString(1, lt.getId());
			ps.executeUpdate();
		} catch (SQLException e) {
			logger.error("Failed to update library entry", e);
		}
		for (Adduct cm : lt.getSpectrum().getAdducts())
			insertAdduct(lt.getId(), cm, conn);

		//	Update MSMS if available
		query = "DELETE FROM MSMS_LIBRARY_COMPONENT WHERE PARENT_TARGET_ID = ?";
		try(PreparedStatement ps = conn.prepareStatement(query)){
			ps.setString(1, lt.getId());
			ps.executeUpdate();
		} catch (SQLException e) {
			logger.error("Failed to update library entry", e);
		}
		for(TandemMassSpectrum msms : lt.getSpectrum().getTandemSpectra())
			insertTandemSpectrum(msms, lt, conn);

		//	Update feature
		query =
			"UPDATE MS_LIBRARY_COMPONENT " +
			"SET ACCESSION = ?, LAST_MODIFIED = ?, "
			+ "RETENTION_TIME = ?, RT_MIN = ?, RT_MAX = ?, " +
			"NAME = ?, ID_CONFIDENCE = ? WHERE TARGET_ID = ?";
		try(PreparedStatement ps = conn.prepareStatement(query)){
			java.sql.Date sqlModified = new java.sql.Date(lt.getLastModified().getTime());
			ps.setString(1, lt.getPrimaryIdentity().getCompoundIdentity().getPrimaryDatabaseId());
			ps.setDate(2, sqlModified);
			ps.setDouble(3, lt.getRetentionTime());

			double rtMin = lt.getRetentionTime();
			double rtMax = lt.getRetentionTime();
			if(lt.getRtRange() != null) {

				rtMin = lt.getRtRange().getMin();
				rtMax = lt.getRetentionTime();
			}
			ps.setDouble(4, rtMin);
			ps.setDouble(5, rtMax);
			ps.setString(6, lt.getName());
			ps.setString(7, lt.getPrimaryIdentity().getConfidenceLevel().getLevelId());
			ps.setString(8, lt.getId());
			ps.executeUpdate();
		} catch (SQLException e) {
			logger.error("Failed to update library entry", e);
		}
		ConnectionManager.releaseConnection(conn);
	}

	//	TODO use REF_MSMS ... tables?
	private static void insertTandemSpectrum(
			TandemMassSpectrum msms,
			LibraryMsFeature lt,
			Connection conn) {

		//	Insert MSMS entry in MSMS components table
		String query =
			"INSERT INTO MSMS_LIBRARY_COMPONENT " +
			"(MSMS_TARGET_ID, PARENT_TARGET_ID, FRAG_VOLTAGE, CID_VALUE, MS_LEVEL) "+
			"VALUES (?, ?, ?, ?, ?)";
		try(PreparedStatement ps = conn.prepareStatement(query)){
			ps.setString(1, msms.getId());
			ps.setString(2, lt.getId());
			ps.setDouble(3, msms.getFragmenterVoltage());
			ps.setDouble(4, msms.getCidLevel());
			ps.setInt(5, msms.getDepth());
			ps.executeUpdate();
		} catch (SQLException e) {
			logger.error(String.format("Failed to insert msms for target ID  %s", lt.getId()), e);
		}
		query =
			"INSERT INTO MSMS_LIBRARY_PEAK (MSMS_TARGET_ID, MZ, INTENSITY, IS_PARENT) " +
			"VALUES (?, ?, ?, ?)";
		try(PreparedStatement ps = conn.prepareStatement(query)){
			ps.setString(1, msms.getId());
			MsPoint parent = msms.getParent();
			for (MsPoint p : msms.getSpectrum()) {
				ps.setDouble(2, p.getMz());
				ps.setDouble(3, p.getIntensity());
				if(p.equals(parent))
					ps.setString(4, "Y");
				else
					ps.setNull(4, java.sql.Types.NULL);

				ps.addBatch();
			}
			ps.executeBatch();
		} catch (SQLException e) {
			logger.error(String.format("Failed to insert msms for target ID  %s", lt.getId()), e);
		}
	}

	private static void insertAdduct(
			String targetId, Adduct adduct, Connection conn) {

		String query =
			"INSERT INTO MS_LIBRARY_COMPONENT_ADDUCT "
			+ "(TARGET_ID, ADDUCT_ID, COMPOSITE_ADDUCT_ID) VALUES (?, ?, ?)";
		try(PreparedStatement ps = conn.prepareStatement(query)){	
			ps.setString(1, targetId);		
			String adductId = null;
			String caId = null;
			if(adduct instanceof SimpleAdduct)
				adductId = adduct.getId();
			
			if(adduct instanceof CompositeAdduct)
				caId = adduct.getId();
			
			ps.setString(2, adductId);
			ps.setString(3, caId);
			ps.executeUpdate();
		} catch (SQLException e) {
			logger.error(String.format("Failed to add adduct %s to library entry ID %s", adduct.getName(), targetId), e);
		}
	}

	/**
	 * Load new library feature with all associated information into the database
	 * and attach it to the specified library
	 *
	 * @param lt - new library feature to be inserted
	 * @param libId	- library ID for the parent library
	 * @throws IOException 
	 * @throws Exception
	 */
	public static void loadLibraryFeature(
			LibraryMsFeature lt, String libId) {

		Connection conn = ConnectionManager.getConnection();
		loadLibraryFeature(lt, libId, conn);
		ConnectionManager.releaseConnection(conn);
	}
	
	public static void loadLibraryFeature(
			LibraryMsFeature lt, String libId, Connection conn) {
		
		lt.setLibraryId(libId);
		insertNewLibraryEntry(lt, conn);

		if(lt.getSpectrum() != null)
			insertSpectrum(lt, conn);

		for(ObjectAnnotation annotation : lt.getAnnotations())
			AnnotationUtils.insertNewAnnotation(annotation, conn);		
	}

	public static boolean isTargetInDatabase(String targetId, Connection conn) {

		boolean isInDatabase = false;
		String query =
			"SELECT C.TARGET_ID FROM MS_LIBRARY_COMPONENT C WHERE C.TARGET_ID = ?";
		try(PreparedStatement ps = conn.prepareStatement(query)){
			ps.setString(1, targetId);
			try(ResultSet rs = ps.executeQuery()){
				if (rs.next())
					isInDatabase = true;
			}
		} catch (SQLException e) {
			logger.error(String.format("Failed to check if library entry with ID %s is in database", targetId), e);
		}
		return isInDatabase;
	}

	private static void insertSpectrum(LibraryMsFeature lt, Connection conn){

		for (Adduct cm : lt.getSpectrum().getAdducts())
			 insertAdduct(lt.getId(), cm, conn);

		//	Add tandem MS
		for(TandemMassSpectrum msms : lt.getSpectrum().getTandemSpectra())
			insertTandemSpectrum(msms, lt, conn);
	}
	
	public static void setTargetEnabled(String targetId, boolean isEnabled) {
		
		Connection conn = ConnectionManager.getConnection();
		setTargetEnabled(targetId, isEnabled, conn);
		ConnectionManager.releaseConnection(conn);		
	}

	public static void setTargetEnabled(
			String targetId, boolean isEnabled, Connection conn) {
		
		String query = 
				"UPDATE MS_LIBRARY_COMPONENT K SET ENABLED = ? WHERE TARGET_ID = ?";
		try(PreparedStatement ps = conn.prepareStatement(query)){
	
			if(isEnabled)
				ps.setString(1, "Y");
			else
				ps.setNull(1,  java.sql.Types.NULL);
			
			ps.setString(2, targetId);
			ps.executeUpdate();
		} catch (SQLException e) {
			logger.error(String.format("Failed change enabled status for library entry with ID %s", targetId), e);
		}
	}
	
	public static void setTargetQcStatus(String targetId, boolean isQc) {
		
		Connection conn = ConnectionManager.getConnection();
		setTargetQcStatus(targetId, isQc, conn);
		ConnectionManager.releaseConnection(conn);
	}

	public static void setTargetQcStatus(
			String targetId, boolean isQc, Connection conn) {
		
		String query =
				"UPDATE MS_LIBRARY_COMPONENT SET IS_QC = ? WHERE TARGET_ID = ?";
		try(PreparedStatement ps = conn.prepareStatement(query)){

			if(isQc)
				ps.setString(1, "Y");
			else
				ps.setNull(1,  java.sql.Types.NULL);
			
			ps.setString(2, targetId);
			ps.executeUpdate();
		} catch (SQLException e) {
			logger.error(String.format("Failed change QC status for library entry with ID %s", targetId), e);
		}
	}

	public static Collection<LibraryMsFeatureDbBundle> createFeatureBundlesForLibrary(
			String libraryId, Connection conn) {

		Collection<LibraryMsFeatureDbBundle>bundles = new ArrayList<>();
		String query =
			"SELECT TARGET_ID, ACCESSION, NAME, RETENTION_TIME, RT_MIN, RT_MAX, ID_CONFIDENCE, "+
			"DATE_LOADED, LAST_MODIFIED, ENABLED, IS_QC FROM MS_LIBRARY_COMPONENT "
			+ "WHERE LIBRARY_ID = ? ORDER BY NAME";
		try(PreparedStatement ps = conn.prepareStatement(query)){
			ps.setString(1, libraryId);
			try(ResultSet idrs = ps.executeQuery()){
				while (idrs.next()) {		
					double rt = idrs.getDouble("RETENTION_TIME");
					LibraryMsFeature feature = new LibraryMsFeature(
							idrs.getString("NAME"),
							rt,
							idrs.getString("ENABLED"),
							idrs.getString("TARGET_ID"),
							idrs.getDate("DATE_LOADED").getTime(),
							idrs.getDate("LAST_MODIFIED").getTime());		
					feature.setLibraryId(libraryId);
					double rtMin = idrs.getDouble("RT_MIN");
					double rtMax = idrs.getDouble("RT_MAX");
					feature.setRtRange(new Range(rtMin, rtMax));	
					boolean qcStandard = (idrs.getString("IS_QC") != null);
					CompoundIdentificationConfidence confidenceLevel  =
							CompoundIdentificationConfidence.getLevelById(idrs.getString("ID_CONFIDENCE"));
					bundles.add(new LibraryMsFeatureDbBundle(
							feature, idrs.getString("ACCESSION"), confidenceLevel, qcStandard));
				}
			}
		} catch (SQLException e) {
			logger.error(String.format("Failed to fetch feature bundles for library with ID %s", libraryId), e);
		}
		return bundles;
	}

	public static LibraryMsFeatureDbBundle createFeatureBundleForFeature(
			String targetId, Connection conn) {

		LibraryMsFeatureDbBundle bundle = null;
		String query =
			"SELECT TARGET_ID, LIBRARY_ID, ACCESSION, NAME, "
			+ "RETENTION_TIME, RT_MIN, RT_MAX, ID_CONFIDENCE, "+
			"DATE_LOADED, LAST_MODIFIED, ENABLED, IS_QC "
			+ "FROM MS_LIBRARY_COMPONENT WHERE LIBRARY_ID = ? ORDER BY NAME";

		try(PreparedStatement ps = conn.prepareStatement(query)){
			ps.setString(1, targetId);
			try(ResultSet idrs = ps.executeQuery()){
				while (idrs.next()) {
		
					double rt = idrs.getDouble("RETENTION_TIME");
					LibraryMsFeature feature = new LibraryMsFeature(
							idrs.getString("NAME"),
							rt,
							idrs.getString("ENABLED"),
							idrs.getString("TARGET_ID"),
							idrs.getDate("DATE_LOADED").getTime(),
							idrs.getDate("LAST_MODIFIED").getTime());
		
					feature.setLibraryId(idrs.getString("LIBRARY_ID"));
					double rtMin = idrs.getDouble("RT_MIN");
					double rtMax = idrs.getDouble("RT_MAX");
					feature.setRtRange(new Range(rtMin, rtMax));
		
					boolean qcStandard = (idrs.getString("IS_QC") != null);
					CompoundIdentificationConfidence confidenceLevel  =
							CompoundIdentificationConfidence.getLevelById(idrs.getString("ID_CONFIDENCE"));
					bundle = new LibraryMsFeatureDbBundle(
							feature, idrs.getString("ACCESSION"), confidenceLevel, qcStandard);
				}
			}
		} catch (SQLException e) {
			logger.error(String.format("Failed to fetch feature bundle for library entry ID %s", targetId), e);
		}
		return bundle;
	}

	public static void attachMassSpectrum(
			LibraryMsFeature newTarget, Connection conn) {
		
		String query =
				"SELECT ADDUCT_ID, COMPOSITE_ADDUCT_ID FROM MS_LIBRARY_COMPONENT_ADDUCT "
				+ "WHERE TARGET_ID = ?";

		Collection<Adduct>adducts = new TreeSet<>(new AdductComparator(SortProperty.Name));
		try(PreparedStatement ps = conn.prepareStatement(query)){
			ps.setString(1, newTarget.getId());
			try(ResultSet msrs = ps.executeQuery()){
				while(msrs.next()) {
		
					Adduct adduct = null;
					String adductId = msrs.getString("ADDUCT_ID");
					if(adductId !=  null) {
						adduct = AdductManager.getAdductById(adductId);
					}
					else {
						adductId = msrs.getString("COMPOSITE_ADDUCT_ID");
						if(adductId !=  null)
							adduct = AdductManager.getAdductById(adductId);
					}			
					if(adduct != null)
						adducts.add(adduct);
				}
			}
		} catch (SQLException e) {
			logger.error(String.format("Failed to attach mass spectrum to library entry ID %s", newTarget), e);
		}		
		generateMassSpectrumFromAdducts(newTarget, adducts);
	}
	
	public static void generateMassSpectrumFromAdducts(
			LibraryMsFeature newTarget, Collection<Adduct>adducts) {
		
		if(adducts == null || adducts.isEmpty())
			return;
		
		if(newTarget.getPrimaryIdentity() == null 
				|| newTarget.getPrimaryIdentity().getCompoundIdentity() == null)
			return;
		
		Map<Adduct, Collection<MsPoint>> adductMap =
				MsUtils.createIsotopicPatternCollection(
						newTarget.getPrimaryIdentity().getCompoundIdentity(), adducts);
		MassSpectrum spectrum = new MassSpectrum();
		adductMap.entrySet().
			forEach(e -> spectrum.addSpectrumForAdduct(e.getKey(), e.getValue()));

		newTarget.setSpectrum(spectrum);
	}

	public static void attachTandemMassSpectrum(
			LibraryMsFeature newTarget, Connection conn) {

		// Select tandem spectra
		String query =
			"SELECT MSMS_TARGET_ID, FRAG_VOLTAGE, CID_VALUE, MS_LEVEL " +
			"FROM MSMS_LIBRARY_COMPONENT WHERE PARENT_TARGET_ID = ?";

		try(PreparedStatement ps = conn.prepareStatement(query)){
			ps.setString(1, newTarget.getId());
				try(ResultSet result = ps.executeQuery()){
				while(result.next()) {
		
					TandemMassSpectrum msms = new TandemMassSpectrum(
							result.getString("MSMS_TARGET_ID"),
							result.getInt("MS_LEVEL"),
							result.getDouble("FRAG_VOLTAGE"),
							result.getDouble("CID_VALUE"),
							newTarget.getPolarity());	//	TODO check if LibMsFeature polarity always not null		
					populateTandemMs(msms, conn);
					newTarget.getSpectrum().addTandemMs(msms);
				}
			}
		} catch (SQLException e) {
			logger.error(String.format("Failed to attach tandem mass spectrum to target ID  %s", newTarget.getTargetId()), e);
		}
	}

	public static void populateTandemMs(TandemMassSpectrum msms, Connection conn) {

		String query =
			"SELECT MZ, INTENSITY, IS_PARENT FROM MSMS_LIBRARY_PEAK WHERE MSMS_TARGET_ID = ?";
		try(PreparedStatement ps = conn.prepareStatement(query)){
				ps.setString(1, msms.getId());
				try(ResultSet result = ps.executeQuery()){
				while(result.next()) {
		
					MsPoint p = new MsPoint(
							result.getDouble("MZ"),
							result.getDouble("INTENSITY"));
		
					msms.getSpectrum().add(p);
					if(result.getString("IS_PARENT") != null)
						msms.setParent(p);
				}
			}
		} catch (SQLException e) {
			logger.error(String.format("Failed to populate Tandem MS ID  %s", msms.getId()), e);
		}
	}

	public static void attachIdentity(
			LibraryMsFeature newTarget,
			String cid,
			boolean qcStandard,
			Connection conn) {

		String query =
			"SELECT SOURCE_DB, PRIMARY_NAME, MOL_FORMULA, EXACT_MASS, SMILES, INCHI_KEY "+
			"FROM COMPOUND_DATA D WHERE D.ACCESSION = ?";

		try (PreparedStatement ps = conn.prepareStatement(query)) {
			ps.setString(1, cid);
			try (ResultSet cidrs = ps.executeQuery()) {
				while (cidrs.next()) {
					CompoundDatabaseEnum dbSource = CompoundDatabaseEnum
							.getCompoundDatabaseByName(cidrs.getString("SOURCE_DB"));
					CompoundIdentity identity = new CompoundIdentity(dbSource, 
																	cid, 
																	cidrs.getString("PRIMARY_NAME"),
																	cidrs.getString("MOL_FORMULA"), 
																	cidrs.getDouble("EXACT_MASS"), 
																	cidrs.getString("SMILES"),
																	cidrs.getString("INCHI_KEY"));
					if (dbSource != null) {
						// TODO handle MSMS confidence
						MsFeatureIdentity mid = new MsFeatureIdentity(identity,
								CompoundIdentificationConfidence.ACCURATE_MASS_RT);
						mid.setQcStandard(qcStandard);
						mid.setIdentityName(newTarget.getName());
						newTarget.setPrimaryIdentity(mid);
						newTarget.setNeutralMass(identity.getExactMass());
						newTarget.removeDefaultPrimaryIdentity();
					} else {
						logger.debug(String.format("%s %s", "Couldn't find source database for accession", cid));
					}
				}
			}
		} catch (SQLException e) {
			logger.debug(String.format("Failed to attach compound id %s to feature id  %s", cid, newTarget.getTargetId()));
		}
	}

	public static Map<String, MsFeatureIdentity>
		getCompoundIdentitiesByTargetIds(Collection<String> libraryTargetIdList){

		TreeMap<String, MsFeatureIdentity> identityMap = new TreeMap<String, MsFeatureIdentity>();
		Connection conn = ConnectionManager.getConnection();
		String query =
			"SELECT D.ACCESSION, D.SOURCE_DB, D.PRIMARY_NAME, "
			+ "D.MOL_FORMULA, D.EXACT_MASS, D.SMILES, D.INCHI_KEY, "
			+ "C.RETENTION_TIME, C.IS_QC, C.LIBRARY_ID, C.NAME " +
			"FROM COMPOUND_DATA D, MS_LIBRARY_COMPONENT C "
			+ "WHERE D.ACCESSION = C.ACCESSION AND C.TARGET_ID = ?";
		try(PreparedStatement ps = conn.prepareStatement(query)){
			for(String libraryTargetId : libraryTargetIdList) {
					ps.setString(1, libraryTargetId);
					try(ResultSet rs = ps.executeQuery()){
					while (rs.next()){
		
						CompoundDatabaseEnum dbSource =
								CompoundDatabaseEnum.getCompoundDatabaseByName(rs.getString("SOURCE_DB"));
		
						CompoundIdentity identity = new CompoundIdentity(
								dbSource,
								rs.getString("ACCESSION"),
								rs.getString("PRIMARY_NAME"),
								rs.getString("MOL_FORMULA"),
								rs.getDouble("EXACT_MASS"),
								rs.getString("SMILES"),
								rs.getString("INCHI_KEY"));
		
						MsFeatureIdentity msId = new MsFeatureIdentity(
								identity, CompoundIdentificationConfidence.ACCURATE_MASS_RT);
						msId.setIdSource(CompoundIdSource.LIBRARY);
						MsRtLibraryMatch libMatch = new MsRtLibraryMatch(
								rs.getString("LIBRARY_ID"), 			
								libraryTargetId, 
								rs.getString("NAME"), 
								100.0d,
								rs.getDouble("RETENTION_TIME"), 
								null,
								null);
						
						msId.setMsRtLibraryMatch(libMatch);
						msId.setQcStandard(rs.getString("IS_QC") != null);
						identityMap.put(libraryTargetId, msId);
					}
				}
			}
		} catch (SQLException e) {
			logger.error("Failed to get compound identities by target IDs", e);
		}
		ConnectionManager.releaseConnection(conn);
		return identityMap;
	}

	public static LibraryMsFeature getLibraryFeatureById(String targetId) {

		Connection conn = ConnectionManager.getConnection();
		LibraryMsFeatureDbBundle fBundle =  createFeatureBundleForFeature(targetId, conn);
		if(fBundle != null) {

			LibraryMsFeature newTarget = fBundle.getFeature();

			//	Add identity
			if(fBundle.getConmpoundDatabaseAccession() != null)
				attachIdentity(newTarget, fBundle.getConmpoundDatabaseAccession(), fBundle.isQcStandard(), conn);

			// Attach spectrum
			attachMassSpectrum(newTarget, conn);

			//	Attach MSMS
			attachTandemMassSpectrum(newTarget, conn);

			//	Attach annotations
			attachAnnotations(newTarget, conn);
			
			ConnectionManager.releaseConnection(conn);
			
			return newTarget;
		}
		else {
			ConnectionManager.releaseConnection(conn);
			return null;
		}
	}

	public static void attachAnnotations(LibraryMsFeature newTarget, Connection conn) {

		Collection<ObjectAnnotation> annotations = AnnotationUtils.getObjectAnnotations(
				AnnotatedObjectType.MS_LIB_FEATURE, newTarget.getId(), conn);

		for(ObjectAnnotation annotation : annotations)
			newTarget.addAnnotation(annotation);
	}
	
	public static void addCompoundToLibrary(
			String accession, String libraryId) {
		
		Connection conn = ConnectionManager.getConnection();
		addCompoundToLibrary(accession, libraryId, conn);
		ConnectionManager.releaseConnection(conn);
	}
	
	public static void addCompoundToLibrary(
			String accession, String libraryId, Connection conn) {

		String query =
			"INSERT INTO MS_LIBRARY_COMPONENT " +
			"(TARGET_ID, ACCESSION, DATE_LOADED, LAST_MODIFIED, LIBRARY_ID, ENABLED) " +
			"VALUES (?, ?, ?, ?, ?, ?)";
		String newId = SQLUtils.getNextIdFromSequence(conn, 
				"MS_RT_LIBRARY_TARGET_SEQ",
				DataPrefix.MS_LIBRARY_TARGET,
				"0",
				7);
		if(newId != null) {
			try(PreparedStatement ps = conn.prepareStatement(query)){

				java.sql.Date sqlCreated = new java.sql.Date(new Date().getTime());
				java.sql.Date sqlModified = new java.sql.Date(new Date().getTime());
				
				ps.setString(1, newId);
				ps.setString(2, accession);
				ps.setDate(3, sqlCreated);
				ps.setDate(4, sqlModified);
				ps.setString(5, libraryId);
				ps.setString(6, "Y");	//	Enable by default
				ps.executeUpdate();
			} catch (SQLException e) {
				logger.error(String.format("Failed to add compound with accession %s to library ID  %s", accession, libraryId), e);
			}
		}
	}
}































