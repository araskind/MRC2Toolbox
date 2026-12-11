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

import java.util.Objects;

public class CompoundClassifier implements Comparable<CompoundClassifier>{

	private String superClass;
	private String mainClass;
	private String subClass;

	public CompoundClassifier() {
		super();
		superClass = "";
		mainClass = "";
		subClass = "";
	}

	public String getSuperClass() {
		return superClass;
	}

	public String getMainClass() {
		return mainClass;
	}

	public String getSubClass() {
		return subClass;
	}

	public void setSuperClass(String superClass) {
		this.superClass = superClass;
	}

	public void setMainClass(String mainClass) {
		this.mainClass = mainClass;
	}

	public void setSubClass(String subClass) {
		this.subClass = subClass;
	}

    @Override
    public boolean equals(Object obj) {

		if (obj == null || !obj.getClass().equals(CompoundClassifier.class)) {
    		return false;
    	}
    	if (obj == this)
    		return true;

    	final CompoundClassifier other = (CompoundClassifier) obj;
    	if(!Objects.equals(this.superClass, other.getSuperClass()))
    		return false;
    	
    	if(!Objects.equals(this.mainClass, other.getMainClass()))
    		return false;
    	
    	return Objects.equals(this.subClass, other.getSubClass());
    }

    @Override
    public int hashCode() {

        int hash = 3;
        hash = 53 * hash + (this.superClass != null ? this.superClass.hashCode() : 0)
        		+ (this.mainClass != null ? this.mainClass.hashCode() : 0)
        		+ (this.subClass != null ? this.subClass.hashCode() : 0);
        return hash;
    }

	@Override
	public int compareTo(CompoundClassifier o) {

		String name = superClass + mainClass + subClass;
		String otherName = o.getSuperClass() + o.getMainClass() + o.getSubClass();
		return name.compareTo(otherName);
	}

	@Override
	public String toString() {
		return superClass + "\n" + mainClass + "\n" + subClass;
	}
}


















