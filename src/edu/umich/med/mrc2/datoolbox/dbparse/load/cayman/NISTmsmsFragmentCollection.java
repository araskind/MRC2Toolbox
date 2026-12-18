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

package edu.umich.med.mrc2.datoolbox.dbparse.load.cayman;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.apache.commons.math4.legacy.stat.descriptive.rank.Median;

import edu.umich.med.mrc2.datoolbox.utils.Range;

public class NISTmsmsFragmentCollection {

	private final String parentId;
	private final double massWindowMda;
	private final Set<Integer>nistIdSet;
	private final Map<Range,Set<NISTfragment>>fragmentMap;
	private CaymanRecord caymanRecord;
	
	public NISTmsmsFragmentCollection(String parentId, double massWindowMda) {
		super();
		this.parentId = parentId;
		this.massWindowMda = massWindowMda;
		nistIdSet = new TreeSet<>();
		fragmentMap = new TreeMap<>();
	}
	
	public NISTmsmsFragmentCollection(
			String parentId, 
			double massWindowMda, 
			NISTfragment firstFragment) {
		this(parentId, massWindowMda);
		Range mzRange = new Range(
				firstFragment.getMz() - massWindowMda,
				firstFragment.getMz() + massWindowMda);
		fragmentMap.put(mzRange, new HashSet<>(Collections.singleton(firstFragment)));
	}

	public void addNewNISTfragment(NISTfragment newFragment) {
		
		boolean added = false;
		for(Entry<Range, Set<NISTfragment>> me : fragmentMap.entrySet()) {
			
			if(me.getKey().contains(newFragment.getMz())) {
				me.getValue().add(newFragment);
				added = true;
			}
		}
		if(!added) {
			Range mzRange = new Range(
					newFragment.getMz() - massWindowMda,
					newFragment.getMz() + massWindowMda);
			fragmentMap.put(mzRange, new HashSet<>(Collections.singleton(newFragment)));
		}
	}
	
	public NISTfragment getMostCommonNISTfragment() {
		
		if(fragmentMap.isEmpty())
			return null;
		
		Range bestRange = null;
		int maxCounts = 0;
		for(Entry<Range, Set<NISTfragment>> fme : fragmentMap.entrySet()) {
			
			if(fme.getValue().size() > maxCounts) {
				maxCounts = fme.getValue().size();
				bestRange = fme.getKey();
			}
		}
		Set<NISTfragment>inBestRange = fragmentMap.get(bestRange);
		String mostCommonAdduct = inBestRange.stream().map(NISTfragment::getAdduct).
			collect(Collectors.groupingBy(Function.identity(), Collectors.counting())).
			entrySet().stream().max(Map.Entry.comparingByValue()).get().getKey();
		double[] mzValues = inBestRange.stream().
				mapToDouble(NISTfragment::getMz).toArray();
		double mzMedian = new Median().evaluate(mzValues);
		double[] intensityValues = inBestRange.stream().
				mapToDouble(NISTfragment::getIntensity).toArray();
		double intensityMedian = new Median().evaluate(intensityValues);
		return new NISTfragment(mzMedian, intensityMedian, mostCommonAdduct);
	}
	
	public double getMostCommonAdductFrequency(Set<NISTfragment>inBestRange) {
		
		long mcaCounts = inBestRange.stream().map(NISTfragment::getAdduct).
				collect(Collectors.groupingBy(Function.identity(), Collectors.counting())).
				entrySet().stream().max(Map.Entry.comparingByValue()).get().getValue();
		
		long totalCount = fragmentMap.values().stream().flatMap(v -> v.stream()).count();
		return mcaCounts / totalCount * 100.0d;
	}

	public String getParentId() {
		return parentId;
	}

	public Map<Range, Set<NISTfragment>> getFragmentMap() {
		return fragmentMap;
	}

	public CaymanRecord getCaymanRecord() {
		return caymanRecord;
	}

	public void setCaymanRecord(CaymanRecord caymanRecord) {
		this.caymanRecord = caymanRecord;
	}
}
