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

package edu.umich.med.mrc2.datoolbox.data.motrpac;

import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

import edu.umich.med.mrc2.datoolbox.data.lims.LIMSExperiment;

public class MoTrPACStudy implements Comparable<MoTrPACStudy>{

	private String id;
	private String code;
	private MotracSubjectType subjectType;
	private String description;
	private final Collection<LIMSExperiment>experiments;
	private final Collection<MoTrPACAssay>assays;
	private final Map<LIMSExperiment, Collection<MoTrPACTissueCode>>experimentTissueMap;
	
	public MoTrPACStudy(String id, String code, MotracSubjectType subjectType, String description) {
		super();
		this.id = id;
		this.code = code;
		this.subjectType = subjectType;
		this.description = description;
		experiments = new TreeSet<LIMSExperiment>();
		assays = new TreeSet<MoTrPACAssay>();
		experimentTissueMap = new TreeMap<LIMSExperiment, Collection<MoTrPACTissueCode>>();
	}
	
	public MoTrPACStudy(MoTrPACStudy toCopy) {
		this(toCopy.getId(), toCopy.getCode(), toCopy.getSubjectType(), toCopy.getDescription());
		experiments.addAll(toCopy.getExperiments());
		assays.addAll(toCopy.getAssays());
		for(LIMSExperiment experiment : toCopy.getExperiments()) {
			experimentTissueMap.put(experiment, new TreeSet<MoTrPACTissueCode>());
			experimentTissueMap.get(experiment).addAll(toCopy.getTissueCodesForExperiment(experiment));			
		}
	}

	@Override
	public int compareTo(MoTrPACStudy o) {
		return id.compareTo(o.getId());
	}

	public String getCode() {
		return code;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}
	
	@Override
	public String toString() {
		return code + " - " + description;
	}
	
    @Override
    public boolean equals(Object obj) {

		if (obj == null || !obj.getClass().equals(MoTrPACStudy.class)) {
    		return false;
    	}
    	if (obj == this)
    		return true;

    	final MoTrPACStudy other = (MoTrPACStudy) obj;
    	return Objects.equals(this.id, other.getId());
    }

    @Override
    public int hashCode() {

        int hash = 3;
        hash = 53 * hash + (this.id != null ? this.id.hashCode() : 0);
        return hash;
    }

	public MotracSubjectType getSubjectType() {
		return subjectType;
	}

	public void setSubjectType(MotracSubjectType subjectType) {
		this.subjectType = subjectType;
	}
	
	public Collection<LIMSExperiment> getExperiments() {
		return experiments;
	}
	
	public void addExperiment(LIMSExperiment experiment) {
		experiments.add(experiment);		
		experimentTissueMap.put(experiment, new TreeSet<MoTrPACTissueCode>());
	}
	
	public void removeExperiment(LIMSExperiment experiment) {
		experiments.remove(experiment);
		experimentTissueMap.remove(experiment);
	}
	
	public Collection<MoTrPACAssay>getAssays(){
		return assays;
	}
	
	public void addAssay(MoTrPACAssay assay) {
		assays.add(assay);
	}
	
	public void removeAssay(MoTrPACAssay assay) {
		assays.remove(assay);
	}
	
	public Collection<MoTrPACTissueCode>getTissueCodesForExperiment(LIMSExperiment experiment){
		return experimentTissueMap.get(experiment);
	}
	
	public Collection<MoTrPACTissueCode>getAllTissueCodes(){
		return experimentTissueMap.values().stream().
				flatMap(c -> c.stream()).collect(Collectors.toCollection(TreeSet::new));
	}
	
	public void addTissueForExperiment(LIMSExperiment experiment, MoTrPACTissueCode tissue) {	
		
		if(experimentTissueMap.get(experiment) != null)
			experimentTissueMap.get(experiment).add(tissue);
	}
	
	public void removeTissueFromExperiment(LIMSExperiment experiment, MoTrPACTissueCode tissue) {	
		
		if(experimentTissueMap.get(experiment) != null)
			experimentTissueMap.get(experiment).remove(tissue);
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public void setCode(String code) {
		this.code = code;
	}
}








