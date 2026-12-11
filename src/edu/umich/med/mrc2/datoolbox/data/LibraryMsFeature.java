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

import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import org.apache.commons.lang3.StringUtils;
import org.jdom2.Element;

import edu.umich.med.mrc2.datoolbox.data.enums.AnnotatedObjectType;
import edu.umich.med.mrc2.datoolbox.data.enums.DataPrefix;
import edu.umich.med.mrc2.datoolbox.project.store.CommonFields;
import edu.umich.med.mrc2.datoolbox.project.store.MsFeatureFields;
import edu.umich.med.mrc2.datoolbox.project.store.ObjectNames;
import edu.umich.med.mrc2.datoolbox.project.store.ProjectStoreUtils;
import edu.umich.med.mrc2.datoolbox.utils.Range;

public class LibraryMsFeature extends MsFeature {

	private String libraryId;
	private String parentFeatureId;
	private Date dateCreated;
	private Date lastModified;
	private final Set<String>parentIdSet;
	
	public LibraryMsFeature() {

		super();
		initFields();
		parentIdSet = new HashSet<>();		
	}
	
	private void initFields() {
		id = DataPrefix.MS_LIBRARY_TARGET.getName() + UUID.randomUUID().toString();
		dateCreated = new Date();
		lastModified = new Date();
	}

	// Copy constructor to create new entry
	public LibraryMsFeature(LibraryMsFeature source) {

		super(source);
		initFields();
		parentIdSet = new HashSet<>();
		libraryId = source.getLibraryId();
		parentFeatureId = source.getParentFeatureId();

			//	TODO handle "copy annotations" to save them to the database as new and linked to the current feature
//		for(ObjectAnnotation annotation : annotations)
//			annotation.setUniqueId(DataPrefix.ANNOTATION.getName() + UUID.randomUUID().toString());
	}

	public LibraryMsFeature(MsFeature source) {

		super(source);
		initFields();	
		parentIdSet = new HashSet<>();
		parentFeatureId = source.getId();
		id = source.getTargetId();
		
		if(id == null)
			id = DataPrefix.MS_LIBRARY_TARGET.getName() + UUID.randomUUID().toString();
		
		if(spectrum == null && source.getSpectrum() != null)
			spectrum = source.getSpectrum();

		if(source.getStatsSummary() != null) {
			double observedRt = source.getStatsSummary().getMeanObservedRetention();
			if(observedRt > 0)
				retentionTime = observedRt;
		}
	}

	public LibraryMsFeature(
			String name,
			double rt,
			String enabled,
			String dbTargetId,
			long created,
			long modified) {

		super(name, 0.0d, rt);
		parentIdSet = new HashSet<>();
		active = false;
		if(enabled != null)
			active = true;

		id = dbTargetId;
		dateCreated = new Date(created);
		lastModified = new Date(modified);
	}

	public LibraryMsFeature(String name, MassSpectrum spectrum, double retentionTime) {

		super(name, retentionTime);
		initFields();
		this.spectrum = spectrum;
		parentIdSet = new HashSet<>();
	}

	public LibraryMsFeature(String name, double retentionTime) {

		super(name, retentionTime);
		initFields();
		parentIdSet = new HashSet<>();
	}

	public LibraryMsFeature(String name, double mass, double rt) {

		super(name, mass, rt);
		initFields();
		parentIdSet = new HashSet<>();
	}

	public Date getDateCreated() {
		return dateCreated;
	}

	public Date getLastModified() {
		return lastModified;
	}

	public String getLibraryId() {
		return libraryId;
	}

	public void setDateCreated(Date dateCreated) {
		this.dateCreated = dateCreated;
	}

	public void setLastModified(Date lastModified) {
		this.lastModified = lastModified;
	}

	public void setLibraryId(String libraryId) {
		this.libraryId = libraryId;
	}

	public Range getLibraryMatchRtRange(
			double rtWindow, boolean useCustomRange) {

		if(useCustomRange && rtRange.getSize() > 0.0d)
			return rtRange;
		
		if(retentionTime == 0.0d)
			return new Range(0.0d, rtWindow * 2.0d);
		else
			return new Range(
					retentionTime - rtWindow, 
					retentionTime  + rtWindow);
	}
	
	@Override
	public String getName() {
		
		if(name != null && !name.isEmpty())
			return name;
		else if(getPrimaryIdentity() != null)
			return getPrimaryIdentity().getCompoundName();
		else
			return id;			
	}
	
	@Override
	public AnnotatedObjectType getAnnotatedObjectType() {
		return AnnotatedObjectType.MS_LIB_FEATURE;
	}
	
	@Override
	public boolean equals(Object obj) {

		if (obj == null || !obj.getClass().equals(LibraryMsFeature.class)) {
			return false;
		}
		if (obj == this)
			return true;

		final LibraryMsFeature other = (LibraryMsFeature) obj;
		return Objects.equals(this.id, other.getId());
	}

	@Override
	public int hashCode() {

		int hash = 3;
		hash = 53 * hash + (this.id != null ? this.id.hashCode() : 0);
		return hash;
	}
	
	public LibraryMsFeature(Element libraryMsFeatureElement) {
		
		super(libraryMsFeatureElement);
		parentIdSet = new HashSet<>();
		dateCreated = ProjectStoreUtils.getDateFromAttribute(
				libraryMsFeatureElement, CommonFields.DateCreated);
		lastModified = ProjectStoreUtils.getDateFromAttribute(
				libraryMsFeatureElement, CommonFields.LastModified);		
		parentFeatureId  = libraryMsFeatureElement.getAttributeValue(
				MsFeatureFields.ParentFeatureId.name());
		
		Element parentIdSetElement = 
				libraryMsFeatureElement.getChild(MsFeatureFields.ParentIdSet.name());
		if(parentIdSetElement != null) {
			String[]parentIds = parentIdSetElement.getText().split(",");
			 getParentIdSet().addAll(Arrays.asList(parentIds));
		}
	}
	
	@Override
	public Element getXmlElement() {
		
		Element libraryMsFeatureElement = super.getXmlElement();
		libraryMsFeatureElement.setName(ObjectNames.LibraryMsFeature.name());
		
		ProjectStoreUtils.setDateAttribute(
				dateCreated, CommonFields.DateCreated, libraryMsFeatureElement);
		ProjectStoreUtils.setDateAttribute(
				lastModified, CommonFields.LastModified, libraryMsFeatureElement);
		
		if(parentFeatureId != null)
			libraryMsFeatureElement.setAttribute(
					MsFeatureFields.ParentFeatureId.name(), parentFeatureId);
		
		if(!getParentIdSet().isEmpty()) {
			Element parentIdSetElement = new Element(MsFeatureFields.ParentIdSet.name());
			parentIdSetElement.setText(StringUtils.join(parentIdSet, ','));
			libraryMsFeatureElement.addContent(parentIdSetElement);
		}		
		return libraryMsFeatureElement;
	}

	public String getParentFeatureId() {
		return parentFeatureId;
	}

	public Set<String> getParentIdSet() {
		return parentIdSet;
	}
	
	public boolean isMerged() {
		return getParentIdSet().size() > 1;
	}
	
	public void generateUniqueId() {
		id = DataPrefix.MS_LIBRARY_TARGET.getName() + UUID.randomUUID().toString();
	}
}





























