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

package edu.umich.med.mrc2.datoolbox.data.cpdcoll;

import java.util.Map;
import java.util.TreeMap;

import edu.umich.med.mrc2.datoolbox.data.CompoundIdentity;

public class CompoundCollectionComponent {

	private String id;
	private String collectionId;
	private String cas;
	private Map<CpdMetadataField,String>metadata;
	private CompoundIdentity cid;
	
	private String primarySmiles;
	private String primaryFormula;
	private double primaryMass;
	private String formulaFromPrimarySmiles;
	private int chargeFromPrimarySmiles;
	private double massFromPrimarySmiles;
	private String primaryInchiKeySmilesConflict;
	private String primarySmilesFormulaConflict;
	private double primaryFormulaMassConflict;
	
	private String msReadySmiles;
	private String msReadyFormula;
	
	public CompoundCollectionComponent(String id, String collectionId, String cas) {
		super();
		this.id = id;
		this.collectionId = collectionId;
		this.cas = cas;
		metadata = 
				new TreeMap<CpdMetadataField,String>(new CpdMetadataFieldComparator());
	}

	public CompoundCollectionComponent(String collectionId, String cas) {
		this(null, collectionId, cas);
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getCollectionId() {
		return collectionId;
	}

	public String getCas() {
		return cas;
	}

	public Map<CpdMetadataField, String> getMetadata() {
		return metadata;
	}
	
	public void addMetadata(CpdMetadataField field, String value) {
		metadata.put(field, value);
	}
	
	@Override
	public boolean equals(Object obj) {

		if (obj == null)
			return false;
		
		if (obj == this)
			return true;

		if (!CompoundCollectionComponent.class.isAssignableFrom(obj.getClass()))
			return false;

		final CompoundCollectionComponent other = (CompoundCollectionComponent) obj;

		if ((this.id == null) ? (other.getId() != null) : !this.id.equals(other.getId()))
			return false;

		return true;
	}

	@Override
	public int hashCode() {

		int hash = 3;
		hash = 53 * hash + (this.id != null ? this.id.hashCode() : 0);
		return hash;
	}

	public CompoundIdentity getCid() {
		return cid;
	}

	public void setCid(CompoundIdentity cid) {
		this.cid = cid;
	}

	public String getPrimarySmiles() {
		return primarySmiles;
	}

	public void setPrimarySmiles(String primarySmiles) {
		this.primarySmiles = primarySmiles;
	}

	public String getPrimaryFormula() {
		return primaryFormula;
	}

	public void setPrimaryFormula(String primaryFormula) {
		this.primaryFormula = primaryFormula;
	}

	public double getPrimaryMass() {
		return primaryMass;
	}

	public void setPrimaryMass(double primaryMass) {
		this.primaryMass = primaryMass;
	}

	public String getFormulaFromPrimarySmiles() {
		return formulaFromPrimarySmiles;
	}

	public void setFormulaFromPrimarySmiles(String formulaFromPrimarySmiles) {
		this.formulaFromPrimarySmiles = formulaFromPrimarySmiles;
	}

	public int getChargeFromPrimarySmiles() {
		return chargeFromPrimarySmiles;
	}

	public void setChargeFromPrimarySmiles(int chargeFromPrimarySmiles) {
		this.chargeFromPrimarySmiles = chargeFromPrimarySmiles;
	}

	public double getMassFromPrimarySmiles() {
		return massFromPrimarySmiles;
	}

	public void setMassFromPrimarySmiles(double massFromPrimarySmiles) {		
		this.massFromPrimarySmiles = massFromPrimarySmiles;
	}

	public String getPrimaryInchiKeySmilesConflict() {
		return primaryInchiKeySmilesConflict;
	}

	public void setPrimaryInchiKeySmilesConflict(String primaryInchiKeySmilesConflict) {
		this.primaryInchiKeySmilesConflict = primaryInchiKeySmilesConflict;
	}

	public String getPrimarySmilesFormulaConflict() {
		return primarySmilesFormulaConflict;
	}

	public void setPrimarySmilesFormulaConflict(String primarySmilesFormulaConflict) {
		this.primarySmilesFormulaConflict = primarySmilesFormulaConflict;
	}

	public double getPrimaryFormulaMassConflict() {
		return primaryFormulaMassConflict;
	}

	public void setPrimaryFormulaMassConflict(double primaryFormulaMassConflict) {
		this.primaryFormulaMassConflict = primaryFormulaMassConflict;
	}

	public void setCollectionId(String collectionId) {
		this.collectionId = collectionId;
	}

	public void setCas(String cas) {
		this.cas = cas;
	}

	public void setMetadata(Map<CpdMetadataField, String> metadata) {
		this.metadata = metadata;
	}
	
	public boolean hasConflict() {
		
		return (primaryInchiKeySmilesConflict != null
				&& primarySmilesFormulaConflict != null);
	}

	public String getMsReadySmiles() {
		return msReadySmiles;
	}

	public void setMsReadySmiles(String msReadySmiles) {
		this.msReadySmiles = msReadySmiles;
	}

	public String getMsReadyFormula() {
		return msReadyFormula;
	}

	public void setMsReadyFormula(String msReadyFormula) {
		this.msReadyFormula = msReadyFormula;
	}
	
	public boolean isMsReady() {		
		return (msReadySmiles != null && msReadyFormula != null);
	}
}
