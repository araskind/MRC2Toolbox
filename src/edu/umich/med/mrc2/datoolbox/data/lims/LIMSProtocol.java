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

package edu.umich.med.mrc2.datoolbox.data.lims;

import java.io.Serializable;
import java.util.Date;

import org.jdom2.Element;

import edu.umich.med.mrc2.datoolbox.project.store.CommonFields;
import edu.umich.med.mrc2.datoolbox.project.store.LIMSProtocolFields;
import edu.umich.med.mrc2.datoolbox.project.store.ObjectNames;
import edu.umich.med.mrc2.datoolbox.project.store.ProjectStoreUtils;
import edu.umich.med.mrc2.datoolbox.project.store.XmlStorable;

public class LIMSProtocol implements Serializable, Comparable<LIMSProtocol>, XmlStorable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -8021665754926145812L;
	private String sopId;
	private String sopGroup;
	private String sopName;
	private String sopDescription;
	private String sopVersion;
	private Date dateCrerated;
	private LIMSUser createdBy;
	private SopCategory sopCategory;
	private String sopDetailLevel;

	public LIMSProtocol(
			String sopId,
			String sopGroup,
			String sopName,
			String sopDescription,
			String sopVersion,
			Date dateCrerated,
			LIMSUser createdBy) {
		super();
		this.sopId = sopId;
		this.sopGroup = sopGroup;
		this.sopName = sopName;
		this.sopDescription = sopDescription;
		this.sopVersion = sopVersion;
		this.dateCrerated = dateCrerated;
		this.createdBy = createdBy;
	}

	public String getSopId() {
		return sopId;
	}

	public String getSopName() {
		return sopName;
	}

	public String getSopDescription() {
		return sopDescription;
	}

	public String getSopVersion() {
		return sopVersion;
	}

	public Date getDateCrerated() {
		return dateCrerated;
	}

	public LIMSUser getCreatedBy() {
		return createdBy;
	}

	public SopCategory getSopCategory() {
		return sopCategory;
	}

	public String getSopDetailLevel() {
		return sopDetailLevel;
	}

	public void setSopId(String sopId) {
		this.sopId = sopId;
	}

	public void setSopName(String sopName) {
		this.sopName = sopName;
	}

	public void setSopDescription(String sopDescription) {
		this.sopDescription = sopDescription;
	}

	public void setSopVersion(String sopVersion) {
		this.sopVersion = sopVersion;
	}

	public void setDateCrerated(Date dateCrerated) {
		this.dateCrerated = dateCrerated;
	}

	public void setCreatedBy(LIMSUser createdBy) {
		this.createdBy = createdBy;
	}

	public void setSopCategory(SopCategory sopCategory) {
		this.sopCategory = sopCategory;
	}

	public void setSopDetailLevel(String sopDetailLevel) {
		this.sopDetailLevel = sopDetailLevel;
	}

	@Override
	public int compareTo(LIMSProtocol o) {
		return sopId.compareTo(o.getSopId());
	}

	@Override
	public String toString() {
		return sopName;
	}

    @Override
    public boolean equals(Object obj) {

        if (obj == null)
            return false;

		if (obj == this)
			return true;
		
        if (!LIMSProtocol.class.isAssignableFrom(obj.getClass()))
            return false;

        final LIMSProtocol other = (LIMSProtocol) obj;

        if ((this.sopId == null) ? (other.getSopId() != null) : !this.sopId.equals(other.getSopId()))
            return false;

        return true;
    }

    @Override
    public int hashCode() {

        int hash = 3;
        hash = 53 * hash + (this.sopId != null ? this.sopId.hashCode() : 0);
        return hash;
    }

	public String getSopGroup() {
		return sopGroup;
	}

	public void setSopGroup(String sopGroup) {
		this.sopGroup = sopGroup;
	}
	
	public LIMSProtocol(Element limsProtocolElement) {
		
		super();
		sopId = limsProtocolElement.getAttributeValue(CommonFields.Id.name());
		sopName = ProjectStoreUtils.getTextFromElement(limsProtocolElement, CommonFields.Name);
		sopDescription = ProjectStoreUtils.getDescriptionFromElement(limsProtocolElement);
		dateCrerated = ProjectStoreUtils.getDateFromAttribute(limsProtocolElement, CommonFields.DateCreated);	
		createdBy = ProjectStoreUtils.getUserFromAttribute(limsProtocolElement);

		sopGroup = limsProtocolElement.getAttributeValue(LIMSProtocolFields.SOPGroup.name());
		sopVersion = limsProtocolElement.getAttributeValue(LIMSProtocolFields.SOPVersion.name());		
		sopDetailLevel = limsProtocolElement.getAttributeValue(LIMSProtocolFields.SOPDetailLevel.name());
		Element sopCategoryElement = limsProtocolElement.getChild(ObjectNames.SopCategory.name());
		if(sopCategoryElement != null)
			sopCategory = new SopCategory(sopCategoryElement);
	}

	@Override
	public Element getXmlElement() {
		
		Element limsProtocolElement = new Element(ObjectNames.LIMSProtocol.name());
		limsProtocolElement.setAttribute(CommonFields.Id.name(), sopId);
		ProjectStoreUtils.addTextElement(sopName, limsProtocolElement, CommonFields.Name);
		ProjectStoreUtils.addDescriptionElement(sopDescription, limsProtocolElement);
		ProjectStoreUtils.setUserIdAttribute(createdBy, limsProtocolElement);
		ProjectStoreUtils.setDateAttribute(
				dateCrerated, CommonFields.DateCreated, limsProtocolElement);

		if(sopGroup != null)
			limsProtocolElement.setAttribute(LIMSProtocolFields.SOPGroup.name(), sopGroup);
		
		if(sopVersion != null)
			limsProtocolElement.setAttribute(LIMSProtocolFields.SOPVersion.name(), sopVersion);
		
		if(sopDetailLevel != null)
			limsProtocolElement.setAttribute(LIMSProtocolFields.SOPDetailLevel.name(), sopDetailLevel);
		
		if(sopCategory != null)
			limsProtocolElement.addContent(sopCategory.getXmlElement());
		
		return limsProtocolElement;
	}
}









