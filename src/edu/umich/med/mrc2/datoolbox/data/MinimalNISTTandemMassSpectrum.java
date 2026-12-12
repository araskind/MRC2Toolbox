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

import java.util.Collection;
import java.util.Objects;
import java.util.TreeSet;

import edu.umich.med.mrc2.datoolbox.utils.MsUtils;
import edu.umich.med.mrc2.datoolbox.utils.Range;

public class MinimalNISTTandemMassSpectrum {

	private final MsPoint parent;
	private final Collection<MsPoint>spectrum;
	private final String spectrumHash;
	private final double entropy;

	private int nistId;
	private String mrc2id;
	
	private MinimalNISTTandemMassSpectrum(
			MsPoint parent,
			Collection<MsPoint> points) {
		super();
		this.parent = parent;
		this.spectrum = new TreeSet<MsPoint>(MsUtils.mzSorter);
		spectrum.addAll(points);
		spectrumHash = MsUtils.calculateSpectrumHash(spectrum);
		entropy = MsUtils.calculateCleanedSpectrumEntropyNatLog(spectrum);
	}	

	public MinimalNISTTandemMassSpectrum(
			int nistId,
			MsPoint parent,
			Collection<MsPoint> points) {
		this(parent, points);
		this.nistId = nistId;
	}
	
	public MinimalNISTTandemMassSpectrum(
			String mrc2id,
			MsPoint parent,
			Collection<MsPoint> points) {
		this(parent, points);
		this.mrc2id = mrc2id;	
	}

	public MsPoint getParent() {
		return parent;
	}
	
	public MsPoint getParentFromSpectrum(double mzerrorPpm) {
		
		if(parent == null)
			return null;
		
		Range parentMzRange = MsUtils.createPpmMassRange(parent.getMz(), mzerrorPpm);
		return spectrum.stream().
				filter(p -> parentMzRange.contains(p.getMz())).
				sorted(MsUtils.reverseIntensitySorter).findFirst().orElse(null);
	}
	
	public double getMinimalIntensity() {	
		
		if(spectrum == null || spectrum.isEmpty())
			return 0.0d;
		
		return spectrum.stream().
				mapToDouble(MsPoint::getIntensity).min().getAsDouble();		
	}
	
	public Collection<MsPoint> getSpectrum() {
		return spectrum;
	}

	public int getId() {
		return nistId;
	}

	public double getEntropy() {
		return entropy;
	}

	public String getSpectrumHash() {
		return spectrumHash;
	}

	public String getMrc2id() {
		return mrc2id;
	}
	
    @Override
    public boolean equals(Object obj) {

		if (obj == null || !obj.getClass().equals(MinimalNISTTandemMassSpectrum.class)) {
    		return false;
    	}
    	if (obj == this)
    		return true;

    	final MinimalNISTTandemMassSpectrum other = (MinimalNISTTandemMassSpectrum) obj;
    	
    	if(!Objects.equals(this.nistId, other.getId()))
    		return false;
    	
    	return Objects.equals(this.mrc2id, other.getMrc2id());
    }

    @Override
    public int hashCode() {
        return spectrumHash.hashCode();
    }
}

















