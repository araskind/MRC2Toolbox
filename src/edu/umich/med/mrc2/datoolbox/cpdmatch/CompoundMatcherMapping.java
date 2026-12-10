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

package edu.umich.med.mrc2.datoolbox.cpdmatch;

public class CompoundMatcherMapping {

	private final String unknownFeature;
	private final double mz;
	private final double rt;
	private final double correlation;
	
	public CompoundMatcherMapping(String unknownFeature, double mz, double rt, double correlation) {
		super();
		this.unknownFeature = unknownFeature;
		this.mz = mz;
		this.rt = rt;
		this.correlation = correlation;
	}
	
	public String getUnknownFeature() {
		return unknownFeature;
	}
	public double getMz() {
		return mz;
	}
	public double getRt() {
		return rt;
	}
	public double getCorrelation() {
		return correlation;
	}
}
