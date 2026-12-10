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

import edu.umich.med.mrc2.datoolbox.data.enums.Polarity;

public class LibraryEntrySource {

	String bulkId;
	double rt;
	Polarity polarity;
	Adduct adduct;

	public LibraryEntrySource(String bulkId, double rt, Polarity polarity, Adduct adduct) {
		super();
		this.bulkId = bulkId;
		this.rt = rt;
		this.polarity = polarity;
		this.adduct = adduct;
	}

	public String getBulkId() {
		return bulkId;
	}

	public double getRt() {
		return rt;
	}

	public Polarity getPolarity() {
		return polarity;
	}

	public Adduct getAdduct() {
		return adduct;
	}

    @Override
    public boolean equals(Object obj) {

		if (obj == null || !obj.getClass().equals(LibraryEntrySource.class))
			return false;
		
		if (obj == this)
			return true;

        final LibraryEntrySource other = (LibraryEntrySource) obj;

        if(!Objects.equals(this.bulkId, other.getBulkId()))
            return false;

        if (this.rt != other.getRt())
            return false;

        if(!Objects.equals(this.adduct, other.getAdduct()))
            return false;

        return Objects.equals(this.polarity, other.getPolarity());
    }

    @Override
    public int hashCode() {

        int hash = 3;
        hash = 53 * hash + (this.adduct.getName() != null ? this.adduct.getName().hashCode() : 0)
        		+ (this.bulkId != null ? this.bulkId.hashCode() : 0);
        return hash;
    }
}
