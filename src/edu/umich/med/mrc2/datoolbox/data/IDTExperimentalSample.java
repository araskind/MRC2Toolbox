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

import java.util.Date;
import java.util.Objects;
import java.util.Set;

import org.jdom2.Element;

import edu.umich.med.mrc2.datoolbox.database.idt.IDTDataCache;
import edu.umich.med.mrc2.datoolbox.project.Project;
import edu.umich.med.mrc2.datoolbox.project.store.IDTExperimentalSampleFields;
import edu.umich.med.mrc2.datoolbox.utils.ProjectUtils;

public class IDTExperimentalSample extends ExperimentalSample  {
	
	private StockSample parentStockSample;
	private Date dateCreated;
	private String description;

	public IDTExperimentalSample(
			String sampleId2,
			String sampleName2,
			String description,
			Date dateCreated,
			StockSample parentStockSample) {

		super(sampleId2, sampleName2);
		this.description = description;
		this.dateCreated = dateCreated;
		this.parentStockSample = parentStockSample;
	}

	public StockSample getParentStockSample() {
		return parentStockSample;
	}

	public void setParentStockSample(StockSample parentStockSample) {
		this.parentStockSample = parentStockSample;
	}

	public Date getDateCreated() {
		return dateCreated;
	}

	public String getDescription() {
		return description;
	}

	public void setDateCreated(Date dateCreated) {
		this.dateCreated = dateCreated;
	}

	public void setDescription(String description) {
		this.description = description;
	}
	
    @Override
    public boolean equals(Object obj) {

		if (obj == null || !obj.getClass().equals(IDTExperimentalSample.class)) {
    		return false;
    	}
    	if (obj == this)
    		return true;

    	final IDTExperimentalSample other = (IDTExperimentalSample) obj;
    	
    	if(!Objects.equals(this.parentStockSample, other.getParentStockSample()))
    		return false;
    	
    	return Objects.equals(this.id, other.getId());
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }
	
	@Override
	public Element getXmlElement() {
		
		Element sampleElement = super.getXmlElement();		
		if(parentStockSample != null)
			sampleElement.setAttribute(
					IDTExperimentalSampleFields.StockSampleId.name(), 
					parentStockSample.getSampleId());
		
		Element descriptionElement = 
				new Element(IDTExperimentalSampleFields.Description.name());
		if(description != null)
			descriptionElement.setText(description);
		
		sampleElement.addContent(descriptionElement);
		
		if(dateCreated == null)
			dateCreated = new Date();
		
		sampleElement.setAttribute(IDTExperimentalSampleFields.DateCreated.name(), 
				ProjectUtils.dateTimeFormat.format(dateCreated));
		
		return sampleElement;
	}

	public IDTExperimentalSample(			
			Element sampleElement, 
			Set<ExperimentDesignFactor> factorSet,
			Project parentProject) {
		super(sampleElement, factorSet, parentProject);
		
		String stockSampleId = sampleElement.getAttributeValue(
				IDTExperimentalSampleFields.StockSampleId.name());
		if(stockSampleId != null)
			parentStockSample = IDTDataCache.getStockSampleById(stockSampleId);

		Element descriptionElement =
				sampleElement.getChild(IDTExperimentalSampleFields.Description.name());
		if(descriptionElement != null && !descriptionElement.getText().isEmpty())
			description = descriptionElement.getText();
		
		dateCreated = ProjectUtils.parseDateString(
				sampleElement.getAttributeValue(IDTExperimentalSampleFields.DateCreated.name()));
		if(dateCreated == null)
			dateCreated = new Date();
	}

	public IDTExperimentalSample(IDTExperimentalSample sample) {
		super(sample);
		this.parentStockSample = sample.getParentStockSample();
		this.dateCreated = sample.getDateCreated();
		this.description = sample.getDescription();
	}		
}













