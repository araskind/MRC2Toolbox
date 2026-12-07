/*******************************************************************************
 *
 * (C) Copyright 2018-2020 MRC2 (http://mrc2.umich.edu).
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

package edu.umich.med.mrc2.datoolbox.gui.fdata.cleanup;

import org.jdom2.Element;

import edu.umich.med.mrc2.datoolbox.project.store.LibrarySearchCleanupParameterFields;
import edu.umich.med.mrc2.datoolbox.project.store.ObjectNames;
import edu.umich.med.mrc2.datoolbox.project.store.XmlStorable;

public class LibrarySearchCleanupParameters implements XmlStorable {

	private int maxPercentMissing;
	private double maxDistanceBetweenAdducts;
	private int minPercentOfMinorAdduct;
	private double minCorrelationBetweenAdducts;
	
	
	public LibrarySearchCleanupParameters() {
		super();
	}

	public LibrarySearchCleanupParameters(
			int maxPercentMissing, 
			double maxDistanceBetweenAdducts,
			int minPercentOfMinorAdduct, 
			double minCorrelationBetweenAdducts) {
		super();
		this.maxPercentMissing = maxPercentMissing;
		this.maxDistanceBetweenAdducts = maxDistanceBetweenAdducts;
		this.minPercentOfMinorAdduct = minPercentOfMinorAdduct;
		this.minCorrelationBetweenAdducts = minCorrelationBetweenAdducts;
	}

	public int getMaxPercentMissing() {
		return maxPercentMissing;
	}

	public void setMaxPercentMissing(int maxPercentMissing) {
		this.maxPercentMissing = maxPercentMissing;
	}

	public double getMaxDistanceBetweenAdducts() {
		return maxDistanceBetweenAdducts;
	}

	public void setMaxDistanceBetweenAdducts(double maxDistanceBetweenAdducts) {
		this.maxDistanceBetweenAdducts = maxDistanceBetweenAdducts;
	}

	public int getMinPercentOfMinorAdduct() {
		return minPercentOfMinorAdduct;
	}

	public void setMinPercentOfMinorAdduct(int minPercentOfMinorAdduct) {
		this.minPercentOfMinorAdduct = minPercentOfMinorAdduct;
	}

	public double getMinCorrelationBetweenAdducts() {
		return minCorrelationBetweenAdducts;
	}

	public void setMinCorrelationBetweenAdducts(double minCorrelationBetweenAdducts) {
		this.minCorrelationBetweenAdducts = minCorrelationBetweenAdducts;
	}
	
	public LibrarySearchCleanupParameters(Element librarySearchCleanupParametersElement) {
		
		maxPercentMissing = Integer.parseInt(
				librarySearchCleanupParametersElement.getAttributeValue(
						LibrarySearchCleanupParameterFields.maxPercentMissing.name()));
		maxDistanceBetweenAdducts = Double.parseDouble(
				librarySearchCleanupParametersElement.getAttributeValue(
						LibrarySearchCleanupParameterFields.maxDistanceBetweenAdducts.name()));
		minPercentOfMinorAdduct = Integer.parseInt(
				librarySearchCleanupParametersElement.getAttributeValue(
						LibrarySearchCleanupParameterFields.minPercentOfMinorAdduct.name()));
		minCorrelationBetweenAdducts = Double.parseDouble(
				librarySearchCleanupParametersElement.getAttributeValue(
						LibrarySearchCleanupParameterFields.minCorrelationBetweenAdducts.name()));
	}

	@Override
	public Element getXmlElement() {

		Element librarySearchCleanupParametersElement = 
				new Element(ObjectNames.LibrarySearchCleanupParameters.name());
		librarySearchCleanupParametersElement.setAttribute(
				LibrarySearchCleanupParameterFields.maxPercentMissing.name(), 
				Integer.toString(maxPercentMissing));
		librarySearchCleanupParametersElement.setAttribute(
				LibrarySearchCleanupParameterFields.maxDistanceBetweenAdducts.name(), 
				Double.toString(maxDistanceBetweenAdducts));
		librarySearchCleanupParametersElement.setAttribute(
				LibrarySearchCleanupParameterFields.minPercentOfMinorAdduct.name(), 
				Integer.toString(minPercentOfMinorAdduct));
		librarySearchCleanupParametersElement.setAttribute(
				LibrarySearchCleanupParameterFields.minCorrelationBetweenAdducts.name(), 
				Double.toString(minCorrelationBetweenAdducts));
		
		return librarySearchCleanupParametersElement;
	}
}
