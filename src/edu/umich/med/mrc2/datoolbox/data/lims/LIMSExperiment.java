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
import java.util.Set;
import java.util.TreeSet;

import org.jdom2.Element;

import edu.umich.med.mrc2.datoolbox.data.ExperimentDesign;
import edu.umich.med.mrc2.datoolbox.database.lims.LIMSDataCache;
import edu.umich.med.mrc2.datoolbox.project.Project;
import edu.umich.med.mrc2.datoolbox.project.store.CommonFields;
import edu.umich.med.mrc2.datoolbox.project.store.LIMSExperimentFields;
import edu.umich.med.mrc2.datoolbox.project.store.ObjectNames;
import edu.umich.med.mrc2.datoolbox.project.store.ProjectStoreUtils;
import edu.umich.med.mrc2.datoolbox.project.store.XmlStorable;

public class LIMSExperiment implements Serializable, Comparable<LIMSExperiment>, XmlStorable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -213980463044107366L;
	private String id;
	private LIMSProject project;
	private String name;
	private String description;
	private String notes;
	private String serviceRequestId;
	private Date startDate;
	private String nihGrant;
	private ExperimentDesign design;
	private boolean isChear;
	private boolean isMotrpac;
	private LIMSUser creator;
	private final Set<LIMSSamplePreparation>samplePreps;
	
	//	TODO add DataPipelines collection

	public LIMSExperiment(String name, String description) {
		super();
		this.name = name;
		this.description = description;
		samplePreps = new TreeSet<>();
	}
	
	public LIMSExperiment(
			String experimentId, 
			String name, 
			String description, 
			String notes, 
			String serviceRequestId, 
			Date startDate) {
		this(name, description);
		this.id = experimentId;
		this.notes = notes;
		this.serviceRequestId = serviceRequestId;
		this.startDate = startDate;		
	}

	public LIMSExperiment(
			String name,
			String description, 
			String notes, 
			LIMSProject parentProject) {
		this(name, description);
		this.notes = notes;
		this.project = parentProject;	
	}
	
	public LIMSExperiment(LIMSExperiment experimentToCopy) {

		this(experimentToCopy.getName(), experimentToCopy.getDescription());
		this.id = experimentToCopy.getId();	//	TODO change ID otherwise this is equal to source?
		this.notes = experimentToCopy.getNotes();
		this.serviceRequestId = experimentToCopy.getServiceRequestId();
		this.startDate = experimentToCopy.getStartDate();
		this.creator = experimentToCopy.getCreator();		
		this.project = experimentToCopy.getProject();
		for(LIMSSamplePreparation prep : experimentToCopy.getSamplePreps()) {			
			LIMSSamplePreparation prepCopy = new LIMSSamplePreparation (prep);
			samplePreps.add(prepCopy);
		}
		this.nihGrant = experimentToCopy.getNihGrant();
		this.isChear = experimentToCopy.isChear();
		this.isMotrpac = experimentToCopy.isMotrpac();
		
		if(experimentToCopy.getExperimentDesign() != null)
			this.design = new ExperimentDesign(experimentToCopy.getExperimentDesign());
	}
	
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

    @Override
    public boolean equals(Object obj) {

		if (obj == null)
			return false;
		
		if (obj == this)
			return true;

        if (!LIMSExperiment.class.isAssignableFrom(obj.getClass()))
            return false;

        final LIMSExperiment other = (LIMSExperiment) obj;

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

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public String getNotes() {
		return notes;
	}

	public String getServiceRequestId() {
		return serviceRequestId;
	}

	public void setName(String name) {
		this.name = name;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public void setNotes(String notes) {
		this.notes = notes;
	}

	public void setServiceRequestId(String serviceRequestId) {
		this.serviceRequestId = serviceRequestId;
	}

	public Date getStartDate() {
		return startDate;
	}

	public void setStartDate(Date startDate) {
		this.startDate = startDate;
	}

	public LIMSProject getProject() {
		return project;
	}

	public void setProject(LIMSProject project) {
		this.project = project;
	}

	@Override
	public int compareTo(LIMSExperiment o) {
		
		if(this.id == null && o.getId() == null)
			return 0;
		else if(this.id == null && o.getId() != null)
			return -1;
		else if(this.id != null && o.getId() == null)
			return 1;
		else
			return id.compareTo(o.getId());
	}

	public ExperimentDesign getExperimentDesign() {
		return design;
	}

	public void setDesign(ExperimentDesign design) {
		this.design = design;
	}

	public String getNihGrant() {
		return nihGrant;
	}

	public void setNihGrant(String nihGrant) {
		this.nihGrant = nihGrant;
	}

	@Override
	public String toString() {
		return id + " (" + name +")";
	}

	public Set<LIMSSamplePreparation> getSamplePreps() {
		return samplePreps;
	}

	public boolean isChear() {
		return isChear;
	}

	public void setChear(boolean isChear) {
		this.isChear = isChear;
	}

	public boolean isMotrpac() {
		return isMotrpac;
	}

	public void setMotrpac(boolean isMotrpac) {
		this.isMotrpac = isMotrpac;
	}

	public LIMSUser getCreator() {
		return creator;
	}

	public void setCreator(LIMSUser creator) {
		this.creator = creator;
	}
	
	public Element getXmlElement() {
		
		Element experimentElement = 
				new Element(ObjectNames.limsExperiment.name());

		if(id != null)
			experimentElement.setAttribute(CommonFields.Id.name(), id);	
		
		ProjectStoreUtils.addTextElement(name, experimentElement, CommonFields.Name);
		ProjectStoreUtils.addDescriptionElement(description, experimentElement);
		ProjectStoreUtils.addTextElement(notes, experimentElement, LIMSExperimentFields.Notes);
		
		if(project != null)
			experimentElement.setAttribute(
					LIMSExperimentFields.ProjectId.name(), project.getId());
					
		if(startDate == null)
			startDate = new Date();
		
		ProjectStoreUtils.setDateAttribute(
				startDate, CommonFields.DateCreated, experimentElement);
		ProjectStoreUtils.setUserIdAttribute(creator, experimentElement);
		
		//	ExperimentDesign
		if(design != null) 
			experimentElement.addContent(design.getXmlElement());
			
		//	LIMSSamplePreparation list
		Element samplePrepListElement = 
				new Element(LIMSExperimentFields.SamplePrepList.name());
		
		if(samplePreps != null && !samplePreps.isEmpty()) {
			
			for(LIMSSamplePreparation prep : samplePreps)
				samplePrepListElement.addContent(prep.getXmlElement());
		}	
		experimentElement.addContent(samplePrepListElement);
		
		return experimentElement;
	}
	
	public LIMSExperiment(
			Element experimentElement, 
			Project parentProject) {
		
		id = experimentElement.getAttributeValue(CommonFields.Id.name());
		name = ProjectStoreUtils.getTextFromElement(experimentElement, CommonFields.Name);
		description = ProjectStoreUtils.getDescriptionFromElement(experimentElement);
		notes = ProjectStoreUtils.getTextFromElement(experimentElement, LIMSExperimentFields.Notes);

		String projectId = experimentElement.getAttributeValue(
						LIMSExperimentFields.ProjectId.name());
		if(projectId != null)
			project = LIMSDataCache.getProjectById(projectId);
		
		if(project == null) {
			LIMSExperiment dbExperiment = LIMSDataCache.getExperimentById(id);
			if(dbExperiment != null)
				project = dbExperiment.getProject();
		}
		startDate = ProjectStoreUtils.getDateFromAttribute(
				experimentElement, CommonFields.DateCreated);
		if(startDate == null)
			startDate = new Date();

		creator = ProjectStoreUtils.getUserFromAttribute(experimentElement);
		
		//	ExperimentDesign
		Element experimentDesignElement =
				experimentElement.getChild(ObjectNames.ExperimentDesign.name());
		if(experimentDesignElement != null )
			design = new ExperimentDesign(
					experimentDesignElement, parentProject);
				
		//	LIMSSamplePreparation list
		samplePreps = new TreeSet<>();
		Element prepListElement = 
				experimentElement.getChild(LIMSExperimentFields.SamplePrepList.name());
		if(prepListElement != null) {
			
			for(Element prepElement : prepListElement.getChildren()) {
				LIMSSamplePreparation prep = new LIMSSamplePreparation(prepElement);
				if(prep != null)
					samplePreps.add(prep);
			}
		}
	}
}










