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
import java.util.Objects;
import java.util.TreeSet;

public class MoTrPACReportCodeBlock implements Comparable<MoTrPACReportCodeBlock>{
	
	private String blockId;
	private int blockOrder;
	private final Collection<MoTrPACReportCode>blockCodes;
	
	public MoTrPACReportCodeBlock(String blockId, int blockOrder) {
		super();
		this.blockId = blockId;
		this.blockOrder = blockOrder;
		blockCodes = new TreeSet<MoTrPACReportCode>();
	}

	public String getBlockId() {
		return blockId;
	}

	public void setBlockId(String blockId) {
		this.blockId = blockId;
	}

	public int getBlockOrder() {
		return blockOrder;
	}

	public void setBlockOrder(int blockOrder) {
		this.blockOrder = blockOrder;
	}

	public Collection<MoTrPACReportCode> getBlockCodes() {
		return blockCodes;
	}

	@Override
	public int compareTo(MoTrPACReportCodeBlock o) {
		return Integer.compare(blockOrder, o.getBlockOrder());
	}
	
	@Override
	public String toString() {
		return blockId;
	}
	
	public MoTrPACReportCode getMoTrPACReportCodeByName(String name) {
		return blockCodes.stream().
				filter(c -> c.getOptionName().equals(name)).
				findFirst().orElse(null);
	}
	
    @Override
    public boolean equals(Object obj) {

		if (obj == null || !obj.getClass().equals(MoTrPACReportCodeBlock.class)) {
    		return false;
    	}
    	if (obj == this)
    		return true;

    	final MoTrPACReportCodeBlock other = (MoTrPACReportCodeBlock) obj;
    	return Objects.equals(this.blockId, other.getBlockId());
    }

    @Override
    public int hashCode() {

        int hash = 3;
        hash = 53 * hash + (this.blockId != null ? this.blockId.hashCode() : 0);
        return hash;
    }
}
