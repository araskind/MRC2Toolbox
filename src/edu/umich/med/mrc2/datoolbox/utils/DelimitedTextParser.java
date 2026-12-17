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

import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;

import org.apache.commons.io.FilenameUtils;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import org.mozilla.universalchardet.UniversalDetector;

import com.Ostermiller.util.BadDelimiterException;
import com.Ostermiller.util.CSVParser;

public class DelimitedTextParser {
	
	private static final Logger logger = LogManager.getLogger(DelimitedTextParser.class);
	
	private DelimitedTextParser() {
		/* This utility class should not be instantiated */
	}

	public static final char TAB_DELIMITER = '\t';
	
	public static String[][] parseCSVFile(File fileToParse) {

		if (fileToParse == null || !fileToParse.exists() || !fileToParse.canRead())
			return new String[0][];
		
		String[][] parsedFile = new String[0][];
		FileReader dbFileReader = null;
		try {
			dbFileReader = new FileReader(fileToParse);
			parsedFile = CSVParser.parse(dbFileReader);
		} catch (BadDelimiterException| IOException e) {
			logger.error(String.format(
					"Failed to parse CSV file %s", fileToParse.getAbsolutePath()), e);		
		}		
		return parsedFile;
	}
	
	public static String[][] parseTabSeparatedFile(File fileToParse) {

		if (fileToParse == null || !fileToParse.exists() || !fileToParse.canRead())
			return new String[0][];
		
		String[][] parsedFile = new String[0][];
		FileReader dbFileReader = null;
		try {
			dbFileReader = new FileReader(fileToParse);
			parsedFile = CSVParser.parse(dbFileReader, TAB_DELIMITER);
		} catch (BadDelimiterException| IOException e) {
			logger.error(String.format(
					"Failed to parse tab-separated file %s", fileToParse.getAbsolutePath()), e);		
		} 		
		return parsedFile;
	}
	
	public static String[][] parseTextFile(File fileToParse, char delimiter) {

		if (fileToParse == null || !fileToParse.exists() || !fileToParse.canRead())
			return new String[0][];
		
		String[][] parsedFile = new String[0][];
		FileReader dbFileReader = null;
		try {
			dbFileReader = new FileReader(fileToParse);
			parsedFile = CSVParser.parse(dbFileReader, delimiter);
		} catch (BadDelimiterException| IOException e) {
			logger.error(String.format(
					"Failed to parse file %s with delimiter %s", 
					fileToParse.getAbsolutePath(), delimiter), e);		
		}		
		return parsedFile;
	}

	public static String getEncoding(File fileToParse) {
		
		if (fileToParse == null || !fileToParse.exists() || !fileToParse.canRead())
			return null;
		
		String encoding = null;
		UniversalDetector detector = new UniversalDetector(null);
		int nread;
		byte[] buf = new byte[4096];
		try (InputStream inputStream = new FileInputStream(fileToParse)){
			while ((nread = inputStream.read(buf)) > 0 && !detector.isDone())
				detector.handleData(buf, 0, nread);
		} catch (BadDelimiterException| IOException e) {
			logger.error(String.format(
					"Failed to parse file %s", fileToParse.getAbsolutePath()), e);
		}
		detector.dataEnd();
		encoding = detector.getDetectedCharset();
		if(encoding == null)
			encoding = "UTF-8";

		return encoding;
	}

	public static String[][] parseTextFileWithEncoding(File fileToParse, char delimiter) {

		if (fileToParse == null || !fileToParse.exists() || !fileToParse.canRead())
			return new String[0][];
		
		String[][] parsedFile = new String[0][];
		String encoding = DelimitedTextParser.getEncoding(fileToParse);
		try (InputStream inputStream = new FileInputStream(fileToParse);	
			Reader inputStreamReader = new InputStreamReader(inputStream, encoding)){			
			parsedFile = CSVParser.parse(inputStreamReader, delimiter);
			inputStream.close();
		} catch (BadDelimiterException| IOException e) {
			logger.error(String.format(
					"Failed to parse file %s", fileToParse.getAbsolutePath()), e);
		}		
		return parsedFile;
	}

	public static String[][] parseTextFileWithEncodingSkippingComments(
			File fileToParse, char delimiter, String commentDelims) throws IOException {

		if (fileToParse == null || !fileToParse.exists() || !fileToParse.canRead())
			return new String[0][];
		
		String[][] parsedFile = new String[0][];
		String encoding = DelimitedTextParser.getEncoding(fileToParse);		
		try(InputStream inputStream = new FileInputStream(fileToParse);
			Reader inputStreamReader = new InputStreamReader(inputStream, encoding)){
			parsedFile = CSVParser.parse(inputStreamReader, delimiter, "", "", commentDelims);
			inputStream.close();
		} catch (BadDelimiterException| IOException e) {
			logger.error(String.format(
					"Failed to parse file %s", fileToParse.getAbsolutePath()), e);
		}		
		return parsedFile;
	}
	
	public static String[][] parseDataFileBasedOnExtension(File inputFile){
		
		String[][] inputDataArray = new String[0][0];		
		String extension = FilenameUtils.getExtension(inputFile.getName());
		
		if(extension.equalsIgnoreCase("TXT") || extension.equalsIgnoreCase("TSV"))		
			inputDataArray = parseTextFile(inputFile, TAB_DELIMITER);
		
		if(extension.equalsIgnoreCase("CSV"))
			inputDataArray = DelimitedTextParser.parseCSVFile(inputFile);
		
		return inputDataArray;
	}
}
