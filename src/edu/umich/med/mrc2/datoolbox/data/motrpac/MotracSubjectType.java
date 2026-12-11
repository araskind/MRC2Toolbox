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

public class MotracSubjectType implements Comparable<MotracSubjectType>{

	private String subjectType;
	
	public MotracSubjectType(String subjectType) {
		super();
		this.subjectType = subjectType;
	}
	
	public String getSubjectType() {
		return subjectType;
	}

	public void setSubjectType(String subjectType) {
		this.subjectType = subjectType;
	}
	
	@Override
	public int compareTo(MotracSubjectType o) {
		return subjectType.compareTo(o.getSubjectType());
	}

	
	@Override
	public String toString() {
		return subjectType;
	}
	
    @Override
    public boolean equals(Object obj) {

		if (obj == null || !obj.getClass().equals(MotracSubjectType.class)) {
    		return false;
    	}
    	if (obj == this)
    		return true;

    	final MotracSubjectType other = (MotracSubjectType) obj;
    	return Objects.equals(this.subjectType, other.getSubjectType());
    }

    @Override
    public int hashCode() {

        int hash = 3;
        hash = 53 * hash + (this.subjectType != null ? this.subjectType.hashCode() : 0);
        return hash;
    }
}
