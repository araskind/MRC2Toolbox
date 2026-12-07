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

package edu.umich.med.mrc2.datoolbox.project;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import org.jdom2.Element;

import edu.umich.med.mrc2.datoolbox.data.enums.FeatureSetProperties;
import edu.umich.med.mrc2.datoolbox.project.store.CommonFields;
import edu.umich.med.mrc2.datoolbox.project.store.XmlStorable;

public class FeatureSetPropertiesXmlHandler {
	
	private static final Logger logger = LogManager.getLogger(FeatureSetPropertiesXmlHandler.class);
	
	private FeatureSetPropertiesXmlHandler() {
	   /* This utility class should not be instantiated */
	}

	public static void restorePropertiesFromXml(
			Element parentElement,
			Map<FeatureSetProperties,XmlStorable>properties) {
		
		if(parentElement.getChild(CommonFields.Properties.name()) == null)
			return;
		
		List<Element>propertyElementList = 
				parentElement.getChild(CommonFields.Properties.name()).
				getChildren(CommonFields.Property.name());
		for(Element propertyElement : propertyElementList) {
			
			FeatureSetProperties property = null;
			String propertyName = 
					propertyElement.getAttributeValue(CommonFields.Name.name());
			
			if(propertyName != null && !propertyName.isBlank())
				property =  FeatureSetProperties.getOptionByName(propertyName);
			
			if(property == null)
				continue;
			
			String propertyClazzName = 
					propertyElement.getAttributeValue(CommonFields.Id.name());
			
			Class<?> myPropertyClass = null;
			try {
				myPropertyClass = Class.forName(propertyClazzName);
			} catch (ClassNotFoundException e) {
				logger.error(String.format("Class  %s not found", propertyClazzName), e);
			}
			if(myPropertyClass != null 
					&& XmlStorable.class.isAssignableFrom(myPropertyClass)) {
				
				Constructor<?> xmlElementConstructor = null;
				try {
					xmlElementConstructor = myPropertyClass.getConstructor(Element.class);
				} catch (NoSuchMethodException | SecurityException e) {
					logger.error(String.format("Failed to get constructor "
							+ "with XML Element argument for %s class", propertyClazzName), e);
				}
				if(xmlElementConstructor != null) {
					
					XmlStorable propValue = null;
					try {
						propValue = (XmlStorable) xmlElementConstructor.newInstance(propertyElement.getChildren().get(0));
					} catch (InstantiationException | IllegalAccessException |
							IllegalArgumentException | InvocationTargetException e) {
						logger.error(String.format("Failed to instantiate class %s from XML element", propertyClazzName), e);
					}
					if(propValue != null)
						properties.put(property, propValue);
				}
			}			
		}
	}
	
	public static Element createPropertiesXmlElement(Map<FeatureSetProperties,XmlStorable>properties) {
		
		Element propertiesElement = new Element(CommonFields.Properties.name());
		for(Entry<FeatureSetProperties,XmlStorable>pEntry : properties.entrySet()) {
			
			Element propertyElement = new Element(CommonFields.Property.name());
			propertyElement.setAttribute(CommonFields.Name.name(), pEntry.getKey().name());
			propertyElement.setAttribute(
					CommonFields.Id.name(), pEntry.getKey().getClazz().getName());
			propertyElement.addContent(pEntry.getValue().getXmlElement());
			
			propertiesElement.addContent(propertyElement);
		}
		return propertiesElement;
	}
}
