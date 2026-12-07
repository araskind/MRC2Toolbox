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
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.UUID;
import java.util.stream.Collectors;

import org.jdom2.Element;
import org.ujmp.core.Matrix;

import edu.umich.med.mrc2.datoolbox.data.enums.DataPrefix;
import edu.umich.med.mrc2.datoolbox.data.enums.FeatureSetProperties;
import edu.umich.med.mrc2.datoolbox.data.enums.ParameterSetStatus;
import edu.umich.med.mrc2.datoolbox.data.lims.DataPipeline;
import edu.umich.med.mrc2.datoolbox.project.DataAnalysisProject;
import edu.umich.med.mrc2.datoolbox.project.FeatureSetPropertiesXmlHandler;
import edu.umich.med.mrc2.datoolbox.project.store.CommonFields;
import edu.umich.med.mrc2.datoolbox.project.store.ObjectNames;
import edu.umich.med.mrc2.datoolbox.project.store.XmlStorable;

public class MsFeatureClusterSet implements 
		Comparable<MsFeatureClusterSet>, Serializable, Renamable, XmlStorable{
	
	private static final long serialVersionUID = 9196484589262614732L;

	protected String id;
	protected Set<MsFeatureCluster> clusters;
	protected String clusterSetName;
	protected boolean active;
	protected boolean locked;
	protected ParameterSetStatus status;
	protected boolean nameIsValid;
	protected Matrix mergedDataMatrix;
	protected Map<FeatureSetProperties,XmlStorable>properties;

	public MsFeatureClusterSet(String clusterSetName) {

		super();
		this.id = DataPrefix.MS_FEATURE_CLUSTER_SET.getName() 
				+ UUID.randomUUID().toString();
		this.clusterSetName = clusterSetName;
		active = false;
		clusters = new HashSet<>();
		status = ParameterSetStatus.CREATED;
		properties = new TreeMap<>();
	}

	public MsFeatureClusterSet(
			String clusterSetName, 
			Collection<MsFeatureCluster> clustersToAdd) {

		this(clusterSetName);
		clusters.addAll(clustersToAdd);
		status = ParameterSetStatus.CREATED;
	}

	public void addCluster(MsFeatureCluster clusterToAdd) {

		clusters.add(clusterToAdd);
		status = ParameterSetStatus.CHANGED;
	}

	public void addClusterCollection(Collection<MsFeatureCluster> clustersToAdd) {

		clusters.addAll(clustersToAdd);
		status = ParameterSetStatus.CHANGED;
	}

	public void removeCluster(MsFeatureCluster clusterToremove) {

		clusters.remove(clusterToremove);
		status = ParameterSetStatus.CHANGED;
	}

	public void clearClusters() {

		clusters.clear();
	}

	public MsFeatureSet getPrimaryFeatures() {

		MsFeatureSet primaryFeatures  = new MsFeatureSet(clusterSetName);
		clusters.forEach(c -> primaryFeatures.addFeature(c.getPrimaryFeature()));

		return primaryFeatures;
	}

	//	TODO rewrite when Cluster id rewritten
	public Collection<Assay>getAssays(){

//		return clusters.stream().
//				flatMap(c -> c.getFeatures().stream()).
//				map(f -> f.g).
//				collect(Collectors.toCollection(TreeSet::new));
		return new ArrayList<Assay>();
	}
	
	public Set<DataPipeline>getDataPipelines(){
		return clusters.stream().flatMap(c -> c.getFeatureMap().keySet().stream()).
				collect(Collectors.toCollection(TreeSet::new));
	}
	
	public Set<MsFeature>getFeaturesForDataPipeline(DataPipeline dp){
		return clusters.stream().filter(c -> Objects.nonNull(c.getFeturesForDataPipeline(dp))).
				flatMap(c -> c.getFeturesForDataPipeline(dp).stream()).
				collect(Collectors.toCollection(HashSet::new));
	}

	@Override
	public void setName(String name) {
		clusterSetName = name;
	}
	
	@Override
	public String getName() {
		return clusterSetName;
	}

	public String getId() {
		return id;
	}
	
	@Override
	public String toString() {
		return clusterSetName;
	}

	@Override
	public boolean nameIsValid() {

		return nameIsValid;
	}
	@Override
	public void setNameValid(boolean valid) {

		nameIsValid = valid;
	}
	@Override
	public int compareTo(MsFeatureClusterSet  o) {
		return clusterSetName.compareToIgnoreCase(o.getName());
	}

	public boolean isActive() {
		return active;
	}
	public void setActive(boolean active) {
		this.active = active;
	}
	public boolean isLocked() {
		return locked;
	}
	public void setLocked(boolean locked) {
		this.locked = locked;
	}
	public ParameterSetStatus getStatus() {
		return status;
	}
	public void setStatus(ParameterSetStatus status) {
		this.status = status;
	}

	public Set<MsFeatureCluster> getClusters() {
		return clusters;
	}
	
	public int getNumberOfClusters() {
		return clusters.size();
	}
	
	public int getNumberOfFeatures() {
		return clusters.stream().mapToInt(c -> c.getFeatures().size()).sum();
	}
	
	public Matrix getMergedDataMatrix() {
		return mergedDataMatrix;
	}

	public void setMergedDataMatrix(Matrix mergedDataMatrix) {
		this.mergedDataMatrix = mergedDataMatrix;
	}
	
	public Collection<DataPipeline>getNonEmptyDataPipelines(){
		
		Collection<DataPipeline>nonEmptyDataPipelines = new TreeSet<>();	
		clusters.forEach(c -> nonEmptyDataPipelines.addAll(c.getNonEmptyDataPipelines()));
		return nonEmptyDataPipelines;
	}
	
	public void setProperty(FeatureSetProperties fsProperty, XmlStorable value) {
		
		if(fsProperty != null && value != null 
				&& value.getClass().equals(fsProperty.getClazz()))
			properties.put(fsProperty, value);	
	}
	
	public Object getProperty(FeatureSetProperties property) {
		
		if(property == null)
			return null;
		else
			return properties.get(property);		
	}

	public Map<FeatureSetProperties, XmlStorable> getProperties() {
		return properties;
	}
	
    @Override
    public boolean equals(Object obj) {

		if (obj == null)
			return false;
		
		if (obj == this)
			return true;

        if (!MsFeatureClusterSet.class.isAssignableFrom(obj.getClass()))
            return false;

        return this.id.equals(((MsFeatureClusterSet) obj).getId());
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

	@Override
	public Element getXmlElement() {
		
		Element msFeatureClusterSetElement = 
				new Element(ObjectNames.MsFeatureClusterSet.name());
		msFeatureClusterSetElement.setAttribute(CommonFields.Id.name(), id);
		msFeatureClusterSetElement.setAttribute(CommonFields.Name.name(), clusterSetName);
		msFeatureClusterSetElement.setAttribute(
				CommonFields.Enabled.name(), Boolean.toString(active));
		msFeatureClusterSetElement.setAttribute(
				CommonFields.Locked.name(), Boolean.toString(locked));
		Element clusterListElement = new Element(CommonFields.ItemList.name());
		for(MsFeatureCluster cluster : clusters)
			clusterListElement.addContent(cluster.getXmlElement());
		
		msFeatureClusterSetElement.addContent(clusterListElement);		
		Element propertiesElement = 
				FeatureSetPropertiesXmlHandler.createPropertiesXmlElement(properties);
		msFeatureClusterSetElement.addContent(propertiesElement);
		return msFeatureClusterSetElement;
	}
	
	public MsFeatureClusterSet(Element msFeatureClusterSetElement, DataAnalysisProject project) {
		
		this(msFeatureClusterSetElement.getAttributeValue(CommonFields.Name.name()));
		id = msFeatureClusterSetElement.getAttributeValue(CommonFields.Id.name());
		active = Boolean.parseBoolean(
				msFeatureClusterSetElement.getAttributeValue(CommonFields.Enabled.name()));
		locked = Boolean.parseBoolean(
				msFeatureClusterSetElement.getAttributeValue(CommonFields.Locked.name()));
		List<Element>clusterElementList = 
				msFeatureClusterSetElement.getChild(CommonFields.ItemList.name()).
				getChildren(ObjectNames.MsFeatureCluster.name());
		for(Element clusterElement : clusterElementList)
			clusters.add(new MsFeatureCluster(clusterElement, project));
		
		properties = new TreeMap<>();
		FeatureSetPropertiesXmlHandler.restorePropertiesFromXml(
				msFeatureClusterSetElement, properties);
	}
}













