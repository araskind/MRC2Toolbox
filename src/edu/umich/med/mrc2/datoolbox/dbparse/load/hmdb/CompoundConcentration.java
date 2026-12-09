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

package edu.umich.med.mrc2.datoolbox.dbparse.load.hmdb;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;

import edu.umich.med.mrc2.datoolbox.data.enums.DataPrefix;

public class CompoundConcentration implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1217086420780647240L;
	
	private String uniqueId;
	private String biospecimen;
	private String value;
	private String units;
	private ConcentrationType type;
	private String age;
	private String sex;
	private String condition;
	private String patientInfo;
	private String comment;
	private Collection<HMDBCitation>references;

	public CompoundConcentration(
			String biospecimen, String value, String units, ConcentrationType type) {
		super();

		uniqueId = DataPrefix.HMDB_CONCENTRATION.getName() + 
				UUID.randomUUID().toString();
		this.biospecimen = biospecimen;
		this.value = value;
		this.units = units;
		this.type = type;
		references = new ArrayList<HMDBCitation>();
	}

	public String getUniqueId() {
		return uniqueId;
	}

	public String getBiospecimen() {
		return biospecimen;
	}

	public String getValue() {
		return value;
	}

	public String getUnits() {
		return units;
	}

	public String getAge() {
		return age;
	}

	public String getSex() {
		return sex;
	}

	public String getCondition() {
		return condition;
	}

	public String getComment() {
		return comment;
	}

	public void setAge(String age) {
		this.age = age;
	}

	public void setSex(String sex) {
		this.sex = sex;
	}

	public void setCondition(String condition) {
		this.condition = condition;
	}

	public void setComment(String comment) {
		this.comment = comment;
	}

	public Collection<HMDBCitation> getReferences() {
		return references;
	}

	public ConcentrationType getType() {
		return type;
	}

	public String getPatientInfo() {
		return patientInfo;
	}

	public void setPatientInfo(String patientInfo) {
		this.patientInfo = patientInfo;
	}



}
