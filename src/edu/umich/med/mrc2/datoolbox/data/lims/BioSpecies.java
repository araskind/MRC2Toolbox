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

import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.TreeMap;

public class BioSpecies implements Comparable<BioSpecies>{

	private final int taxId;
	private final Map<String,String>nameMap;

	public static final String SCIENTIFIC_NAME = "scientific name";
	public static final String COMMON_NAME = "common name";

	public BioSpecies(int taxId) {
		super();
		this.taxId = taxId;
		nameMap = new TreeMap<String,String>();
	}

	public void addName(String name, String nameClass) {
		nameMap.put(name, nameClass);
	}

	public String getName() {

		if(nameMap.isEmpty())
			return null;
		
		Entry<String, String> commonPair = 
				nameMap.entrySet().stream().
				filter(e -> e.getValue().equals(COMMON_NAME)).
				findFirst().orElse(null);
		if(commonPair != null)
			return commonPair.getKey();
		
		Entry<String, String> sciPair = 
				nameMap.entrySet().stream().
				filter(e -> e.getValue().equals(SCIENTIFIC_NAME)).
				findFirst().orElse(null);
		if(sciPair != null)
			return sciPair.getKey();

		return nameMap.entrySet().iterator().next().getKey();
	}

	public int getTaxId() {
		return taxId;
	}

	@Override
	public int compareTo(BioSpecies o) {
		return Integer.compare(taxId, o.getTaxId());
	}
	
    @Override
    public boolean equals(Object obj) {
    	
		if (obj == null || !obj.getClass().equals(BioSpecies.class))
			return false;
		
		if (obj == this)
			return true;

        final BioSpecies other = (BioSpecies) obj;
        return Objects.equals(this.taxId, other.getTaxId());
    }

    @Override
    public int hashCode() {
        return taxId;
    }
}












