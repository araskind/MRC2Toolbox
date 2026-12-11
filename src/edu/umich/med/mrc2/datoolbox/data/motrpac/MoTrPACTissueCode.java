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

import java.util.Objects;

public class MoTrPACTissueCode implements Comparable<MoTrPACTissueCode>{

	private final String code;
	private String description;
	
	public MoTrPACTissueCode(String sampleType, String description) {
		super();
		this.code = sampleType;
		this.description = description;
	}

	@Override
	public int compareTo(MoTrPACTissueCode o) {
		return code.compareTo(o.getCode());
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
		return description + " (" + code + ")";
	}
	
    @Override
    public boolean equals(Object obj) {

		if (obj == null || !obj.getClass().equals(MoTrPACTissueCode.class)) {
    		return false;
    	}
    	if (obj == this)
    		return true;

    	final MoTrPACTissueCode other = (MoTrPACTissueCode) obj;
    	return Objects.equals(this.code, other.getCode());
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }	
}
