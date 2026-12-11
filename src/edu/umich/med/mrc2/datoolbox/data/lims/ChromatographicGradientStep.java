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
import java.text.NumberFormat;
import java.util.List;

import org.apache.commons.math3.util.Precision;
import org.jdom2.Element;

import edu.umich.med.mrc2.datoolbox.main.config.DefaultFormatStore;
import edu.umich.med.mrc2.datoolbox.project.store.ChromatographicGradientStepFields;
import edu.umich.med.mrc2.datoolbox.project.store.ObjectNames;
import edu.umich.med.mrc2.datoolbox.project.store.XmlStorable;

public class ChromatographicGradientStep implements Serializable, Comparable<ChromatographicGradientStep>, XmlStorable{
	
	private static final long serialVersionUID = -7515195422493600374L;
	
	private double startTime;
	private double flowRate;
	private final double[] mobilePhaseStartingPercent;
	
	public ChromatographicGradientStep(double startTime, double flowRate) {
		this(startTime, 
			flowRate,
			0.0d,
			0.0d,
			0.0d,
			0.0d);
	}

	public ChromatographicGradientStep(
			double startTime, 
			double mobilePhaseBpercent, 
			double flowRate) {
		this(startTime, 
			flowRate,
			100.0d - mobilePhaseBpercent,
			mobilePhaseBpercent,
			0.0d,
			0.0d);
	}

	public ChromatographicGradientStep(
			double startTime, 
			double flowRate, 
			double mobilePhaseApercent,
			double mobilePhaseBpercent, 
			double mobilePhaseCpercent, 
			double mobilePhaseDpercent) {
		super();
		this.startTime = startTime;
		this.flowRate = flowRate;
		mobilePhaseStartingPercent = new double[]{
				mobilePhaseApercent,
				mobilePhaseBpercent,
				mobilePhaseCpercent,
				mobilePhaseDpercent
			};
	}

	public double getStartTime() {
		return startTime;
	}

	public double getFlowRate() {
		return flowRate;
	}

	public void setStartTime(double startTime) {
		this.startTime = startTime;
	}

	public void setFlowRate(double flowRate) {
		this.flowRate = flowRate;
	}

	@Override
	public int compareTo(ChromatographicGradientStep o) {
		return Double.compare(startTime, o.getStartTime());
	}

	public double[] getMobilePhaseStartingPercent() {
		return mobilePhaseStartingPercent;
	}
	
    @Override
    public boolean equals(Object obj) {

        if (obj == null || !obj.getClass().equals(ChromatographicGradientStep.class))
            return false;
        
		if (obj == this)
			return true;

        final ChromatographicGradientStep other = (ChromatographicGradientStep) obj;
        if(!Precision.equals(this.startTime, other.getStartTime()) || !Precision.equals(this.flowRate, other.getFlowRate()))
        	 return false;
        
        for(int i=0; i<mobilePhaseStartingPercent.length; i++) {
        	
        	if(!Precision.equals(this.mobilePhaseStartingPercent[i], other.getMobilePhaseStartingPercent()[i])) {
				return false;    
        	}
        }
        return true;
    }
    
    @Override
	public int hashCode() {

		String toHash = Double.toString(startTime) + Double.toString(flowRate);
		for (int i = 0; i < mobilePhaseStartingPercent.length; i++)
			toHash += Double.toString(mobilePhaseStartingPercent[i]);

		return toHash.hashCode();
	}
    
	public ChromatographicGradientStep(Element gradientStepElement) {
		
		this(0.0, 0.0);
		
		startTime = Double.parseDouble(gradientStepElement.getAttributeValue(
				ChromatographicGradientStepFields.startTime.name()));
		flowRate = Double.parseDouble(gradientStepElement.getAttributeValue(
				ChromatographicGradientStepFields.flowRate.name()));
		List<Element> mobilePhaseStartingPercentList = 
				gradientStepElement.getChild(ChromatographicGradientStepFields.mobilePhaseStartingPercentList.name()).
				getChildren(ChromatographicGradientStepFields.mpsp.name());
		for(int i=0; i<mobilePhaseStartingPercentList.size(); i++) {
			
			Element mpspElement = mobilePhaseStartingPercentList.get(i);
			if(mpspElement != null)
				mobilePhaseStartingPercent[i] = Double.parseDouble(mpspElement.getAttributeValue(
						ChromatographicGradientStepFields.spValue.name()));
		}
	}

	@Override
	public Element getXmlElement() {
		
		NumberFormat formatter = DefaultFormatStore.getDecimalFormatWithPrecision(3);

		Element gradientStepElement = 
				new Element(ObjectNames.ChromatographicGradientStep.name());
		gradientStepElement.setAttribute(
				ChromatographicGradientStepFields.startTime.name(), formatter.format(startTime));
		gradientStepElement.setAttribute(
				ChromatographicGradientStepFields.flowRate.name(), formatter.format(flowRate));
		Element mobilePhaseStartingPercentList = 
				new Element(ChromatographicGradientStepFields.mobilePhaseStartingPercentList.name());
		for(int i=0; i<4; i++) {
			
			Element mpspElement = new Element(ChromatographicGradientStepFields.mpsp.name());
			mpspElement.setAttribute(
					ChromatographicGradientStepFields.spValue.name(), 
					formatter.format(mobilePhaseStartingPercent[i]));
			mobilePhaseStartingPercentList.addContent(mpspElement);
		}
		gradientStepElement.addContent(mobilePhaseStartingPercentList);

		return gradientStepElement;
	}
}









