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

package edu.umich.med.mrc2.datoolbox.data;

import java.io.Serializable;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

import edu.umich.med.mrc2.datoolbox.data.enums.CompoundIdentificationConfidence;

public class PostProcessorAnnotation implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -6303466686293703271L;
	private CompoundIdentity cid;
	private BinnerAnnotation ba;
	private double rtMatchEror;
	private double mzMatchEror;
	private Map<String,String>synonyms;
	private String versionInfo;
	private String note;
	private CompoundClassifier classifier;
	private CompoundIdentificationConfidence idConfidence;

	public PostProcessorAnnotation(
			CompoundIdentity cid, BinnerAnnotation ba) {
		super();
		this.cid = cid;
		this.ba = ba;
		synonyms = new TreeMap<String,String>();
	}

	public void addSynonym(String synonym, String type) {

		if(synonym == null)
			return;

		if(synonym.trim().isEmpty())
			return;

		synonyms.put(synonym, Objects.toString(type, ""));
	}

	public CompoundIdentity getCid() {
		return cid;
	}

	public BinnerAnnotation getBa() {
		return ba;
	}

	public double getRtMatchEror() {
		return rtMatchEror;
	}

	public double getMzMatchEror() {
		return mzMatchEror;
	}

	public void setRtMatchEror(double rtMatchEror) {
		this.rtMatchEror = rtMatchEror;
	}

	public void setMzMatchEror(double mzMatchEror) {
		this.mzMatchEror = mzMatchEror;
	}

	public Map<String,String> getSynonyms() {
		return synonyms;
	}

	public String getVersionInfo() {
		return versionInfo;
	}

	public void setVersionInfo(String versionInfo) {
		this.versionInfo = versionInfo;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public CompoundClassifier getClassifier() {
		return classifier;
	}

	public void setClassifier(CompoundClassifier classifier) {
		this.classifier = classifier;
	}

	public CompoundIdentificationConfidence getIdConfidence() {
		return idConfidence;
	}

	public void setIdConfidence(CompoundIdentificationConfidence idConfidence) {
		this.idConfidence = idConfidence;
	}


}
