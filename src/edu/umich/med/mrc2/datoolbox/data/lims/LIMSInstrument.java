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

import java.io.Serializable;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

import edu.umich.med.mrc2.datoolbox.data.InstrumentPlatform;
import edu.umich.med.mrc2.datoolbox.data.MassAnalyzerType;
import edu.umich.med.mrc2.datoolbox.data.enums.DataPrefix;

public class LIMSInstrument implements Serializable, Comparable<LIMSInstrument>{

	/**
	 * 
	 */
	private static final long serialVersionUID = -2469246064895497950L;
	private String instrumentId;
	private String instrumentName;
	private String description;
	private MassAnalyzerType massAnalyzerType;
	private String manufacturer;
	private String model;
	private String serialNumber;
	private ChromatographicSeparationType chromatographicSeparationType;
	private InstrumentPlatform instrumentPlatform;
	private final Map<String,String>properties;

	public LIMSInstrument(
			String instrumentName, 
			String manufacturer,
			String model, 
			String serialNumber) {
		super();
		this.instrumentId = DataPrefix.INSTRUMENT.getName() +
				UUID.randomUUID().toString().substring(0, 12);
		this.instrumentName = instrumentName;
		this.manufacturer = manufacturer;
		this.model = model;
		this.serialNumber = serialNumber;
		properties = new TreeMap<String,String>();
	}
	
	public LIMSInstrument(
			String instrumentName,
			String description,
			MassAnalyzerType massAnalyzerType,
			ChromatographicSeparationType chromatographicSeparationType,
			String manufacturer,
			String model,
			String serialNumber) {
		this(instrumentName, manufacturer, model, serialNumber);
		this.description = description;
		this.massAnalyzerType = massAnalyzerType;
		this.chromatographicSeparationType = chromatographicSeparationType;
	}
	
	public LIMSInstrument(
			String instrumentId,
			String instrumentName,
			String description,
			MassAnalyzerType massAnalyzerType,
			ChromatographicSeparationType chromatographicSeparationType,
			String manufacturer,
			String model,
			String serialNumber) {
		this(instrumentName, manufacturer, model, serialNumber);
		this.instrumentId = instrumentId;
		this.description = description;
		this.massAnalyzerType = massAnalyzerType;
		this.chromatographicSeparationType = chromatographicSeparationType;
	}

	public String getInstrumentId() {
		return instrumentId;
	}

	public String getInstrumentName() {
		return instrumentName;
	}

	public String toString() {
		return instrumentName + " (" + instrumentId + ")";
	}

	public String getDescription() {
		return description;
	}

	public MassAnalyzerType getMassAnalyzerType() {
		return massAnalyzerType;
	}

	public String getManufacturer() {
		return manufacturer;
	}

	public String getModel() {
		return model;
	}

	public String getSerialNumber() {
		return serialNumber;
	}

	public void setInstrumentId(String instrumentId) {
		this.instrumentId = instrumentId;
	}

	public void setInstrumentName(String instrumentName) {
		this.instrumentName = instrumentName;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public void setMassAnalyzerType(MassAnalyzerType massAnalyzerType) {
		this.massAnalyzerType = massAnalyzerType;
	}

	public void setManufacturer(String manufacturer) {
		this.manufacturer = manufacturer;
	}

	public void setModel(String model) {
		this.model = model;
	}

	public void setSerialNumber(String serialNumber) {
		this.serialNumber = serialNumber;
	}

	@Override
	public int compareTo(LIMSInstrument o) {
		return this.instrumentId.compareTo(o.getInstrumentId());
	}

    @Override
    public boolean equals(Object obj) {

		if (obj == null)
			return false;
		
		if (obj == this)
			return true;

        if (!LIMSInstrument.class.isAssignableFrom(obj.getClass()))
            return false;

        final LIMSInstrument other = (LIMSInstrument) obj;

        if ((this.instrumentId == null) ? (other.getInstrumentId() != null) : !this.instrumentId.equals(other.getInstrumentId()))
            return false;

        return true;
    }

    @Override
    public int hashCode() {

        int hash = 3;
        hash = 53 * hash + (this.instrumentId != null ? this.instrumentId.hashCode() : 0);
        return hash;
    }

	public ChromatographicSeparationType getChromatographicSeparationType() {
		return chromatographicSeparationType;
	}

	public void setChromatographicSeparationType(ChromatographicSeparationType chromatographicSeparationType) {
		this.chromatographicSeparationType = chromatographicSeparationType;
	}

	public InstrumentPlatform getInstrumentPlatform() {
		return instrumentPlatform;
	}

	public void setInstrumentPlatform(InstrumentPlatform instrumentPlatform) {
		this.instrumentPlatform = instrumentPlatform;
	}

	public Map<String, String> getProperties() {
		return properties;
	}
	
	public void addProperty(String name, String value) {
		properties.put(name, value);
	}
	
	public String getProperty(String name) {
		return properties.get(name);
	}
}




